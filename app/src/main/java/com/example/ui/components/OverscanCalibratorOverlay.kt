package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.TvSurfaceVariant
import kotlin.math.roundToInt

@Composable
fun OverscanCalibratorOverlay(
    overscanMarginDp: Int,
    accentColor: Color,
    onChangeMargin: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onDismiss() }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {}
            .testTag("overscan_calibrator_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Live safe-area corner L-brackets matching overscanMarginDp
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(overscanMarginDp.dp)
        ) {
            val stroke = 4.dp.toPx()
            val arm = 36.dp.toPx()
            val inset = stroke / 2f

            // Top-Left
            drawLine(accentColor, Offset(inset, inset), Offset(inset + arm, inset), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(inset, inset), Offset(inset, inset + arm), strokeWidth = stroke, cap = StrokeCap.Round)

            // Top-Right
            drawLine(accentColor, Offset(size.width - inset, inset), Offset(size.width - inset - arm, inset), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), strokeWidth = stroke, cap = StrokeCap.Round)

            // Bottom-Left
            drawLine(accentColor, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(inset, size.height - inset), Offset(inset, size.height - inset - arm), strokeWidth = stroke, cap = StrokeCap.Round)

            // Bottom-Right
            drawLine(accentColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset - arm, size.height - inset), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(size.width - inset, size.height - inset), Offset(size.width - inset, size.height - inset - arm), strokeWidth = stroke, cap = StrokeCap.Round)
        }

        Column(
            modifier = Modifier
                .width(460.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0C1324).copy(alpha = 0.96f))
                .border(1.5.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AspectRatio,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.overscan_calibrator_title),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.overscan_calibrator_desc),
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.overscan_value_dp, overscanMarginDp),
                    color = accentColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                var isMinusFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isMinusFocused) accentColor else TvSurfaceVariant)
                        .onFocusChanged { isMinusFocused = it.isFocused }
                        .focusable()
                        .clickable { onChangeMargin((overscanMarginDp - 4).coerceIn(0, 48)) }
                        .testTag("btn_overscan_minus"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = stringResource(R.string.overscan_decrease_desc),
                        tint = if (isMinusFocused) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Slider(
                    value = overscanMarginDp.toFloat(),
                    onValueChange = { onChangeMargin(((it / 4f).roundToInt() * 4).coerceIn(0, 48)) },
                    valueRange = 0f..48f,
                    steps = 11,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.DirectionLeft -> {
                                        onChangeMargin((overscanMarginDp - 4).coerceIn(0, 48))
                                        true
                                    }
                                    Key.DirectionRight -> {
                                        onChangeMargin((overscanMarginDp + 4).coerceIn(0, 48))
                                        true
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }
                        .testTag("slider_overscan_calibrator")
                )

                var isPlusFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPlusFocused) accentColor else TvSurfaceVariant)
                        .onFocusChanged { isPlusFocused = it.isFocused }
                        .focusable()
                        .clickable { onChangeMargin((overscanMarginDp + 4).coerceIn(0, 48)) }
                        .testTag("btn_overscan_plus"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.overscan_increase_desc),
                        tint = if (isPlusFocused) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                var isResetFocused by remember { mutableStateOf(false) }
                Button(
                    onClick = { onChangeMargin(0) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isResetFocused) Color.White else TvSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .onFocusChanged { isResetFocused = it.isFocused }
                        .testTag("btn_overscan_reset")
                ) {
                    Text(
                        text = stringResource(R.string.overscan_reset),
                        color = if (isResetFocused) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                var isDoneFocused by remember { mutableStateOf(false) }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDoneFocused) Color.White else accentColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { isDoneFocused = it.isFocused }
                        .testTag("btn_overscan_done")
                ) {
                    Text(
                        text = stringResource(R.string.done),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
