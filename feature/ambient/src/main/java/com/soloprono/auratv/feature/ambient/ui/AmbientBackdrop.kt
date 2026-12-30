package com.soloprono.auratv.feature.ambient.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.feature.ambient.data.AmbientWallpaperItem

@Composable
fun AmbientBackdrop(
    wallpaper: AmbientWallpaperItem?,
    reduceMotion: Boolean = false,
    scrimAlpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    val kenBurns = rememberInfiniteTransition(label = "ambient_ken_burns")
    val kbScale by kenBurns.animateFloat(
        initialValue = 1.0f,
        targetValue = if (reduceMotion) 1.0f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kb_scale"
    )
    val kbPanX by kenBurns.animateFloat(
        initialValue = if (reduceMotion) 0f else -12f,
        targetValue = if (reduceMotion) 0f else 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 34000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kb_pan_x"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AuraPalette.VoidBlack)
    ) {
        Crossfade(
            targetState = wallpaper,
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else 1100),
            label = "ambient_wallpaper_crossfade"
        ) { target ->
            val url = target?.imageUrl
            if (!url.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(url)
                        .crossfade(!reduceMotion)
                        .build(),
                    contentDescription = target.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = kbScale
                            scaleY = kbScale
                            translationX = kbPanX
                        }
                )
            } else {
                val colors = if (target != null && target.offlineGradientColors.size >= 2) {
                    target.offlineGradientColors.map { Color(it) }
                } else {
                    listOf(Color(0xFF131D2D), Color(0xFF090D14), Color(0xFF04060A))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = kbScale
                            scaleY = kbScale
                        }
                        .background(Brush.radialGradient(colors = colors))
                )
            }
        }

        // Readability scrims for 10ft TV viewing
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC070A0F).copy(alpha = 0.8f * scrimAlpha),
                            Color(0x880A0E17).copy(alpha = 0.55f * scrimAlpha),
                            Color(0xEC070A0F).copy(alpha = 0.92f * scrimAlpha)
                        )
                    )
                )
        )
    }
}
