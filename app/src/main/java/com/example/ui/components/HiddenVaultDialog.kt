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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant
import com.example.util.VaultSecurity

@Composable
fun HiddenVaultDialog(
    isVaultUnlocked: Boolean = false,
    hasCustomPin: Boolean = false,
    currentSequence: String = "UP,UP,DOWN,LEFT",
    accentColor: Color = TvFocusGlow,
    onDismiss: () -> Unit,
    onLockVault: (() -> Unit)? = null,
    onOpenVaultSettings: (() -> Unit)? = null,
    onUnlockWithCode: (String) -> Boolean
) {
    var codeText by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier
                .width(420.dp)
                .border(1.dp, accentColor, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                    contentDescription = stringResource(R.string.stealth_vault_label),
                    tint = if (isVaultUnlocked) Color(0xFF10B981) else accentColor,
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isVaultUnlocked) stringResource(R.string.vault_status_unlocked)
                    else stringResource(R.string.vault_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = when {
                        isVaultUnlocked -> stringResource(R.string.vault_unlocked_dialog_desc)
                        hasCustomPin -> stringResource(
                            R.string.vault_custom_unlock_desc,
                            "• • • •"
                        )
                        else -> stringResource(R.string.vault_desc)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isVaultUnlocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        if (onOpenVaultSettings != null && (isVaultUnlocked || !hasCustomPin)) {
                            var isCfgFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isCfgFocused) Color.White else TvSurfaceVariant)
                                    .onFocusChanged { isCfgFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        onDismiss()
                                        onOpenVaultSettings()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.vault_configure_btn),
                                    color = if (isCfgFocused) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        var isLockFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isLockFocused) Color.White else accentColor)
                                .onFocusChanged { isLockFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    onLockVault?.invoke()
                                    onDismiss()
                                }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.vault_lock_now),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    var isInputFocused by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isInputFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.1f))
                            .border(
                                1.dp,
                                if (isInputFocused) accentColor else Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = codeText,
                            onValueChange = {
                                codeText = it
                                hasError = false
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(accentColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isInputFocused = it.isFocused }
                                .focusable(),
                            decorationBox = { innerTextField ->
                                if (codeText.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.enter_passcode_hint),
                                        color = Color.White.copy(alpha = 0.4f),
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }

                    if (hasError) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.vault_invalid_passcode),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenVaultSettings != null && (isVaultUnlocked || !hasCustomPin)) {
                            var isCfgFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCfgFocused) TvSurfaceVariant else Color.Transparent)
                                    .onFocusChanged { isCfgFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        onDismiss()
                                        onOpenVaultSettings()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.vault_configure_btn),
                                    color = accentColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                            var isUnlockFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isUnlockFocused) Color.White else accentColor)
                                    .onFocusChanged { isUnlockFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        val success = onUnlockWithCode(codeText)
                                        if (success) {
                                            onDismiss()
                                        } else {
                                            hasError = true
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(stringResource(R.string.unlock), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
