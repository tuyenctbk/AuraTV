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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.data.model.AppItem
import com.example.data.model.AppType
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvPrimary
import com.example.ui.theme.TvSurfaceVariant
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppOptionDialog(
    app: AppItem,
    onDismiss: () -> Unit,
    onLaunch: (AppItem) -> Unit,
    onToggleFavorite: (AppItem) -> Unit,
    onDeepStopInfo: (AppItem) -> Unit,
    onOpenCustomBanner: (AppItem) -> Unit,
    onOpenHotkeyAssign: (AppItem) -> Unit,
    onOpenCategoryMove: (AppItem) -> Unit,
    onToggleHide: (AppItem) -> Unit,
    onOpenRename: ((AppItem) -> Unit)? = null,
    onUninstall: ((AppItem) -> Unit)? = null,
    canMoveLeft: Boolean = false,
    canMoveRight: Boolean = false,
    onMoveLeft: ((AppItem) -> Unit)? = null,
    onMoveRight: ((AppItem) -> Unit)? = null,
    onStartReorderMode: ((AppItem) -> Unit)? = null,
    isSpotlightPinned: Boolean = false,
    onTogglePinSpotlight: ((AppItem) -> Unit)? = null,
    onEditWebShortcut: ((AppItem) -> Unit)? = null,
    onDeleteWebShortcut: ((AppItem) -> Unit)? = null,
    accentColor: Color = TvFocusGlow
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isWebShortcut = app.appType == AppType.WEB_SHORTCUT
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val installDateStr = remember(app.firstInstallTime) {
        if (app.firstInstallTime > 0) dateFormat.format(Date(app.firstInstallTime)) else context.getString(R.string.app_install_preinstalled)
    }
    val lastLaunchedStr = remember(app.lastLaunchedTime) {
        if (app.lastLaunchedTime > 0) dateFormat.format(Date(app.lastLaunchedTime)) else context.getString(R.string.app_last_launch_never)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .width(480.dp)
                .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("app_context_overlay")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Bar with App Icon & Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val appBitmap = remember(app.iconDrawable) {
                        try {
                            app.iconDrawable?.toBitmap(96, 96)?.asImageBitmap()
                        } catch (e: Exception) {
                            null
                        }
                    }

                    if (appBitmap != null) {
                        Image(
                            bitmap = appBitmap,
                            contentDescription = app.label,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(TvSurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isWebShortcut) Icons.Default.Language else Icons.Default.Info,
                                contentDescription = null,
                                tint = TvFocusGlow,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isWebShortcut && !app.shortcutUrl.isNullOrBlank()) app.shortcutUrl else app.packageName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 11.sp
                        )
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // App Type Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accentColor.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = localizedAppTypeName(app.appType),
                                    color = accentColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // Category Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accentColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = localizedCategoryName(app.category),
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (app.fastLaunchKey != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFF59E0B).copy(alpha = 0.25f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.current_hotkey_label, app.fastLaunchKey ?: 0),
                                        color = Color(0xFFFBBF24),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detailed App Information Grid Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TvSurfaceVariant.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_info_details),
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        InfoColumn(label = stringResource(R.string.version_code), value = "v${app.versionName} (${app.versionCode})", modifier = Modifier.weight(1f))
                        InfoColumn(label = stringResource(R.string.launch_count), value = stringResource(R.string.launch_count_format, app.launchCount), modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        InfoColumn(label = stringResource(R.string.install_date), value = installDateStr, modifier = Modifier.weight(1f))
                        InfoColumn(label = stringResource(R.string.last_used), value = lastLaunchedStr, modifier = Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.actions_header),
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Actions List
                OptionItem(
                    icon = Icons.Default.PlayArrow,
                    title = stringResource(R.string.launch_app),
                    subtitle = stringResource(R.string.open_app_desc, app.label),
                    accentColor = accentColor,
                    onClick = {
                        onDismiss()
                        onLaunch(app)
                    }
                )

                if (!isWebShortcut) {
                    OptionItem(
                        icon = Icons.Default.Settings,
                        title = stringResource(R.string.system_app_settings),
                        subtitle = stringResource(R.string.deep_stop_desc),
                        accentColor = accentColor,
                        onClick = {
                            onDismiss()
                            onDeepStopInfo(app)
                        }
                    )

                    if (onUninstall != null) {
                        OptionItem(
                            icon = Icons.Default.Delete,
                            title = stringResource(R.string.uninstall_app),
                            subtitle = if (app.isSystem) stringResource(R.string.uninstall_system_app_warning) else stringResource(R.string.uninstall_desc),
                            isDestructive = true,
                            accentColor = accentColor,
                            onClick = {
                                onDismiss()
                                onUninstall(app)
                            }
                        )
                    }
                } else {
                    if (onEditWebShortcut != null) {
                        OptionItem(
                            icon = Icons.Default.Link,
                            title = stringResource(R.string.web_shortcut_edit_option),
                            subtitle = stringResource(R.string.web_shortcut_edit_option_desc),
                            accentColor = accentColor,
                            onClick = {
                                onDismiss()
                                onEditWebShortcut(app)
                            }
                        )
                    }
                    if (onDeleteWebShortcut != null) {
                        OptionItem(
                            icon = Icons.Default.Delete,
                            title = stringResource(R.string.web_shortcut_delete_option),
                            subtitle = stringResource(R.string.web_shortcut_delete_option_desc),
                            isDestructive = true,
                            accentColor = accentColor,
                            onClick = {
                                onDismiss()
                                onDeleteWebShortcut(app)
                            }
                        )
                    }
                }

                OptionItem(
                    icon = if (app.category == "Favorites") Icons.Default.Star else Icons.Default.StarOutline,
                    title = if (app.category == "Favorites") stringResource(R.string.remove_from_favorites) else stringResource(R.string.add_to_favorites),
                    subtitle = if (app.category == "Favorites") stringResource(R.string.favorited) else stringResource(R.string.standard_priority),
                    accentColor = accentColor,
                    onClick = {
                        onDismiss()
                        onToggleFavorite(app)
                    }
                )

                if (onTogglePinSpotlight != null) {
                    OptionItem(
                        icon = Icons.Default.PushPin,
                        title = if (isSpotlightPinned) stringResource(R.string.unpin_from_spotlight) else stringResource(R.string.pin_to_spotlight),
                        subtitle = if (isSpotlightPinned) stringResource(R.string.unpin_spotlight_desc) else stringResource(R.string.pin_spotlight_desc),
                        accentColor = accentColor,
                        onClick = {
                            onDismiss()
                            onTogglePinSpotlight(app)
                        }
                    )
                }

                if (onOpenRename != null) {
                    OptionItem(
                        icon = Icons.Default.Edit,
                        title = stringResource(R.string.rename_app),
                        subtitle = if (app.customTitle != null) stringResource(R.string.rename_app_custom_subtitle, app.customTitle) else stringResource(R.string.rename_app_desc),
                        accentColor = accentColor,
                        onClick = {
                            onDismiss()
                            onOpenRename(app)
                        }
                    )
                }

                OptionItem(
                    icon = Icons.Default.Category,
                    title = stringResource(R.string.change_category),
                    subtitle = stringResource(R.string.current_folder_label, localizedCategoryName(app.category)),
                    accentColor = accentColor,
                    onClick = {
                        onDismiss()
                        onOpenCategoryMove(app)
                    }
                )

                if (onMoveLeft != null || onMoveRight != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.reorder_app_label),
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReorderStepButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            label = stringResource(R.string.move_left),
                            enabled = canMoveLeft && onMoveLeft != null,
                            accentColor = accentColor,
                            onClick = { onMoveLeft?.invoke(app) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_move_app_left")
                        )
                        ReorderStepButton(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            label = stringResource(R.string.move_right),
                            enabled = canMoveRight && onMoveRight != null,
                            accentColor = accentColor,
                            onClick = { onMoveRight?.invoke(app) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_move_app_right")
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (onStartReorderMode != null) {
                    OptionItem(
                        icon = Icons.Default.SwapHoriz,
                        title = stringResource(R.string.reorder_mode_start_option),
                        subtitle = stringResource(R.string.reorder_mode_start_desc),
                        accentColor = accentColor,
                        onClick = {
                            onDismiss()
                            onStartReorderMode(app)
                        }
                    )
                }

                OptionItem(
                    icon = Icons.Default.Key,
                    title = stringResource(R.string.map_hotkey),
                    subtitle = if (app.fastLaunchKey != null) stringResource(R.string.current_hotkey_label, app.fastLaunchKey) else stringResource(R.string.map_hotkey_desc),
                    accentColor = accentColor,
                    onClick = {
                        onDismiss()
                        onOpenHotkeyAssign(app)
                    }
                )

                OptionItem(
                    icon = Icons.Default.Image,
                    title = stringResource(R.string.banner_fixer),
                    subtitle = stringResource(R.string.banner_fixer_desc),
                    accentColor = accentColor,
                    onClick = {
                        onDismiss()
                        onOpenCustomBanner(app)
                    }
                )

                OptionItem(
                    icon = Icons.Default.VisibilityOff,
                    title = if (app.isHidden) stringResource(R.string.unhide_app) else stringResource(R.string.hide_app),
                    subtitle = if (app.isHidden) stringResource(R.string.visible_on_grid) else stringResource(R.string.stealth_vault_label),
                    accentColor = accentColor,
                    onClick = {
                        onDismiss()
                        onToggleHide(app)
                    }
                )
            }
        }
    }
}

@Composable
private fun InfoColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun OptionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    accentColor: Color = TvFocusGlow,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isFocused -> accentColor
                    isDestructive -> Color(0xFFEF4444).copy(alpha = 0.1f)
                    else -> TvSurfaceVariant.copy(alpha = 0.4f)
                }
            )
            .border(
                1.dp,
                if (isFocused) accentColor else (if (isDestructive) Color(0xFFEF4444).copy(alpha = 0.2f) else Color.Transparent),
                RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = when {
                isFocused -> Color.Black
                isDestructive -> Color(0xFFF87171)
                else -> accentColor
            },
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                color = when {
                    isFocused -> Color.Black
                    isDestructive -> Color(0xFFF87171)
                    else -> Color.White
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = when {
                    isFocused -> Color.Black.copy(alpha = 0.8f)
                    isDestructive -> Color(0xFFF87171).copy(alpha = 0.8f)
                    else -> Color.White.copy(alpha = 0.6f)
                },
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ReorderStepButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    !enabled -> TvSurfaceVariant.copy(alpha = 0.2f)
                    isFocused -> accentColor
                    else -> TvSurfaceVariant.copy(alpha = 0.55f)
                }
            )
            .border(
                1.dp,
                when {
                    isFocused && enabled -> accentColor
                    enabled -> accentColor.copy(alpha = 0.35f)
                    else -> Color.White.copy(alpha = 0.08f)
                },
                RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(enabled = enabled)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                !enabled -> Color.White.copy(alpha = 0.25f)
                isFocused -> Color.Black
                else -> accentColor
            },
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = when {
                !enabled -> Color.White.copy(alpha = 0.3f)
                isFocused -> Color.Black
                else -> Color.White
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
