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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant
import com.example.util.VaultSecurity

@Composable
fun VaultSettingsDialog(
    hasCustomPin: Boolean,
    currentSequence: String,
    isVaultUnlocked: Boolean,
    accentColor: Color = TvFocusGlow,
    onSavePin: (String) -> Unit,
    onClearPin: () -> Unit,
    onSaveSequence: (String) -> Unit,
    onToggleLock: () -> Unit,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    val recordedKeys = remember { mutableStateListOf<String>() }

    val pinTooShortMsg = stringResource(R.string.vault_pin_min_length)
    val seqTooShortMsg = stringResource(R.string.vault_sequence_min_length)
    var sequenceError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .width(520.dp)
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .testTag("vault_settings_dialog")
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
                            imageVector = Icons.Default.Security,
                            contentDescription = stringResource(R.string.vault_security_title),
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.vault_security_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.vault_security_desc),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    var isCloseFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isCloseFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.6f))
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

                Spacer(modifier = Modifier.height(16.dp))

                // Quick Lock / Unlock status strip
                var isLockBtnFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isVaultUnlocked) Color(0xFF10B981).copy(alpha = 0.14f)
                            else TvSurfaceVariant.copy(alpha = 0.5f)
                        )
                        .border(
                            1.dp,
                            if (isVaultUnlocked) Color(0xFF10B981).copy(alpha = 0.45f)
                            else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isVaultUnlocked) Color(0xFF10B981) else accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isVaultUnlocked) stringResource(R.string.vault_status_unlocked)
                                else stringResource(R.string.vault_status_locked),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hasCustomPin) stringResource(R.string.vault_pin_active)
                                else stringResource(R.string.vault_pin_default_active),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isLockBtnFocused) Color.White else accentColor)
                            .onFocusChanged { isLockBtnFocused = it.isFocused }
                            .focusable()
                            .clickable { onToggleLock() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isVaultUnlocked) stringResource(R.string.vault_lock_now)
                            else stringResource(R.string.unlock),
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = Color.White.copy(alpha = 0.1f)
                )

                // Custom PIN Section
                Text(
                    text = stringResource(R.string.vault_custom_pin_title),
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.vault_custom_pin_desc),
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                )

                var isPinInputFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isPinInputFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.08f))
                            .border(
                                1.dp,
                                if (isPinInputFocused) accentColor else Color.White.copy(alpha = 0.15f),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = pinInput,
                            onValueChange = {
                                pinInput = it
                                pinError = null
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(accentColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isPinInputFocused = it.isFocused }
                                .focusable()
                                .testTag("vault_custom_pin_input"),
                            decorationBox = { innerTextField ->
                                if (pinInput.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.vault_new_pin_hint),
                                        color = Color.White.copy(alpha = 0.35f),
                                        fontSize = 12.sp
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }

                    var isSavePinFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSavePinFocused) Color.White else accentColor)
                            .onFocusChanged { isSavePinFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                if (pinInput.trim().length < 4) {
                                    pinError = pinTooShortMsg
                                } else {
                                    onSavePin(pinInput.trim())
                                    pinInput = ""
                                    pinError = null
                                }
                            }
                            .padding(horizontal = 16.dp)
                            .testTag("vault_save_pin_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.save),
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (pinError != null) {
                    Text(
                        text = pinError.orEmpty(),
                        color = Color(0xFFF87171),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                if (hasCustomPin) {
                    Spacer(modifier = Modifier.height(8.dp))
                    var isResetPinFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isResetPinFocused) Color(0xFFEF4444).copy(alpha = 0.25f) else Color.Transparent)
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .onFocusChanged { isResetPinFocused = it.isFocused }
                            .focusable()
                            .clickable { onClearPin() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.vault_reset_pin_default),
                            color = Color(0xFFF87171),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = Color.White.copy(alpha = 0.1f)
                )

                // Interactive D-Pad Combo Recorder
                Text(
                    text = stringResource(R.string.vault_combo_recorder_title),
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(
                        R.string.vault_current_combo_format,
                        VaultSecurity.formatSequenceArrows(currentSequence)
                    ),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                )

                // Live recorded sequence preview box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (recordedKeys.isEmpty()) {
                        Text(
                            text = stringResource(R.string.vault_recorder_hint),
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 11.sp
                        )
                    } else {
                        Text(
                            text = VaultSecurity.formatSequenceArrows(recordedKeys.joinToString(",")),
                            color = accentColor,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Arrow tap/D-pad buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DirectionRecorderButton(
                        icon = Icons.Default.ArrowUpward,
                        label = "UP",
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (recordedKeys.size < 8) {
                                recordedKeys.add("UP")
                                sequenceError = null
                            }
                        }
                    )
                    DirectionRecorderButton(
                        icon = Icons.Default.ArrowDownward,
                        label = "DOWN",
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (recordedKeys.size < 8) {
                                recordedKeys.add("DOWN")
                                sequenceError = null
                            }
                        }
                    )
                    DirectionRecorderButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        label = "LEFT",
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (recordedKeys.size < 8) {
                                recordedKeys.add("LEFT")
                                sequenceError = null
                            }
                        }
                    )
                    DirectionRecorderButton(
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        label = "RIGHT",
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (recordedKeys.size < 8) {
                                recordedKeys.add("RIGHT")
                                sequenceError = null
                            }
                        }
                    )
                }

                if (sequenceError != null) {
                    Text(
                        text = sequenceError.orEmpty(),
                        color = Color(0xFFF87171),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    var isClearSeqFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isClearSeqFocused) TvSurfaceVariant else Color.Transparent)
                            .onFocusChanged { isClearSeqFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                recordedKeys.clear()
                                sequenceError = null
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.clear),
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    var isSaveSeqFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSaveSeqFocused) Color.White else accentColor)
                            .onFocusChanged { isSaveSeqFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                if (recordedKeys.size < 4) {
                                    sequenceError = seqTooShortMsg
                                } else {
                                    onSaveSequence(recordedKeys.joinToString(","))
                                    recordedKeys.clear()
                                    sequenceError = null
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                            .testTag("vault_save_combo_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.vault_save_combo),
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectionRecorderButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.7f))
            .border(
                1.dp,
                if (isFocused) Color.White else accentColor.copy(alpha = 0.3f),
                RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isFocused) Color.Black else accentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = if (isFocused) Color.Black else Color.White.copy(alpha = 0.75f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
