package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.TvSurfaceVariant
import com.soloprono.auratv.core.designsystem.tvButtonFocus

private data class QuickTileSpec(
    val id: String,
    val icon: ImageVector,
    val title: String,
    val statusText: String,
    val isActive: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun QuickControlPanel(
    visible: Boolean,
    layoutMode: String,
    isReorderMode: Boolean,
    nightDimEnabled: Boolean,
    sleepTimerRemainingSeconds: Int?,
    overscanMarginDp: Int,
    isGuestModeEnabled: Boolean,
    accentColor: Color,
    reduceMotion: Boolean,
    onToggleLayoutMode: () -> Unit,
    onToggleReorderMode: () -> Unit,
    onToggleNightDim: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onStartScreensaver: () -> Unit,
    onOpenOverscanCalibrator: () -> Unit,
    onRefreshApps: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenSoundSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit,
    isVaultUnlocked: Boolean = false,
    onOpenVault: (() -> Unit)? = null,
    storageSummary: String? = null,
    onOpenStorageSettings: (() -> Unit)? = null,
    onOpenNetworkSettings: (() -> Unit)? = null,
    onOpenHelp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (visible) {
        BackHandler { onDismiss() }
    }

    val firstTileFocusRequester = remember { FocusRequester() }
    LaunchedEffect(visible) {
        if (visible) {
            try {
                firstTileFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) fadeIn(tween(0)) else expandVertically(spring(dampingRatio = 0.8f, stiffness = 360f)) + fadeIn(tween(180)),
        exit = if (reduceMotion) fadeOut(tween(0)) else shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 420f)) + fadeOut(tween(140)),
        modifier = modifier
    ) {
        val isRows = layoutMode == "ROWS"
        val sleepMins = sleepTimerRemainingSeconds?.let { (it + 59) / 60 } ?: 0

        val layoutLabel = if (isRows) {
            stringResource(R.string.layout_mode_rows)
        } else {
            stringResource(R.string.layout_mode_grid)
        }
        val reorderStatus = if (isReorderMode) {
            stringResource(R.string.quick_tile_on)
        } else {
            stringResource(R.string.quick_tile_off)
        }
        val nightStatus = if (nightDimEnabled) {
            stringResource(R.string.quick_tile_on)
        } else {
            stringResource(R.string.quick_tile_off)
        }
        val sleepStatus = if (sleepMins > 0) {
            stringResource(R.string.sleep_timer_mins_format, sleepMins)
        } else {
            stringResource(R.string.sleep_timer_off)
        }
        val overscanStatus = stringResource(R.string.overscan_value_dp, overscanMarginDp)

        val tiles = buildList {
            add(
                QuickTileSpec(
                    id = "layout",
                    icon = if (isRows) Icons.Default.ViewCarousel else Icons.Default.GridView,
                    title = stringResource(R.string.quick_panel_layout),
                    statusText = layoutLabel,
                    isActive = isRows,
                    testTag = "quick_tile_layout",
                    onClick = onToggleLayoutMode
                )
            )
            if (!isGuestModeEnabled) {
                add(
                    QuickTileSpec(
                        id = "reorder",
                        icon = Icons.Default.SwapHoriz,
                        title = stringResource(R.string.quick_panel_reorder),
                        statusText = reorderStatus,
                        isActive = isReorderMode,
                        testTag = "quick_tile_reorder",
                        onClick = onToggleReorderMode
                    )
                )
            }
            add(
                QuickTileSpec(
                    id = "sleep",
                    icon = Icons.Default.Bedtime,
                    title = stringResource(R.string.quick_panel_sleep),
                    statusText = sleepStatus,
                    isActive = sleepMins > 0,
                    testTag = "quick_tile_sleep",
                    onClick = onCycleSleepTimer
                )
            )
            add(
                QuickTileSpec(
                    id = "night_dim",
                    icon = Icons.Default.NightsStay,
                    title = stringResource(R.string.night_dim_badge),
                    statusText = nightStatus,
                    isActive = nightDimEnabled,
                    testTag = "quick_tile_night_dim",
                    onClick = onToggleNightDim
                )
            )
            add(
                QuickTileSpec(
                    id = "screensaver",
                    icon = Icons.Default.Tv,
                    title = stringResource(R.string.quick_panel_screensaver),
                    statusText = stringResource(R.string.quick_panel_start),
                    isActive = false,
                    testTag = "quick_tile_screensaver",
                    onClick = {
                        onDismiss()
                        onStartScreensaver()
                    }
                )
            )
            if (!isGuestModeEnabled) {
                if (onOpenVault != null) {
                    add(
                        QuickTileSpec(
                            id = "vault",
                            icon = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            title = stringResource(R.string.vault_title),
                            statusText = if (isVaultUnlocked) stringResource(R.string.quick_tile_on) else stringResource(R.string.quick_tile_off),
                            isActive = isVaultUnlocked,
                            testTag = "quick_tile_vault",
                            onClick = {
                                onDismiss()
                                onOpenVault()
                            }
                        )
                    )
                }
                if (onOpenStorageSettings != null) {
                    add(
                        QuickTileSpec(
                            id = "storage",
                            icon = Icons.Default.Storage,
                            title = stringResource(R.string.storage_used),
                            statusText = storageSummary ?: stringResource(R.string.quick_panel_device),
                            isActive = false,
                            testTag = "quick_tile_storage",
                            onClick = {
                                onDismiss()
                                onOpenStorageSettings()
                            }
                        )
                    )
                }
                if (onOpenNetworkSettings != null) {
                    add(
                        QuickTileSpec(
                            id = "network",
                            icon = Icons.Default.Wifi,
                            title = stringResource(R.string.open_network_settings_desc),
                            statusText = stringResource(R.string.quick_panel_device),
                            isActive = false,
                            testTag = "quick_tile_network",
                            onClick = {
                                onDismiss()
                                onOpenNetworkSettings()
                            }
                        )
                    )
                }
                if (onOpenHelp != null) {
                    add(
                        QuickTileSpec(
                            id = "help",
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = stringResource(R.string.remote_guide),
                            statusText = "?",
                            isActive = false,
                            testTag = "quick_tile_help",
                            onClick = {
                                onDismiss()
                                onOpenHelp()
                            }
                        )
                    )
                }
                add(
                    QuickTileSpec(
                        id = "overscan",
                        icon = Icons.Default.AspectRatio,
                        title = stringResource(R.string.overscan_title),
                        statusText = overscanStatus,
                        isActive = overscanMarginDp > 0,
                        testTag = "quick_tile_overscan",
                        onClick = {
                            onDismiss()
                            onOpenOverscanCalibrator()
                        }
                    )
                )
                add(
                    QuickTileSpec(
                        id = "refresh",
                        icon = Icons.Default.Refresh,
                        title = stringResource(R.string.quick_panel_refresh),
                        statusText = stringResource(R.string.quick_panel_apps),
                        isActive = false,
                        testTag = "quick_tile_refresh",
                        onClick = onRefreshApps
                    )
                )
                add(
                    QuickTileSpec(
                        id = "display",
                        icon = Icons.Default.Brightness6,
                        title = stringResource(R.string.quick_action_display),
                        statusText = stringResource(R.string.quick_panel_device),
                        isActive = false,
                        testTag = "quick_tile_display",
                        onClick = onOpenDisplaySettings
                    )
                )
                add(
                    QuickTileSpec(
                        id = "sound",
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = stringResource(R.string.quick_action_sound),
                        statusText = stringResource(R.string.quick_panel_device),
                        isActive = false,
                        testTag = "quick_tile_sound",
                        onClick = onOpenSoundSettings
                    )
                )
                add(
                    QuickTileSpec(
                        id = "bluetooth",
                        icon = Icons.Default.Bluetooth,
                        title = stringResource(R.string.quick_action_bluetooth),
                        statusText = stringResource(R.string.quick_panel_device),
                        isActive = false,
                        testTag = "quick_tile_bluetooth",
                        onClick = onOpenBluetoothSettings
                    )
                )
                add(
                    QuickTileSpec(
                        id = "system",
                        icon = Icons.Default.Settings,
                        title = stringResource(R.string.quick_action_all_settings),
                        statusText = stringResource(R.string.quick_panel_device),
                        isActive = false,
                        testTag = "quick_tile_system",
                        onClick = onOpenSystemSettings
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0E162B).copy(alpha = 0.96f),
                            Color(0xFF080D1B).copy(alpha = 0.96f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.55f),
                            Color(0xFF38BDF8).copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(top = 10.dp, bottom = 12.dp)
                .testTag("tv_quick_panel")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.quick_panel_title).uppercase(),
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }

                var isCloseFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isCloseFocused)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (isCloseFocused) accentColor else Color.White.copy(alpha = 0.08f))
                        .onFocusChanged { isCloseFocused = it.isFocused }
                        .focusable()
                        .clickable { onDismiss() }
                        .testTag("btn_close_quick_panel"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = if (isCloseFocused) Color.Black else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items = tiles, key = { it.id }) { tile ->
                    val isFirst = tile.id == tiles.firstOrNull()?.id
                    QuickControlTileItem(
                        tile = tile,
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        modifier = if (isFirst) Modifier.focusRequester(firstTileFocusRequester) else Modifier
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickControlTileItem(
    tile: QuickTileSpec,
    accentColor: Color,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color.White
            tile.isActive -> accentColor.copy(alpha = 0.24f)
            else -> TvSurfaceVariant.copy(alpha = 0.72f)
        },
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 140),
        label = "quickTileBg"
    )
    val titleColor by animateColorAsState(
        targetValue = if (isFocused) Color.Black else Color.White,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 140),
        label = "quickTileTitle"
    )
    val statusColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color.Black.copy(alpha = 0.72f)
            tile.isActive -> accentColor
            else -> Color.White.copy(alpha = 0.58f)
        },
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 140),
        label = "quickTileStatus"
    )

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(136.dp)
            .height(56.dp)
            .tvButtonFocus(
                isFocused = isFocused,
                shape = RoundedCornerShape(14.dp),
                glowColor = accentColor,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = if (tile.isActive) accentColor.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f),
                focusedScale = 1.06f,
                borderWidth = 2.dp,
                elevation = 10.dp,
                reduceMotion = reduceMotion
            )
            .background(bgColor)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { tile.onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tile.testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(
                    when {
                        isFocused -> Color.Black.copy(alpha = 0.12f)
                        tile.isActive -> accentColor
                        else -> accentColor.copy(alpha = 0.16f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tile.icon,
                contentDescription = tile.title,
                tint = when {
                    isFocused -> Color.Black
                    tile.isActive -> Color.Black
                    else -> accentColor
                },
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tile.title,
                color = titleColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tile.statusText,
                color = statusColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
