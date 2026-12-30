package com.soloprono.auratv.feature.ambient.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.feature.ambient.R
import com.soloprono.auratv.feature.ambient.data.ambientWeatherConditionRes
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Full-screen AmbientDeck inactivity screensaver wired into Aura TV's internal
 * inactivity timer (avoiding Google TV Android 12+ DreamService UI restrictions).
 *
 * Cycles cached 4K artwork (or offline starter themes) and rotates the clock/weather pod
 * across screen corners every 25 seconds for OLED burn-in protection.
 */
@Composable
fun AmbientScreensaverOverlay(
    viewModel: AmbientDeckViewModel,
    accentColor: Color,
    use24HourClock: Boolean,
    reduceMotion: Boolean,
    customLabel: String = "",
    brightness: Float = 0.85f,
    showDate: Boolean = true,
    autoHideHints: Boolean = true,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    var photoIndex by remember { mutableIntStateOf(0) }
    var cornerIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.ensureStarted(use24HourClock)
        runCatching { focusRequester.requestFocus() }
    }

    LaunchedEffect(uiState.wallpapers) {
        if (uiState.wallpapers.size > 1) {
            while (true) {
                delay(15_000L)
                photoIndex = (photoIndex + 1) % uiState.wallpapers.size
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(25_000L)
            cornerIndex = (cornerIndex + 1) % 4
        }
    }

    val activeWallpaper = uiState.wallpapers.getOrNull(photoIndex.coerceIn(0, (uiState.wallpapers.size - 1).coerceAtLeast(0)))
        ?: uiState.currentWallpaper

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuraPalette.PureOledBlack)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    onDismiss()
                }
                true
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("ambient_deck_screensaver_overlay")
    ) {
        AmbientBackdrop(
            wallpaper = activeWallpaper,
            reduceMotion = reduceMotion,
            scrimAlpha = 0.72f
        )

        AnimatedContent(
            targetState = cornerIndex,
            transitionSpec = { fadeIn(tween(if (reduceMotion) 0 else 700)) togetherWith fadeOut(tween(if (reduceMotion) 0 else 450)) },
            label = "ambient_screensaver_corner",
            modifier = Modifier.fillMaxSize()
        ) { corner ->
            val alignment = when (corner) {
                0 -> Alignment.TopStart
                1 -> Alignment.TopEnd
                2 -> Alignment.BottomEnd
                else -> Alignment.BottomStart
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(36.dp),
                contentAlignment = alignment
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x88070A0F))
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    val podAlpha = brightness.coerceIn(0.35f, 1.0f)
                    if (customLabel.isNotBlank()) {
                        Text(
                            text = customLabel.uppercase(Locale.getDefault()),
                            color = accentColor.copy(alpha = 0.9f * podAlpha),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        val displayTime = uiState.currentTime.ifEmpty {
                            SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm", Locale.getDefault()).format(Date())
                        }
                        Text(
                            text = displayTime,
                            color = AuraPalette.TextPrimary.copy(alpha = podAlpha),
                            fontSize = 56.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-1).sp
                        )
                        if (uiState.currentPeriod.isNotBlank()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.currentPeriod,
                                color = accentColor.copy(alpha = podAlpha),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }

                    if (showDate) {
                        Text(
                            text = uiState.currentDate,
                            color = AuraPalette.TextSecondary.copy(alpha = podAlpha),
                            fontSize = 14.sp
                        )
                    }

                    uiState.weather?.let { w ->
                        Spacer(modifier = Modifier.height(8.dp))
                        val rawTemp = if (uiState.settings.isCelsius) w.currentTemp.roundToInt() else (w.currentTemp * 9 / 5 + 32).roundToInt()
                        val temp = if (rawTemp == 0) 0 else rawTemp
                        val unit = if (uiState.settings.isCelsius) "°C" else "°F"
                        val cond = stringResource(ambientWeatherConditionRes(w.weatherCode))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (w.isDay) Icons.Default.WbSunny else Icons.Default.Nightlight,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${uiState.settings.selectedCity.name} • $temp$unit • $cond • AQI ${w.aqiUs}",
                                color = AuraPalette.TextPrimary.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    activeWallpaper?.let { wp ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.ambient_art_by, wp.title, wp.author),
                            color = AuraPalette.TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 22.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = "${stringResource(R.string.ambient_screensaver_hint)}  •  ${stringResource(R.string.ambient_pixel_drift_active)}",
                color = AuraPalette.TextMuted.copy(alpha = 0.8f),
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x88000000))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}
