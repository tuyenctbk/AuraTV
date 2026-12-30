package com.soloprono.auratv.feature.media.data

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import com.hierynomus.msdtyp.AccessMask
import com.hierynomus.msfscc.FileAttributes
import com.hierynomus.mssmb2.SMB2CreateDisposition
import com.hierynomus.mssmb2.SMB2ShareAccess
import com.hierynomus.smbj.SMBClient
import com.hierynomus.smbj.SmbConfig
import com.hierynomus.smbj.auth.AuthenticationContext
import com.hierynomus.smbj.connection.Connection
import com.hierynomus.smbj.session.Session
import com.hierynomus.smbj.share.DiskShare
import com.soloprono.auratv.core.storage.SmbShareConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.EnumSet
import java.util.concurrent.TimeUnit

data class MediaBrowserEntry(
    val id: String,
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val extension: String,
    val isSmb: Boolean,
    val smbShareId: String? = null
)

object MediaFileFilter {
    val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "avi", "mov", "m4v", "ts", "m2ts", "3gp")
    val AUDIO_EXTENSIONS = setOf("mp3", "flac", "m4a", "aac", "ogg", "wav", "opus")
    val SUBTITLE_EXTENSIONS = setOf("srt", "vtt", "ass", "ssa")

    fun isPlayable(fileName: String): Boolean {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return ext in VIDEO_EXTENSIONS || ext in AUDIO_EXTENSIONS
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> "%.2f GB".format(gb)
            mb >= 1.0 -> "%.1f MB".format(mb)
            else -> "%.0f KB".format(kb.coerceAtLeast(1.0))
        }
    }
}

class SmbClientManager {

    private fun buildConfig(): SmbConfig {
        return SmbConfig.builder()
            .withTimeout(12, TimeUnit.SECONDS)
            .withSoTimeout(15, TimeUnit.SECONDS)
            .withBufferSize(64 * 1024) // 64 KB buffer: safe for 2 GB RAM TV sticks
            .build()
    }

    internal fun buildAuth(share: SmbShareConfig): AuthenticationContext {
        return if (share.username.isBlank()) {
            AuthenticationContext.guest()
        } else {
            AuthenticationContext(share.username, share.password.toCharArray(), share.domain.ifBlank { null })
        }
    }

    suspend fun listDirectory(
        share: SmbShareConfig,
        relativePath: String
    ): Result<List<MediaBrowserEntry>> = withContext(Dispatchers.IO) {
        val client = SMBClient(buildConfig())
        var connection: Connection? = null
        var session: Session? = null
        var diskShare: DiskShare? = null
        try {
            connection = client.connect(share.host, share.port)
            session = connection.authenticate(buildAuth(share))
            diskShare = session.connectShare(share.shareName) as? DiskShare
                ?: return@withContext Result.failure(IOException("Share '${share.shareName}' is not a disk share"))

            val normalized = relativePath.trim('/').replace('/', '\\')
            val listed = diskShare.list(normalized)
            val entries = listed.mapNotNull { info ->
                val name = info.fileName ?: return@mapNotNull null
                if (name == "." || name == ".." || name.startsWith(".")) return@mapNotNull null
                val isDir = (info.fileAttributes and FileAttributes.FILE_ATTRIBUTE_DIRECTORY.value) != 0L
                if (!isDir && !MediaFileFilter.isPlayable(name)) return@mapNotNull null
                val childPath = if (normalized.isEmpty()) name else "$normalized\\$name"
                MediaBrowserEntry(
                    id = "smb:${share.id}:$childPath",
                    name = name,
                    path = childPath,
                    isDirectory = isDir,
                    sizeBytes = info.endOfFile,
                    extension = name.substringAfterLast('.', "").uppercase(),
                    isSmb = true,
                    smbShareId = share.id
                )
            }.sortedWith(compareBy<MediaBrowserEntry> { !it.isDirectory }.thenBy { it.name.lowercase() })

            Result.success(entries)
        } catch (e: Throwable) {
            Result.failure(e)
        } finally {
            runCatching { diskShare?.close() }
            runCatching { session?.close() }
            runCatching { connection?.close() }
            runCatching { client.close() }
        }
    }
}

/**
 * Seekable Media3 DataSource backed directly by SMBJ SMB2/3 random-access reads.
 * Streams large MP4/MKV/HEVC NAS files in 64 KB chunks without downloading them to storage
 * or exhausting memory on 2 GB RAM TV sticks.
 */
@UnstableApi
class SmbMediaDataSource(
    private val share: SmbShareConfig,
    private val relativePath: String
) : BaseDataSource(/* isNetwork= */ true) {

    private var client: SMBClient? = null
    private var connection: Connection? = null
    private var session: Session? = null
    private var diskShare: DiskShare? = null
    private var smbFile: com.hierynomus.smbj.share.File? = null
    private var currentOffset: Long = 0L
    private var bytesRemaining: Long = 0L
    private var openedUri: Uri? = null

    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)
        try {
            val cfg = SmbConfig.builder()
                .withTimeout(15, TimeUnit.SECONDS)
                .withSoTimeout(20, TimeUnit.SECONDS)
                .withBufferSize(64 * 1024)
                .build()
            val c = SMBClient(cfg)
            client = c
            val conn = c.connect(share.host, share.port)
            connection = conn
            val auth = if (share.username.isBlank()) {
                AuthenticationContext.guest()
            } else {
                AuthenticationContext(share.username, share.password.toCharArray(), share.domain.ifBlank { null })
            }
            val sess = conn.authenticate(auth)
            session = sess
            val ds = sess.connectShare(share.shareName) as? DiskShare
                ?: throw IOException("Not a valid SMB disk share: ${share.shareName}")
            diskShare = ds

            val normalized = relativePath.trim('/').replace('/', '\\')
            val f = ds.openFile(
                normalized,
                EnumSet.of(AccessMask.GENERIC_READ),
                null,
                SMB2ShareAccess.ALL,
                SMB2CreateDisposition.FILE_OPEN,
                null
            )
            smbFile = f
            val totalLength = f.fileInformation.standardInformation.endOfFile
            currentOffset = dataSpec.position.coerceAtLeast(0L)
            if (currentOffset > totalLength) {
                throw IOException("Requested offset exceeds SMB file length")
            }
            bytesRemaining = if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
                minOf(dataSpec.length, totalLength - currentOffset)
            } else {
                totalLength - currentOffset
            }
            openedUri = dataSpec.uri
            transferStarted(dataSpec)
            return bytesRemaining
        } catch (e: Exception) {
            close()
            throw IOException("SMB open failed: ${e.message}", e)
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (bytesRemaining <= 0L) return C.RESULT_END_OF_INPUT
        val file = smbFile ?: return C.RESULT_END_OF_INPUT
        val toRead = minOf(length.toLong(), bytesRemaining, 64L * 1024L).toInt()
        val bytesRead = try {
            file.read(buffer, currentOffset, offset, toRead)
        } catch (e: Exception) {
            throw IOException("SMB read error: ${e.message}", e)
        }
        if (bytesRead <= 0) return C.RESULT_END_OF_INPUT
        currentOffset += bytesRead
        bytesRemaining -= bytesRead
        bytesTransferred(bytesRead)
        return bytesRead
    }

    override fun getUri(): Uri? = openedUri

    override fun close() {
        val wasOpen = smbFile != null
        runCatching { smbFile?.close() }
        runCatching { diskShare?.close() }
        runCatching { session?.close() }
        runCatching { connection?.close() }
        runCatching { client?.close() }
        smbFile = null
        diskShare = null
        session = null
        connection = null
        client = null
        openedUri = null
        if (wasOpen) transferEnded()
    }

    class Factory(
        private val share: SmbShareConfig,
        private val relativePath: String
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource = SmbMediaDataSource(share, relativePath)
    }
}
