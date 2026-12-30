package com.soloprono.auratv.feature.media.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soloprono.auratv.core.storage.MediaResumeItem
import com.soloprono.auratv.core.storage.MediaResumeStore
import com.soloprono.auratv.core.storage.MediaSourceKind
import com.soloprono.auratv.core.storage.SmbShareConfig
import com.soloprono.auratv.feature.media.R
import com.soloprono.auratv.feature.media.data.LocalMediaScanner
import com.soloprono.auratv.feature.media.data.MediaBrowserEntry
import com.soloprono.auratv.feature.media.data.SmbClientManager
import com.soloprono.auratv.feature.media.data.StorageVolumeRoot
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ActivePlaybackRequest(
    val mediaKey: String,
    val title: String,
    val uriOrPath: String,
    val sourceKind: MediaSourceKind,
    val smbShare: SmbShareConfig? = null,
    val smbRelativePath: String? = null
)

data class MediaHubUiState(
    val continueWatching: List<MediaResumeItem> = emptyList(),
    val volumes: List<StorageVolumeRoot> = emptyList(),
    val smbShares: List<SmbShareConfig> = emptyList(),
    val isSmartLibraryActive: Boolean = false,
    val activeSourceLabel: String = "",
    val activeSourceSubtitle: String = "",
    val activeLocalRoot: String? = null,
    val activeLocalPath: String? = null,
    val activeSmbShare: SmbShareConfig? = null,
    val activeSmbPath: String = "",
    val entries: List<MediaBrowserEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showAddSmbDialog: Boolean = false,
    val activePlayback: ActivePlaybackRequest? = null
)

class MediaHubViewModel(application: Application) : AndroidViewModel(application) {

    private val resumeStore = MediaResumeStore(application)
    private val localScanner = LocalMediaScanner(application)
    private val smbClient = SmbClientManager()

    private val _uiState = MutableStateFlow(MediaHubUiState())
    val uiState: StateFlow<MediaHubUiState> = _uiState.asStateFlow()
    private var browseJob: Job? = null

    init {
        refreshSources()
    }

    fun refreshSources() {
        viewModelScope.launch {
            val volumes = localScanner.discoverVolumes()
            val shares = resumeStore.getSmbShares()
            val resume = resumeStore.getResumeItems()
            _uiState.update {
                it.copy(
                    volumes = volumes,
                    smbShares = shares,
                    continueWatching = resume
                )
            }
            if (!_uiState.value.isSmartLibraryActive && _uiState.value.activeLocalPath == null && _uiState.value.activeSmbShare == null) {
                openSmartLibrary(volumes)
            }
        }
    }

    fun openSmartLibrary(preloadedVolumes: List<StorageVolumeRoot>? = null) {
        browseJob?.cancel()
        val app = getApplication<Application>()
        _uiState.update {
            it.copy(
                isSmartLibraryActive = true,
                activeSourceLabel = app.getString(R.string.media_all_library),
                activeSourceSubtitle = app.getString(R.string.media_all_library_sub),
                activeLocalRoot = null,
                activeLocalPath = null,
                activeSmbShare = null,
                activeSmbPath = "",
                isLoading = true,
                errorMessage = null
            )
        }
        browseJob = viewModelScope.launch {
            val vols = preloadedVolumes ?: _uiState.value.volumes.ifEmpty { localScanner.discoverVolumes() }
            val items = localScanner.scanAllPlayableMedia(vols)
            _uiState.update { it.copy(entries = items, isLoading = false, errorMessage = null) }
        }
    }

    fun openLocalVolume(volume: StorageVolumeRoot) {
        _uiState.update {
            it.copy(
                isSmartLibraryActive = false,
                activeSourceLabel = volume.label,
                activeSourceSubtitle = volume.subtitle,
                activeLocalRoot = volume.rootPath,
                activeLocalPath = volume.rootPath,
                activeSmbShare = null,
                activeSmbPath = "",
                isLoading = true,
                errorMessage = null
            )
        }
        loadLocalDirectory(volume.rootPath)
    }

    fun openLocalDirectory(path: String) {
        val folderName = File(path).name.ifBlank { path }
        _uiState.update {
            it.copy(
                isSmartLibraryActive = false,
                activeLocalPath = path,
                activeSourceSubtitle = folderName,
                isLoading = true,
                errorMessage = null
            )
        }
        loadLocalDirectory(path)
    }

    private fun loadLocalDirectory(path: String) {
        browseJob?.cancel()
        browseJob = viewModelScope.launch {
            val result = localScanner.listLocalDirectory(path)
            result.onSuccess { list ->
                _uiState.update { it.copy(entries = list, isLoading = false, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        entries = emptyList(),
                        isLoading = false,
                        errorMessage = getApplication<Application>().getString(R.string.media_err_folder_open)
                    )
                }
            }
        }
    }

    fun openSmbShare(share: SmbShareConfig, relativePath: String = "") {
        browseJob?.cancel()
        _uiState.update {
            it.copy(
                isSmartLibraryActive = false,
                activeSourceLabel = share.displayName,
                activeSourceSubtitle = if (relativePath.isBlank()) "${share.host} • ${share.shareName}" else relativePath.replace('\\', '/'),
                activeLocalRoot = null,
                activeLocalPath = null,
                activeSmbShare = share,
                activeSmbPath = relativePath,
                isLoading = true,
                errorMessage = null
            )
        }
        browseJob = viewModelScope.launch {
            val result = smbClient.listDirectory(share, relativePath)
            result.onSuccess { list ->
                _uiState.update { it.copy(entries = list, isLoading = false, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        entries = emptyList(),
                        isLoading = false,
                        errorMessage = friendlySmbError(err)
                    )
                }
            }
        }
    }

    fun navigateUp() {
        val state = _uiState.value
        val smbShare = state.activeSmbShare
        if (smbShare != null && state.activeSmbPath.isNotEmpty()) {
            val parent = state.activeSmbPath.substringBeforeLast('\\', "")
            openSmbShare(smbShare, parent)
            return
        }
        val localPath = state.activeLocalPath
        val localRoot = state.activeLocalRoot
        if (localPath != null && localRoot != null && localPath != localRoot) {
            val parent = File(localPath).parentFile?.absolutePath
            if (parent != null && parent.startsWith(localRoot)) {
                openLocalDirectory(parent)
            }
        }
    }

    fun canNavigateUp(): Boolean {
        val state = _uiState.value
        if (state.activeSmbShare != null && state.activeSmbPath.isNotEmpty()) return true
        val localPath = state.activeLocalPath
        val localRoot = state.activeLocalRoot
        return localPath != null && localRoot != null && localPath != localRoot
    }

    fun onEntrySelected(entry: MediaBrowserEntry) {
        if (entry.isDirectory) {
            if (entry.isSmb) {
                _uiState.value.activeSmbShare?.let { openSmbShare(it, entry.path) }
            } else {
                openLocalDirectory(entry.path)
            }
            return
        }

        if (entry.isSmb) {
            val share = _uiState.value.activeSmbShare ?: return
            _uiState.update {
                it.copy(
                    activePlayback = ActivePlaybackRequest(
                        mediaKey = entry.id,
                        title = entry.name,
                        uriOrPath = "smb://${share.host}/${share.shareName}/${entry.path}",
                        sourceKind = MediaSourceKind.SMB_SHARE,
                        smbShare = share,
                        smbRelativePath = entry.path
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    activePlayback = ActivePlaybackRequest(
                        mediaKey = entry.id,
                        title = entry.name,
                        uriOrPath = entry.path,
                        sourceKind = MediaSourceKind.LOCAL_USB
                    )
                )
            }
        }
    }

    fun playPickedUri(uri: Uri) {
        // Persist SAF read permission so Continue Watching still works after TV reboot
        runCatching {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val title = resolveDisplayName(uri)
        val uriStr = uri.toString()
        _uiState.update {
            it.copy(
                activePlayback = ActivePlaybackRequest(
                    mediaKey = "saf:$uriStr",
                    title = title,
                    uriOrPath = uriStr,
                    sourceKind = MediaSourceKind.SAF_URI
                )
            )
        }
    }

    fun resumeItem(item: MediaResumeItem) {
        if (item.sourceKind == MediaSourceKind.SMB_SHARE) {
            val share = _uiState.value.smbShares.firstOrNull { it.id == item.smbShareId } ?: return
            _uiState.update {
                it.copy(
                    activePlayback = ActivePlaybackRequest(
                        mediaKey = item.mediaKey,
                        title = item.title,
                        uriOrPath = item.uriOrPath,
                        sourceKind = MediaSourceKind.SMB_SHARE,
                        smbShare = share,
                        smbRelativePath = item.smbRelativePath
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    activePlayback = ActivePlaybackRequest(
                        mediaKey = item.mediaKey,
                        title = item.title,
                        uriOrPath = item.uriOrPath,
                        sourceKind = item.sourceKind
                    )
                )
            }
        }
    }

    fun removeResumeItem(mediaKey: String) {
        resumeStore.clearResumeItem(mediaKey)
        _uiState.update { it.copy(continueWatching = resumeStore.getResumeItems()) }
    }

    fun getSavedPositionMs(mediaKey: String): Long = resumeStore.getPositionMs(mediaKey)

    fun savePlaybackProgress(request: ActivePlaybackRequest, positionMs: Long, durationMs: Long) {
        if (durationMs <= 15_000L || positionMs < 5_000L) return
        if (positionMs >= durationMs - 10_000L) {
            resumeStore.clearResumeItem(request.mediaKey)
        } else {
            resumeStore.saveResumeItem(
                MediaResumeItem(
                    mediaKey = request.mediaKey,
                    title = request.title,
                    uriOrPath = request.uriOrPath,
                    sourceKind = request.sourceKind,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    lastPlayedAt = System.currentTimeMillis(),
                    smbShareId = request.smbShare?.id,
                    smbRelativePath = request.smbRelativePath
                )
            )
        }
        _uiState.update { it.copy(continueWatching = resumeStore.getResumeItems()) }
    }

    fun closePlayback() {
        _uiState.update { it.copy(activePlayback = null, continueWatching = resumeStore.getResumeItems()) }
    }

    fun showAddSmbDialog(show: Boolean) {
        _uiState.update { it.copy(showAddSmbDialog = show) }
    }

    fun saveSmbShare(
        displayName: String,
        host: String,
        shareName: String,
        port: Int,
        username: String,
        password: String
    ) {
        val cleanHost = host.trim()
        val cleanShare = shareName.trim().trimStart('/', '\\')
        if (cleanHost.isEmpty() || cleanShare.isEmpty()) return
        val cfg = SmbShareConfig(
            displayName = displayName.trim().ifEmpty { "$cleanHost/$cleanShare" },
            host = cleanHost,
            shareName = cleanShare,
            port = port.coerceIn(1, 65535),
            username = username.trim(),
            password = password
        )
        resumeStore.saveSmbShare(cfg)
        val updated = resumeStore.getSmbShares()
        _uiState.update { it.copy(smbShares = updated, showAddSmbDialog = false) }
        openSmbShare(cfg)
    }

    fun deleteSmbShare(id: String) {
        resumeStore.deleteSmbShare(id)
        val updated = resumeStore.getSmbShares()
        _uiState.update { state ->
            val wasActive = state.activeSmbShare?.id == id
            state.copy(
                smbShares = updated,
                activeSmbShare = if (wasActive) null else state.activeSmbShare,
                entries = if (wasActive) emptyList() else state.entries
            )
        }
    }

    private fun friendlySmbError(err: Throwable): String {
        val app = getApplication<Application>()
        val msg = err.message.orEmpty().lowercase()
        return when {
            "logon" in msg || "auth" in msg || "access_denied" in msg ->
                app.getString(R.string.media_err_smb_auth)
            "timed out" in msg || "timeout" in msg || "unreachable" in msg || "refused" in msg ->
                app.getString(R.string.media_err_smb_reach)
            "bad_network_name" in msg || "not a disk share" in msg ->
                app.getString(R.string.media_err_smb_share)
            else -> app.getString(R.string.media_err_smb_generic)
        }
    }

    private fun resolveDisplayName(uri: Uri): String {
        val app = getApplication<Application>()
        return runCatching {
            app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "Local Media"
    }
}
