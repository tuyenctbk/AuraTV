package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant
import com.soloprono.auratv.core.designsystem.tvButtonFocus
import kotlinx.coroutines.delay

@Composable
fun OnboardingDialog(
    accentColor: Color = TvFocusGlow,
    onComplete: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }

    BackHandler {
        if (step > 0) step--
    }

    LaunchedEffect(step) {
        delay(80L)
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    Dialog(
        onDismissRequest = { if (step > 0) step-- },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.86f))
            .testTag("onboarding_dialog"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(600.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0E152B),
                            Color(0xFF080C18)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.65f),
                            Color(0xFF38BDF8).copy(alpha = 0.55f)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with step badge and Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_step_badge, step + 1),
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                var isSkipFocused by remember { mutableStateOf(false) }
                val skipBg by animateColorAsState(
                    targetValue = if (isSkipFocused) accentColor else Color.White.copy(alpha = 0.06f),
                    animationSpec = tween(140),
                    label = "onboardingSkipBg"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .tvButtonFocus(
                            isFocused = isSkipFocused,
                            shape = RoundedCornerShape(8.dp),
                            glowColor = accentColor,
                            focusedBorderColor = Color.White,
                            focusedScale = 1.06f,
                            elevation = 8.dp
                        )
                        .background(skipBg)
                        .onFocusChanged { isSkipFocused = it.isFocused }
                        .focusable()
                        .clickable { onComplete() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("btn_onboarding_skip"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        color = if (isSkipFocused) Color.Black else Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { it / 4 } + fadeOut())
                    }
                },
                label = "onboardingStep"
            ) { activeStep ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (activeStep == 0) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF0A0E19))
                                .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_aura_prism_icon),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.18f))
                                .border(1.5.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val icon = if (activeStep == 1) Icons.Default.Category else Icons.Default.Shield
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    val title = when (activeStep) {
                        0 -> stringResource(R.string.onboarding_welcome_title)
                        1 -> stringResource(R.string.onboarding_cats_title)
                        else -> stringResource(R.string.onboarding_oled_title)
                    }

                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val desc = when (activeStep) {
                        0 -> stringResource(R.string.onboarding_welcome_desc)
                        1 -> stringResource(R.string.onboarding_cats_v2_desc)
                        else -> stringResource(R.string.onboarding_oled_v2_desc)
                    }

                    Text(
                        text = desc,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    if (activeStep == 1) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                Triple(Icons.Default.Landscape, stringResource(R.string.onboarding_pillar_ambient), Color(0xFF38BDF8)),
                                Triple(Icons.Default.GraphicEq, stringResource(R.string.onboarding_pillar_lounge), Color(0xFFA78BFA)),
                                Triple(Icons.Default.PermMedia, stringResource(R.string.onboarding_pillar_media), Color(0xFF10B981))
                            ).forEach { (pillarIcon, pillarTitle, pillarColor) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(pillarColor.copy(alpha = 0.14f))
                                        .border(1.dp, pillarColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(pillarIcon, contentDescription = null, tint = pillarColor, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(pillarTitle, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (activeStep == 0) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.onboarding_local_privacy_note),
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Animated Step dots indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { i ->
                    val dotWidth by animateDpAsState(
                        targetValue = if (i == step) 26.dp else 8.dp,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = 380f),
                        label = "dotWidth"
                    )
                    Box(
                        modifier = Modifier
                            .size(dotWidth, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i == step) accentColor else Color.White.copy(alpha = 0.2f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (step > 0) {
                    var isBackFocused by remember { mutableStateOf(false) }
                    val backBg by animateColorAsState(
                        targetValue = if (isBackFocused) Color.White else TvSurfaceVariant,
                        animationSpec = tween(140),
                        label = "onboardingBackBg"
                    )
                    Button(
                        onClick = { step-- },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = backBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .tvButtonFocus(
                                isFocused = isBackFocused,
                                shape = RoundedCornerShape(12.dp),
                                glowColor = accentColor,
                                focusedBorderColor = accentColor,
                                focusedScale = 1.05f,
                                elevation = 12.dp
                            )
                            .onFocusChanged { isBackFocused = it.isFocused }
                            .testTag("btn_onboarding_back")
                    ) {
                        Text(
                            text = stringResource(R.string.back),
                            color = if (isBackFocused) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                var isNextFocused by remember { mutableStateOf(false) }
                val nextBg by animateColorAsState(
                    targetValue = if (isNextFocused) Color.White else accentColor,
                    animationSpec = tween(140),
                    label = "onboardingNextBg"
                )
                Button(
                    onClick = {
                        if (step < 2) {
                            step++
                        } else {
                            onComplete()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = nextBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .tvButtonFocus(
                            isFocused = isNextFocused,
                            shape = RoundedCornerShape(12.dp),
                            glowColor = accentColor,
                            focusedBorderColor = accentColor,
                            focusedScale = 1.05f,
                            elevation = 14.dp
                        )
                        .focusRequester(focusRequester)
                        .onFocusChanged { isNextFocused = it.isFocused }
                        .testTag("btn_onboarding_next")
                ) {
                    Text(
                        text = if (step < 2) stringResource(R.string.next) else stringResource(R.string.get_started),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    }
}
