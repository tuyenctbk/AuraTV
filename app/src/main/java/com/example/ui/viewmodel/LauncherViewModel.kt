package com.example.ui.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.example.R
import com.example.data.db.AppMetadataEntity
import com.example.data.db.GhostDatabase
import com.example.data.db.UserSettingsEntity
import com.example.data.model.AppItem
import com.example.data.model.AppType
import com.example.data.model.StorageInfo
import com.example.data.repository.LauncherRepository
import com.soloprono.auratv.core.network.AssetCacheManager
import com.soloprono.auratv.core.storage.HubPreferences
import com.soloprono.auratv.core.storage.HubSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LauncherRepository
    private val hubPreferences = HubPreferences(application)
    private val assetCacheManager = AssetCacheManager(application)
    val hubSettings: StateFlow<HubSettings> = hubPreferences.settings
    val cacheUsageMb = MutableStateFlow(0f)
    private val _isSettingsLoaded = MutableStateFlow(false)
    val isSettingsLoaded: StateFlow<Boolean> = _isSettingsLoaded
    private val _isAppsLoaded = MutableStateFlow(false)
    val isAppsLoaded: StateFlow<Boolean> = _isAppsLoaded
    val settings: StateFlow<UserSettingsEntity>
    val allApps: StateFlow<List<AppItem>>

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val isVaultUnlocked = MutableStateFlow(false)
    val storageInfo = MutableStateFlow(StorageInfo(0, 0, 0, 0f))
    val statusMessage = MutableStateFlow<String?>(null)

    // Dialog state
    val selectedAppForOptions = MutableStateFlow<AppItem?>(null)
    val showSettings = MutableStateFlow(false)
    val showHelpOverlay = MutableStateFlow(false)
    val showVaultUnlockModal = MutableStateFlow(false)
    val showCustomBannerDialogForApp = MutableStateFlow<AppItem?>(null)
    val showHotkeyDialogForApp = MutableStateFlow<AppItem?>(null)
    val showCategoryDialogForApp = MutableStateFlow<AppItem?>(null)
    val showTransparencyNotice = MutableStateFlow(false)
    val showAppVisibilityManager = MutableStateFlow(false)
    val showFolderManager = MutableStateFlow(false)
    val showRenameDialogForApp = MutableStateFlow<AppItem?>(null)
    val showVaultSettings = MutableStateFlow(false)
    val showUsageInsights = MutableStateFlow(false)
    val showTvSearchDialog = MutableStateFlow(false)
    val showStartupAppPicker = MutableStateFlow(false)
    val hasHandledStartupAutoLaunch = MutableStateFlow(false)
    val showGuestModeManager = MutableStateFlow(false)
    val showGuestExitDialog = MutableStateFlow(false)
    val showWebShortcutDialog = MutableStateFlow(false)
    val editingWebShortcut = MutableStateFlow<AppItem?>(null)
    val sleepTimerRemainingSeconds = MutableStateFlow<Int?>(null)
    val sleepTimerScreensaverRequested = MutableStateFlow(false)
    val showQuickPanel = MutableStateFlow(false)
    val isReorderMode = MutableStateFlow(false)
    val showOverscanCalibrator = MutableStateFlow(false)
    private var sleepTimerJob: Job? = null

    private val isFirebaseAvailable: Boolean by lazy {
        try {
            val apps = FirebaseApp.getApps(application)
            apps.isNotEmpty() && !FirebaseApp.getInstance().options.applicationId.isNullOrBlank()
        } catch (e: Exception) {
            false
        }
    }

    private val firebaseAnalytics: FirebaseAnalytics? by lazy {
        if (isFirebaseAvailable) {
            try {
                FirebaseAnalytics.getInstance(application)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    private fun safeLogEvent(name: String, params: Bundle? = null) {
        try {
            firebaseAnalytics?.logEvent(name, params)
        } catch (_: Exception) {}
    }

    // D-Pad secret sequence tracking
    private val keySequenceList = mutableListOf<String>()

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val pkgName = intent?.data?.schemeSpecificPart
            if (!pkgName.isNullOrBlank()) {
                repository.refreshApps(pkgName)
            } else {
                repository.refreshApps()
            }
            refreshStorage()
        }
    }

    init {
        if (isFirebaseAvailable) {
            try {
                FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
                val remoteConfig = FirebaseRemoteConfig.getInstance()
                remoteConfig.setConfigSettingsAsync(
                    FirebaseRemoteConfigSettings.Builder()
                        .setMinimumFetchIntervalInSeconds(3600)
                        .build()
                ).addOnCompleteListener {
                    try {
                        remoteConfig.fetchAndActivate()
                    } catch (_: Exception) {}
                }
            } catch (e: Exception) {
                // Ignored if google-services.json not configured
            }
        }

        safeLogEvent("app_started", null)

        val db = GhostDatabase.getInstance(application)
        repository = LauncherRepository(application, db.appDao(), db.settingsDao())

        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_PACKAGE_ADDED)
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addAction(Intent.ACTION_PACKAGE_CHANGED)
                addDataScheme("package")
            }
            ContextCompat.registerReceiver(application, packageChangeReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } catch (_: Exception) {
        }

        settings = repository.settingsFlow
            .onEach { _isSettingsLoaded.value = true }
            .map { s -> s ?: UserSettingsEntity() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = UserSettingsEntity()
            )

        allApps = repository.appsFlow
            .onEach { _isAppsLoaded.value = true }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

        refreshStorage()
        checkTransparencyNotice()
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val s = repository.getSettings().copy(
                isOnboardingCompleted = true,
                hasAcceptedTransparency = true
            )
            repository.updateSettings(s)
            showTransparencyNotice.value = false
            safeLogEvent("onboarding_completed", null)
        }
    }

    fun refreshStorage() {
        viewModelScope.launch(Dispatchers.IO) {
            storageInfo.value = repository.getStorageInfo()
            cacheUsageMb.value = assetCacheManager.getTotalCacheUsageMb()
        }
    }

    fun setMediaCacheCapMb(capMb: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            assetCacheManager.setCacheCapMb(capMb)
            cacheUsageMb.value = assetCacheManager.getTotalCacheUsageMb()
        }
    }

    fun setShowSoloPronoShelf(show: Boolean) {
        hubPreferences.setShowSoloPronoShelf(show)
    }

    fun refreshInstalledApps(showToast: Boolean = false) {
        repository.refreshApps()
        refreshStorage()
        if (showToast) {
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.quick_panel_refreshed_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun checkTransparencyNotice() {
        viewModelScope.launch {
            val s = repository.getSettings()
            if (!s.hasAcceptedTransparency && s.isOnboardingCompleted) {
                showTransparencyNotice.value = true
            }
        }
    }

    fun acceptTransparencyNotice() {
        viewModelScope.launch {
            val s = repository.getSettings().copy(hasAcceptedTransparency = true)
            repository.updateSettings(s)
            showTransparencyNotice.value = false
        }
    }

    private fun recordSuccessfulLaunch(app: AppItem) {
        viewModelScope.launch {
            repository.recordAppLaunch(app.packageName)
            val latest = repository.getSettings()
            val newCount = latest.appLaunchCount + 1
            repository.updateSettings(latest.copy(appLaunchCount = newCount))
        }
        safeLogEvent("app_launched", Bundle().apply {
            putString("app_type", app.appType.name)
        })
    }

    fun launchApp(app: AppItem) {
        try {
            val url = app.shortcutUrl?.trim()
            if (!url.isNullOrEmpty()) {
                val uri = Uri.parse(url)
                val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    getApplication<Application>().startActivity(browserIntent)
                    recordSuccessfulLaunch(app)
                } catch (_: Exception) {
                    Toast.makeText(
                        getApplication(),
                        getApplication<Application>().getString(R.string.unable_to_open_url_format, app.label),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return
            }

            val pm = getApplication<Application>().packageManager
            val intent = if (app.appType == AppType.LEANBACK) {
                pm.getLeanbackLaunchIntentForPackage(app.packageName)
                    ?: pm.getLaunchIntentForPackage(app.packageName)
            } else {
                pm.getLaunchIntentForPackage(app.packageName)
                    ?: pm.getLeanbackLaunchIntentForPackage(app.packageName)
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                getApplication<Application>().startActivity(intent)
                recordSuccessfulLaunch(app)
            } else {
                Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.unable_to_launch_format, app.label), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            if (isFirebaseAvailable) {
                try {
                    FirebaseCrashlytics.getInstance().recordException(e)
                } catch (_: Exception) {}
            }
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.error_launching_format, app.label, e.localizedMessage ?: ""), Toast.LENGTH_SHORT).show()
        }
    }

    fun uninstallApp(app: AppItem) {
        try {
            if (app.isSystem) {
                Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.uninstall_system_app_warning), Toast.LENGTH_SHORT).show()
                openAppDetails(app)
                return
            }
            val intent = Intent(Intent.ACTION_UNINSTALL_PACKAGE).apply {
                data = Uri.parse("package:${app.packageName}")
                putExtra(Intent.EXTRA_RETURN_RESULT, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            getApplication<Application>().startActivity(intent)
            safeLogEvent("app_uninstall_requested", Bundle().apply {
                putString("app_type", app.appType.name)
            })
        } catch (e: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.parse("package:${app.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                getApplication<Application>().startActivity(fallbackIntent)
            } catch (ex: Exception) {
                Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.uninstall_failed_format, ex.localizedMessage ?: ""), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun setSortOrder(sortOrder: String) {
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(sortOrder = sortOrder))
        }
    }

    fun moveAppInOrder(app: AppItem, delta: Int, orderedSiblings: List<AppItem>, showFeedbackToast: Boolean = true) {
        val currentIndex = orderedSiblings.indexOfFirst { it.packageName == app.packageName }
        if (currentIndex == -1) return
        val targetIndex = (currentIndex + delta).coerceIn(0, orderedSiblings.lastIndex)
        if (targetIndex == currentIndex) return

        val mutable = orderedSiblings.map { it.packageName }.toMutableList()
        val moved = mutable.removeAt(currentIndex)
        mutable.add(targetIndex, moved)

        viewModelScope.launch {
            repository.saveAppDisplayOrders(mutable)
            val current = repository.getSettings()
            if (current.sortOrder != "CUSTOM") {
                repository.updateSettings(current.copy(sortOrder = "CUSTOM"))
            }
            val updatedItem = app.copy(displayOrder = targetIndex)
            if (selectedAppForOptions.value?.packageName == app.packageName) {
                selectedAppForOptions.value = updatedItem
            }
            if (showFeedbackToast) {
                Toast.makeText(
                    getApplication(),
                    getApplication<Application>().getString(
                        if (delta < 0) R.string.app_moved_left_toast else R.string.app_moved_right_toast,
                        app.label
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun toggleQuickPanel() {
        showQuickPanel.value = !showQuickPanel.value
    }

    fun setLayoutMode(mode: String) {
        val cleanMode = if (mode == "ROWS") "ROWS" else "GRID"
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(layoutMode = cleanMode))
        }
    }

    fun toggleLayoutMode() {
        val next = if (settings.value.layoutMode == "ROWS") "GRID" else "ROWS"
        setLayoutMode(next)
    }

    fun toggleReorderMode() {
        val next = !isReorderMode.value
        isReorderMode.value = next
        if (next) {
            showQuickPanel.value = false
        }
    }

    fun toggleNightDim() {
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(nightDimEnabled = !current.nightDimEnabled))
        }
    }

    fun cycleSleepTimer() {
        val currentSecs = sleepTimerRemainingSeconds.value ?: 0
        val nextMinutes = when {
            currentSecs <= 0 -> 15
            currentSecs <= 15 * 60 -> 30
            currentSecs <= 30 * 60 -> 60
            currentSecs <= 60 * 60 -> 90
            else -> 0
        }
        startSleepTimer(nextMinutes)
    }

    fun setOverscanMarginDp(marginDp: Int) {
        val clamped = marginDp.coerceIn(0, 48)
        viewModelScope.launch {
            val current = repository.getSettings()
            if (current.overscanMarginDp != clamped) {
                repository.updateSettings(current.copy(overscanMarginDp = clamped))
            }
        }
    }

    fun launchAppByHotkey(key: Int): Boolean {
        val currentSettings = settings.value
        val guestMode = currentSettings.isGuestModeEnabled
        val matchingApp = allApps.value.firstOrNull { app ->
            app.fastLaunchKey == key &&
                (!app.isHidden || isVaultUnlocked.value) &&
                (!currentSettings.autoHideSideloaded || app.appType != AppType.SIDELOADED || isVaultUnlocked.value) &&
                (!guestMode || app.isGuestApproved)
        }
        if (matchingApp != null) {
            launchApp(matchingApp)
            return true
        }
        return false
    }

    fun openAppDetails(app: AppItem) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${app.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.failed_open_app_info), Toast.LENGTH_SHORT).show()
        }
    }

    fun openNetworkSettings() {
        val app = getApplication<Application>()
        val candidates = listOf(
            Settings.ACTION_WIFI_SETTINGS,
            Settings.ACTION_WIRELESS_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in candidates) {
            try {
                val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                app.startActivity(intent)
                return
            } catch (_: Exception) {
            }
        }
        Toast.makeText(app, app.getString(R.string.unable_open_network_settings), Toast.LENGTH_SHORT).show()
    }

    fun openStorageSettings() {
        val app = getApplication<Application>()
        val candidates = listOf(
            Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            Settings.ACTION_MEMORY_CARD_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in candidates) {
            try {
                val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                app.startActivity(intent)
                return
            } catch (_: Exception) {
            }
        }
        Toast.makeText(app, app.getString(R.string.unable_open_storage_settings), Toast.LENGTH_SHORT).show()
    }

    fun openDisplaySettings() = launchSettingsIntent(
        listOf(Settings.ACTION_DISPLAY_SETTINGS, Settings.ACTION_SETTINGS),
        R.string.unable_open_system_settings
    )

    fun openSoundSettings() = launchSettingsIntent(
        listOf(Settings.ACTION_SOUND_SETTINGS, Settings.ACTION_SETTINGS),
        R.string.unable_open_system_settings
    )

    fun openBluetoothSettings() = launchSettingsIntent(
        listOf(Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS, Settings.ACTION_SETTINGS),
        R.string.unable_open_system_settings
    )

    fun openSystemSettings() = launchSettingsIntent(
        listOf(Settings.ACTION_SETTINGS),
        R.string.unable_open_system_settings
    )

    private fun launchSettingsIntent(actions: List<String>, errorResId: Int) {
        val app = getApplication<Application>()
        for (action in actions) {
            try {
                val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                app.startActivity(intent)
                return
            } catch (_: Exception) {
            }
        }
        Toast.makeText(app, app.getString(errorResId), Toast.LENGTH_SHORT).show()
    }

    fun resetLaunchStats() {
        viewModelScope.launch {
            repository.resetAllLaunchStats()
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.usage_stats_reset_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun toggleAppFavorite(app: AppItem) {
        viewModelScope.launch {
            val newCat = if (app.category == "Favorites") {
                when (app.appType) {
                    AppType.LEANBACK -> "TV Apps"
                    AppType.SIDELOADED -> "Sideloaded"
                    AppType.SYSTEM -> "System"
                    AppType.WEB_SHORTCUT -> "Streaming"
                }
            } else {
                "Favorites"
            }
            repository.setAppCategory(app.packageName, newCat)
            Toast.makeText(
                getApplication(),
                if (newCat == "Favorites") getApplication<Application>().getString(R.string.app_added_favorites, app.label) else getApplication<Application>().getString(R.string.app_removed_favorites, app.label),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun toggleAppHidden(app: AppItem) {
        viewModelScope.launch {
            val nextState = !app.isHidden
            repository.setAppHidden(app.packageName, nextState)
            Toast.makeText(
                getApplication(),
                if (nextState) getApplication<Application>().getString(R.string.app_hidden_format, app.label) else getApplication<Application>().getString(R.string.app_unhidden_format, app.label),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun unhideAllApps() {
        val hiddenPackages = allApps.value.filter { it.isHidden }.map { it.packageName }
        if (hiddenPackages.isEmpty()) return
        viewModelScope.launch {
            repository.setAppsHiddenBatch(hiddenPackages, false)
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.bulk_unhidden_toast, hiddenPackages.size),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun hideAllSideloadedApps() {
        val sideloadedPackages = allApps.value
            .filter { it.appType == AppType.SIDELOADED && !it.isHidden }
            .map { it.packageName }
        if (sideloadedPackages.isEmpty()) return
        viewModelScope.launch {
            repository.setAppsHiddenBatch(sideloadedPackages, true)
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.bulk_hidden_sideloaded_toast, sideloadedPackages.size),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun setCustomBanner(app: AppItem, bannerPath: String?) {
        viewModelScope.launch {
            repository.setAppCustomBanner(app.packageName, bannerPath)
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.banner_updated_format, app.label), Toast.LENGTH_SHORT).show()
        }
    }

    fun setAppCategory(app: AppItem, category: String) {
        val sanitized = repository.sanitizeFolderName(category)
        if (sanitized.isEmpty() || sanitized.equals("All", ignoreCase = true)) return
        viewModelScope.launch {
            repository.setAppCategory(app.packageName, sanitized)
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.moved_category_format, app.label, sanitized), Toast.LENGTH_SHORT).show()
        }
    }

    fun setCustomTitle(app: AppItem, customTitle: String?) {
        viewModelScope.launch {
            val cleaned = customTitle?.trim()?.takeIf { it.isNotEmpty() }
            repository.setAppCustomTitle(app.packageName, cleaned)
            val toastText = if (cleaned != null) {
                getApplication<Application>().getString(R.string.app_renamed_toast, cleaned)
            } else {
                getApplication<Application>().getString(R.string.app_name_reset_toast)
            }
            Toast.makeText(getApplication(), toastText, Toast.LENGTH_SHORT).show()
        }
    }

    fun createFolder(folderName: String) {
        val trimmed = repository.sanitizeFolderName(folderName)
        if (trimmed.isEmpty() || trimmed.equals("All", ignoreCase = true)) return
        viewModelScope.launch {
            val current = repository.getSettings()
            val list = current.categoriesOrder.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val updated = (list + trimmed).distinct().joinToString(",")
            repository.updateSettings(current.copy(categoriesOrder = updated))
        }
    }

    fun renameFolder(oldName: String, newName: String) {
        val trimmed = repository.sanitizeFolderName(newName)
        if (trimmed.isEmpty() || trimmed.equals("All", ignoreCase = true) || oldName == trimmed) return
        viewModelScope.launch {
            repository.renameCategory(oldName, trimmed)
            if (selectedCategory.value == oldName) {
                selectedCategory.value = trimmed
            }
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.folder_renamed_toast, oldName, trimmed),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun deleteFolder(folderName: String) {
        viewModelScope.launch {
            val appsInFolder = allApps.value.filter { it.category == folderName }
            repository.deleteFolder(folderName, appsInFolder)
            if (selectedCategory.value == folderName) {
                selectedCategory.value = "All"
            }
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.folder_deleted_toast, folderName),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun reorderFolders(newOrder: List<String>) {
        viewModelScope.launch {
            val current = repository.getSettings()
            val hadFavorites = current.categoriesOrder.split(",").map { it.trim() }.any { it == "Favorites" }
            val cleanedList = newOrder.map { repository.sanitizeFolderName(it) }
                .filter { it.isNotEmpty() && !it.equals("All", ignoreCase = true) }
            val finalList = if (hadFavorites && "Favorites" !in cleanedList) {
                listOf("Favorites") + cleanedList
            } else {
                cleanedList
            }
            repository.updateSettings(current.copy(categoriesOrder = finalList.distinct().joinToString(",")))
        }
    }

    fun setFastLaunchHotkey(app: AppItem, key: Int?) {
        viewModelScope.launch {
            repository.setFastLaunchKey(app.packageName, key)
            Toast.makeText(
                getApplication(),
                if (key != null) getApplication<Application>().getString(R.string.hotkey_mapped_format, key, app.label) else getApplication<Application>().getString(R.string.hotkey_cleared_format, app.label),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun updateSettings(newSettings: UserSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
        }
    }

    fun togglePinSpotlight(app: AppItem) {
        viewModelScope.launch {
            val current = repository.getSettings()
            val isCurrentlyPinned = current.pinnedSpotlightPackage == app.packageName
            val nextPinned = if (isCurrentlyPinned) "" else app.packageName
            repository.updateSettings(current.copy(pinnedSpotlightPackage = nextPinned))
            val msg = if (isCurrentlyPinned) {
                getApplication<Application>().getString(R.string.spotlight_unpinned_toast, app.label)
            } else {
                getApplication<Application>().getString(R.string.spotlight_pinned_toast, app.label)
            }
            Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
        }
    }

    fun setStartupApp(app: AppItem?) {
        viewModelScope.launch {
            val current = repository.getSettings()
            val pkg = app?.packageName ?: ""
            repository.updateSettings(current.copy(startupAppPackage = pkg))
            val msg = if (app != null) {
                getApplication<Application>().getString(R.string.startup_app_saved_toast, app.label)
            } else {
                getApplication<Application>().getString(R.string.startup_app_cleared_toast)
            }
            Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
        }
    }

    fun saveWebShortcut(existingPackageName: String?, title: String, url: String, category: String) {
        val trimmedUrl = url.trim()
        if (trimmedUrl.isEmpty()) {
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.web_shortcut_invalid_url),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        viewModelScope.launch {
            try {
                val pkg = repository.upsertWebShortcut(
                    existingPackageName = existingPackageName,
                    title = title,
                    rawUrl = trimmedUrl,
                    category = category
                )
                val displayName = title.trim().ifBlank { repository.inferShortcutLabel(repository.normalizeShortcutUrl(trimmedUrl)) }
                showWebShortcutDialog.value = false
                editingWebShortcut.value = null
                safeLogEvent("web_shortcut_saved", null)
                Toast.makeText(
                    getApplication(),
                    getApplication<Application>().getString(R.string.web_shortcut_saved_toast, displayName),
                    Toast.LENGTH_SHORT
                ).show()
            } catch (_: Exception) {
                Toast.makeText(
                    getApplication(),
                    getApplication<Application>().getString(R.string.web_shortcut_invalid_url),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun deleteWebShortcut(app: AppItem) {
        viewModelScope.launch {
            val current = repository.getSettings()
            var updatedSettings = current
            if (current.pinnedSpotlightPackage == app.packageName) {
                updatedSettings = updatedSettings.copy(pinnedSpotlightPackage = "")
            }
            if (current.startupAppPackage == app.packageName) {
                updatedSettings = updatedSettings.copy(startupAppPackage = "")
            }
            if (updatedSettings != current) {
                repository.updateSettings(updatedSettings)
            }
            repository.deleteWebShortcut(app.packageName)
            if (selectedAppForOptions.value?.packageName == app.packageName) {
                selectedAppForOptions.value = null
            }
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.web_shortcut_deleted_toast, app.label),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes <= 0) {
            sleepTimerRemainingSeconds.value = null
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.sleep_timer_cancelled_toast),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val totalSeconds = minutes * 60
        sleepTimerRemainingSeconds.value = totalSeconds
        Toast.makeText(
            getApplication(),
            getApplication<Application>().getString(R.string.sleep_timer_started_toast, minutes),
            Toast.LENGTH_SHORT
        ).show()
        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                sleepTimerRemainingSeconds.value = remaining
            }
            sleepTimerRemainingSeconds.value = null
            sleepTimerScreensaverRequested.value = true
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.sleep_timer_triggered_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun cancelSleepTimer() {
        startSleepTimer(0)
    }

    fun toggleGuestApproved(app: AppItem) {
        viewModelScope.launch {
            repository.setAppGuestApproved(app.packageName, !app.isGuestApproved)
        }
    }

    fun approveAllTvAppsForGuest() {
        viewModelScope.launch {
            val tvPkgs = allApps.value
                .filter { !it.isHidden && it.appType == AppType.LEANBACK }
                .map { it.packageName }
            if (tvPkgs.isNotEmpty()) {
                repository.setAppsGuestApprovedBatch(tvPkgs, true)
                Toast.makeText(
                    getApplication(),
                    getApplication<Application>().getString(R.string.guest_approved_tv_toast, tvPkgs.size),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun clearGuestApprovals() {
        viewModelScope.launch {
            val approvedPkgs = allApps.value.filter { it.isGuestApproved }.map { it.packageName }
            if (approvedPkgs.isNotEmpty()) {
                repository.setAppsGuestApprovedBatch(approvedPkgs, false)
            }
        }
    }

    fun enterGuestMode() {
        val hasApproved = allApps.value.any { it.isGuestApproved && !it.isHidden }
        if (!hasApproved) {
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.guest_need_one_app),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(isGuestModeEnabled = true))
            isVaultUnlocked.value = false
            isReorderMode.value = false
            showQuickPanel.value = false
            selectedAppForOptions.value = null
            showOverscanCalibrator.value = false
            showTvSearchDialog.value = false
            selectedCategory.value = "All"
            searchQuery.value = ""
            showSettings.value = false
            showGuestModeManager.value = false
            Toast.makeText(
                getApplication(),
                getApplication<Application>().getString(R.string.guest_mode_enabled_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun exitGuestModeWithCode(enteredCode: String): Boolean {
        val raw = enteredCode.trim()
        val storedHash = settings.value.vaultPinHash
        val isMatch = if (storedHash.isNotBlank()) {
            com.example.util.VaultSecurity.matchesCustomPin(raw, storedHash) ||
                raw.equals(settings.value.vaultSequence, ignoreCase = true)
        } else {
            val upper = raw.uppercase()
            upper == "AURA" || upper == "GHOST" || raw == "1234" ||
                raw.equals(settings.value.vaultSequence, ignoreCase = true)
        }
        if (isMatch) {
            viewModelScope.launch {
                val current = repository.getSettings()
                repository.updateSettings(current.copy(isGuestModeEnabled = false))
                keySequenceList.clear()
                showGuestExitDialog.value = false
                Toast.makeText(
                    getApplication(),
                    getApplication<Application>().getString(R.string.guest_mode_exited_toast),
                    Toast.LENGTH_SHORT
                ).show()
            }
            return true
        }
        Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.vault_incorrect_code), Toast.LENGTH_SHORT).show()
        return false
    }

    // D-Pad secret sequence tracking for hidden vault unlock or Guest Mode exit
    fun registerDpadKey(keyName: String) {
        val targetTokens = settings.value.vaultSequence
            .split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
        if (targetTokens.isEmpty()) return

        keySequenceList.add(keyName.trim().uppercase())
        val maxKeep = maxOf(8, targetTokens.size)
        while (keySequenceList.size > maxKeep) {
            keySequenceList.removeAt(0)
        }

        if (keySequenceList.size >= targetTokens.size &&
            keySequenceList.takeLast(targetTokens.size) == targetTokens
        ) {
            keySequenceList.clear()
            if (settings.value.isGuestModeEnabled) {
                viewModelScope.launch {
                    val current = repository.getSettings()
                    repository.updateSettings(current.copy(isGuestModeEnabled = false))
                    showGuestExitDialog.value = false
                    Toast.makeText(
                        getApplication(),
                        getApplication<Application>().getString(R.string.guest_mode_exited_toast),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                isVaultUnlocked.value = !isVaultUnlocked.value
                Toast.makeText(
                    getApplication(),
                    if (isVaultUnlocked.value) getApplication<Application>().getString(R.string.vault_unlocked_toast) else getApplication<Application>().getString(R.string.vault_locked_toast),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun unlockVaultWithCode(enteredCode: String): Boolean {
        val raw = enteredCode.trim()
        val storedHash = settings.value.vaultPinHash
        val isMatch = if (storedHash.isNotBlank()) {
            com.example.util.VaultSecurity.matchesCustomPin(raw, storedHash) ||
                raw.equals(settings.value.vaultSequence, ignoreCase = true)
        } else {
            val upper = raw.uppercase()
            upper == "AURA" || upper == "GHOST" || raw == "1234" ||
                raw.equals(settings.value.vaultSequence, ignoreCase = true)
        }

        if (isMatch) {
            isVaultUnlocked.value = true
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.vault_unlocked_toast), Toast.LENGTH_SHORT).show()
            return true
        }
        Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.vault_incorrect_code), Toast.LENGTH_SHORT).show()
        return false
    }

    fun lockVault() {
        isVaultUnlocked.value = false
        keySequenceList.clear()
        Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.vault_locked_toast), Toast.LENGTH_SHORT).show()
    }

    fun setVaultPin(newPin: String) {
        val trimmed = newPin.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val hash = com.example.util.VaultSecurity.hashPin(trimmed)
            val current = repository.getSettings()
            repository.updateSettings(current.copy(vaultPinHash = hash))
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.vault_pin_saved_toast), Toast.LENGTH_SHORT).show()
        }
    }

    fun clearVaultPin() {
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(vaultPinHash = ""))
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.vault_pin_cleared_toast), Toast.LENGTH_SHORT).show()
        }
    }

    fun setVaultSequence(sequence: String) {
        val tokens = sequence.split(",")
            .map { it.trim().uppercase() }
            .filter { it in setOf("UP", "DOWN", "LEFT", "RIGHT") }
        if (tokens.size < 4) return
        val cleaned = tokens.joinToString(",")
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(vaultSequence = cleaned))
            keySequenceList.clear()
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.vault_sequence_saved_toast), Toast.LENGTH_SHORT).show()
        }
    }

    suspend fun generateBackupJson(): String {
        val currentSettings = repository.getSettings()
        return repository.exportBackupJson(
            metadataList = emptyList(),
            settings = currentSettings
        )
    }

    fun parseBackupPreview(jsonText: String): LauncherRepository.BackupPreviewSummary {
        return repository.parseBackupPreview(jsonText)
    }

    fun exportBackup() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            try {
                val json = generateBackupJson()
                val backupFile = withContext(Dispatchers.IO) {
                    val targetDir = app.getExternalFilesDir(null) ?: app.filesDir
                    val file = File(targetDir, "auratv_backup.json")
                    file.writeText(json)
                    file
                }
                val msg = app.getString(R.string.backup_saved_toast, backupFile.name)
                statusMessage.value = msg
                Toast.makeText(app, msg, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                val errMsg = app.getString(R.string.backup_failed_format, e.localizedMessage ?: "")
                statusMessage.value = errMsg
                Toast.makeText(app, errMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    fun importBackup(jsonText: String) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            try {
                repository.importBackupJson(jsonText)
                val msg = app.getString(R.string.config_restored_toast)
                statusMessage.value = msg
                Toast.makeText(app, msg, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                val errMsg = app.getString(R.string.import_failed_format, e.localizedMessage ?: "")
                statusMessage.value = errMsg
                Toast.makeText(app, errMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    fun resetAllBannersAndMetadata() {
        viewModelScope.launch {
            repository.clearAllMetadata()
            val current = repository.getSettings()
            var updated = current
            if (current.pinnedSpotlightPackage.startsWith("web_shortcut_")) {
                updated = updated.copy(pinnedSpotlightPackage = "")
            }
            if (current.startupAppPackage.startsWith("web_shortcut_")) {
                updated = updated.copy(startupAppPackage = "")
            }
            if (updated != current) {
                repository.updateSettings(updated)
            }
            withContext(Dispatchers.IO) {
                try {
                    val bannersDir = File(getApplication<Application>().filesDir, "banners")
                    if (bannersDir.exists()) {
                        bannersDir.listFiles()?.forEach { it.delete() }
                    }
                } catch (_: Exception) {
                }
            }
            Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.banners_reset_toast), Toast.LENGTH_SHORT).show()
        }
    }

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    fun clearImageCache() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val loader = coil.Coil.imageLoader(getApplication())
                loader.memoryCache?.clear()
                loader.diskCache?.clear()
                assetCacheManager.clearAllAssetCaches()
                cacheUsageMb.value = assetCacheManager.getTotalCacheUsageMb()
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.cache_cleared_success_toast), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), getApplication<Application>().getString(R.string.cache_clear_error_format, e.localizedMessage ?: ""), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        sleepTimerJob?.cancel()
        try {
            getApplication<Application>().unregisterReceiver(packageChangeReceiver)
        } catch (_: Exception) {
        }
    }
}
