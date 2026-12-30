package com.soloprono.auratv.feature.lounge.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.core.designsystem.tvFocusHighlight
import com.soloprono.auratv.feature.lounge.R
import com.soloprono.auratv.feature.lounge.data.LoungeCatalog
import com.soloprono.auratv.feature.lounge.data.LoungeStem
import com.soloprono.auratv.feature.lounge.data.LoungeTimerMode
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoungeHubScreen(
    viewModel: LoungeViewModel,
    accentColor: Color,
    use24HourClock: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val pulse = rememberInfiniteTransition(label = "lounge_bg_pulse")
    val bgScale by pulse.animateFloat(
        initialValue = 1.0f,
        targetValue = if (reduceMotion) 1.0f else 1.06f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bg_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("lounge_hub_screen")
    ) {
        // Streaming / Offline Atmospheric Backdrop
        Crossfade(
            targetState = uiState.activeBackdrop,
            animationSpec = tween(if (reduceMotion) 0 else 900),
            label = "lounge_backdrop"
        ) { backdrop ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (!backdrop.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(backdrop.imageUrl)
                            .crossfade(!reduceMotion)
                            .build(),
                        contentDescription = stringResource(backdrop.titleRes),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bgScale
                                scaleY = bgScale
                            }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.radialGradient(backdrop.gradientColors.map { Color(it) }))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xBB070A0F), Color(0xCC0A0E18), Color(0xEE05070B))
                            )
                        )
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // LEFT COLUMN: Transport, Mood Presets, Backdrops & Pomodoro / Sleep Timer
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero Transport Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AuraPalette.GlassOverlay)
                        .border(1.dp, AuraPalette.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.lounge_title),
                                color = AuraPalette.TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.lounge_subtitle),
                                color = AuraPalette.TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        if (uiState.timerRemainingSeconds > 0) {
                            val mins = uiState.timerRemainingSeconds / 60
                            val secs = uiState.timerRemainingSeconds % 60
                            val tag = stringResource(
                                when {
                                    uiState.timerMode.isSleepTimer -> R.string.lounge_tag_sleep
                                    uiState.isBreakPhase -> R.string.lounge_tag_break
                                    else -> R.string.lounge_tag_focus
                                }
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "%s %02d:%02d", tag, mins, secs),
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accentColor)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        // Play / Pause Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accentColor)
                                .tvFocusHighlight(shape = RoundedCornerShape(14.dp), focusedBorderColor = Color.White, reduceMotion = reduceMotion)
                                .clickable { viewModel.togglePlayback() }
                                .padding(vertical = 12.dp)
                                .testTag("lounge_play_pause_btn")
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.isPlaying) stringResource(R.string.lounge_pause) else stringResource(R.string.lounge_play),
                                color = Color.Black,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // AetherScreen OLED Blackout Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AuraPalette.PureOledBlack)
                                .tvFocusHighlight(
                                    shape = RoundedCornerShape(14.dp),
                                    focusedBorderColor = accentColor,
                                    unfocusedBorderColor = accentColor.copy(alpha = 0.55f),
                                    reduceMotion = reduceMotion
                                )
                                .clickable { viewModel.setOledBlackout(true) }
                                .padding(vertical = 12.dp)
                                .testTag("lounge_oled_blackout_btn")
                        ) {
                            Icon(Icons.Default.NightsStay, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.lounge_oled_blackout),
                                color = AuraPalette.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Mood Presets
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AuraPalette.GlassOverlay)
                        .border(1.dp, AuraPalette.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(13.dp)
                ) {
                    Text(
                        text = stringResource(R.string.lounge_presets_heading),
                        color = AuraPalette.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LoungeCatalog.PRESETS.forEach { preset ->
                            val selected = uiState.activePresetId == preset.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) accentColor.copy(alpha = 0.24f) else AuraPalette.DarkSurfaceElevated)
                                    .tvFocusHighlight(
                                        shape = RoundedCornerShape(12.dp),
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = if (selected) accentColor else AuraPalette.DarkBorder,
                                        reduceMotion = reduceMotion
                                    )
                                    .clickable { viewModel.selectPreset(preset) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("lounge_preset_${preset.id}")
                            ) {
                                Text(
                                    text = stringResource(preset.nameRes),
                                    color = if (selected) accentColor else AuraPalette.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Pomodoro & Sleep Timer Card (single-row compact strip so Background Scene fits above fold!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AuraPalette.GlassOverlay)
                        .border(1.dp, AuraPalette.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bedtime, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.lounge_timers_heading),
                            color = AuraPalette.TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        LoungeTimerMode.entries.forEach { mode ->
                            val selected = uiState.timerMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) accentColor.copy(alpha = 0.24f) else AuraPalette.DarkSurfaceElevated)
                                    .tvFocusHighlight(
                                        shape = RoundedCornerShape(10.dp),
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = if (selected) accentColor else AuraPalette.DarkBorder,
                                        reduceMotion = reduceMotion
                                    )
                                    .clickable { viewModel.selectTimerMode(mode) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = stringResource(mode.labelRes),
                                    color = if (selected) accentColor else AuraPalette.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Backdrops Row
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AuraPalette.GlassOverlay)
                        .border(1.dp, AuraPalette.GlassBorder, RoundedCornerShape(18.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.lounge_backdrops_heading),
                        color = AuraPalette.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LoungeCatalog.BACKDROPS.forEach { bd ->
                            val selected = uiState.activeBackdrop.id == bd.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) Color(bd.accentHex).copy(alpha = 0.25f) else AuraPalette.DarkSurfaceElevated)
                                    .tvFocusHighlight(
                                        shape = RoundedCornerShape(10.dp),
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = if (selected) Color(bd.accentHex) else AuraPalette.DarkBorder,
                                        reduceMotion = reduceMotion
                                    )
                                    .clickable { viewModel.selectBackdrop(bd) }
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = stringResource(bd.titleRes),
                                    color = if (selected) Color(bd.accentHex) else AuraPalette.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: 6-Stem D-Pad Sound Mixer (precisely sized so ALL 6 stems fit above the fold on 1080p)
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(AuraPalette.GlassOverlay)
                    .border(1.dp, AuraPalette.GlassBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.lounge_mixer_heading),
                        color = AuraPalette.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                                .tvFocusHighlight(shape = CircleShape, focusedBorderColor = accentColor, reduceMotion = reduceMotion)
                                .clickable { viewModel.adjustMasterVolume(-0.1f) }
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease Master Volume", tint = AuraPalette.TextPrimary, modifier = Modifier.size(13.dp))
                        }
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                        Text(
                            text = "${(uiState.masterVolume * 100).roundToInt()}%",
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.22f))
                                .tvFocusHighlight(shape = CircleShape, focusedBorderColor = Color.White, reduceMotion = reduceMotion)
                                .clickable { viewModel.adjustMasterVolume(0.1f) }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase Master Volume", tint = accentColor, modifier = Modifier.size(13.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                LoungeStem.entries.forEach { stem ->
                    val vol = uiState.stemVolumes[stem] ?: 0f
                    StemMixerRow(
                        stem = stem,
                        volume = vol,
                        accentColor = accentColor,
                        reduceMotion = reduceMotion,
                        onStep = { delta -> viewModel.adjustStemVolume(stem, delta) },
                        onToggleMute = {
                            if (vol > 0.01f) viewModel.setStemVolume(stem, 0f)
                            else viewModel.setStemVolume(stem, 0.5f)
                        }
                    )
                }
            }
        }

        if (uiState.isOledBlackoutActive) {
            AetherBlackoutOverlay(
                isAudioPlaying = uiState.isPlaying,
                timerRemainingSeconds = uiState.timerRemainingSeconds,
                use24HourClock = use24HourClock,
                reduceMotion = reduceMotion,
                onWake = { viewModel.setOledBlackout(false) }
            )
        }
    }
}

@Composable
private fun StemMixerRow(
    stem: LoungeStem,
    volume: Float,
    accentColor: Color,
    reduceMotion: Boolean,
    onStep: (Float) -> Unit,
    onToggleMute: () -> Unit
) {
    val pct = (volume * 100).roundToInt()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AuraPalette.DarkSurfaceElevated.copy(alpha = 0.85f))
            .tvFocusHighlight(
                shape = RoundedCornerShape(14.dp),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = if (pct > 0) accentColor.copy(alpha = 0.3f) else AuraPalette.DarkBorder,
                focusedScale = 1.02f,
                reduceMotion = reduceMotion
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionLeft -> {
                            // Allow D-pad Left to escape back to the left column once this stem reaches 0%
                            if (volume > 0.001f) {
                                onStep(-0.1f)
                                true
                            } else {
                                false
                            }
                        }
                        Key.DirectionRight -> {
                            onStep(0.1f)
                            true
                        }
                        else -> false
                    }
                } else false
            }
            .clickable { onToggleMute() }
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .testTag("lounge_stem_${stem.id}")
    ) {
        val stemLabel = stringResource(stem.labelRes)
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stemLabel,
                    color = if (pct > 0) AuraPalette.TextPrimary else AuraPalette.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (pct > 0) "$pct%" else stringResource(R.string.lounge_off),
                    color = if (pct > 0) accentColor else AuraPalette.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(text = stringResource(stem.subtitleRes), color = AuraPalette.TextMuted, fontSize = 9.5.sp, maxLines = 1)
            Spacer(modifier = Modifier.height(3.dp))
            // Visual progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(volume.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentColor)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Touch/click step buttons for non-D-pad or quick adjustments
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
                .clickable { onStep(-0.15f) }
        ) {
            Icon(Icons.Default.Remove, contentDescription = stemLabel, tint = AuraPalette.TextPrimary, modifier = Modifier.size(14.dp))
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.25f))
                .clickable { onStep(0.15f) }
        ) {
            Icon(Icons.Default.Add, contentDescription = stemLabel, tint = accentColor, modifier = Modifier.size(14.dp))
        }
    }
}
