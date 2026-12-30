package com.soloprono.auratv.feature.ambient.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.core.designsystem.tvFocusHighlight
import com.soloprono.auratv.feature.ambient.R
import com.soloprono.auratv.feature.ambient.data.AmbientLayoutMode
import com.soloprono.auratv.feature.ambient.data.ambientWeatherConditionRes
import kotlinx.coroutines.delay

@Composable
fun AmbientHubScreen(
    viewModel: AmbientDeckViewModel,
    accentColor: Color,
    use24HourClock: Boolean,
    reduceMotion: Boolean,
    onStartAmbientScreensaver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDock by remember { mutableStateOf(true) }
    var dockInteractionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(use24HourClock) {
        viewModel.ensureStarted(use24HourClock)
        viewModel.setClock24Hour(use24HourClock)
    }

    LaunchedEffect(dockInteractionTick, uiState.isSettingsOpen, uiState.inspectedWidget) {
        showDock = true
        if (!uiState.isSettingsOpen && uiState.inspectedWidget == null) {
            delay(7_500L)
            showDock = false
        }
    }

    val shiftX by animateDpAsState(
        targetValue = if (reduceMotion) 0.dp else uiState.pixelShiftX.dp,
        animationSpec = tween(1600),
        label = "ambient_shift_x"
    )
    val shiftY by animateDpAsState(
        targetValue = if (reduceMotion) 0.dp else uiState.pixelShiftY.dp,
        animationSpec = tween(1600),
        label = "ambient_shift_y"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent {
                dockInteractionTick++
                false
            }
            .testTag("ambient_hub_screen")
    ) {
        AmbientBackdrop(
            wallpaper = uiState.currentWallpaper,
            reduceMotion = reduceMotion
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = shiftX, y = shiftY)
                .padding(horizontal = 24.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = uiState.settings.layoutMode,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                    label = "ambient_layout_mode"
                ) { mode ->
                    when (mode) {
                        AmbientLayoutMode.CINEMATIC -> AmbientDashboardGrid(
                            uiState = uiState,
                            viewModel = viewModel,
                            accentColor = accentColor,
                            reduceMotion = reduceMotion,
                            cryptoOnMiddle = true
                        )
                        AmbientLayoutMode.GRID -> AmbientDashboardGrid(
                            uiState = uiState,
                            viewModel = viewModel,
                            accentColor = accentColor,
                            reduceMotion = reduceMotion,
                            cryptoOnMiddle = false
                        )
                        AmbientLayoutMode.ZEN -> AmbientZenView(
                            uiState = uiState,
                            accentColor = accentColor,
                            onOpenSettings = { viewModel.openSettings(true) }
                        )
                    }
                }
            }

            // Bottom Control Dock & Artwork Watermark
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.currentWallpaper?.let { wp ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f, fill = false)) {
                        if (wp.isOfflineStarter) {
                            Text(
                                text = stringResource(R.string.ambient_offline_starter_badge),
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AuraPalette.EmeraldGreen)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = stringResource(R.string.ambient_art_by, wp.title, wp.author),
                            color = AuraPalette.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } ?: Spacer(modifier = Modifier.width(1.dp))

                AnimatedVisibility(
                    visible = showDock,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(500))
                ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AmbientDockAction(
                        icon = Icons.Default.Image,
                        label = stringResource(R.string.ambient_next_art),
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onClick = { dockInteractionTick++; viewModel.nextWallpaper() }
                    )
                    AmbientDockAction(
                        icon = Icons.Default.Dashboard,
                        label = stringResource(R.string.ambient_switch_layout),
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onClick = { dockInteractionTick++; viewModel.cycleLayoutMode() }
                    )
                    AmbientDockAction(
                        icon = Icons.Default.NightsStay,
                        label = stringResource(R.string.ambient_preview_screensaver),
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onClick = { dockInteractionTick++; onStartAmbientScreensaver() }
                    )
                    AmbientDockAction(
                        icon = Icons.Default.Refresh,
                        label = stringResource(R.string.ambient_refresh_data),
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onClick = { dockInteractionTick++; viewModel.refreshAllData() }
                    )
                    AmbientDockAction(
                        icon = Icons.Default.Tune,
                        label = stringResource(R.string.ambient_customize),
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onClick = { dockInteractionTick++; viewModel.openSettings(true) }
                    )
                }
                }
            }
        }

        uiState.inspectedWidget?.let { inspected ->
            AmbientWidgetDetailDialog(
                widget = inspected,
                uiState = uiState,
                accentColor = accentColor,
                onClose = { viewModel.inspectWidget(null) }
            )
        }

        if (uiState.isSettingsOpen) {
            AmbientSettingsDialog(
                settings = uiState.settings,
                accentColor = accentColor,
                onSelectLocation = { viewModel.selectLocation(it) },
                onSelectLayout = { viewModel.selectLayoutMode(it) },
                onSelectCollection = { viewModel.selectCollection(it) },
                onSelectInterval = { viewModel.selectWallpaperInterval(it) },
                onToggleWidget = { viewModel.toggleWidget(it) },
                onToggleTempUnit = { viewModel.toggleTempUnit() },
                onToggleSpeedUnit = { viewModel.toggleSpeedUnit() },
                onToggleBurnIn = { viewModel.toggleBurnInShift() },
                onClose = { viewModel.openSettings(false) }
            )
        }
    }
}

@Composable
private fun AmbientDashboardGrid(
    uiState: AmbientUiState,
    viewModel: AmbientDeckViewModel,
    accentColor: Color,
    reduceMotion: Boolean,
    cryptoOnMiddle: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        if (uiState.settings.showClock || uiState.settings.showWeather) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
            ) {
                if (uiState.settings.showClock) {
                    AmbientClockWidget(
                        currentTime = uiState.currentTime,
                        currentSeconds = uiState.currentSeconds,
                        currentPeriod = uiState.currentPeriod,
                        currentDate = uiState.currentDate,
                        settings = uiState.settings,
                        lastUpdatedTime = uiState.lastUpdatedTime,
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onOpenSettings = { viewModel.openSettings(true) },
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                    )
                }
                if (uiState.settings.showWeather) {
                    AmbientWeatherAqiWidget(
                        weather = uiState.weather,
                        isCelsius = uiState.settings.isCelsius,
                        isMph = uiState.settings.isMph,
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onInspect = { viewModel.inspectWidget(AmbientInspectWidget.WEATHER) },
                        modifier = Modifier
                            .weight(1.25f)
                            .fillMaxHeight(),
                        isOfflineFallback = uiState.weatherFailed
                    )
                }
            }
        }

        if (cryptoOnMiddle && uiState.settings.showCrypto && uiState.cryptoTickers.isNotEmpty()) {
            AmbientCryptoTickerWidget(
                tickers = uiState.cryptoTickers,
                reduceMotion = reduceMotion,
                onInspect = { viewModel.inspectWidget(AmbientInspectWidget.CRYPTO) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.settings.showRadar || uiState.settings.showHistory) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
            ) {
                if (uiState.settings.showRadar) {
                    AmbientFlightRadarWidget(
                        flights = uiState.flights,
                        centerLat = uiState.settings.selectedCity.latitude,
                        centerLon = uiState.settings.selectedCity.longitude,
                        isAltitudeFeet = uiState.settings.isAltitudeFeet,
                        isKnots = !uiState.settings.isMph,
                        reduceMotion = reduceMotion,
                        onInspect = { viewModel.inspectWidget(AmbientInspectWidget.RADAR) },
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                        hasCheckedAirspace = uiState.radarChecked
                    )
                }
                if (uiState.settings.showHistory) {
                    AmbientHistoryWidget(
                        items = uiState.historyItems,
                        activeIndex = uiState.activeHistoryIndex,
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onInspect = { viewModel.inspectWidget(AmbientInspectWidget.HISTORY) },
                        modifier = Modifier
                            .weight(1.0f)
                            .fillMaxHeight(),
                        isOfflineFallback = uiState.historyFailed
                    )
                }
            }
        }

        if (!cryptoOnMiddle && uiState.settings.showCrypto && uiState.cryptoTickers.isNotEmpty()) {
            AmbientCryptoTickerWidget(
                tickers = uiState.cryptoTickers,
                reduceMotion = reduceMotion,
                onInspect = { viewModel.inspectWidget(AmbientInspectWidget.CRYPTO) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AmbientZenView(
    uiState: AmbientUiState,
    accentColor: Color,
    onOpenSettings: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = uiState.currentTime,
                    color = AuraPalette.TextPrimary,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-2).sp
                )
                Text(
                    text = uiState.currentSeconds,
                    color = accentColor,
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 16.dp, start = 6.dp)
                )
            }
            Text(text = uiState.currentDate, color = AuraPalette.TextSecondary, fontSize = 20.sp)
            uiState.weather?.let { w ->
                Spacer(modifier = Modifier.height(14.dp))
                val temp = if (uiState.settings.isCelsius) w.currentTemp else w.currentTemp * 9 / 5 + 32
                val unit = if (uiState.settings.isCelsius) "°C" else "°F"
                val cond = stringResource(ambientWeatherConditionRes(w.weatherCode))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(AuraPalette.GlassOverlay)
                        .tvFocusHighlight(shape = RoundedCornerShape(20.dp), focusedBorderColor = accentColor)
                        .clickable { onOpenSettings() }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${uiState.settings.selectedCity.name} • %.0f%s • %s • AQI %d".format(temp, unit, cond, w.aqiUs),
                        color = AuraPalette.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun AmbientDockAction(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    reduceMotion: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AuraPalette.GlassOverlay)
            .tvFocusHighlight(
                shape = RoundedCornerShape(14.dp),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = AuraPalette.GlassBorder,
                focusedScale = 1.06f,
                reduceMotion = reduceMotion
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = AuraPalette.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
