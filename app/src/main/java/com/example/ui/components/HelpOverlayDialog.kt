package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.data.model.AppItem
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant
import com.example.util.VaultSecurity

@Composable
fun HelpOverlayDialog(
    allApps: List<AppItem> = emptyList(),
    currentVaultSequence: String = "UP,UP,DOWN,LEFT",
    isVaultUnlocked: Boolean = false,
    isGuestModeEnabled: Boolean = false,
    hasCustomPin: Boolean = false,
    accentColor: Color = TvFocusGlow,
    onDismiss: () -> Unit
) {
    val mappedHotkeys = remember(allApps, isVaultUnlocked) {
        allApps
            .filter { it.fastLaunchKey != null && (!it.isHidden || isVaultUnlocked) }
            .sortedBy { it.fastLaunchKey }
    }
    val formattedCombo = remember(currentVaultSequence) {
        VaultSecurity.formatSequenceArrows(currentVaultSequence)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .width(560.dp)
                .padding(16.dp)
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                .testTag("help_overlay_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = stringResource(R.string.remote_guide),
                            tint = accentColor,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.remote_guide),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.aura_shortcuts),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }

                    var isCloseFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isCloseFocused) accentColor else TvSurfaceVariant)
                            .onFocusChanged { isCloseFocused = it.isFocused }
                            .focusable()
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = if (isCloseFocused) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(12.dp))

                // Shortcuts Legend Items
                HelpShortcutRow(
                    icon = Icons.Default.Navigation,
                    title = stringResource(R.string.help_dpad_title),
                    description = stringResource(R.string.help_dpad_desc),
                    accentColor = accentColor
                )

                HelpShortcutRow(
                    icon = Icons.Default.TouchApp,
                    title = stringResource(R.string.help_long_press_title),
                    description = stringResource(R.string.help_long_press_v2_desc),
                    accentColor = accentColor
                )

                HelpShortcutRow(
                    icon = Icons.Default.Tune,
                    title = stringResource(R.string.help_header_shortcuts_title),
                    description = stringResource(R.string.help_header_shortcuts_desc),
                    accentColor = accentColor
                )

                HelpShortcutRow(
                    icon = Icons.Default.Settings,
                    title = stringResource(R.string.help_settings_title),
                    description = stringResource(R.string.help_settings_desc),
                    accentColor = accentColor
                )

                HelpShortcutRow(
                    icon = Icons.Default.Mic,
                    title = stringResource(R.string.help_mic_title),
                    description = stringResource(R.string.help_mic_desc),
                    accentColor = accentColor
                )

                HelpShortcutRow(
                    icon = Icons.Default.Numbers,
                    title = stringResource(R.string.help_hotkey_title),
                    description = stringResource(R.string.help_hotkey_desc),
                    accentColor = accentColor
                )

                if (!isGuestModeEnabled) {
                    HelpShortcutRow(
                        icon = Icons.Default.Security,
                        title = stringResource(R.string.help_vault_title),
                        description = stringResource(
                            R.string.help_vault_dynamic_desc,
                            if (!isVaultUnlocked && hasCustomPin) "• • • •" else formattedCombo
                        ),
                        accentColor = accentColor
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(12.dp))

                // Live Mapped 0-9 Hotkeys Section
                Text(
                    text = stringResource(R.string.help_mapped_hotkeys_title),
                    color = accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (mappedHotkeys.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TvSurfaceVariant.copy(alpha = 0.4f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                            .testTag("help_mapped_hotkeys_empty")
                    ) {
                        Text(
                            text = stringResource(R.string.help_mapped_hotkeys_empty),
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("help_mapped_hotkeys_list")
                    ) {
                        mappedHotkeys.forEach { app ->
                            MappedHotkeyRow(app = app, accentColor = accentColor)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action Got It Button
                var isGotItFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isGotItFocused) Color.White else accentColor)
                        .onFocusChanged { isGotItFocused = it.isFocused }
                        .focusable()
                        .clickable { onDismiss() }
                        .testTag("btn_help_got_it"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.got_it),
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MappedHotkeyRow(
    app: AppItem,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(TvSurfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = app.fastLaunchKey?.toString() ?: "",
                color = Color.Black,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        val bmp = remember(app.iconDrawable) {
            try {
                app.iconDrawable?.toBitmap(48, 48)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = app.label,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        } else {
            Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = app.label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = localizedCategoryName(app.category),
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun HelpShortcutRow(
    icon: ImageVector,
    title: String,
    description: String,
    accentColor: Color = TvFocusGlow
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}
