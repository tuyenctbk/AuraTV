package com.soloprono.auratv.feature.lounge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.feature.lounge.R
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * AetherScreen-inspired true pure-black (#000000) OLED blackout mode.
 * Keeps OLED pixels completely off while Lo-Fi Lounge audio stems continue playing,
 * showing only an ultra-dim slowly drifting clock & active timer.
 */
@Composable
fun AetherBlackoutOverlay(
    isAudioPlaying: Boolean,
    timerRemainingSeconds: Int,
    use24HourClock: Boolean,
    reduceMotion: Boolean,
    onWake: () -> Unit
) {
    BackHandler { onWake() }
    val focusRequester = remember { FocusRequester() }
    var timeText by remember(use24HourClock) {
        mutableStateOf(
            SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm a", Locale.getDefault()).format(Date())
        )
    }
    var showWakeHint by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(6_000L)
        showWakeHint = false
    }

    LaunchedEffect(use24HourClock) {
        runCatching { focusRequester.requestFocus() }
        val fmt = SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm a", Locale.getDefault())
        while (true) {
            timeText = fmt.format(Date())
            delay(5_000L)
        }
    }

    val drift = rememberInfiniteTransition(label = "aether_blackout_drift")
    val driftX by drift.animateFloat(
        initialValue = if (reduceMotion) 0f else -42f,
        targetValue = if (reduceMotion) 0f else 42f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift_x"
    )
    val driftY by drift.animateFloat(
        initialValue = if (reduceMotion) 0f else -28f,
        targetValue = if (reduceMotion) 0f else 28f,
        animationSpec = infiniteRepeatable(tween(31_000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift_y"
    )

    Dialog(
        onDismissRequest = onWake,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(AuraPalette.PureOledBlack)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    onWake()
                }
                true
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onWake
            )
            .testTag("aether_oled_blackout_overlay")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                translationX = driftX
                translationY = driftY
            }
        ) {
            Text(
                text = timeText,
                color = Color.White.copy(alpha = 0.24f),
                fontSize = 64.sp,
                fontWeight = FontWeight.Thin,
                letterSpacing = 4.sp
            )
            if (timerRemainingSeconds > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                val mins = timerRemainingSeconds / 60
                val secs = timerRemainingSeconds % 60
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d", mins, secs),
                    color = AuraPalette.VioletLounge.copy(alpha = 0.35f),
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedVisibility(
                visible = showWakeHint,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(1200))
            ) {
                Text(
                    text = if (isAudioPlaying) stringResource(R.string.lounge_blackout_wake_hint) else stringResource(R.string.lounge_blackout_idle_hint),
                    color = Color.White.copy(alpha = 0.16f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    }
    }
}
