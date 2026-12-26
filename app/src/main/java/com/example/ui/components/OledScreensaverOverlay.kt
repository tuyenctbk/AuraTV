package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.TvPrimary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun OledScreensaverOverlay(
    accentColor: Color = TvPrimary,
    use24HourClock: Boolean = true,
    clockStyle: String = "DIGITAL",
    wallpaperTintEnabled: Boolean = false,
    wallpaperUri: String? = null,
    reduceMotion: Boolean = false,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val focusRequester = remember { FocusRequester() }
    var currentTime by remember { mutableStateOf("") }
    var currentTimeNoSeconds by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var currentSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(use24HourClock) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
        val fullTimeFmt = SimpleDateFormat(
            if (use24HourClock) "HH:mm:ss" else "h:mm:ss a",
            Locale.getDefault()
        )
        val shortTimeFmt = SimpleDateFormat(
            if (use24HourClock) "HH:mm" else "h:mm a",
            Locale.getDefault()
        )
        val dateFmt = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        while (true) {
            val now = Date()
            val cal = Calendar.getInstance().apply { time = now }
            currentSeconds = cal.get(Calendar.SECOND)
            currentTime = fullTimeFmt.format(now)
            currentTimeNoSeconds = shortTimeFmt.format(now)
            currentDate = dateFmt.format(now)
            delay(1000L)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "oledMotion")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = if (reduceMotion) 0f else -28f,
        targetValue = if (reduceMotion) 0f else 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )
    val offsetX by infiniteTransition.animateFloat(
        initialValue = if (reduceMotion) 0f else -18f,
        targetValue = if (reduceMotion) 0f else 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetX"
    )
    val breathingAlpha by infiniteTransition.animateFloat(
        initialValue = if (reduceMotion) 0.7f else 0.4f,
        targetValue = if (reduceMotion) 0.7f else 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "screensaverAlpha"
    )

    var shiftStep by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            shiftStep = (shiftStep + 1) % 8
        }
    }
    val pixelShiftMatrix = remember {
        listOf(
            0f to 0f,
            -24f to -16f,
            28f to -18f,
            36f to 14f,
            -32f to 20f,
            18f to -24f,
            -16f to 24f,
            24f to 16f
        )
    }
    val (targetShiftX, targetShiftY) = pixelShiftMatrix[shiftStep]
    val pixelShiftX by animateFloatAsState(
        targetValue = targetShiftX,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 1600, easing = LinearEasing),
        label = "pixelShiftX"
    )
    val pixelShiftY by animateFloatAsState(
        targetValue = targetShiftY,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 1600, easing = LinearEasing),
        label = "pixelShiftY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    onDismiss()
                }
                true
            }
            .clickable { onDismiss() }
            .testTag("oled_screensaver_overlay"),
        contentAlignment = Alignment.Center
    ) {
        if (wallpaperTintEnabled) {
            WallpaperBackground(
                wallpaperUri = wallpaperUri,
                dimLevel = 0.84f,
                reduceMotion = reduceMotion
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.14f),
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier.graphicsLayer {
                translationX = offsetX + pixelShiftX
                translationY = offsetY + pixelShiftY
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (clockStyle) {
                "MINIMAL" -> {
                    Text(
                        text = currentTimeNoSeconds.ifEmpty { "00:00" },
                        color = Color.White.copy(alpha = breathingAlpha * 0.95f),
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = 6.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(accentColor.copy(alpha = breathingAlpha * 0.85f))
                    )
                    if (currentDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentDate.uppercase(),
                            color = Color.White.copy(alpha = 0.42f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp
                        )
                    }
                }

                "AMBIENT_RING" -> {
                    Box(
                        modifier = Modifier.size(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val sweep = (currentSeconds / 60f) * 360f
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 4.dp.toPx()
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                style = Stroke(width = strokeWidth)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.16f * breathingAlpha),
                                        Color.Transparent
                                    )
                                )
                            )
                            drawArc(
                                color = accentColor.copy(alpha = 0.85f),
                                startAngle = -90f,
                                sweepAngle = sweep.coerceAtLeast(3f),
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = currentTimeNoSeconds.ifEmpty { "00:00" },
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = String.format(Locale.getDefault(), ":%02d", currentSeconds),
                                color = accentColor.copy(alpha = breathingAlpha),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 2.sp
                            )
                            if (currentDate.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentDate.substringBeforeLast(","),
                                    color = Color.White.copy(alpha = 0.45f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "AURA TV",
                        color = accentColor.copy(alpha = breathingAlpha * 0.85f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 5.sp
                    )
                }

                else -> { // DIGITAL
                    Text(
                        text = currentTime.ifEmpty { "00:00:00" },
                        color = Color.White.copy(alpha = breathingAlpha),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraLight,
                        letterSpacing = 2.sp
                    )
                    if (currentDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentDate,
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "AURA TV",
                        color = accentColor.copy(alpha = breathingAlpha * 0.9f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 6.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.screensaver_resume_hint),
                color = Color.White.copy(alpha = 0.3f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.oled_pixel_shift_badge),
                color = accentColor.copy(alpha = 0.42f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.8.sp,
                modifier = Modifier.testTag("oled_pixel_shift_badge")
            )
        }
    }
}
