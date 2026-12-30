package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.db.UserSettingsEntity
import com.example.data.repository.LauncherRepository
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvPrimary
import com.example.ui.theme.TvSurfaceVariant
import com.example.util.MediaPickerHelper
import com.soloprono.auratv.core.designsystem.tvButtonFocus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsSidebar(
    settings: UserSettingsEntity,
    onUpdateSettings: (UserSettingsEntity) -> Unit,
    onDismiss: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: ((String) -> Unit)? = null,
    onResetAllBanners: () -> Unit,
    onToggleVaultUnlock: () -> Unit,
    onClearCache: (() -> Unit)? = null,
    onOpenHelp: (() -> Unit)? = null,
    onOpenAppVisibilityManager: (() -> Unit)? = null,
    onOpenFolderManager: (() -> Unit)? = null,
    onOpenVaultSettings: (() -> Unit)? = null,
    onPreviewScreensaver: (() -> Unit)? = null,
    onOpenUsageInsights: (() -> Unit)? = null,
    onOpenDisplaySettings: (() -> Unit)? = null,
    onOpenSoundSettings: (() -> Unit)? = null,
    onOpenBluetoothSettings: (() -> Unit)? = null,
    onOpenSystemSettings: (() -> Unit)? = null,
    startupAppLabel: String? = null,
    onOpenStartupAppPicker: (() -> Unit)? = null,
    onOpenGuestModeManager: (() -> Unit)? = null,
    onGenerateBackupJson: (suspend () -> String)? = null,
    onParseBackupPreview: ((String) -> LauncherRepository.BackupPreviewSummary)? = null,
    sleepTimerRemainingSeconds: Int? = null,
    onSetSleepTimer: ((Int) -> Unit)? = null,
    onOpenAddWebShortcut: (() -> Unit)? = null,
    isReorderMode: Boolean = false,
    onToggleReorderMode: (() -> Unit)? = null,
    onOpenOverscanCalibrator: (() -> Unit)? = null,
    mediaCacheCapMb: Int = 250,
    cacheUsageMb: Float = 0f,
    onSelectMediaCacheCapMb: ((Int) -> Unit)? = null,
    showSoloPronoShelf: Boolean = true,
    onToggleSoloPronoShelf: ((Boolean) -> Unit)? = null
) {
    var versionClickCount by remember { mutableIntStateOf(0) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var pendingRestoreSummary by remember { mutableStateOf<LauncherRepository.BackupPreviewSummary?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentSettings by rememberUpdatedState(settings)
    val initialFocusRequester = remember { FocusRequester() }
    val accentColor = remember(settings.accentColorHex) {
        try {
            Color(android.graphics.Color.parseColor(settings.accentColorHex))
        } catch (_: Exception) {
            TvFocusGlow
        }
    }
    val visibleState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }
    LaunchedEffect(Unit) {
        try {
            initialFocusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val localPath = MediaPickerHelper.savePickedUriLocally(
                    context = context,
                    uri = uri,
                    subfolder = "wallpapers",
                    prefix = "wallpaper"
                )
                if (!localPath.isNullOrEmpty()) {
                    onUpdateSettings(currentSettings.copy(wallpaperUri = localPath))
                } else {
                    Toast.makeText(context, context.getString(R.string.picker_unavailable), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val backupPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && onImportBackup != null) {
            coroutineScope.launch {
                val content = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    } catch (_: Exception) {
                        null
                    }
                }
                if (!content.isNullOrBlank()) {
                    if (onParseBackupPreview != null) {
                        try {
                            val summary = onParseBackupPreview(content)
                            pendingRestoreSummary = summary
                            pendingRestoreJson = content
                        } catch (_: Exception) {
                            Toast.makeText(context, context.getString(R.string.backup_invalid_file), Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        onImportBackup(content)
                    }
                }
            }
        }
    }

    val saveBackupAsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && onGenerateBackupJson != null) {
            coroutineScope.launch {
                val json = try {
                    onGenerateBackupJson()
                } catch (_: Exception) {
                    null
                }
                if (json != null) {
                    val saved = withContext(Dispatchers.IO) {
                        try {
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(json.toByteArray(Charsets.UTF_8))
                            }
                            true
                        } catch (_: Exception) {
                            false
                        }
                    }
                    if (saved) {
                        Toast.makeText(context, context.getString(R.string.backup_saved_portable_toast), Toast.LENGTH_SHORT).show()
                    } else {
                        onExportBackup()
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.CenterEnd
        ) {
            AnimatedVisibility(
                visibleState = visibleState,
                enter = if (settings.reduceMotion) fadeIn() else slideInHorizontally { it / 2 } + fadeIn(),
                exit = fadeOut() + slideOutHorizontally { it / 2 }
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
                    color = Color(0xFF0F172A),
                    modifier = Modifier
                        .width(440.dp)
                        .fillMaxHeight()
                        .clickable(enabled = false, onClick = {})
                        .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                        .testTag("settings_sidebar")
                ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    var isCloseFocused by remember { mutableStateOf(false) }
                    val closeBg by animateColorAsState(
                        targetValue = if (isCloseFocused) accentColor else TvSurfaceVariant,
                        animationSpec = tween(140),
                        label = "settingsCloseBg"
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .tvButtonFocus(
                                isFocused = isCloseFocused,
                                shape = RoundedCornerShape(8.dp),
                                glowColor = accentColor,
                                focusedBorderColor = Color.White,
                                focusedScale = 1.08f,
                                elevation = 8.dp
                            )
                            .background(closeBg)
                            .focusRequester(initialFocusRequester)
                            .onFocusChanged { isCloseFocused = it.isFocused }
                            .focusable()
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = if (isCloseFocused) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4-Category Quick Tab Strip so everyday users find any setting in 1 click
                var selectedSettingsTab by remember { mutableIntStateOf(0) }
                val settingsTabs = listOf(
                    stringResource(R.string.settings_tab_display),
                    stringResource(R.string.settings_tab_ambient),
                    stringResource(R.string.settings_tab_privacy),
                    stringResource(R.string.settings_tab_storage)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    settingsTabs.forEachIndexed { idx, tabLabel ->
                        val isSelected = selectedSettingsTab == idx
                        var isTabFocused by remember { mutableStateOf(false) }
                        val tabBg by animateColorAsState(
                            targetValue = when {
                                isTabFocused -> Color.White
                                isSelected -> accentColor
                                else -> Color.Transparent
                            },
                            animationSpec = tween(140),
                            label = "settingsTabBg_$idx"
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .tvButtonFocus(
                                    isFocused = isTabFocused,
                                    shape = RoundedCornerShape(9.dp),
                                    glowColor = accentColor,
                                    focusedBorderColor = accentColor,
                                    focusedScale = 1.04f,
                                    elevation = 8.dp
                                )
                                .background(tabBg)
                                .onFocusChanged { isTabFocused = it.isFocused }
                                .focusable()
                                .clickable { selectedSettingsTab = idx }
                                .padding(vertical = 8.dp)
                                .testTag("settings_tab_$idx")
                        ) {
                            Text(
                                text = tabLabel,
                                color = if (isSelected || isTabFocused) Color.Black else Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected || isTabFocused) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedSettingsTab == 0) {
                // Section 1: UI Layout
                SettingsSectionHeader(icon = Icons.Default.Tv, title = stringResource(R.string.section_grid_display), accentColor = accentColor)

                Spacer(modifier = Modifier.height(8.dp))

                // Columns Selector
                Text(
                    text = stringResource(R.string.grid_columns_format, settings.columnsCount),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (4..7).forEach { cols ->
                        val isSelected = settings.columnsCount == cols
                        var isBtnFocused by remember { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isBtnFocused) Color.White else (if (isSelected) accentColor else TvSurfaceVariant))
                            .onFocusChanged { isBtnFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                onUpdateSettings(settings.copy(columnsCount = cols))
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.cols_format, cols),
                                color = if (isBtnFocused || isSelected) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Card Ratio
                Text(
                    text = stringResource(R.string.card_aspect_ratio),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("16:9", "1:1").forEach { ratio ->
                        val isSelected = settings.cardRatio == ratio
                        var isBtnFocused by remember { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isBtnFocused) Color.White else (if (isSelected) accentColor else TvSurfaceVariant))
                            .onFocusChanged { isBtnFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                onUpdateSettings(settings.copy(cardRatio = ratio))
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (ratio == "16:9") stringResource(R.string.aspect_ratio_16_9) else stringResource(R.string.aspect_ratio_1_1),
                                color = if (isBtnFocused || isSelected) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Home Layout Mode (Grid vs Horizontal Category Rows)
                Text(
                    text = stringResource(R.string.layout_mode_label),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "GRID" to stringResource(R.string.layout_mode_grid),
                        "ROWS" to stringResource(R.string.layout_mode_rows)
                    ).forEach { (modeKey, modeLabel) ->
                        val isSelected = settings.layoutMode == modeKey
                        var isModeFocused by remember { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isModeFocused) Color.White else (if (isSelected) accentColor else TvSurfaceVariant))
                                .onFocusChanged { isModeFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    onUpdateSettings(settings.copy(layoutMode = modeKey))
                                }
                                .testTag("layout_mode_$modeKey"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = modeLabel,
                                color = if (isModeFocused || isSelected) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Overscan Screen Margin Calibration Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.overscan_settings_format, settings.overscanMarginDp),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.overscan_settings_desc),
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    }
                    if (onOpenOverscanCalibrator != null) {
                        var isCalBtnFocused by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCalBtnFocused) Color.White else accentColor.copy(alpha = 0.18f))
                                .border(
                                    1.dp,
                                    if (isCalBtnFocused) Color.White else accentColor.copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .onFocusChanged { isCalBtnFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenOverscanCalibrator() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("btn_open_overscan_calibrator"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AspectRatio,
                                contentDescription = stringResource(R.string.overscan_calibrate_btn),
                                tint = if (isCalBtnFocused) Color.Black else accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.overscan_calibrate_btn),
                                color = if (isCalBtnFocused) Color.Black else accentColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Slider(
                    value = settings.overscanMarginDp.toFloat(),
                    onValueChange = {
                        val snapped = (kotlin.math.round(it / 4f).toInt() * 4).coerceIn(0, 48)
                        onUpdateSettings(settings.copy(overscanMarginDp = snapped))
                    },
                    valueRange = 0f..48f,
                    steps = 11,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = TvSurfaceVariant
                    ),
                    modifier = Modifier.testTag("slider_overscan_settings")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Toggles
                SettingsToggleRow(
                    title = stringResource(R.string.show_app_labels),
                    checked = settings.showLabels,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showLabels = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.reduce_motion_desc),
                    checked = settings.reduceMotion,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(reduceMotion = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.show_storage_desc),
                    checked = settings.showStorageWidget,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showStorageWidget = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.show_clock_desc),
                    checked = settings.showClockWidget,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showClockWidget = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.show_network_title),
                    subtitle = stringResource(R.string.show_network_desc),
                    checked = settings.showNetworkWidget,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showNetworkWidget = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.clock_24h_title),
                    subtitle = stringResource(R.string.clock_24h_desc),
                    checked = settings.use24HourClock,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(use24HourClock = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.show_spotlight_title),
                    subtitle = stringResource(R.string.show_spotlight_desc),
                    checked = settings.showSpotlightBanner,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showSpotlightBanner = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.show_quick_launch_title),
                    subtitle = stringResource(R.string.show_quick_launch_desc),
                    checked = settings.showQuickLaunchRow,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showQuickLaunchRow = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.show_app_badges_title),
                    subtitle = stringResource(R.string.show_app_badges_desc),
                    checked = settings.showAppBadges,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showAppBadges = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.auto_hide_sideloaded_title),
                    subtitle = stringResource(R.string.auto_hide_sideloaded_desc),
                    checked = settings.autoHideSideloaded,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(autoHideSideloaded = it)) }
                )

                SettingsToggleRow(
                    title = stringResource(R.string.focus_click_sound_title),
                    subtitle = stringResource(R.string.focus_click_sound_desc),
                    checked = settings.focusClickSoundEnabled,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(focusClickSoundEnabled = it)) }
                )

                if (onToggleSoloPronoShelf != null) {
                    SettingsToggleRow(
                        title = stringResource(R.string.soloprono_shelf_toggle_title),
                        subtitle = stringResource(R.string.soloprono_shelf_toggle_desc),
                        checked = showSoloPronoShelf,
                        accentColor = accentColor,
                        onCheckedChange = onToggleSoloPronoShelf
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // App Grid Sorting Order
                Text(
                    text = stringResource(R.string.app_sort_order),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                val sortRows = listOf(
                    listOf(
                        "ALPHABETICAL" to stringResource(R.string.sort_alphabetical_short),
                        "CUSTOM" to stringResource(R.string.sort_custom_short),
                        "RECENTLY_USED" to stringResource(R.string.sort_recent_short)
                    ),
                    listOf(
                        "FREQUENTLY_USED" to stringResource(R.string.sort_frequent_short),
                        "INSTALL_DATE" to stringResource(R.string.sort_newest_short)
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sortRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { (sortKey, sortLabel) ->
                                val isSelected = settings.sortOrder == sortKey
                                var isSortFocused by remember { mutableStateOf(false) }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSortFocused) Color.White else (if (isSelected) accentColor else TvSurfaceVariant))
                                        .onFocusChanged { isSortFocused = it.isFocused }
                                        .focusable()
                                        .clickable {
                                            onUpdateSettings(settings.copy(sortOrder = sortKey))
                                        }
                                        .testTag("sort_option_$sortKey"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = sortLabel,
                                        color = if (isSortFocused || isSelected) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (onToggleReorderMode != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    var isReorderBtnFocused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isReorderBtnFocused -> accentColor
                                    isReorderMode -> accentColor.copy(alpha = 0.22f)
                                    else -> TvSurfaceVariant.copy(alpha = 0.6f)
                                }
                            )
                            .border(
                                1.dp,
                                if (isReorderBtnFocused || isReorderMode) accentColor else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .onFocusChanged { isReorderBtnFocused = it.isFocused }
                            .focusable()
                            .clickable { onToggleReorderMode() }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("btn_sidebar_reorder_mode"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = stringResource(R.string.reorder_mode_start_option),
                            tint = if (isReorderBtnFocused) Color.Black else accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.reorder_mode_start_option),
                                color = if (isReorderBtnFocused) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.reorder_mode_start_desc),
                                color = if (isReorderBtnFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = if (isReorderMode) stringResource(R.string.quick_tile_on) else stringResource(R.string.quick_tile_off),
                            color = if (isReorderBtnFocused) Color.Black else accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                } // end Tab 0 part 1

                if (selectedSettingsTab == 2) {
                // App Visibility, Vault & Guest Mode (Privacy & Family)
                if (onOpenAppVisibilityManager != null || onOpenFolderManager != null || onOpenGuestModeManager != null || onOpenAddWebShortcut != null) {
                    Text(
                        text = stringResource(R.string.app_folder_org),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (onOpenAddWebShortcut != null) {
                        var isWebBtnFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isWebBtnFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (isWebBtnFocused) accentColor else Color.Transparent, RoundedCornerShape(10.dp))
                                .onFocusChanged { isWebBtnFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenAddWebShortcut() }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("btn_add_web_shortcut")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = if (isWebBtnFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.web_shortcut_add_title),
                                        color = if (isWebBtnFocused) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.web_shortcut_settings_desc),
                                        color = if (isWebBtnFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (onOpenAppVisibilityManager != null) {
                        var isVisBtnFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isVisBtnFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (isVisBtnFocused) accentColor else Color.Transparent, RoundedCornerShape(10.dp))
                                .onFocusChanged { isVisBtnFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenAppVisibilityManager() }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Tv,
                                    contentDescription = null,
                                    tint = if (isVisBtnFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.manage_app_visibility),
                                        color = if (isVisBtnFocused) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.toggle_apps_home),
                                        color = if (isVisBtnFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (onOpenFolderManager != null) {
                        var isFldBtnFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isFldBtnFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (isFldBtnFocused) accentColor else Color.Transparent, RoundedCornerShape(10.dp))
                                .onFocusChanged { isFldBtnFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenFolderManager() }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = if (isFldBtnFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.organize_folders),
                                        color = if (isFldBtnFocused) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.organize_folders_desc),
                                        color = if (isFldBtnFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    if (onOpenVaultSettings != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        var isVaultCfgFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isVaultCfgFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (isVaultCfgFocused) accentColor else Color.Transparent, RoundedCornerShape(10.dp))
                                .onFocusChanged { isVaultCfgFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenVaultSettings() }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("btn_vault_security_settings")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = if (isVaultCfgFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.vault_security_title),
                                        color = if (isVaultCfgFocused) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.vault_security_desc),
                                        color = if (isVaultCfgFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    if (onOpenUsageInsights != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        var isInsightsFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isInsightsFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (isInsightsFocused) accentColor else Color.Transparent, RoundedCornerShape(10.dp))
                                .onFocusChanged { isInsightsFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenUsageInsights() }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("btn_usage_insights")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = if (isInsightsFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.usage_insights_title),
                                        color = if (isInsightsFocused) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.usage_insights_desc),
                                        color = if (isInsightsFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    if (onOpenStartupAppPicker != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        var isStartupFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isStartupFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (isStartupFocused) accentColor else Color.Transparent, RoundedCornerShape(10.dp))
                                .onFocusChanged { isStartupFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenStartupAppPicker() }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("btn_startup_app_picker")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.RocketLaunch,
                                    contentDescription = null,
                                    tint = if (isStartupFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.startup_app_title),
                                        color = if (isStartupFocused) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (!startupAppLabel.isNullOrBlank()) {
                                            stringResource(R.string.startup_app_active_format, startupAppLabel)
                                        } else {
                                            stringResource(R.string.startup_app_off)
                                        },
                                        color = if (isStartupFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    if (onOpenGuestModeManager != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        var isGuestFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isGuestFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (isGuestFocused) accentColor else Color.Transparent, RoundedCornerShape(10.dp))
                                .onFocusChanged { isGuestFocused = it.isFocused }
                                .focusable()
                                .clickable { onOpenGuestModeManager() }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("btn_guest_mode_manager")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ChildCare,
                                    contentDescription = null,
                                    tint = if (isGuestFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.guest_mode_title),
                                        color = if (isGuestFocused) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.guest_mode_desc),
                                        color = if (isGuestFocused) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                } // end Tab 2

                if (selectedSettingsTab == 1) {
                if (onOpenDisplaySettings != null || onOpenSoundSettings != null || onOpenBluetoothSettings != null || onOpenSystemSettings != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    SettingsSectionHeader(
                        icon = Icons.Default.Tune,
                        title = stringResource(R.string.system_quick_actions_title),
                        accentColor = accentColor
                    )
                    Text(
                        text = stringResource(R.string.system_quick_actions_desc),
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val quickActions = listOfNotNull(
                        onOpenDisplaySettings?.let { Triple(Icons.Default.Brightness6, stringResource(R.string.quick_action_display), "btn_quick_display" to it) },
                        onOpenSoundSettings?.let { Triple(Icons.AutoMirrored.Filled.VolumeUp, stringResource(R.string.quick_action_sound), "btn_quick_sound" to it) },
                        onOpenBluetoothSettings?.let { Triple(Icons.Default.Bluetooth, stringResource(R.string.quick_action_bluetooth), "btn_quick_bluetooth" to it) },
                        onOpenSystemSettings?.let { Triple(Icons.Default.Settings, stringResource(R.string.quick_action_all_settings), "btn_quick_system" to it) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickActions.forEach { (icon, label, tagAndAction) ->
                            val (tag, action) = tagAndAction
                            var isTileFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isTileFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.72f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isTileFocused) Color.White else Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .onFocusChanged { isTileFocused = it.isFocused }
                                    .focusable()
                                    .clickable { action() }
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                                    .testTag(tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (isTileFocused) Color.Black else accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        color = if (isTileFocused) Color.Black else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                SettingsScreensaverSection(
                    settings = settings,
                    accentColor = accentColor,
                    onUpdateSettings = onUpdateSettings,
                    onPreviewScreensaver = onPreviewScreensaver
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Sleep Timer & Night Dim Schedule
                SettingsSectionHeader(
                    icon = Icons.Default.Bedtime,
                    title = stringResource(R.string.sleep_timer_section),
                    accentColor = accentColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (onSetSleepTimer != null) {
                    Text(
                        text = stringResource(R.string.sleep_timer_label),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val sleepOptions = listOf(0, 15, 30, 60, 90)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        sleepOptions.forEach { mins ->
                            val remainingMins = sleepTimerRemainingSeconds?.let { (it + 59) / 60 } ?: 0
                            val isActive = when (mins) {
                                0 -> remainingMins <= 0
                                15 -> remainingMins in 1..15
                                30 -> remainingMins in 16..30
                                60 -> remainingMins in 31..60
                                90 -> remainingMins > 60
                                else -> false
                            }
                            var isSleepOptFocused by remember { mutableStateOf(false) }
                            val label = if (mins == 0) {
                                stringResource(R.string.sleep_timer_off)
                            } else {
                                stringResource(R.string.sleep_timer_mins_format, mins)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSleepOptFocused) Color.White else (if (isActive) accentColor else TvSurfaceVariant))
                                    .onFocusChanged { isSleepOptFocused = it.isFocused }
                                    .focusable()
                                    .clickable { onSetSleepTimer(mins) }
                                    .padding(vertical = 8.dp)
                                    .testTag("sleep_timer_opt_$mins"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isActive || isSleepOptFocused) Color.Black else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                SettingsToggleRow(
                    title = stringResource(R.string.night_dim_title),
                    subtitle = stringResource(R.string.night_dim_desc),
                    checked = settings.nightDimEnabled,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(nightDimEnabled = it)) }
                )

                if (settings.nightDimEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.night_dim_schedule_label),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val schedules = listOf(
                        Triple(20, 5, "20:00-05:00"),
                        Triple(21, 6, "21:00-06:00"),
                        Triple(22, 6, "22:00-06:00"),
                        Triple(23, 7, "23:00-07:00")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        schedules.forEach { (startHr, endHr, label) ->
                            val isSelected = settings.nightDimStartHour == startHr && settings.nightDimEndHour == endHr
                            var isSchedFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSchedFocused) Color.White else (if (isSelected) accentColor else TvSurfaceVariant))
                                    .onFocusChanged { isSchedFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        onUpdateSettings(
                                            settings.copy(
                                                nightDimStartHour = startHr,
                                                nightDimEndHour = endHr
                                            )
                                        )
                                    }
                                    .padding(vertical = 8.dp)
                                    .testTag("night_dim_schedule_${startHr}_${endHr}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected || isSchedFocused) Color.Black else Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                } // end Tab 1

                if (selectedSettingsTab == 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = Color.White.copy(alpha = 0.1f)
                )

                // Section 2: Wallpaper Engine
                SettingsSectionHeader(icon = Icons.Default.Palette, title = stringResource(R.string.section_wallpaper_engine), accentColor = accentColor)

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.preset_themes),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                val presetRows = listOf(
                    listOf(
                        "preset_dark_cyber" to stringResource(R.string.preset_dark_cyber),
                        "preset_neon_aurora" to stringResource(R.string.preset_neon_aurora),
                        "preset_cyber_grid" to stringResource(R.string.preset_cyber_grid)
                    ),
                    listOf(
                        "preset_pure_oled" to stringResource(R.string.preset_pure_oled),
                        "preset_ember_noir" to stringResource(R.string.preset_ember_noir),
                        "preset_emerald_void" to stringResource(R.string.preset_emerald_void)
                    )
                )
                presetRows.forEach { presetRow ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presetRow.forEach { (presetKey, presetLabel) ->
                            val isSelected = settings.wallpaperUri == presetKey
                            var isBtnFocused by remember { mutableStateOf(false) }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isBtnFocused) Color.White else (if (isSelected) accentColor else TvSurfaceVariant))
                                    .onFocusChanged { isBtnFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        onUpdateSettings(settings.copy(wallpaperUri = presetKey))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = presetLabel,
                                    color = if (isBtnFocused || isSelected) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                var isPickerFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPickerFocused) Color.White else accentColor)
                        .border(1.dp, if (isPickerFocused) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
                        .onFocusChanged { isPickerFocused = it.isFocused }
                        .focusable()
                        .clickable {
                            try {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } catch (e: Exception) {
                                Toast.makeText(context, context.getString(R.string.picker_unavailable), Toast.LENGTH_SHORT).show()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.choose_photo_picker),
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom 4K Wallpaper File Path Input
                var customWallpaperInput by remember(settings.wallpaperUri) {
                    mutableStateOf(if (settings.wallpaperUri?.startsWith("preset_") == false) settings.wallpaperUri.orEmpty() else "")
                }
                var isWpInputFocused by remember { mutableStateOf(false) }

                Text(
                    text = stringResource(R.string.custom_wallpaper_path),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isWpInputFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = customWallpaperInput,
                        onValueChange = { customWallpaperInput = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isWpInputFocused = it.isFocused }
                            .focusable(),
                        decorationBox = { innerTextField ->
                            if (customWallpaperInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.custom_wallpaper_hint),
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 11.sp
                                )
                            }
                            innerTextField()
                        }
                    )

                    if (customWallpaperInput.isNotBlank()) {
                        var isApplyFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isApplyFocused) Color.White else accentColor)
                                .onFocusChanged { isApplyFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    onUpdateSettings(settings.copy(wallpaperUri = customWallpaperInput.trim()))
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.apply),
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.brightness_dimmer_format, (settings.wallpaperDimLevel * 100).toInt()),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.dimmer_desc),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )

                Slider(
                    value = settings.wallpaperDimLevel,
                    onValueChange = { onUpdateSettings(settings.copy(wallpaperDimLevel = it)) },
                    valueRange = 0f..0.9f,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = TvSurfaceVariant
                    )
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = Color.White.copy(alpha = 0.1f)
                )

                // Section 3: Accent Color & Focus Glow System
                SettingsSectionHeader(icon = Icons.Default.ColorLens, title = stringResource(R.string.section_accent_glow), accentColor = accentColor)

                Spacer(modifier = Modifier.height(8.dp))

                SettingsToggleRow(
                    title = stringResource(R.string.extract_accent_title),
                    subtitle = stringResource(R.string.extract_accent_desc),
                    checked = settings.usePaletteExtraction,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(usePaletteExtraction = it)) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.global_accent_theme),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (settings.usePaletteExtraction) stringResource(R.string.accent_fallback_desc) else stringResource(R.string.accent_primary_desc),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                val accentSwatches = listOf(
                    "#D0BCFF" to stringResource(R.string.color_lavender),
                    "#00E5FF" to stringResource(R.string.color_cyan),
                    "#00E676" to stringResource(R.string.color_emerald),
                    "#FFD700" to stringResource(R.string.color_gold),
                    "#FF1744" to stringResource(R.string.color_crimson),
                    "#FF4081" to stringResource(R.string.color_pink),
                    "#9C27B0" to stringResource(R.string.color_purple)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accentSwatches.forEach { (hex, name) ->
                        val swatchColor = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { TvFocusGlow }
                        val isSelected = settings.accentColorHex.equals(hex, ignoreCase = true)
                        var isSwatchFocused by remember { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(swatchColor)
                                .border(
                                    width = if (isSelected || isSwatchFocused) 3.dp else 1.dp,
                                    color = if (isSelected || isSwatchFocused) Color.White else Color.Black.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isSwatchFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    onUpdateSettings(settings.copy(accentColorHex = hex))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = Color.White.copy(alpha = 0.1f)
                )

                // Section 4: Custom Folders & Categories
                SettingsSectionHeader(icon = Icons.Default.Folder, title = stringResource(R.string.section_custom_folders), accentColor = accentColor)

                Spacer(modifier = Modifier.height(8.dp))

                SettingsToggleRow(
                    title = stringResource(R.string.show_category_headers_title),
                    subtitle = stringResource(R.string.show_category_headers_desc),
                    checked = settings.showCategoryHeaders,
                    accentColor = accentColor,
                    onCheckedChange = { onUpdateSettings(settings.copy(showCategoryHeaders = it)) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                var newFolderName by remember { mutableStateOf("") }
                var isFolderInputFocused by remember { mutableStateOf(false) }

                Text(
                    text = stringResource(R.string.create_custom_folder),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isFolderInputFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isFolderInputFocused = it.isFocused }
                            .focusable(),
                        decorationBox = { innerTextField ->
                            if (newFolderName.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.folder_name_hint),
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 11.sp
                                )
                            }
                            innerTextField()
                        }
                    )

                    val sanitizedFolderName = newFolderName.replace(",", " ").trim()
                    if (sanitizedFolderName.isNotEmpty() && !sanitizedFolderName.equals("All", ignoreCase = true)) {
                        var isAddFolderFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isAddFolderFocused) Color.White else accentColor)
                                .onFocusChanged { isAddFolderFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    val currentOrders = settings.categoriesOrder.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                    val updatedOrders = (currentOrders + sanitizedFolderName).distinct().joinToString(",")
                                    onUpdateSettings(settings.copy(categoriesOrder = updatedOrders))
                                    newFolderName = ""
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.add_folder),
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val existingFolderList = remember(settings.categoriesOrder) {
                    settings.categoriesOrder.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                }

                if (existingFolderList.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.active_folders_format, existingFolderList.joinToString(", ")),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                }

                } // end Tab 0 part 2

                if (selectedSettingsTab == 3) {
                    SettingsStorageTab(
                        accentColor = accentColor,
                        mediaCacheCapMb = mediaCacheCapMb,
                        cacheUsageMb = cacheUsageMb,
                        onSelectMediaCacheCapMb = onSelectMediaCacheCapMb,
                        onClearCache = onClearCache,
                        hasBackupGenerator = onGenerateBackupJson != null,
                        onSaveBackupAs = {
                            try {
                                saveBackupAsLauncher.launch("auratv_backup.json")
                            } catch (_: Exception) {
                                onExportBackup()
                            }
                        },
                        onExportBackup = onExportBackup,
                        hasImportBackup = onImportBackup != null,
                        onLaunchImportPicker = {
                            try {
                                backupPickerLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream"))
                            } catch (_: Exception) {
                                Toast.makeText(context, context.getString(R.string.picker_unavailable), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onRequestReset = { showResetConfirmDialog = true },
                        onOpenHelp = onOpenHelp,
                        onVersionClick = {
                            versionClickCount++
                            if (versionClickCount >= 5) {
                                versionClickCount = 0
                                onToggleVaultUnlock()
                            }
                        }
                    )
                }
            }
        }
    }
    }
    }

    if (showResetConfirmDialog) {
        Dialog(onDismissRequest = { showResetConfirmDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0B1120),
                modifier = Modifier
                    .width(440.dp)
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .testTag("reset_confirm_dialog")
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = stringResource(R.string.reset_confirm_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.reset_confirm_desc),
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        var isCancelFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCancelFocused) accentColor else TvSurfaceVariant)
                                .onFocusChanged { isCancelFocused = it.isFocused }
                                .focusable()
                                .clickable { showResetConfirmDialog = false }
                                .testTag("btn_reset_cancel"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.cancel),
                                color = if (isCancelFocused) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        var isConfirmFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isConfirmFocused) Color(0xFFEF4444) else Color(0xFFEF4444).copy(alpha = 0.85f))
                                .border(
                                    width = if (isConfirmFocused) 2.dp else 0.dp,
                                    color = if (isConfirmFocused) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isConfirmFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    showResetConfirmDialog = false
                                    onResetAllBanners()
                                }
                                .testTag("btn_reset_confirm"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.reset_confirm_action),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    val restoreSummary = pendingRestoreSummary
    val restoreJson = pendingRestoreJson
    if (restoreSummary != null && restoreJson != null) {
        Dialog(onDismissRequest = {
            pendingRestoreSummary = null
            pendingRestoreJson = null
        }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0B1120),
                modifier = Modifier
                    .width(460.dp)
                    .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .testTag("restore_preview_dialog")
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = stringResource(R.string.restore_preview_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.restore_preview_desc),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TvSurfaceVariant.copy(alpha = 0.5f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.restore_preview_layout,
                                restoreSummary.columnsCount,
                                restoreSummary.cardRatio,
                                restoreSummary.sortOrder
                            ),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (restoreSummary.hasCustomVaultPin) {
                                stringResource(R.string.restore_preview_vault_custom)
                            } else {
                                stringResource(R.string.restore_preview_vault_default)
                            },
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = stringResource(
                                R.string.restore_preview_apps_summary,
                                restoreSummary.appsCount,
                                restoreSummary.hiddenCount,
                                restoreSummary.hotkeysCount
                            ),
                            color = accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(
                                R.string.restore_preview_custom_summary,
                                restoreSummary.customBannersCount,
                                restoreSummary.customTitlesCount
                            ),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        var isCancelRestoreFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCancelRestoreFocused) Color.White else TvSurfaceVariant)
                                .onFocusChanged { isCancelRestoreFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    pendingRestoreSummary = null
                                    pendingRestoreJson = null
                                }
                                .testTag("btn_cancel_restore_backup"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.cancel),
                                color = if (isCancelRestoreFocused) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        var isConfirmRestoreFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isConfirmRestoreFocused) Color.White else accentColor)
                                .onFocusChanged { isConfirmRestoreFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    val jsonToApply = restoreJson
                                    pendingRestoreSummary = null
                                    pendingRestoreJson = null
                                    onImportBackup?.invoke(jsonToApply)
                                }
                                .testTag("btn_confirm_restore_backup"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.restore_confirm_btn),
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsStorageTab(
    accentColor: Color,
    mediaCacheCapMb: Int,
    cacheUsageMb: Float,
    onSelectMediaCacheCapMb: ((Int) -> Unit)?,
    onClearCache: (() -> Unit)?,
    hasBackupGenerator: Boolean,
    onSaveBackupAs: () -> Unit,
    onExportBackup: () -> Unit,
    hasImportBackup: Boolean,
    onLaunchImportPicker: () -> Unit,
    onRequestReset: () -> Unit,
    onOpenHelp: (() -> Unit)?,
    onVersionClick: () -> Unit
) {
    SettingsSectionHeader(icon = Icons.Default.CleaningServices, title = stringResource(R.string.section_storage_cleanup), accentColor = accentColor)
    Spacer(modifier = Modifier.height(8.dp))

    if (onSelectMediaCacheCapMb != null) {
        Text(
            text = stringResource(R.string.media_cache_cap_title),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(R.string.media_cache_cap_usage_format, cacheUsageMb, mediaCacheCapMb),
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(50, 150, 250, 500).forEach { cap ->
                val isSelected = mediaCacheCapMb == cap
                var isCapFocused by remember { mutableStateOf(false) }
                val capBg by animateColorAsState(
                    targetValue = if (isCapFocused) Color.White else if (isSelected) accentColor else TvSurfaceVariant,
                    animationSpec = tween(140),
                    label = "cacheCapBg_$cap"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .tvButtonFocus(
                            isFocused = isCapFocused,
                            shape = RoundedCornerShape(8.dp),
                            glowColor = accentColor,
                            focusedBorderColor = accentColor,
                            focusedScale = 1.05f,
                            elevation = 8.dp
                        )
                        .background(capBg)
                        .onFocusChanged { isCapFocused = it.isFocused }
                        .focusable()
                        .clickable { onSelectMediaCacheCapMb(cap) }
                        .testTag("cache_cap_$cap"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${cap}MB",
                        color = if (isCapFocused || isSelected) Color.Black else Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }

    Text(
        text = stringResource(R.string.image_cache_cleaner_title),
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
    Text(
        text = stringResource(R.string.image_cache_cleaner_desc),
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 10.sp,
        lineHeight = 14.sp
    )
    Spacer(modifier = Modifier.height(8.dp))

    var isClearCacheFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isClearCacheFocused) accentColor else TvSurfaceVariant)
            .onFocusChanged { isClearCacheFocused = it.isFocused }
            .focusable()
            .clickable { onClearCache?.invoke() }
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.CleaningServices,
                contentDescription = stringResource(R.string.clear_cache),
                tint = if (isClearCacheFocused) Color.Black else accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.clear_coil_cache_btn),
                color = if (isClearCacheFocused) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color.White.copy(alpha = 0.1f))
    SettingsSectionHeader(icon = Icons.Default.Save, title = stringResource(R.string.section_backup_help), accentColor = accentColor)
    Spacer(modifier = Modifier.height(8.dp))

    if (hasBackupGenerator) {
        var isSaveAsFocused by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isSaveAsFocused) accentColor else accentColor.copy(alpha = 0.18f))
                .border(1.dp, accentColor.copy(alpha = if (isSaveAsFocused) 1f else 0.45f), RoundedCornerShape(10.dp))
                .onFocusChanged { isSaveAsFocused = it.isFocused }
                .focusable()
                .clickable { onSaveBackupAs() }
                .padding(vertical = 12.dp)
                .testTag("btn_save_backup_as"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.backup_save_as_btn),
                color = if (isSaveAsFocused) Color.Black else accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    var isExportFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isExportFocused) accentColor else TvSurfaceVariant)
            .onFocusChanged { isExportFocused = it.isFocused }
            .focusable()
            .clickable { onExportBackup() }
            .padding(vertical = 12.dp)
            .testTag("btn_export_backup"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.export_backup_btn),
            color = if (isExportFocused) Color.Black else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
    Spacer(modifier = Modifier.height(8.dp))

    if (hasImportBackup) {
        var isImportFocused by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isImportFocused) accentColor else TvSurfaceVariant)
                .onFocusChanged { isImportFocused = it.isFocused }
                .focusable()
                .clickable { onLaunchImportPicker() }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.backup_import),
                color = if (isImportFocused) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    var isResetFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isResetFocused) Color(0xFFEF4444) else Color(0xFFEF4444).copy(alpha = 0.14f))
            .border(1.dp, Color(0xFFEF4444).copy(alpha = if (isResetFocused) 1f else 0.35f), RoundedCornerShape(10.dp))
            .onFocusChanged { isResetFocused = it.isFocused }
            .focusable()
            .clickable { onRequestReset() }
            .padding(vertical = 10.dp)
            .testTag("btn_reset_all_metadata"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.reset_all_banners_btn),
            color = if (isResetFocused) Color.Black else Color(0xFFF87171),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
    Spacer(modifier = Modifier.height(8.dp))

    var isHelpBtnFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isHelpBtnFocused) accentColor else TvSurfaceVariant)
            .onFocusChanged { isHelpBtnFocused = it.isFocused }
            .focusable()
            .clickable { onOpenHelp?.invoke() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = stringResource(R.string.remote_guide),
                tint = if (isHelpBtnFocused) Color.Black else accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.remote_shortcuts_legend_btn),
                color = if (isHelpBtnFocused) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color.White.copy(alpha = 0.1f))
    SettingsSectionHeader(icon = Icons.Default.Shield, title = stringResource(R.string.section_about), accentColor = accentColor)
    Spacer(modifier = Modifier.height(6.dp))

    var isVersionFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isVersionFocused) accentColor else Color.Transparent)
            .onFocusChanged { isVersionFocused = it.isFocused }
            .focusable()
            .clickable { onVersionClick() }
            .padding(vertical = 6.dp)
    ) {
        Column {
            Text(
                text = stringResource(R.string.about_app_title, BuildConfig.VERSION_NAME),
                color = if (isVersionFocused) Color.Black else Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.about_app_desc),
                color = if (isVersionFocused) Color.Black.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.5f),
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    accentColor: Color = TvFocusGlow
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = accentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsScreensaverSection(
    settings: UserSettingsEntity,
    accentColor: Color,
    onUpdateSettings: (UserSettingsEntity) -> Unit,
    onPreviewScreensaver: (() -> Unit)?
) {
    Text(
        text = stringResource(R.string.screensaver_label),
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
    Text(
        text = stringResource(R.string.screensaver_desc),
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 10.sp
    )

    Spacer(modifier = Modifier.height(6.dp))

    val screensaverOptions = listOf(
        0 to stringResource(R.string.screensaver_off),
        1 to stringResource(R.string.screensaver_min, 1),
        3 to stringResource(R.string.screensaver_min, 3),
        5 to stringResource(R.string.screensaver_min, 5),
        10 to stringResource(R.string.screensaver_min, 10),
        15 to stringResource(R.string.screensaver_min, 15)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        screensaverOptions.forEach { (mins, label) ->
            SettingsCompactPill(
                label = label,
                isSelected = settings.screensaverTimeoutMinutes == mins,
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
                onClick = { onUpdateSettings(settings.copy(screensaverTimeoutMinutes = mins)) }
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
        text = stringResource(R.string.screensaver_style_label),
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(modifier = Modifier.height(6.dp))
    val styleRow1 = listOf(
        "DIGITAL" to stringResource(R.string.screensaver_style_digital),
        "MINIMAL" to stringResource(R.string.screensaver_style_minimal),
        "FLIP_CLOCK" to stringResource(R.string.screensaver_style_flip),
        "ANALOG" to stringResource(R.string.screensaver_style_analog)
    )
    val styleRow2 = listOf(
        "AMBIENT_RING" to stringResource(R.string.screensaver_style_ambient),
        "AMBIENT_DECK" to stringResource(R.string.screensaver_style_ambient_deck),
        "PURE_BLACK" to stringResource(R.string.screensaver_style_pure_black)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        styleRow1.forEach { (styleKey, styleLabel) ->
            SettingsCompactPill(
                label = styleLabel,
                isSelected = settings.screensaverStyle == styleKey,
                accentColor = accentColor,
                modifier = Modifier
                    .weight(1f)
                    .testTag("screensaver_style_$styleKey"),
                onClick = { onUpdateSettings(settings.copy(screensaverStyle = styleKey)) }
            )
        }
    }
    Spacer(modifier = Modifier.height(5.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        styleRow2.forEach { (styleKey, styleLabel) ->
            SettingsCompactPill(
                label = styleLabel,
                isSelected = settings.screensaverStyle == styleKey,
                accentColor = accentColor,
                modifier = Modifier
                    .weight(1f)
                    .testTag("screensaver_style_$styleKey"),
                onClick = { onUpdateSettings(settings.copy(screensaverStyle = styleKey)) }
            )
        }
    }

    if (settings.screensaverStyle != "PURE_BLACK") {
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.screensaver_custom_text_label),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))

        val presetLivingRoom = stringResource(R.string.screensaver_preset_living_room)
        val presetBedroom = stringResource(R.string.screensaver_preset_bedroom)
        val presetCinema = stringResource(R.string.screensaver_preset_cinema)

        val labelPresetsRow1 = listOf(
            "" to stringResource(R.string.screensaver_preset_default),
            SCREENSAVER_LABEL_HIDDEN to stringResource(R.string.screensaver_preset_hidden),
            presetLivingRoom to presetLivingRoom
        )
        val labelPresetsRow2 = listOf(
            presetBedroom to presetBedroom,
            presetCinema to presetCinema
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            labelPresetsRow1.forEach { (value, label) ->
                SettingsCompactPill(
                    label = label,
                    isSelected = settings.screensaverCustomText == value,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateSettings(settings.copy(screensaverCustomText = value)) }
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            labelPresetsRow2.forEach { (value, label) ->
                SettingsCompactPill(
                    label = label,
                    isSelected = settings.screensaverCustomText == value,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateSettings(settings.copy(screensaverCustomText = value)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        val editableText = if (settings.screensaverCustomText == SCREENSAVER_LABEL_HIDDEN) "" else settings.screensaverCustomText
        var isCustomInputFocused by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .tvButtonFocus(
                    isFocused = isCustomInputFocused,
                    shape = RoundedCornerShape(10.dp),
                    glowColor = accentColor,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                    focusedScale = 1.02f,
                    elevation = 6.dp
                )
                .background(Color.White.copy(alpha = 0.06f))
                .onFocusChanged { isCustomInputFocused = it.isFocused || it.hasFocus }
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .testTag("screensaver_custom_text_input")
        ) {
            BasicTextField(
                value = editableText,
                onValueChange = { updated ->
                    onUpdateSettings(settings.copy(screensaverCustomText = updated.take(36)))
                },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(accentColor),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (editableText.isEmpty()) {
                        Text(
                            text = stringResource(R.string.screensaver_custom_text_placeholder),
                            color = Color.White.copy(alpha = 0.42f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.screensaver_brightness_label),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        val brightnessOptions = listOf(
            0.25f to stringResource(R.string.screensaver_brightness_night),
            0.55f to stringResource(R.string.screensaver_brightness_dim),
            0.85f to stringResource(R.string.screensaver_brightness_balanced),
            1.0f to stringResource(R.string.screensaver_brightness_bright)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            brightnessOptions.forEach { (level, label) ->
                val isSelected = kotlin.math.abs(settings.screensaverBrightness - level) < 0.08f
                SettingsCompactPill(
                    label = label,
                    isSelected = isSelected,
                    accentColor = accentColor,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdateSettings(settings.copy(screensaverBrightness = level)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        SettingsToggleRow(
            title = stringResource(R.string.screensaver_show_date_title),
            subtitle = stringResource(R.string.screensaver_show_date_desc),
            checked = settings.screensaverShowDate,
            accentColor = accentColor,
            onCheckedChange = { onUpdateSettings(settings.copy(screensaverShowDate = it)) }
        )

        SettingsToggleRow(
            title = stringResource(R.string.screensaver_auto_hide_hints_title),
            subtitle = stringResource(R.string.screensaver_auto_hide_hints_desc),
            checked = settings.screensaverAutoHideHints,
            accentColor = accentColor,
            onCheckedChange = { onUpdateSettings(settings.copy(screensaverAutoHideHints = it)) }
        )

        if (settings.screensaverStyle != "AMBIENT_DECK") {
            SettingsToggleRow(
                title = stringResource(R.string.screensaver_wallpaper_tint_title),
                subtitle = stringResource(R.string.screensaver_wallpaper_tint_desc),
                checked = settings.screensaverWallpaperTint,
                accentColor = accentColor,
                onCheckedChange = { onUpdateSettings(settings.copy(screensaverWallpaperTint = it)) }
            )
        }
    }

    if (onPreviewScreensaver != null) {
        Spacer(modifier = Modifier.height(8.dp))
        var isPreviewFocused by remember { mutableStateOf(false) }
        val previewBg by animateColorAsState(
            targetValue = if (isPreviewFocused) accentColor else accentColor.copy(alpha = 0.16f),
            animationSpec = tween(140),
            label = "previewScreensaverBg"
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .tvButtonFocus(
                    isFocused = isPreviewFocused,
                    shape = RoundedCornerShape(10.dp),
                    glowColor = accentColor,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = accentColor.copy(alpha = 0.45f),
                    focusedScale = 1.03f,
                    elevation = 10.dp
                )
                .background(previewBg)
                .onFocusChanged { isPreviewFocused = it.isFocused }
                .focusable()
                .clickable { onPreviewScreensaver() }
                .testTag("btn_preview_screensaver"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.screensaver_preview_btn),
                color = if (isPreviewFocused) Color.Black else accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SettingsCompactPill(
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val pillBg by animateColorAsState(
        targetValue = when {
            isFocused -> Color.White
            isSelected -> accentColor
            else -> TvSurfaceVariant
        },
        animationSpec = tween(140),
        label = "settingsCompactPillBg"
    )
    Box(
        modifier = modifier
            .height(34.dp)
            .tvButtonFocus(
                isFocused = isFocused,
                shape = RoundedCornerShape(8.dp),
                glowColor = accentColor,
                focusedBorderColor = accentColor,
                focusedScale = 1.05f,
                elevation = 8.dp
            )
            .background(pillBg)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected || isFocused) Color.Black else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color = TvFocusGlow,
    subtitle: String? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val rowBg by animateColorAsState(
        targetValue = if (isFocused) accentColor.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = tween(140),
        label = "settingsToggleRowBg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .tvButtonFocus(
                isFocused = isFocused,
                shape = RoundedCornerShape(10.dp),
                glowColor = accentColor,
                focusedBorderColor = accentColor,
                focusedScale = 1.02f,
                borderWidth = 1.5.dp,
                elevation = 6.dp
            )
            .background(rowBg)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = TvSurfaceVariant
            )
        )
    }
}
