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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.soloprono.auratv.core.designsystem.tvButtonFocus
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
 * Single unified, distraction-free TV top bar shared consistently across all 4 pillars
 * (Home, Ambient, Lounge, Media) so switching tabs never causes vertical layout jumps.
 */
@Composable
fun HubNavigationBar(
    selectedTab: AuraHubTab,
    isLoungeAudioPlaying: Boolean,
    accentColor: Color,
    reduceMotion: Boolean,
    onSelectTab: (AuraHubTab) -> Unit,
    use24HourClock: Boolean = true,
    showClockWidget: Boolean = true,
    searchQuery: String = "",
    onClearSearch: (() -> Unit)? = null,
    onOpenSearch: (() -> Unit)? = null,
    isQuickPanelOpen: Boolean = false,
    onToggleQuickPanel: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    isGuestModeEnabled: Boolean = false,
    onOpenGuestExit: (() -> Unit)? = null,
    sleepTimerRemainingSeconds: Int? = null,
    onClickSleepTimer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var currentTimeText by remember(use24HourClock) {
        mutableStateOf(
            SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm a", Locale.getDefault()).format(Date())
        )
    }
    val showClockHere = showClockWidget && selectedTab != AuraHubTab.AMBIENT
    if (showClockHere) {
        LaunchedEffect(use24HourClock) {
            val fmt = SimpleDateFormat(if (use24HourClock) "HH:mm" else "h:mm a", Locale.getDefault())
            while (true) {
                currentTimeText = fmt.format(Date())
                delay(15_000L)
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT: Brand Mark + Primary 4-Pillar Pill Switcher
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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

            if (!isGuestModeEnabled) {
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
        }

        // RIGHT: Compact Actions (Active Search Chip, Sleep Pill, Search, Clock, Quick Panel, Settings)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedTab == AuraHubTab.HOME && searchQuery.isNotBlank() && onClearSearch != null) {
                var isClearFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isClearFocused)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isClearFocused) accentColor else accentColor.copy(alpha = 0.22f))
                        .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .onFocusChanged { isClearFocused = it.isFocused }
                        .focusable()
                        .clickable { onClearSearch() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "\"$searchQuery\"",
                        color = if (isClearFocused) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.clear),
                        tint = if (isClearFocused) Color.Black else accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            if (sleepTimerRemainingSeconds != null && sleepTimerRemainingSeconds > 0 && onClickSleepTimer != null) {
                val mins = (sleepTimerRemainingSeconds + 59) / 60
                var isSleepFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isSleepFocused)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSleepFocused) accentColor else Color(0x33F59E0B))
                        .border(1.dp, if (isSleepFocused) Color.White else Color(0x88F59E0B), RoundedCornerShape(16.dp))
                        .onFocusChanged { isSleepFocused = it.isFocused }
                        .focusable()
                        .clickable { onClickSleepTimer() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = null,
                        tint = if (isSleepFocused) Color.Black else Color(0xFFFBBF24),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.sleep_timer_mins_format, mins),
                        color = if (isSleepFocused) Color.Black else Color(0xFFFDE68A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (selectedTab == AuraHubTab.HOME && onOpenSearch != null) {
                TopBarIconButton(
                    icon = Icons.Default.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    accentColor = accentColor,
                    reduceMotion = reduceMotion,
                    testTag = "btn_hub_search",
                    onClick = onOpenSearch
                )
            }

            if (showClockHere && currentTimeText.isNotBlank()) {
                Text(
                    text = currentTimeText,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (selectedTab == AuraHubTab.HOME && !isGuestModeEnabled && onToggleQuickPanel != null) {
                TopBarIconButton(
                    icon = Icons.Default.Tune,
                    contentDescription = stringResource(R.string.quick_panel_title),
                    accentColor = accentColor,
                    isActive = isQuickPanelOpen,
                    reduceMotion = reduceMotion,
                    testTag = "btn_quick_panel",
                    onClick = onToggleQuickPanel
                )
            }

            if (isGuestModeEnabled && onOpenGuestExit != null) {
                TopBarIconButton(
                    icon = Icons.Default.Lock,
                    contentDescription = stringResource(R.string.guest_exit_title),
                    accentColor = Color(0xFFF59E0B),
                    isActive = true,
                    reduceMotion = reduceMotion,
                    testTag = "btn_guest_exit",
                    onClick = onOpenGuestExit
                )
            } else if (onOpenSettings != null) {
                TopBarIconButton(
                    icon = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                    accentColor = accentColor,
                    reduceMotion = reduceMotion,
                    testTag = "btn_settings",
                    onClick = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun TopBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    accentColor: Color,
    reduceMotion: Boolean,
    testTag: String,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bg by animateColorAsState(
        targetValue = when {
            isFocused -> accentColor
            isActive -> accentColor.copy(alpha = 0.24f)
            else -> Color(0xB80A0E19)
        },
        animationSpec = tween(if (reduceMotion) 0 else 140),
        label = "topBarBtnBg"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .tvButtonFocus(
                isFocused = isFocused,
                shape = CircleShape,
                glowColor = accentColor,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = if (isActive) accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                focusedScale = 1.12f,
                borderWidth = 1.8.dp,
                elevation = 10.dp,
                reduceMotion = reduceMotion
            )
            .background(bg)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isFocused) Color.Black else if (isActive) accentColor else Color.White.copy(alpha = 0.88f),
            modifier = Modifier.size(18.dp)
        )
    }
}
