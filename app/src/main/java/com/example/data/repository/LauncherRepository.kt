package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import com.example.data.db.AppDao
import com.example.data.db.AppMetadataEntity
import com.example.data.db.SettingsDao
import com.example.data.db.UserSettingsEntity
import com.example.data.model.AppItem
import com.example.data.model.AppType
import com.example.data.model.StorageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class LauncherRepository(
    private val context: Context,
    private val appDao: AppDao,
    private val settingsDao: SettingsDao
) {
    private data class CachedEntry<T>(val value: T?)

    private val iconCache = ConcurrentHashMap<String, CachedEntry<Drawable>>()
    private val bannerCache = ConcurrentHashMap<String, CachedEntry<Drawable>>()
    private val labelCache = ConcurrentHashMap<String, String>()
    private val autoBannerPathCache = ConcurrentHashMap<String, CachedEntry<String>>()
    private val packageInfoCache = ConcurrentHashMap<String, PackageVersionInfo>()

    private data class PackageVersionInfo(
        val versionName: String,
        val versionCode: Long,
        val firstInstallTime: Long,
        val lastUpdateTime: Long
    )

    private val refreshTrigger = MutableStateFlow(0L)

    val settingsFlow: Flow<UserSettingsEntity?> = settingsDao.getSettingsFlow()

    val appsFlow: Flow<List<AppItem>> = combine(
        appDao.getAllMetadata(),
        refreshTrigger
    ) { metadataList, _ ->
        metadataList
    }
        .map { metadataList ->
            scanInstalledApps(metadataList.associateBy { it.packageName })
        }
        .flowOn(Dispatchers.IO)

    fun refreshApps(packageName: String? = null) {
        invalidateAppCache(packageName)
        refreshTrigger.value = refreshTrigger.value + 1L
    }

    fun invalidateAppCache(packageName: String? = null) {
        if (packageName != null) {
            iconCache.remove(packageName)
            bannerCache.remove(packageName)
            labelCache.remove(packageName)
            autoBannerPathCache.remove(packageName)
            packageInfoCache.remove(packageName)
        } else {
            iconCache.clear()
            bannerCache.clear()
            labelCache.clear()
            autoBannerPathCache.clear()
            packageInfoCache.clear()
        }
    }

    suspend fun getSettings(): UserSettingsEntity {
        return withContext(Dispatchers.IO) {
            settingsDao.getSettings() ?: UserSettingsEntity().also {
                settingsDao.insertOrUpdate(it)
            }
        }
    }

    suspend fun updateSettings(settings: UserSettingsEntity) {
        withContext(Dispatchers.IO) {
            settingsDao.insertOrUpdate(settings)
        }
    }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) {
        withContext(Dispatchers.IO) {
            val existing = appDao.getMetadata(packageName)
            if (existing != null) {
                appDao.setHidden(packageName, hidden)
            } else {
                appDao.insertOrUpdate(
                    AppMetadataEntity(packageName = packageName, isHidden = hidden)
                )
            }
        }
    }

    suspend fun setAppsHiddenBatch(packageNames: List<String>, hidden: Boolean) {
        withContext(Dispatchers.IO) {
            packageNames.forEach { pkg ->
                val existing = appDao.getMetadata(pkg)
                if (existing != null) {
                    appDao.setHidden(pkg, hidden)
                } else {
                    appDao.insertOrUpdate(
                        AppMetadataEntity(packageName = pkg, isHidden = hidden)
                    )
                }
            }
        }
    }

    suspend fun setAppCustomBanner(packageName: String, bannerPath: String?) {
        withContext(Dispatchers.IO) {
            val existing = appDao.getMetadata(packageName)
            if (existing != null) {
                appDao.setCustomBanner(packageName, bannerPath)
            } else {
                appDao.insertOrUpdate(
                    AppMetadataEntity(packageName = packageName, customBannerPath = bannerPath)
                )
            }
        }
    }

    fun sanitizeFolderName(name: String): String = name.replace(",", " ").trim()

    suspend fun setAppCategory(packageName: String, category: String?) {
        withContext(Dispatchers.IO) {
            val sanitized = category?.let { sanitizeFolderName(it) }
                ?.takeIf { it.isNotEmpty() && !it.equals("All", ignoreCase = true) }
            if (category != null && sanitized == null) return@withContext
            val existing = appDao.getMetadata(packageName)
            if (existing != null) {
                appDao.setCategory(packageName, sanitized)
            } else {
                appDao.insertOrUpdate(
                    AppMetadataEntity(packageName = packageName, category = sanitized)
                )
            }
        }
    }

    suspend fun setAppCustomTitle(packageName: String, customTitle: String?) {
        withContext(Dispatchers.IO) {
            val cleaned = customTitle?.trim()?.takeIf { it.isNotEmpty() }
            val existing = appDao.getMetadata(packageName)
            if (existing != null) {
                appDao.setCustomTitle(packageName, cleaned)
            } else {
                appDao.insertOrUpdate(
                    AppMetadataEntity(packageName = packageName, customTitle = cleaned)
                )
            }
        }
    }

    suspend fun renameCategory(oldCategory: String, newCategory: String) {
        withContext(Dispatchers.IO) {
            val trimmedNew = sanitizeFolderName(newCategory)
            if (trimmedNew.isEmpty() || trimmedNew.equals("All", ignoreCase = true) || oldCategory == trimmedNew) return@withContext
            appDao.renameCategory(oldCategory, trimmedNew)
            val current = getSettings()
            val updatedOrder = current.categoriesOrder
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { if (it == oldCategory) trimmedNew else it }
                .distinct()
                .joinToString(",")
            if (updatedOrder != current.categoriesOrder) {
                settingsDao.insertOrUpdate(current.copy(categoriesOrder = updatedOrder))
            }
        }
    }

    suspend fun deleteFolder(folderName: String, appsInFolder: List<AppItem>) {
        withContext(Dispatchers.IO) {
            appsInFolder.forEach { app ->
                val fallbackCategory = when (app.appType) {
                    AppType.LEANBACK -> "TV Apps"
                    AppType.SIDELOADED -> "Sideloaded"
                    AppType.SYSTEM -> "System"
                    AppType.WEB_SHORTCUT -> "Streaming"
                }
                setAppCategory(app.packageName, fallbackCategory)
            }
            val current = getSettings()
            val updatedOrder = current.categoriesOrder
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() && it != folderName }
                .joinToString(",")
            settingsDao.insertOrUpdate(current.copy(categoriesOrder = updatedOrder))
        }
    }

    suspend fun setFastLaunchKey(packageName: String, key: Int?) {
        withContext(Dispatchers.IO) {
            if (key != null) {
                appDao.clearFastLaunchKey(key)
            }
            val existing = appDao.getMetadata(packageName)
            if (existing != null) {
                appDao.setFastLaunchKey(packageName, key)
            } else {
                appDao.insertOrUpdate(
                    AppMetadataEntity(packageName = packageName, fastLaunchKey = key)
                )
            }
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val existing = appDao.getMetadata(packageName)
            if (existing != null) {
                appDao.incrementLaunchStats(packageName, now)
            } else {
                appDao.insertOrUpdate(
                    AppMetadataEntity(
                        packageName = packageName,
                        launchCount = 1,
                        lastLaunchedTime = now
                    )
                )
            }
        }
    }

    suspend fun saveAppDisplayOrders(orderedPackages: List<String>) {
        withContext(Dispatchers.IO) {
            orderedPackages.forEachIndexed { index, pkg ->
                val existing = appDao.getMetadata(pkg)
                if (existing != null) {
                    appDao.setDisplayOrder(pkg, index)
                } else {
                    appDao.insertOrUpdate(
                        AppMetadataEntity(
                            packageName = pkg,
                            displayOrder = index
                        )
                    )
                }
            }
        }
    }

    suspend fun resetAllLaunchStats() {
        withContext(Dispatchers.IO) {
            appDao.resetAllLaunchStats()
        }
    }

    suspend fun setAppGuestApproved(packageName: String, approved: Boolean) {
        withContext(Dispatchers.IO) {
            val existing = appDao.getMetadata(packageName)
            if (existing != null) {
                appDao.setGuestApproved(packageName, approved)
            } else {
                appDao.insertOrUpdate(
                    AppMetadataEntity(packageName = packageName, isGuestApproved = approved)
                )
            }
        }
    }

    suspend fun setAppsGuestApprovedBatch(packageNames: List<String>, approved: Boolean) {
        withContext(Dispatchers.IO) {
            packageNames.forEach { pkg ->
                val existing = appDao.getMetadata(pkg)
                if (existing != null) {
                    appDao.setGuestApproved(pkg, approved)
                } else {
                    appDao.insertOrUpdate(
                        AppMetadataEntity(packageName = pkg, isGuestApproved = approved)
                    )
                }
            }
        }
    }

    fun normalizeShortcutUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return ""
        val candidate = if (trimmed.contains("://")) {
            trimmed
        } else {
            val rawScheme = try { Uri.parse(trimmed).scheme } catch (_: Exception) { null }
            val looksLikeHostPort = Regex("^[A-Za-z0-9.-]+:\\d+(?:[/?#].*)?$").matches(trimmed)
            if (!rawScheme.isNullOrEmpty() && !looksLikeHostPort) {
                return ""
            }
            val isLocal = trimmed.startsWith("localhost", ignoreCase = true) ||
                trimmed.startsWith("127.") ||
                trimmed.startsWith("192.168.") ||
                trimmed.startsWith("10.") ||
                trimmed.startsWith("172.")
            if (isLocal) "http://$trimmed" else "https://$trimmed"
        }
        return try {
            val parsed = Uri.parse(candidate)
            val scheme = parsed.scheme?.lowercase()
            if (scheme !in setOf("http", "https") || parsed.host.isNullOrBlank()) {
                ""
            } else {
                candidate
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun inferShortcutLabel(url: String): String {
        return try {
            val host = Uri.parse(url).host?.removePrefix("www.")
            if (!host.isNullOrBlank()) host else url.take(28)
        } catch (_: Exception) {
            url.take(28)
        }
    }

    suspend fun upsertWebShortcut(
        existingPackageName: String? = null,
        title: String,
        rawUrl: String,
        category: String = "Streaming"
    ): String = withContext(Dispatchers.IO) {
        val normalizedUrl = normalizeShortcutUrl(rawUrl)
        require(normalizedUrl.isNotBlank()) { "Invalid shortcut URL" }
        val cleanTitle = title.trim().ifBlank { inferShortcutLabel(normalizedUrl) }
        val cleanCategory = sanitizeFolderName(category)
            .takeIf { it.isNotBlank() && !it.equals("All", ignoreCase = true) }
            ?: "Streaming"
        val pkgName = existingPackageName?.takeIf { it.isNotBlank() }
            ?: "web_shortcut_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val existing = appDao.getMetadata(pkgName)
        val now = System.currentTimeMillis()
        appDao.insertOrUpdate(
            AppMetadataEntity(
                packageName = pkgName,
                customBannerPath = existing?.customBannerPath,
                customTitle = cleanTitle,
                category = cleanCategory,
                isHidden = existing?.isHidden ?: false,
                fastLaunchKey = existing?.fastLaunchKey,
                displayOrder = existing?.displayOrder ?: 0,
                launchCount = existing?.launchCount ?: 0,
                lastLaunchedTime = existing?.lastLaunchedTime ?: 0L,
                installedTime = existing?.installedTime?.takeIf { it > 0L } ?: now,
                isGuestApproved = existing?.isGuestApproved ?: false,
                shortcutUrl = normalizedUrl
            )
        )
        invalidateAppCache(pkgName)
        pkgName
    }

    suspend fun deleteWebShortcut(packageName: String) {
        withContext(Dispatchers.IO) {
            appDao.delete(packageName)
            invalidateAppCache(packageName)
        }
    }

    suspend fun clearAllMetadata() {
        withContext(Dispatchers.IO) {
            appDao.clearAll()
            invalidateAppCache()
        }
    }

    fun getStorageInfo(): StorageInfo {
        return try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong

            val totalBytes = totalBlocks * blockSize
            val freeBytes = availableBlocks * blockSize
            val usedBytes = totalBytes - freeBytes
            val percentage = if (totalBytes > 0) (usedBytes.toFloat() / totalBytes.toFloat()) * 100f else 0f

            StorageInfo(totalBytes, freeBytes, usedBytes, percentage)
        } catch (e: Exception) {
            StorageInfo(0, 0, 0, 0f)
        }
    }

    private suspend fun scanInstalledApps(metadataMap: Map<String, AppMetadataEntity>): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager

        // Query Leanback TV Launcher intents
        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val leanbackActivities = try {
            pm.queryIntentActivities(leanbackIntent, 0)
        } catch (e: Throwable) {
            emptyList()
        }.associateBy { it.activityInfo.packageName }

        // Query standard Launcher intents
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val launcherActivities = try {
            pm.queryIntentActivities(launcherIntent, 0)
        } catch (e: Throwable) {
            emptyList()
        }

        val ownPackageName = context.packageName

        val autoFolderBannersAura = File(Environment.getExternalStorageDirectory(), "AuraTV/Banners")
        val autoFolderBannersLegacy = File(Environment.getExternalStorageDirectory(), "GhostLauncher/Banners")

        val items = mutableListOf<AppItem>()
        val processedPackages = mutableSetOf<String>()

        // Combine activities
        val allActivities = (leanbackActivities.values + launcherActivities).distinctBy { it.activityInfo.packageName }

        for (resolveInfo in allActivities) {
            val pkgName = resolveInfo.activityInfo.packageName
            if (pkgName == ownPackageName) continue // Don't show launcher inside launcher
            if (processedPackages.contains(pkgName)) continue
            processedPackages.add(pkgName)

            val isLeanback = leanbackActivities.containsKey(pkgName)
            val isSystem = (resolveInfo.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

            val appType = when {
                isLeanback -> AppType.LEANBACK
                isSystem -> AppType.SYSTEM
                else -> AppType.SIDELOADED
            }

            val meta = metadataMap[pkgName]

            val defaultLabel = labelCache.getOrPut(pkgName) {
                try {
                    val raw = resolveInfo.loadLabel(pm).toString().trim()
                    if (raw.isNotBlank()) raw else pkgName.substringAfterLast('.').ifBlank { pkgName }
                } catch (e: Throwable) {
                    pkgName.substringAfterLast('.').ifBlank { pkgName }
                }
            }
            val label = meta?.customTitle?.trim()?.takeIf { it.isNotBlank() } ?: defaultLabel

            val iconDrawable: Drawable? = iconCache.getOrPut(pkgName) {
                val loaded = try {
                    resolveInfo.loadIcon(pm)
                } catch (e: Throwable) {
                    null
                }
                CachedEntry(loaded)
            }.value

            val bannerDrawable: Drawable? = if (isLeanback) {
                bannerCache.getOrPut(pkgName) {
                    val loaded = try {
                        resolveInfo.activityInfo.loadBanner(pm)
                            ?: resolveInfo.activityInfo.applicationInfo.loadBanner(pm)
                    } catch (e: Throwable) {
                        null
                    }
                    CachedEntry(loaded)
                }.value
            } else {
                null
            }

            // Check auto folder banner: /AuraTV/Banners/pkgName.(png|jpg|jpeg|webp) or legacy /GhostLauncher/Banners/
            var customBannerPath = meta?.customBannerPath
            if (customBannerPath.isNullOrEmpty()) {
                customBannerPath = autoBannerPathCache.getOrPut(pkgName) {
                    var found: String? = null
                    try {
                        val bannerFolders = listOf(autoFolderBannersAura, autoFolderBannersLegacy)
                        val extensions = listOf("png", "jpg", "jpeg", "webp")
                        for (folder in bannerFolders) {
                            if (folder.exists()) {
                                val matchedFile = extensions.map { File(folder, "$pkgName.$it") }.firstOrNull { it.exists() }
                                if (matchedFile != null) {
                                    found = matchedFile.absolutePath
                                    break
                                }
                            }
                        }
                    } catch (_: Throwable) {
                        // Ignore storage access errors on scoped-storage devices
                    }
                    CachedEntry(found)
                }.value
            }

            // Intelligent Auto-Categorization (Games, Media/Streaming, Tools, Work, System)
            val appCategory = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                resolveInfo.activityInfo.applicationInfo.category
            } else {
                -1
            }
            val detectedCategory = when {
                // Category Game check
                meta?.category != null -> meta.category
                isLeanback && (pkgName.contains("game", ignoreCase = true) || (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && appCategory == ApplicationInfo.CATEGORY_GAME)) -> "Games"
                (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && appCategory == ApplicationInfo.CATEGORY_GAME) ||
                        pkgName.contains(".game", ignoreCase = true) ||
                        label.contains("game", ignoreCase = true) -> "Games"
                // Media / Audio / Video / Streaming check
                (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O && (appCategory == ApplicationInfo.CATEGORY_AUDIO || appCategory == ApplicationInfo.CATEGORY_VIDEO)) ||
                        pkgName.contains("youtube", ignoreCase = true) ||
                        pkgName.contains("netflix", ignoreCase = true) ||
                        pkgName.contains("media", ignoreCase = true) ||
                        pkgName.contains("video", ignoreCase = true) ||
                        pkgName.contains("music", ignoreCase = true) ||
                        pkgName.contains("player", ignoreCase = true) ||
                        pkgName.contains("stream", ignoreCase = true) ||
                        pkgName.contains("plex", ignoreCase = true) ||
                        pkgName.contains("kodi", ignoreCase = true) ||
                        pkgName.contains("spotify", ignoreCase = true) ||
                        pkgName.contains("twitch", ignoreCase = true) ||
                        label.contains("stream", ignoreCase = true) ||
                        label.contains("tv", ignoreCase = true) ||
                        label.contains("music", ignoreCase = true) ||
                        label.contains("player", ignoreCase = true) -> "Media"
                // Tools / Utilities
                pkgName.contains("tool", ignoreCase = true) ||
                        pkgName.contains("util", ignoreCase = true) ||
                        pkgName.contains("clean", ignoreCase = true) ||
                        pkgName.contains("file", ignoreCase = true) ||
                        pkgName.contains("speed", ignoreCase = true) ||
                        pkgName.contains("test", ignoreCase = true) ||
                        pkgName.contains("browser", ignoreCase = true) ||
                        pkgName.contains("manager", ignoreCase = true) ||
                        pkgName.contains("explorer", ignoreCase = true) ||
                        label.contains("file", ignoreCase = true) ||
                        label.contains("cleaner", ignoreCase = true) ||
                        label.contains("tool", ignoreCase = true) -> "Tools"
                // System apps
                isSystem -> "System"
                // Leanback TV apps
                isLeanback -> "TV Apps"
                // Default Sideloaded
                else -> "Sideloaded"
            }

            val category = meta?.category ?: detectedCategory
            val isHidden = meta?.isHidden ?: false
            val fastLaunchKey = meta?.fastLaunchKey

            val pkgInfo = packageInfoCache.getOrPut(pkgName) {
                var vName = ""
                var vCode = 0L
                var fInstall = 0L
                var lUpdate = 0L
                try {
                    val pInfo = pm.getPackageInfo(pkgName, 0)
                    vName = pInfo.versionName ?: ""
                    vCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        pInfo.longVersionCode
                    } else {
                        @Suppress("DEPRECATION")
                        pInfo.versionCode.toLong()
                    }
                    fInstall = pInfo.firstInstallTime
                    lUpdate = pInfo.lastUpdateTime
                } catch (e: Throwable) {
                    // ignore
                }
                PackageVersionInfo(vName, vCode, fInstall, lUpdate)
            }

            items.add(
                AppItem(
                    packageName = pkgName,
                    activityName = resolveInfo.activityInfo.name,
                    label = label.ifBlank { pkgName.substringAfterLast('.').ifBlank { pkgName } },
                    iconDrawable = iconDrawable,
                    bannerDrawable = bannerDrawable,
                    customBannerPath = customBannerPath,
                    appType = appType,
                    category = category,
                    isHidden = isHidden,
                    fastLaunchKey = fastLaunchKey,
                    isSystem = isSystem,
                    versionName = pkgInfo.versionName,
                    versionCode = pkgInfo.versionCode,
                    firstInstallTime = pkgInfo.firstInstallTime,
                    lastUpdateTime = pkgInfo.lastUpdateTime,
                    launchCount = meta?.launchCount ?: 0,
                    lastLaunchedTime = meta?.lastLaunchedTime ?: 0L,
                    customTitle = meta?.customTitle?.trim()?.takeIf { it.isNotBlank() },
                    displayOrder = meta?.displayOrder ?: 0,
                    isGuestApproved = meta?.isGuestApproved ?: false,
                    shortcutUrl = null
                )
            )
        }

        // Include custom Web & URL shortcuts stored in metadataMap
        metadataMap.values
            .filter { !it.shortcutUrl.isNullOrBlank() && !processedPackages.contains(it.packageName) }
            .forEach { meta ->
                val url = meta.shortcutUrl!!.trim()
                val title = meta.customTitle?.trim()?.takeIf { it.isNotBlank() } ?: inferShortcutLabel(url)
                items.add(
                    AppItem(
                        packageName = meta.packageName,
                        activityName = "",
                        label = title,
                        iconDrawable = null,
                        bannerDrawable = null,
                        customBannerPath = meta.customBannerPath,
                        appType = AppType.WEB_SHORTCUT,
                        category = meta.category?.takeIf { it.isNotBlank() } ?: "Streaming",
                        isHidden = meta.isHidden,
                        fastLaunchKey = meta.fastLaunchKey,
                        isSystem = false,
                        versionName = "URL",
                        versionCode = 1L,
                        firstInstallTime = meta.installedTime,
                        lastUpdateTime = meta.installedTime,
                        launchCount = meta.launchCount,
                        lastLaunchedTime = meta.lastLaunchedTime,
                        customTitle = meta.customTitle?.trim()?.takeIf { it.isNotBlank() },
                        displayOrder = meta.displayOrder,
                        isGuestApproved = meta.isGuestApproved,
                        shortcutUrl = url
                    )
                )
            }

        items.sortedWith(
            compareBy<AppItem> { if (it.category == "Favorites") 0 else 1 }
                .thenBy { it.label.lowercase() }
        )
    }

    suspend fun exportBackupJson(metadataList: List<AppMetadataEntity>, settings: UserSettingsEntity): String {
        return withContext(Dispatchers.IO) {
            val list = if (metadataList.isEmpty()) appDao.getAllMetadataList() else metadataList
            val root = JSONObject()
            val settingsObj = JSONObject().apply {
                put("columnsCount", settings.columnsCount)
                put("showLabels", settings.showLabels)
                put("cardRatio", settings.cardRatio)
                put("wallpaperUri", settings.wallpaperUri ?: "")
                put("wallpaperDimLevel", settings.wallpaperDimLevel.toDouble())
                put("reduceMotion", settings.reduceMotion)
                put("showStorageWidget", settings.showStorageWidget)
                put("showClockWidget", settings.showClockWidget)
                put("categoriesOrder", settings.categoriesOrder)
                put("accentColorHex", settings.accentColorHex)
                put("usePaletteExtraction", settings.usePaletteExtraction)
                put("showCategoryHeaders", settings.showCategoryHeaders)
                put("screensaverTimeoutMinutes", settings.screensaverTimeoutMinutes)
                put("sortOrder", settings.sortOrder)
                put("vaultSequence", settings.vaultSequence)
                put("autoHideSideloaded", settings.autoHideSideloaded)
                put("vaultPinHash", settings.vaultPinHash)
                put("use24HourClock", settings.use24HourClock)
                put("showSpotlightBanner", settings.showSpotlightBanner)
                put("screensaverStyle", settings.screensaverStyle)
                put("screensaverWallpaperTint", settings.screensaverWallpaperTint)
                put("screensaverCustomText", settings.screensaverCustomText)
                put("screensaverBrightness", settings.screensaverBrightness.toDouble())
                put("screensaverShowDate", settings.screensaverShowDate)
                put("screensaverAutoHideHints", settings.screensaverAutoHideHints)
                put("showNetworkWidget", settings.showNetworkWidget)
                put("showAppBadges", settings.showAppBadges)
                put("showQuickLaunchRow", settings.showQuickLaunchRow)
                put("pinnedSpotlightPackage", settings.pinnedSpotlightPackage)
                put("startupAppPackage", settings.startupAppPackage)
                put("isGuestModeEnabled", settings.isGuestModeEnabled)
                put("focusClickSoundEnabled", settings.focusClickSoundEnabled)
                put("nightDimEnabled", settings.nightDimEnabled)
                put("nightDimStartHour", settings.nightDimStartHour)
                put("nightDimEndHour", settings.nightDimEndHour)
                put("layoutMode", settings.layoutMode)
                put("overscanMarginDp", settings.overscanMarginDp)
            }
            root.put("settings", settingsObj)

            val metaArray = JSONArray()
            for (m in list) {
                val item = JSONObject().apply {
                    put("packageName", m.packageName)
                    put("customBannerPath", m.customBannerPath ?: "")
                    put("customTitle", m.customTitle ?: "")
                    put("category", m.category ?: "")
                    put("isHidden", m.isHidden)
                    put("fastLaunchKey", m.fastLaunchKey ?: -1)
                    put("displayOrder", m.displayOrder)
                    put("launchCount", m.launchCount)
                    put("lastLaunchedTime", m.lastLaunchedTime)
                    put("isGuestApproved", m.isGuestApproved)
                    put("shortcutUrl", m.shortcutUrl ?: "")
                }
                metaArray.put(item)
            }
            root.put("apps", metaArray)
            root.toString(2)
        }
    }

    suspend fun importBackupJson(jsonString: String) {
        importConfigJson(jsonString)
    }

    suspend fun exportConfigJson(metadataList: List<AppMetadataEntity>, settings: UserSettingsEntity): String {
        return exportBackupJson(metadataList, settings)
    }

    suspend fun importConfigJson(jsonString: String) {
        withContext(Dispatchers.IO) {
            val root = JSONObject(jsonString)
            if (root.has("settings")) {
                val s = root.getJSONObject("settings")
                val current = getSettings()
                val rawVaultSeq = s.optString("vaultSequence", current.vaultSequence)
                val validVaultSeq = rawVaultSeq.split(",")
                    .map { it.trim().uppercase() }
                    .filter { it in setOf("UP", "DOWN", "LEFT", "RIGHT") }
                    .takeIf { it.size >= 4 }
                    ?.joinToString(",")
                    ?: current.vaultSequence
                val validCategoriesOrder = s.optString("categoriesOrder", current.categoriesOrder)
                    .split(",")
                    .map { sanitizeFolderName(it) }
                    .filter { it.isNotEmpty() && !it.equals("All", ignoreCase = true) }
                    .distinct()
                    .joinToString(",")
                    .ifBlank { current.categoriesOrder }
                val rawAccentHex = s.optString("accentColorHex", current.accentColorHex).trim()
                val validAccentHex = rawAccentHex
                    .takeIf { Regex("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$").matches(it) }
                    ?: current.accentColorHex
                val validSortOrder = s.optString("sortOrder", current.sortOrder)
                    .takeIf {
                        it in setOf(
                            "ALPHABETICAL",
                            "CUSTOM",
                            "RECENTLY_USED",
                            "FREQUENTLY_USED",
                            "INSTALL_DATE"
                        )
                    }
                    ?: current.sortOrder
                val validScreensaverStyle = s.optString("screensaverStyle", current.screensaverStyle)
                    .takeIf {
                        it in setOf(
                            "DIGITAL",
                            "MINIMAL",
                            "AMBIENT_RING",
                            "AMBIENT_DECK",
                            "FLIP_CLOCK",
                            "ANALOG",
                            "PURE_BLACK"
                        )
                    }
                    ?: current.screensaverStyle
                val updated = current.copy(
                    columnsCount = s.optInt("columnsCount", current.columnsCount).coerceIn(4, 7),
                    showLabels = s.optBoolean("showLabels", current.showLabels),
                    cardRatio = s.optString("cardRatio", current.cardRatio).takeIf { it == "16:9" || it == "1:1" } ?: current.cardRatio,
                    wallpaperUri = s.optString("wallpaperUri", current.wallpaperUri ?: "").ifBlank { null },
                    wallpaperDimLevel = s.optDouble("wallpaperDimLevel", current.wallpaperDimLevel.toDouble()).toFloat().coerceIn(0f, 0.9f),
                    reduceMotion = s.optBoolean("reduceMotion", current.reduceMotion),
                    showStorageWidget = s.optBoolean("showStorageWidget", current.showStorageWidget),
                    showClockWidget = s.optBoolean("showClockWidget", current.showClockWidget),
                    categoriesOrder = validCategoriesOrder,
                    accentColorHex = validAccentHex,
                    usePaletteExtraction = s.optBoolean("usePaletteExtraction", current.usePaletteExtraction),
                    showCategoryHeaders = s.optBoolean("showCategoryHeaders", current.showCategoryHeaders),
                    screensaverTimeoutMinutes = s.optInt("screensaverTimeoutMinutes", current.screensaverTimeoutMinutes).coerceAtLeast(0),
                    sortOrder = validSortOrder,
                    vaultSequence = validVaultSeq,
                    autoHideSideloaded = s.optBoolean("autoHideSideloaded", current.autoHideSideloaded),
                    vaultPinHash = s.optString("vaultPinHash", current.vaultPinHash),
                    use24HourClock = s.optBoolean("use24HourClock", current.use24HourClock),
                    showSpotlightBanner = s.optBoolean("showSpotlightBanner", current.showSpotlightBanner),
                    screensaverStyle = validScreensaverStyle,
                    screensaverWallpaperTint = s.optBoolean("screensaverWallpaperTint", current.screensaverWallpaperTint),
                    screensaverCustomText = s.optString("screensaverCustomText", current.screensaverCustomText).take(36),
                    screensaverBrightness = s.optDouble("screensaverBrightness", current.screensaverBrightness.toDouble()).toFloat().coerceIn(0.2f, 1.0f),
                    screensaverShowDate = s.optBoolean("screensaverShowDate", current.screensaverShowDate),
                    screensaverAutoHideHints = s.optBoolean("screensaverAutoHideHints", current.screensaverAutoHideHints),
                    showNetworkWidget = s.optBoolean("showNetworkWidget", current.showNetworkWidget),
                    showAppBadges = s.optBoolean("showAppBadges", current.showAppBadges),
                    showQuickLaunchRow = s.optBoolean("showQuickLaunchRow", current.showQuickLaunchRow),
                    pinnedSpotlightPackage = s.optString("pinnedSpotlightPackage", current.pinnedSpotlightPackage),
                    startupAppPackage = s.optString("startupAppPackage", current.startupAppPackage),
                    isGuestModeEnabled = s.optBoolean("isGuestModeEnabled", current.isGuestModeEnabled),
                    focusClickSoundEnabled = s.optBoolean("focusClickSoundEnabled", current.focusClickSoundEnabled),
                    nightDimEnabled = s.optBoolean("nightDimEnabled", current.nightDimEnabled),
                    nightDimStartHour = s.optInt("nightDimStartHour", current.nightDimStartHour).coerceIn(0, 23),
                    nightDimEndHour = s.optInt("nightDimEndHour", current.nightDimEndHour).coerceIn(0, 23),
                    layoutMode = s.optString("layoutMode", current.layoutMode).takeIf { it == "GRID" || it == "ROWS" } ?: current.layoutMode,
                    overscanMarginDp = s.optInt("overscanMarginDp", current.overscanMarginDp).coerceIn(0, 48)
                )
                settingsDao.insertOrUpdate(updated)
            }

            if (root.has("apps")) {
                val arr = root.getJSONArray("apps")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val pkg = obj.optString("packageName")
                    if (pkg.isNotEmpty()) {
                        val existing = appDao.getMetadata(pkg)
                        val banner = obj.optString("customBannerPath").takeIf { it.isNotEmpty() }
                        val title = obj.optString("customTitle").takeIf { it.isNotEmpty() }
                        val cat = sanitizeFolderName(obj.optString("category"))
                            .takeIf { it.isNotEmpty() && !it.equals("All", ignoreCase = true) }
                        val isHidden = obj.optBoolean("isHidden", false)
                        val key = obj.optInt("fastLaunchKey", -1).takeIf { it in 0..9 }
                        if (key != null) {
                            appDao.clearFastLaunchKey(key)
                        }
                        val displayOrder = obj.optInt("displayOrder", existing?.displayOrder ?: 0)
                        val launchCount = obj.optInt("launchCount", existing?.launchCount ?: 0)
                        val lastLaunched = obj.optLong("lastLaunchedTime", existing?.lastLaunchedTime ?: 0L)
                        val isGuestApproved = obj.optBoolean("isGuestApproved", existing?.isGuestApproved ?: false)
                        val shortcutUrl = obj.optString("shortcutUrl")
                            .takeIf { it.isNotEmpty() }
                            ?.let { normalizeShortcutUrl(it).takeIf { u -> u.isNotBlank() } }

                        appDao.insertOrUpdate(
                            AppMetadataEntity(
                                packageName = pkg,
                                customBannerPath = banner,
                                customTitle = title,
                                category = cat,
                                isHidden = isHidden,
                                fastLaunchKey = key,
                                displayOrder = displayOrder,
                                launchCount = launchCount,
                                lastLaunchedTime = lastLaunched,
                                installedTime = existing?.installedTime ?: 0L,
                                isGuestApproved = isGuestApproved,
                                shortcutUrl = shortcutUrl
                            )
                        )
                    }
                }
            }
            invalidateAppCache()
        }
    }

    data class BackupPreviewSummary(
        val hasSettings: Boolean,
        val columnsCount: Int,
        val cardRatio: String,
        val sortOrder: String,
        val hasCustomVaultPin: Boolean,
        val startupAppPackage: String,
        val appsCount: Int,
        val hiddenCount: Int,
        val hotkeysCount: Int,
        val customBannersCount: Int,
        val customTitlesCount: Int
    )

    fun parseBackupPreview(jsonString: String): BackupPreviewSummary {
        val root = JSONObject(jsonString)
        val hasSettings = root.has("settings")
        val hasApps = root.has("apps")
        if (!hasSettings && !hasApps) {
            throw IllegalArgumentException("Invalid Aura TV backup file")
        }
        val s = if (hasSettings) root.optJSONObject("settings") else null
        val arr = if (hasApps) root.optJSONArray("apps") else null

        var hiddenCount = 0
        var hotkeysCount = 0
        var customBannersCount = 0
        var customTitlesCount = 0
        val appsCount = arr?.length() ?: 0

        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (obj.optBoolean("isHidden", false)) hiddenCount++
                if (obj.optInt("fastLaunchKey", -1) in 0..9) hotkeysCount++
                if (obj.optString("customBannerPath", "").isNotBlank()) customBannersCount++
                if (obj.optString("customTitle", "").isNotBlank()) customTitlesCount++
            }
        }

        return BackupPreviewSummary(
            hasSettings = hasSettings,
            columnsCount = s?.optInt("columnsCount", 5) ?: 5,
            cardRatio = s?.optString("cardRatio", "16:9") ?: "16:9",
            sortOrder = s?.optString("sortOrder", "ALPHABETICAL") ?: "ALPHABETICAL",
            hasCustomVaultPin = s?.optString("vaultPinHash", "")?.isNotBlank() == true,
            startupAppPackage = s?.optString("startupAppPackage", "") ?: "",
            appsCount = appsCount,
            hiddenCount = hiddenCount,
            hotkeysCount = hotkeysCount,
            customBannersCount = customBannersCount,
            customTitlesCount = customTitlesCount
        )
    }
}
