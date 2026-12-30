package com.soloprono.auratv.core.designsystem

import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

/** Shared TV focus preferences propagated from Aura TV Settings to every feature module. */
val LocalTvFocusClickSoundEnabled = compositionLocalOf { false }
val LocalTvReduceMotion = compositionLocalOf { false }

@Composable
fun TvFocusClickSoundObserver(isFocused: Boolean) {
    val clickSoundEnabled = LocalTvFocusClickSoundEnabled.current
    val view = LocalView.current
    var wasFocused by remember { mutableStateOf(isFocused) }

    LaunchedEffect(isFocused) {
        if (isFocused && !wasFocused && clickSoundEnabled) {
            runCatching { view.playSoundEffect(SoundEffectConstants.CLICK) }
        }
        wasFocused = isFocused
    }
}

@Composable
fun TvFocusBadge(
    isFocused: Boolean,
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = AuraPalette.CyanAccent
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tv_beacon_pulse")
    val beaconPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beacon_scale"
    )

    AnimatedVisibility(
        visible = isFocused,
        enter = fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.85f),
        exit = fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.85f),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = 0.22f))
                .border(1.dp, accentColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("tv_focus_badge")
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .scale(beaconPulse)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = AuraPalette.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
        }
    }
}

/**
 * Unified high-visibility D-Pad focus modifier for Android TV buttons & tiles across all modules.
 * Uses a snappy TV spring, z-order lift so scaled items never clip under siblings,
 * smooth animated border/background/glow transitions, and optional focus click sound.
 */
@Composable
fun Modifier.tvFocusHighlight(
    shape: Shape = RoundedCornerShape(12.dp),
    focusedBorderColor: Color = AuraPalette.CyanAccent,
    unfocusedBorderColor: Color = Color.Transparent,
    borderWidth: Dp = 2.dp,
    focusedScale: Float = 1.05f,
    focusedBackgroundColor: Color = focusedBorderColor.copy(alpha = 0.22f),
    reduceMotion: Boolean = false,
    addFocusable: Boolean = false,
    onFocusChange: ((Boolean) -> Unit)? = null
): Modifier {
    val effectiveReduceMotion = reduceMotion || LocalTvReduceMotion.current
    var isFocused by remember { mutableStateOf(false) }
    TvFocusClickSoundObserver(isFocused)

    val scale by animateFloatAsState(
        targetValue = if (isFocused && !effectiveReduceMotion) focusedScale else 1.0f,
        animationSpec = if (effectiveReduceMotion) tween(0) else spring(
            dampingRatio = 0.72f,
            stiffness = 420f
        ),
        label = "tv_focus_scale"
    )
    val animatedElevation by animateDpAsState(
        targetValue = if (isFocused) 12.dp else 0.dp,
        animationSpec = tween(durationMillis = if (effectiveReduceMotion) 0 else 140, easing = FastOutSlowInEasing),
        label = "tv_focus_elevation"
    )
    val animatedBorderWidth by animateDpAsState(
        targetValue = if (isFocused) borderWidth else if (unfocusedBorderColor != Color.Transparent) 1.dp else 0.dp,
        animationSpec = tween(durationMillis = if (effectiveReduceMotion) 0 else 140, easing = FastOutSlowInEasing),
        label = "tv_focus_border_width"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isFocused) focusedBorderColor else unfocusedBorderColor,
        animationSpec = tween(durationMillis = if (effectiveReduceMotion) 0 else 140, easing = FastOutSlowInEasing),
        label = "tv_focus_border_color"
    )
    val animatedBgOverlay by animateColorAsState(
        targetValue = if (isFocused) focusedBackgroundColor else Color.Transparent,
        animationSpec = tween(durationMillis = if (effectiveReduceMotion) 0 else 140, easing = FastOutSlowInEasing),
        label = "tv_focus_bg"
    )

    return this
        .zIndex(if (isFocused) 1f else 0f)
        .scale(scale)
        .shadow(
            elevation = animatedElevation,
            shape = shape,
            spotColor = focusedBorderColor.copy(alpha = 0.85f),
            ambientColor = focusedBorderColor.copy(alpha = 0.55f)
        )
        .clip(shape)
        .background(animatedBgOverlay)
        .then(
            if (animatedBorderWidth > 0.dp) {
                Modifier.border(width = animatedBorderWidth, color = animatedBorderColor, shape = shape)
            } else {
                Modifier
            }
        )
        .onFocusChanged {
            val focused = it.isFocused || it.hasFocus
            isFocused = focused
            onFocusChange?.invoke(focused)
        }
        .then(if (addFocusable) Modifier.focusable() else Modifier)
}

/**
 * Reusable TV focus visual modifier for buttons that manage their own `isFocused` state
 * (e.g. to invert text/icon contrast while keeping crisp scale, z-lift, glow halo, and click sound).
 */
@Composable
fun Modifier.tvButtonFocus(
    isFocused: Boolean,
    shape: Shape = RoundedCornerShape(10.dp),
    glowColor: Color = AuraPalette.CyanAccent,
    focusedBorderColor: Color = Color.White,
    unfocusedBorderColor: Color = Color.Transparent,
    focusedScale: Float = 1.05f,
    borderWidth: Dp = 2.dp,
    elevation: Dp = 10.dp,
    reduceMotion: Boolean = false
): Modifier {
    val effectiveReduceMotion = reduceMotion || LocalTvReduceMotion.current
    TvFocusClickSoundObserver(isFocused)

    val scale by animateFloatAsState(
        targetValue = if (isFocused && !effectiveReduceMotion) focusedScale else 1f,
        animationSpec = if (effectiveReduceMotion) tween(0) else spring(
            dampingRatio = 0.72f,
            stiffness = 420f
        ),
        label = "tv_btn_scale"
    )
    val animatedElevation by animateDpAsState(
        targetValue = if (isFocused) elevation else 0.dp,
        animationSpec = tween(durationMillis = if (effectiveReduceMotion) 0 else 140, easing = FastOutSlowInEasing),
        label = "tv_btn_elevation"
    )
    val animatedBorderWidth by animateDpAsState(
        targetValue = if (isFocused) borderWidth else if (unfocusedBorderColor != Color.Transparent) 1.dp else 0.dp,
        animationSpec = tween(durationMillis = if (effectiveReduceMotion) 0 else 140, easing = FastOutSlowInEasing),
        label = "tv_btn_border_width"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isFocused) focusedBorderColor else unfocusedBorderColor,
        animationSpec = tween(durationMillis = if (effectiveReduceMotion) 0 else 140, easing = FastOutSlowInEasing),
        label = "tv_btn_border_color"
    )

    return this
        .zIndex(if (isFocused) 1f else 0f)
        .scale(scale)
        .shadow(
            elevation = animatedElevation,
            shape = shape,
            spotColor = glowColor.copy(alpha = 0.85f),
            ambientColor = glowColor.copy(alpha = 0.5f)
        )
        .clip(shape)
        .then(
            if (animatedBorderWidth > 0.dp) {
                Modifier.border(width = animatedBorderWidth, color = animatedBorderColor, shape = shape)
            } else {
                Modifier
            }
        )
}
