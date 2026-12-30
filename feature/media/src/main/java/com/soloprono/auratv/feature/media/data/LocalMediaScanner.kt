package com.soloprono.auratv.feature.media.data

import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import com.soloprono.auratv.feature.media.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class StorageVolumeRoot(
    val id: String,
    val label: String,
    val subtitle: String,
    val rootPath: String,
    val isRemovableUsb: Boolean
)

/**
 * Discovers readable USB OTG drives and standard local media directories without requesting
 * restricted Google Play broad media permissions, displaying friendly human-readable labels
 * instead of raw Linux paths.
 */
class LocalMediaScanner(private val context: Context) {

    private val systemNoiseDirs = setOf(
        "android", "alarms", "notifications", "ringtones", "lost.dir", "audiobooks", "podcasts"
    )

    suspend fun discoverVolumes(): List<StorageVolumeRoot> = withContext(Dispatchers.IO) {
        val volumes = mutableListOf<StorageVolumeRoot>()
        val seenPaths = mutableSetOf<String>()

        // 1. Inspect Android StorageManager for mounted USB / removable drives
        try {
            val sm = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
            if (sm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                sm.storageVolumes.forEach { vol ->
                    val dir = vol.directory
                    if (dir != null && dir.exists() && dir.canRead() && seenPaths.add(dir.absolutePath)) {
                        val label = vol.getDescription(context)?.takeIf { it.isNotBlank() }
                            ?: if (vol.isRemovable) context.getString(R.string.media_usb_drive_format, dir.name) else context.getString(R.string.media_internal_storage)
                        val subtitle = if (vol.isRemovable) {
                            context.getString(R.string.media_vol_sub_usb)
                        } else {
                            context.getString(R.string.media_vol_sub_tv)
                        }
                        volumes.add(
                            StorageVolumeRoot(
                                id = "vol_${dir.absolutePath}",
                                label = label,
                                subtitle = subtitle,
                                rootPath = dir.absolutePath,
                                isRemovableUsb = vol.isRemovable
                            )
                        )
                    }
                }
            }
        } catch (_: Throwable) {
        }

        // 2. Scan /storage for any mounted external USB drives not yet included
        runCatching {
            File("/storage").listFiles()?.forEach { child ->
                if (child.isDirectory &&
                    child.name != "emulated" &&
                    child.name != "self" &&
                    child.canRead() &&
                    seenPaths.add(child.absolutePath)
                ) {
                    volumes.add(
                        StorageVolumeRoot(
                            id = "usb_${child.name}",
                            label = context.getString(R.string.media_usb_drive_format, child.name),
                            subtitle = context.getString(R.string.media_vol_sub_usb),
                            rootPath = child.absolutePath,
                            isRemovableUsb = true
                        )
                    )
                }
            }
        }

        // 3. Fallback Movies / Downloads directories with human-readable descriptions
        val fallbackDirs = listOf(
            Triple(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                context.getString(R.string.media_folder_movies),
                context.getString(R.string.media_vol_sub_movies)
            ),
            Triple(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                context.getString(R.string.media_folder_downloads),
                context.getString(R.string.media_vol_sub_downloads)
            )
        )
        fallbackDirs.forEach { (dir, title, sub) ->
            if (dir.exists() && dir.canRead() && seenPaths.add(dir.absolutePath)) {
                volumes.add(
                    StorageVolumeRoot(
                        id = "dir_${dir.absolutePath}",
                        label = title,
                        subtitle = sub,
                        rootPath = dir.absolutePath,
                        isRemovableUsb = false
                    )
                )
            }
        }

        volumes.sortedByDescending { it.isRemovableUsb }
    }

    /**
     * Scans all discovered local & USB roots (bounded to depth 3 and 250 files for 2 GB RAM safety)
     * to surface playable videos and songs immediately in the Smart Library view.
     */
    suspend fun scanAllPlayableMedia(volumes: List<StorageVolumeRoot>): List<MediaBrowserEntry> = withContext(Dispatchers.IO) {
        val found = mutableListOf<MediaBrowserEntry>()
        val seenPaths = mutableSetOf<String>()

        fun walk(dir: File, depth: Int) {
            if (depth > 3 || found.size >= 250) return
            val children = dir.listFiles() ?: return
            for (f in children) {
                if (found.size >= 250) break
                if (f.name.startsWith(".")) continue
                if (f.isDirectory) {
                    if (depth == 0 && f.name.lowercase() in systemNoiseDirs) continue
                    walk(f, depth + 1)
                } else if (MediaFileFilter.isPlayable(f.name) && seenPaths.add(f.absolutePath)) {
                    found.add(
                        MediaBrowserEntry(
                            id = "local:${f.absolutePath}",
                            name = f.name,
                            path = f.absolutePath,
                            isDirectory = false,
                            sizeBytes = f.length(),
                            extension = f.extension.uppercase(),
                            isSmb = false
                        )
                    )
                }
            }
        }

        volumes.forEach { vol ->
            runCatching { walk(File(vol.rootPath), 0) }
        }
        found.sortedBy { it.name.lowercase() }
    }

    suspend fun listLocalDirectory(path: String): Result<List<MediaBrowserEntry>> = withContext(Dispatchers.IO) {
        try {
            val dir = File(path)
            if (!dir.exists() || !dir.isDirectory) {
                return@withContext Result.failure(IllegalArgumentException("Directory not accessible: $path"))
            }
            val files = dir.listFiles().orEmpty()
            val entries = files.mapNotNull { f ->
                if (f.name.startsWith(".")) return@mapNotNull null
                val isDir = f.isDirectory
                if (isDir && f.name.lowercase() in systemNoiseDirs) {
                    val hasPlayable = f.listFiles()?.any { !it.isDirectory && MediaFileFilter.isPlayable(it.name) } == true
                    if (!hasPlayable) return@mapNotNull null
                }
                if (!isDir && !MediaFileFilter.isPlayable(f.name)) return@mapNotNull null
                MediaBrowserEntry(
                    id = "local:${f.absolutePath}",
                    name = f.name,
                    path = f.absolutePath,
                    isDirectory = isDir,
                    sizeBytes = if (isDir) 0L else f.length(),
                    extension = f.extension.uppercase(),
                    isSmb = false
                )
            }.sortedWith(compareBy<MediaBrowserEntry> { !it.isDirectory }.thenBy { it.name.lowercase() })

            Result.success(entries)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }
}
