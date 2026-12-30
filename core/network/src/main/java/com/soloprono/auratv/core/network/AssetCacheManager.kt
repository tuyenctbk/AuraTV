package com.soloprono.auratv.core.network

import android.app.ActivityManager
import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.soloprono.auratv.core.storage.HubPreferences
import com.soloprono.auratv.core.storage.HubSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * On-demand asset caching manager designed to keep Aura TV's base APK under 12 MB
 * and bandwidth costs near $0 (supports zero-egress R2/CDN URLs + local LRU disk cache
 * with a user-configurable cap, default 250 MB).
 *
 * Also builds a low-RAM-safe Coil [ImageLoader] tuned for 2 GB RAM Android TV sticks.
 */
class AssetCacheManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val hubPrefs = HubPreferences(appContext)

    val mediaCacheDir: File
        get() = File(appContext.cacheDir, "aura_media_assets").apply { if (!exists()) mkdirs() }

    val imageCacheDir: File
        get() = File(appContext.cacheDir, "aura_coil_images").apply { if (!exists()) mkdirs() }

    fun getCacheCapBytes(): Long {
        val capMb = hubPrefs.load().mediaCacheCapMb.coerceIn(50, 1024)
        return capMb.toLong() * 1024L * 1024L
    }

    fun getCacheCapMb(): Int = hubPrefs.load().mediaCacheCapMb

    fun setCacheCapMb(capMb: Int) {
        hubPrefs.setMediaCacheCapMb(capMb)
        enforceDiskCapSync()
    }

    fun getTotalCacheUsageBytes(): Long {
        return dirSize(mediaCacheDir) + dirSize(imageCacheDir)
    }

    fun getTotalCacheUsageMb(): Float {
        return getTotalCacheUsageBytes() / (1024f * 1024f)
    }

    /**
     * Enforces the user-configured cache cap (default 250 MB) using LRU eviction
     * ordered by file lastModified timestamp.
     */
    fun enforceDiskCapSync(): Long {
        val capBytes = getCacheCapBytes()
        val files = (listFilesRecursive(mediaCacheDir) + listFilesRecursive(imageCacheDir))
            .sortedBy { it.lastModified() }
        var total = files.sumOf { it.length() }
        var removedBytes = 0L
        for (file in files) {
            if (total <= capBytes) break
            val len = file.length()
            if (file.delete()) {
                total -= len
                removedBytes += len
            }
        }
        return removedBytes
    }

    suspend fun clearAllAssetCaches() = withContext(Dispatchers.IO) {
        mediaCacheDir.deleteRecursively()
        imageCacheDir.deleteRecursively()
        mediaCacheDir.mkdirs()
        imageCacheDir.mkdirs()
    }

    /**
     * Builds a low-RAM-safe Coil [ImageLoader] sharing the bounded OkHttpClient and
     * honoring the user's configured disk cache cap (capped for 2 GB RAM sticks).
     */
    fun buildLowRamImageLoader(): ImageLoader {
        val isLowRam = isLowRamDevice()
        // Keep memory cache conservative on 2 GB TV sticks (10% vs 18%) to avoid OOM crashes
        val memFraction = if (isLowRam) 0.10 else 0.18
        val imageDiskCap = (getCacheCapBytes() * 0.65).toLong().coerceAtLeast(32L * 1024L * 1024L)

        return ImageLoader.Builder(appContext)
            .okHttpClient { AuraNetworkClient.getOkHttpClient(appContext) }
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(memFraction)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(imageCacheDir)
                    .maxSizeBytes(imageDiskCap)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }

    fun isLowRamDevice(): Boolean {
        return try {
            val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            if (am == null) return false
            val memInfo = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memInfo)
            am.isLowRamDevice || memInfo.totalMem <= 2_400_000_000L
        } catch (_: Throwable) {
            false
        }
    }

    private fun dirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return listFilesRecursive(dir).sumOf { it.length() }
    }

    private fun listFilesRecursive(dir: File): List<File> {
        if (!dir.exists()) return emptyList()
        val result = mutableListOf<File>()
        dir.walkTopDown().filter { it.isFile }.forEach { result.add(it) }
        return result
    }

    companion object {
        const val DEFAULT_CAP_MB = HubSettings.DEFAULT_CACHE_CAP_MB
    }
}
