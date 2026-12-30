package com.soloprono.auratv.feature.media.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.core.designsystem.tvFocusHighlight
import com.soloprono.auratv.core.storage.MediaResumeItem
import com.soloprono.auratv.feature.media.R
import com.soloprono.auratv.feature.media.data.MediaFileFilter

@Composable
fun MediaHubScreen(
    viewModel: MediaHubViewModel,
    accentColor: Color,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val safMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.playPickedUri(uri)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("media_hub_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 10.dp)
        ) {
            // Continue Watching Shelf
            if (uiState.continueWatching.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.media_continue_watching),
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.continueWatching, key = { it.mediaKey }) { item ->
                        ContinueWatchingCard(
                            item = item,
                            accentColor = accentColor,
                            reduceMotion = reduceMotion,
                            onResume = { viewModel.resumeItem(item) },
                            onRemove = { viewModel.removeResumeItem(item.mediaKey) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Main Split Pane: Sources Rail (Left) + File Browser (Right)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // LEFT RAIL: USB + System File Picker + SMB2/3 Shares
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .width(290.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AuraPalette.GlassOverlay)
                        .border(1.dp, AuraPalette.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.media_sources_heading),
                                color = AuraPalette.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            IconButton(
                                onClick = { viewModel.refreshSources() },
                                modifier = Modifier
                                    .size(28.dp)
                                    .tvFocusHighlight(shape = RoundedCornerShape(8.dp), focusedBorderColor = accentColor, reduceMotion = reduceMotion)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Sources", tint = accentColor, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Smart Library: All Videos & Music across TV & USB
                    item {
                        SourceActionButton(
                            icon = Icons.Default.VideoLibrary,
                            title = stringResource(R.string.media_all_library),
                            subtitle = stringResource(R.string.media_all_library_sub),
                            selected = uiState.isSmartLibraryActive,
                            accentColor = accentColor,
                            reduceMotion = reduceMotion,
                            onClick = { viewModel.openSmartLibrary() }
                        )
                    }

                    // SAF Local/USB File Picker (Play Store compliant)
                    item {
                        SourceActionButton(
                            icon = Icons.Default.FolderOpen,
                            title = stringResource(R.string.media_pick_local_file),
                            subtitle = stringResource(R.string.media_pick_local_file_sub),
                            selected = false,
                            accentColor = accentColor,
                            reduceMotion = reduceMotion,
                            onClick = {
                                runCatching { safMediaPicker.launch(arrayOf("video/*", "audio/*")) }
                            }
                        )
                    }

                    // USB & Local Storage Volumes
                    if (uiState.volumes.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.media_usb_volumes),
                                color = AuraPalette.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        items(uiState.volumes, key = { it.id }) { vol ->
                            SourceActionButton(
                                icon = if (vol.isRemovableUsb) Icons.Default.Usb else Icons.Default.Folder,
                                title = vol.label,
                                subtitle = vol.subtitle,
                                selected = !uiState.isSmartLibraryActive && uiState.activeLocalRoot == vol.rootPath,
                                accentColor = accentColor,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.openLocalVolume(vol) }
                            )
                        }
                    }

                    // SMB2/3 Network Shares
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.media_smb_shares),
                            color = AuraPalette.TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    items(uiState.smbShares, key = { it.id }) { share ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            SourceActionButton(
                                icon = Icons.Default.Dns,
                                title = share.displayName,
                                subtitle = "smb://${share.host}/${share.shareName}",
                                selected = uiState.activeSmbShare?.id == share.id,
                                accentColor = accentColor,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.openSmbShare(share) },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { viewModel.deleteSmbShare(share.id) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .tvFocusHighlight(shape = RoundedCornerShape(8.dp), focusedBorderColor = AuraPalette.CoralRed, reduceMotion = reduceMotion)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Share", tint = AuraPalette.TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(accentColor.copy(alpha = 0.18f))
                                .tvFocusHighlight(
                                    shape = RoundedCornerShape(12.dp),
                                    focusedBorderColor = accentColor,
                                    unfocusedBorderColor = accentColor.copy(alpha = 0.45f),
                                    reduceMotion = reduceMotion
                                )
                                .clickable { viewModel.showAddSmbDialog(true) }
                                .padding(vertical = 10.dp)
                                .testTag("btn_add_smb_share")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.media_add_smb_share),
                                color = accentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // RIGHT PANE: Directory Browser
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AuraPalette.GlassOverlay)
                        .border(1.dp, AuraPalette.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            if (viewModel.canNavigateUp()) {
                                IconButton(
                                    onClick = { viewModel.navigateUp() },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AuraPalette.DarkSurfaceElevated)
                                        .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = accentColor, reduceMotion = reduceMotion)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Up", tint = accentColor, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Column {
                                Text(
                                    text = uiState.activeSourceLabel.ifBlank { stringResource(R.string.media_hub_title) },
                                    color = AuraPalette.TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                val subPath = uiState.activeSourceSubtitle
                                if (subPath.isNotBlank()) {
                                    Text(
                                        text = subPath,
                                        color = AuraPalette.TextMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Text(
                            text = stringResource(R.string.media_items_count, uiState.entries.size),
                            color = AuraPalette.TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when {
                        uiState.isLoading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = accentColor)
                            }
                        }
                        uiState.errorMessage != null -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(uiState.errorMessage!!, color = AuraPalette.CoralRed, fontSize = 13.sp)
                            }
                        }
                        uiState.entries.isEmpty() -> {
                            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = when {
                                        uiState.isSmartLibraryActive -> stringResource(R.string.media_library_empty)
                                        uiState.activeSourceLabel.isBlank() -> stringResource(R.string.media_select_source_hint)
                                        else -> stringResource(R.string.media_empty_folder)
                                    },
                                    color = AuraPalette.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        else -> {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(uiState.entries, key = { it.id }) { entry ->
                                    val isAudio = entry.extension.lowercase() in MediaFileFilter.AUDIO_EXTENSIONS
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(AuraPalette.DarkSurfaceElevated.copy(alpha = 0.85f))
                                            .tvFocusHighlight(
                                                shape = RoundedCornerShape(12.dp),
                                                focusedBorderColor = accentColor,
                                                unfocusedBorderColor = AuraPalette.DarkBorder.copy(alpha = 0.6f),
                                                focusedScale = 1.015f,
                                                reduceMotion = reduceMotion
                                            )
                                            .clickable { viewModel.onEntrySelected(entry) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                entry.isDirectory -> Icons.Default.Folder
                                                isAudio -> Icons.Default.MusicNote
                                                else -> Icons.Default.Movie
                                            },
                                            contentDescription = null,
                                            tint = if (entry.isDirectory) AuraPalette.SunsetAmber else accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = entry.name,
                                            color = AuraPalette.TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = if (entry.isDirectory) FontWeight.SemiBold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!entry.isDirectory) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            if (entry.extension.isNotBlank()) {
                                                Text(
                                                    text = entry.extension,
                                                    color = accentColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(accentColor.copy(alpha = 0.16f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                            }
                                            Text(
                                                text = MediaFileFilter.formatBytes(entry.sizeBytes),
                                                color = AuraPalette.TextMuted,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showAddSmbDialog) {
            AddSmbShareDialog(
                accentColor = accentColor,
                onDismiss = { viewModel.showAddSmbDialog(false) },
                onSave = { name, host, share, port, user, pass ->
                    viewModel.saveSmbShare(name, host, share, port, user, pass)
                }
            )
        }

        uiState.activePlayback?.let { req ->
            Media3PlayerOverlay(
                request = req,
                initialResumeMs = viewModel.getSavedPositionMs(req.mediaKey),
                accentColor = accentColor,
                onSaveProgress = { pos, dur -> viewModel.savePlaybackProgress(req, pos, dur) },
                onDismiss = { viewModel.closePlayback() }
            )
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    item: MediaResumeItem,
    accentColor: Color,
    reduceMotion: Boolean,
    onResume: () -> Unit,
    onRemove: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(236.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AuraPalette.GlassOverlay)
            .tvFocusHighlight(
                shape = RoundedCornerShape(14.dp),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = AuraPalette.GlassBorder,
                focusedScale = 1.04f,
                reduceMotion = reduceMotion
            )
            .clickable { onResume() }
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = item.title,
                color = AuraPalette.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .tvFocusHighlight(shape = RoundedCornerShape(6.dp), focusedBorderColor = AuraPalette.CoralRed, reduceMotion = reduceMotion)
                    .clickable { onRemove() }
            ) {
                Icon(Icons.Default.Close, contentDescription = "Remove from Continue Watching", tint = AuraPalette.TextMuted, modifier = Modifier.size(13.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(item.progressFraction)
                    .fillMaxHeight()
                    .background(accentColor)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${formatMediaTime(item.positionMs)} / ${formatMediaTime(item.durationMs)}",
            color = AuraPalette.TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun SourceActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    accentColor: Color,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accentColor.copy(alpha = 0.2f) else AuraPalette.DarkSurfaceElevated)
            .tvFocusHighlight(
                shape = RoundedCornerShape(12.dp),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = if (selected) accentColor else AuraPalette.DarkBorder,
                focusedScale = 1.02f,
                reduceMotion = reduceMotion
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) accentColor else AuraPalette.TextSecondary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = if (selected) accentColor else AuraPalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = AuraPalette.TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AddSmbShareDialog(
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (displayName: String, host: String, shareName: String, port: Int, username: String, password: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("192.168.1.") }
    var share by remember { mutableStateOf("Movies") }
    var port by remember { mutableStateOf("445") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    val errHostMsg = stringResource(R.string.media_smb_validation_host)
    val errShareMsg = stringResource(R.string.media_smb_validation_share)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = AuraPalette.DarkSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AuraPalette.DarkBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.media_smb_dialog_title), color = accentColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.media_smb_dialog_desc), color = AuraPalette.TextMuted, fontSize = 11.sp)

                SmbTextField(stringResource(R.string.media_smb_field_name), name, { name = it }, accentColor)
                SmbTextField(stringResource(R.string.media_smb_field_host), host, { host = it; validationError = null }, accentColor)
                SmbTextField(stringResource(R.string.media_smb_field_share), share, { share = it; validationError = null }, accentColor)
                SmbTextField(stringResource(R.string.media_smb_field_port), port, { port = it }, accentColor)
                SmbTextField(stringResource(R.string.media_smb_field_user), user, { user = it }, accentColor)
                SmbTextField(stringResource(R.string.media_smb_field_pass), pass, { pass = it }, accentColor)

                validationError?.let { err ->
                    Text(err, color = AuraPalette.CoralRed, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AuraPalette.DarkSurfaceElevated)
                            .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = AuraPalette.TextPrimary)
                            .clickable { onDismiss() }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(stringResource(R.string.media_cancel), color = AuraPalette.TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor)
                            .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = Color.White)
                            .clickable {
                                val cleanHost = host.trim()
                                val cleanShare = share.trim().trimStart('/', '\\')
                                if (cleanHost.isEmpty() || cleanHost.endsWith(".")) {
                                    validationError = errHostMsg
                                } else if (cleanShare.isEmpty()) {
                                    validationError = errShareMsg
                                } else {
                                    onSave(name, cleanHost, cleanShare, port.toIntOrNull() ?: 445, user, pass)
                                }
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(stringResource(R.string.media_connect_save), color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SmbTextField(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AuraPalette.DarkSurfaceElevated)
            .border(1.dp, AuraPalette.DarkBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = AuraPalette.TextPrimary, fontSize = 13.sp),
            cursorBrush = SolidColor(accentColor),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) Text(placeholder, color = AuraPalette.TextMuted, fontSize = 12.sp)
                inner()
            }
        )
    }
}
