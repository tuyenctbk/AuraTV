package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.TvPrimary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val SCREENSAVER_LABEL_HIDDEN = "__NONE__"

internal fun resolveScreensaverLabel(customText: String, defaultLabel: String): String {
    return when {
        customText == SCREENSAVER_LABEL_HIDDEN -> ""
        customText.isBlank() -> defaultLabel
        else -> customText.trim()
    }
}

@Composable
fun OledScreensaverOverlay(
    accentColor: Color = TvPrimary,
    use24HourClock: Boolean = true,
    clockStyle: String = "DIGITAL",
    wallpaperTintEnabled: Boolean = false,
    wallpaperUri: String? = null,
    customText: String = "",
    brightness: Float = 0.85f,
    showDate: Boolean = true,
    autoHideHints: Boolean = true,
    reduceMotion: Boolean = false,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val focusRequester = remember { FocusRequester() }
    val initialNow = remember { Date() }
    val initialCal = remember(initialNow) { Calendar.getInstance().apply { time = initialNow } }

    var currentTime by remember(use24HourClock) {
        mutableStateOf(
            SimpleDateFormat(
                if (use24HourClock) "HH:mm:ss" else "h:mm:ss a",
                Locale.getDefault()
            ).format(initialNow)
        )
    }
    var currentTimeNoSeconds by remember(use24HourClock) {
        mutableStateOf(
            SimpleDateFormat(
                if (use24HourClock) "HH:mm" else "h:mm a",
                Locale.getDefault()
            ).format(initialNow)
        )
    }
    var currentHourPart by remember(use24HourClock) {
        mutableStateOf(
            SimpleDateFormat(
                if (use24HourClock) "HH" else "hh",
                Locale.getDefault()
            ).format(initialNow)
        )
    }
    var currentMinutePart by remember {
        mutableStateOf(SimpleDateFormat("mm", Locale.getDefault()).format(initialNow))
    }
    var currentPeriodPart by remember(use24HourClock) {
        mutableStateOf(
            if (use24HourClock) "" else SimpleDateFormat("a", Locale.getDefault()).format(initialNow)
        )
    }
    var currentDate by remember {
        mutableStateOf(SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(initialNow))
    }
    var currentHours24 by remember { mutableIntStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var currentMinutes by remember { mutableIntStateOf(initialCal.get(Calendar.MINUTE)) }
    var currentSeconds by remember { mutableIntStateOf(initialCal.get(Calendar.SECOND)) }

    var showHints by remember(autoHideHints, clockStyle) { mutableStateOf(true) }
    LaunchedEffect(autoHideHints, clockStyle) {
        if (autoHideHints || clockStyle == "PURE_BLACK") {
            delay(if (clockStyle == "PURE_BLACK") 5_000L else 6_000L)
            showHints = false
        }
    }

    val defaultBrandLabel = stringResource(R.string.app_name).uppercase(Locale.getDefault())
    val brandLabel = remember(customText, defaultBrandLabel) {
        resolveScreensaverLabel(customText, defaultBrandLabel)
    }
    val hasExplicitCustomText = customText.isNotBlank() && customText != SCREENSAVER_LABEL_HIDDEN
    val effectiveBrightness = brightness.coerceIn(0.2f, 1.0f)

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
        val hourFmt = SimpleDateFormat(
            if (use24HourClock) "HH" else "hh",
            Locale.getDefault()
        )
        val minFmt = SimpleDateFormat("mm", Locale.getDefault())
        val periodFmt = SimpleDateFormat("a", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        while (true) {
            val now = Date()
            val cal = Calendar.getInstance().apply { time = now }
            currentHours24 = cal.get(Calendar.HOUR_OF_DAY)
            currentMinutes = cal.get(Calendar.MINUTE)
            currentSeconds = cal.get(Calendar.SECOND)
            currentTime = fullTimeFmt.format(now)
            currentTimeNoSeconds = shortTimeFmt.format(now)
            currentHourPart = hourFmt.format(now)
            currentMinutePart = minFmt.format(now)
            currentPeriodPart = if (use24HourClock) "" else periodFmt.format(now)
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
        initialValue = if (reduceMotion) 0.78f else 0.56f,
        targetValue = if (reduceMotion) 0.78f else 0.96f,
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
        if (wallpaperTintEnabled && clockStyle != "PURE_BLACK") {
            WallpaperBackground(
                wallpaperUri = wallpaperUri,
                dimLevel = (0.92f - (effectiveBrightness * 0.10f)).coerceIn(0.80f, 0.94f),
                reduceMotion = reduceMotion
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.14f * effectiveBrightness),
                                Color.Black.copy(alpha = 0.58f),
                                Color.Black
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .graphicsLayer {
                    translationX = offsetX + pixelShiftX
                    translationY = offsetY + pixelShiftY
                }
                .alpha(if (clockStyle == "PURE_BLACK") 1f else effectiveBrightness),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (clockStyle) {
                "PURE_BLACK" -> {
                    AnimatedVisibility(
                        visible = showHints,
                        enter = fadeIn(tween(250)),
                        exit = fadeOut(tween(1200))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.screensaver_style_pure_black).uppercase(Locale.getDefault()),
                                color = Color.White.copy(alpha = 0.24f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 3.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.screensaver_resume_hint),
                                color = Color.White.copy(alpha = 0.18f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                "MINIMAL" -> {
                    Text(
                        text = currentTimeNoSeconds,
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
                    if (showDate && currentDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentDate.uppercase(Locale.getDefault()),
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp
                        )
                    }
                    if (hasExplicitCustomText && brandLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = brandLabel,
                            color = accentColor.copy(alpha = breathingAlpha * 0.85f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 4.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                "FLIP_CLOCK" -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.testTag("screensaver_flip_clock")
                    ) {
                        FlipClockTile(
                            value = currentHourPart,
                            accentColor = accentColor,
                            reduceMotion = reduceMotion,
                            badge = currentPeriodPart
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val dotAlpha = if (reduceMotion || currentSeconds % 2 == 0) 0.9f else 0.3f
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accentColor.copy(alpha = dotAlpha))
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accentColor.copy(alpha = dotAlpha))
                            )
                        }
                        FlipClockTile(
                            value = currentMinutePart,
                            accentColor = accentColor,
                            reduceMotion = reduceMotion,
                            badge = String.format(Locale.getDefault(), "%02d", currentSeconds)
                        )
                    }
                    if (showDate && currentDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = currentDate.uppercase(Locale.getDefault()),
                            color = Color.White.copy(alpha = 0.52f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp
                        )
                    }
                    if (brandLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = brandLabel,
                            color = accentColor.copy(alpha = breathingAlpha * 0.9f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                "ANALOG" -> {
                    AnalogOledWatch(
                        hours24 = currentHours24,
                        minutes = currentMinutes,
                        seconds = currentSeconds,
                        accentColor = accentColor,
                        breathingAlpha = breathingAlpha,
                        modifier = Modifier
                            .size(264.dp)
                            .testTag("screensaver_analog_watch")
                    )
                    if (showDate && currentDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = currentDate.uppercase(Locale.getDefault()),
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp
                        )
                    }
                    if (brandLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = brandLabel,
                            color = accentColor.copy(alpha = breathingAlpha * 0.88f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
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
                                text = currentTimeNoSeconds,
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
                            if (showDate && currentDate.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentDate.substringBeforeLast(","),
                                    color = Color.White.copy(alpha = 0.45f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    if (brandLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = brandLabel,
                            color = accentColor.copy(alpha = breathingAlpha * 0.85f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> { // DIGITAL
                    Text(
                        text = currentTime,
                        color = Color.White.copy(alpha = breathingAlpha),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraLight,
                        letterSpacing = 2.sp
                    )
                    if (showDate && currentDate.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentDate,
                            color = Color.White.copy(alpha = 0.48f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                    if (brandLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = brandLabel,
                            color = accentColor.copy(alpha = breathingAlpha * 0.9f),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (clockStyle != "PURE_BLACK") {
                AnimatedVisibility(
                    visible = showHints,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(1200))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.screensaver_resume_hint),
                            color = Color.White.copy(alpha = 0.32f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(5.dp))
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
        }
    }
}

@Composable
private fun FlipClockTile(
    value: String,
    accentColor: Color,
    reduceMotion: Boolean,
    badge: String
) {
    Box(
        modifier = Modifier
            .size(width = 164.dp, height = 176.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF171C2B),
                        Color(0xFF0E121D),
                        Color(0xFF141928)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (slideInVertically(tween(260)) { -it / 3 } + fadeIn(tween(220))) togetherWith
                        (slideOutVertically(tween(220)) { it / 3 } + fadeOut(tween(180)))
                }
            },
            label = "flipClockDigit"
        ) { digits ->
            Text(
                text = digits,
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 92.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = (-2).sp
            )
        }

        // Classic split-flap center seam
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(Color.Black.copy(alpha = 0.88f))
        )

        if (badge.isNotBlank()) {
            Text(
                text = badge,
                color = accentColor.copy(alpha = 0.8f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun AnalogOledWatch(
    hours24: Int,
    minutes: Int,
    seconds: Int,
    accentColor: Color,
    breathingAlpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer hairline ring & subtle radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.12f * breathingAlpha),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            )
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = radius - 2.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // 12 precision hour markers
        for (i in 0 until 12) {
            val angleRad = ((i * 30.0) - 90.0) * PI / 180.0
            val isCardinal = i % 3 == 0
            val outerR = radius - 10.dp.toPx()
            val innerR = outerR - if (isCardinal) 14.dp.toPx() else 7.dp.toPx()
            val start = Offset(
                x = center.x + (cos(angleRad) * innerR).toFloat(),
                y = center.y + (sin(angleRad) * innerR).toFloat()
            )
            val end = Offset(
                x = center.x + (cos(angleRad) * outerR).toFloat(),
                y = center.y + (sin(angleRad) * outerR).toFloat()
            )
            drawLine(
                color = if (isCardinal) accentColor.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.35f),
                start = start,
                end = end,
                strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Hour hand
        val hourAngle = (((hours24 % 12) + minutes / 60.0) * 30.0 - 90.0) * PI / 180.0
        val hourLen = radius * 0.48f
        drawLine(
            color = Color.White.copy(alpha = 0.95f),
            start = center,
            end = Offset(
                center.x + (cos(hourAngle) * hourLen).toFloat(),
                center.y + (sin(hourAngle) * hourLen).toFloat()
            ),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Minute hand
        val minuteAngle = ((minutes + seconds / 60.0) * 6.0 - 90.0) * PI / 180.0
        val minuteLen = radius * 0.72f
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = center,
            end = Offset(
                center.x + (cos(minuteAngle) * minuteLen).toFloat(),
                center.y + (sin(minuteAngle) * minuteLen).toFloat()
            ),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Second hand + counterweight tail
        val secondAngle = ((seconds * 6.0) - 90.0) * PI / 180.0
        val secondLen = radius * 0.78f
        val tailLen = radius * 0.16f
        drawLine(
            color = accentColor,
            start = Offset(
                center.x - (cos(secondAngle) * tailLen).toFloat(),
                center.y - (sin(secondAngle) * tailLen).toFloat()
            ),
            end = Offset(
                center.x + (cos(secondAngle) * secondLen).toFloat(),
                center.y + (sin(secondAngle) * secondLen).toFloat()
            ),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Center watch pin
        drawCircle(
            color = accentColor,
            radius = 5.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color.Black,
            radius = 2.dp.toPx(),
            center = center
        )
    }
}
