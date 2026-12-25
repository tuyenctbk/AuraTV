package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.AppItem
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant

@Composable
fun HotkeyDialog(
    app: AppItem,
    allApps: List<AppItem> = emptyList(),
    accentColor: Color = TvFocusGlow,
    onDismiss: () -> Unit,
    onSetHotkey: (Int?) -> Unit
) {
    val ownersByKey = remember(allApps) {
        allApps.filter { it.fastLaunchKey != null }.associateBy { it.fastLaunchKey!! }
    }
    var focusedKey by remember { mutableStateOf<Int?>(app.fastLaunchKey) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier
                .width(460.dp)
                .border(1.dp, accentColor, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = stringResource(R.string.hotkey_dialog_title, app.label),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.hotkey_dialog_desc),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Number Grid 0 to 4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (0..4).forEach { num ->
                        val owner = ownersByKey[num]
                        HotkeyNumberButton(
                            num = num,
                            ownerLabel = owner?.label,
                            isCurrentApp = app.fastLaunchKey == num,
                            isAssignedOther = owner != null && owner.packageName != app.packageName,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onFocused = { focusedKey = num },
                            onSelect = {
                                onSetHotkey(num)
                                onDismiss()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Number Grid 5 to 9
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (5..9).forEach { num ->
                        val owner = ownersByKey[num]
                        HotkeyNumberButton(
                            num = num,
                            ownerLabel = owner?.label,
                            isCurrentApp = app.fastLaunchKey == num,
                            isAssignedOther = owner != null && owner.packageName != app.packageName,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onFocused = { focusedKey = num },
                            onSelect = {
                                onSetHotkey(num)
                                onDismiss()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Assignment / Conflict indicator banner
                val focusedOwner = focusedKey?.let { ownersByKey[it] }
                val hintText = when {
                    focusedKey == null -> stringResource(R.string.hotkey_owner_hint_default)
                    focusedOwner == null -> stringResource(R.string.hotkey_owner_unassigned, focusedKey ?: 0)
                    focusedOwner.packageName == app.packageName -> stringResource(R.string.hotkey_owner_current, focusedKey ?: 0)
                    else -> stringResource(R.string.hotkey_owner_replace_warning, focusedKey ?: 0, focusedOwner.label)
                }
                val hintColor = if (focusedOwner != null && focusedOwner.packageName != app.packageName) {
                    Color(0xFFFBBF24)
                } else {
                    Color.White.copy(alpha = 0.65f)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = hintText,
                        color = hintColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    var isClearFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isClearFocused) TvSurfaceVariant else Color.Transparent)
                            .onFocusChanged { isClearFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                onSetHotkey(null)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(R.string.clear_hotkey), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    var isCancelFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isCancelFocused) TvSurfaceVariant else Color.Transparent)
                            .onFocusChanged { isCancelFocused = it.isFocused }
                            .focusable()
                            .clickable { onDismiss() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(R.string.cancel), color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HotkeyNumberButton(
    num: Int,
    ownerLabel: String?,
    isCurrentApp: Boolean,
    isAssignedOther: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelect: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    isFocused -> accentColor
                    isCurrentApp -> accentColor.copy(alpha = 0.25f)
                    isAssignedOther -> Color(0xFFF59E0B).copy(alpha = 0.14f)
                    else -> TvSurfaceVariant
                }
            )
            .border(
                width = if (isCurrentApp || isFocused) 2.dp else 1.dp,
                color = when {
                    isFocused -> Color.White
                    isCurrentApp -> accentColor
                    isAssignedOther -> Color(0xFFF59E0B).copy(alpha = 0.45f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .focusable()
            .clickable { onSelect() }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$num",
            color = if (isFocused) Color.Black else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )
        Text(
            text = when {
                isCurrentApp -> stringResource(R.string.hotkey_badge_this)
                !ownerLabel.isNullOrBlank() -> ownerLabel
                else -> stringResource(R.string.hotkey_badge_free)
            },
            color = when {
                isFocused -> Color.Black.copy(alpha = 0.8f)
                isCurrentApp -> accentColor
                isAssignedOther -> Color(0xFFFBBF24)
                else -> Color.White.copy(alpha = 0.35f)
            },
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
