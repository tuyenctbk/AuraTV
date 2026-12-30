package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.SoundEffectConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.palette.graphics.Palette
import com.example.ui.theme.TvFocusGlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections
import java.util.WeakHashMap

private val paletteColorCache: MutableMap<Drawable, Int> =
    Collections.synchronizedMap(WeakHashMap<Drawable, Int>())

val LocalFocusClickSoundEnabled = compositionLocalOf { false }

@Composable
fun FocusClickSoundObserver(isFocused: Boolean) {
    val clickSoundEnabled = LocalFocusClickSoundEnabled.current
    val view = LocalView.current
    var wasFocused by remember { mutableStateOf(isFocused) }

    LaunchedEffect(isFocused) {
        if (isFocused && !wasFocused && clickSoundEnabled) {
            try {
                view.playSoundEffect(SoundEffectConstants.CLICK)
            } catch (_: Exception) {
            }
        }
        wasFocused = isFocused
    }
}

fun Modifier.dpadFocusEffect(
    isFocused: Boolean,
    scaleAmount: Float = 1.09f,
    reduceMotion: Boolean = false,
    shape: Shape = RoundedCornerShape(14.dp),
    glowColor: Color = TvFocusGlow,
    usePaletteExtraction: Boolean = true,
    borderWidth: Dp = 2.5.dp,
    elevation: Dp = 18.dp,
    sourceDrawable: Drawable? = null
): Modifier = composed {
    FocusClickSoundObserver(isFocused = isFocused)
    var extractedColor by remember(sourceDrawable, usePaletteExtraction) { mutableStateOf<Color?>(null) }

    LaunchedEffect(sourceDrawable, usePaletteExtraction) {
        if (usePaletteExtraction && sourceDrawable != null) {
            val cachedRgb = paletteColorCache[sourceDrawable]
            if (cachedRgb != null) {
                extractedColor = Color(cachedRgb)
                return@LaunchedEffect
            }
            withContext(Dispatchers.Default) {
                try {
                    val srcBmp = (sourceDrawable as? BitmapDrawable)?.bitmap
                    val bitmap = if (srcBmp != null && !srcBmp.isRecycled) {
                        if (srcBmp.width > 96 || srcBmp.height > 96) {
                            Bitmap.createScaledBitmap(srcBmp, 96, 96, false)
                        } else {
                            srcBmp
                        }
                    } else {
                        val w = 96
                        val h = 96
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        val canvas = android.graphics.Canvas(bmp)
                        val drawCopy = sourceDrawable.constantState?.newDrawable()?.mutate() ?: sourceDrawable
                        drawCopy.setBounds(0, 0, w, h)
                        drawCopy.draw(canvas)
                        bmp
                    }
                    val palette = Palette.from(bitmap).maximumColorCount(16).generate()
                    if (bitmap != srcBmp && !bitmap.isRecycled) {
                        bitmap.recycle()
                    }
                    val swatch = palette.vibrantSwatch ?: palette.lightVibrantSwatch ?: palette.dominantSwatch
                    if (swatch != null) {
                        paletteColorCache[sourceDrawable] = swatch.rgb
                        extractedColor = Color(swatch.rgb)
                    }
                } catch (_: Exception) {
                    // Fallback to default
                }
            }
        }
    }

    val activeGlowColor = if (usePaletteExtraction) (extractedColor ?: glowColor) else glowColor

    val infiniteTransition = rememberInfiniteTransition(label = "dpadPulseTransition")
    val pulseScaleMultiplier by if (isFocused && !reduceMotion) {
        infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.018f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )
    } else {
        rememberUpdatedState(1.0f)
    }

    val targetScale = if (isFocused) {
        (if (reduceMotion) 1.03f else scaleAmount) * pulseScaleMultiplier
    } else 1.0f

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "dpadFocusScale"
    )

    val animatedBorderWidth by animateDpAsState(
        targetValue = if (isFocused) borderWidth else 1.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f),
        label = "dpadBorderWidth"
    )

    val animatedGlowColor by animateColorAsState(
        targetValue = if (isFocused) activeGlowColor else Color.White.copy(alpha = 0.12f),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200, easing = FastOutSlowInEasing),
        label = "dpadGlowColor"
    )

    val animatedElevation by animateDpAsState(
        targetValue = if (isFocused) elevation else 0.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "dpadFocusElevation"
    )

    val animatedHighlightAlpha by animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 180, easing = FastOutSlowInEasing),
        label = "dpadHighlightAlpha"
    )

    val focusBorderBrush = if (isFocused) {
        androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(
                animatedGlowColor,
                Color.White.copy(alpha = 0.85f * animatedHighlightAlpha),
                animatedGlowColor.copy(alpha = 0.9f)
            )
        )
    } else {
        androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.12f))
    }

    this
        .zIndex(if (isFocused) 1f else 0f)
        .scale(scale)
        .shadow(
            elevation = animatedElevation,
            shape = shape,
            ambientColor = if (isFocused) activeGlowColor.copy(alpha = 0.65f) else Color.Transparent,
            spotColor = if (isFocused) activeGlowColor.copy(alpha = 0.9f) else Color.Transparent
        )
        .border(
            width = animatedBorderWidth,
            brush = focusBorderBrush,
            shape = shape
        )
}
