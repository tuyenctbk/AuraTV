package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AuraHubTab(val tag: String, val icon: ImageVector) {
    HOME("hub_tab_home", Icons.Default.Apps),
    AMBIENT("hub_tab_ambient", Icons.Default.Landscape),
    LOUNGE("hub_tab_lounge", Icons.Default.GraphicEq),
    MEDIA("hub_tab_media", Icons.Default.PermMedia)
}

/**
 * Clean, distraction-free 4-pillar TV navigation bar.
 * When [isCompactMode] is true (on Ambient, Lounge, and Media tabs), it acts as the sole
 * ultra-minimal top bar with the Aura TV mark, tab switcher, optional subtle clock, and
 * settings button — reclaiming vertical space and removing launcher-only chrome.
 */
@Composable
fun HubNavigationBar(
    selectedTab: AuraHubTab,
    isLoungeAudioPlaying: Boolean,
    accentColor: Color,
    reduceMotion: Boolean,
    onSelectTab: (AuraHubTab) -> Unit,
    isCompactMode: Boolean = false,
    use24HourClock: Boolean = true,
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var compactTime by remember { mutableStateOf("") }
    if (isCompactMode && selectedTab != AuraHubTab.AMBIENT) {
        LaunchedEffect(use24HourClock) {
            val fmt = SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm a", Locale.getDefault())
            while (true) {
                compactTime = fmt.format(Date())
                delay(15_000L)
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = if (isCompactMode) 12.dp else 2.dp,
                bottom = if (isCompactMode) 6.dp else 4.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isCompactMode) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.app_brand_aura),
                        color = accentColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = stringResource(R.string.app_brand_tv),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 1.6.sp
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xB80A0E19))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 5.dp, vertical = 4.dp)
            ) {
                AuraHubTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    var isFocused by remember { mutableStateOf(false) }
                    FocusClickSoundObserver(isFocused)

                    val scale by animateFloatAsState(
                        targetValue = if (isFocused && !reduceMotion) 1.05f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                        label = "hubTabScale"
                    )
                    val bg by animateColorAsState(
                        targetValue = when {
                            isFocused -> Color.White
                            isSelected -> accentColor
                            else -> Color.Transparent
                        },
                        animationSpec = tween(if (reduceMotion) 0 else 150),
                        label = "hubTabBg"
                    )
                    val contentColor = if (isFocused || isSelected) Color.Black else Color.White.copy(alpha = 0.80f)
                    val label = when (tab) {
                        AuraHubTab.HOME -> stringResource(R.string.hub_tab_home)
                        AuraHubTab.AMBIENT -> stringResource(R.string.hub_tab_ambient)
                        AuraHubTab.LOUNGE -> stringResource(R.string.hub_tab_lounge)
                        AuraHubTab.MEDIA -> stringResource(R.string.hub_tab_media)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .scale(scale)
                            .clip(RoundedCornerShape(18.dp))
                            .background(bg)
                            .border(
                                width = if (isFocused) 1.5.dp else 0.dp,
                                color = if (isFocused) accentColor else Color.Transparent,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .onFocusChanged { isFocused = it.isFocused }
                            .focusable()
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag(tab.tag)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            color = contentColor,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.SemiBold
                        )
                        if (tab == AuraHubTab.LOUNGE && isLoungeAudioPlaying) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSelected || isFocused) Color(0xFF047857) else Color(0xFF10B981))
                            )
                        }
                    }
                }
            }
        }

        if (isCompactMode) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab != AuraHubTab.AMBIENT && compactTime.isNotBlank()) {
                    Text(
                        text = compactTime,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (onOpenSettings != null) {
                    var isSettingsFocused by remember { mutableStateOf(false) }
                    FocusClickSoundObserver(isSettingsFocused)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isSettingsFocused) accentColor else Color(0xB80A0E19))
                            .border(
                                width = 1.dp,
                                color = if (isSettingsFocused) Color.White else Color.White.copy(alpha = 0.14f),
                                shape = CircleShape
                            )
                            .onFocusChanged { isSettingsFocused = it.isFocused }
                            .focusable()
                            .clickable { onOpenSettings() }
                            .testTag("btn_hub_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                            tint = if (isSettingsFocused) Color.Black else Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
