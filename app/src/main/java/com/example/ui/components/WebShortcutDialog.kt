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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AppItem
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant

@Composable
fun WebShortcutDialog(
    editingApp: AppItem? = null,
    existingCategories: List<String> = emptyList(),
    accentColor: Color = TvFocusGlow,
    onSave: (existingPackageName: String?, title: String, url: String, category: String) -> Unit,
    onDismiss: () -> Unit
) {
    var titleInput by remember(editingApp) { mutableStateOf(editingApp?.label ?: "") }
    var urlInput by remember(editingApp) { mutableStateOf(editingApp?.shortcutUrl ?: "") }
    var selectedCategory by remember(editingApp) {
        mutableStateOf(editingApp?.category?.takeIf { it.isNotBlank() } ?: "Streaming")
    }
    val initialFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try {
            initialFocusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    val quickTokens = remember {
        listOf("https://", "http://", "www.", ".com", ".tv", ".org", ".net")
    }

    val categoryOptions = remember(existingCategories) {
        (listOf("Streaming", "Media", "Favorites", "Games", "Tools") + existingCategories)
            .filter { it.isNotBlank() && it != "All" }
            .distinct()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 600.dp)
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .testTag("web_shortcut_dialog")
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
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(
                                    if (editingApp != null) R.string.web_shortcut_edit_title else R.string.web_shortcut_add_title
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.web_shortcut_settings_desc),
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    var isCloseFocused by remember { mutableStateOf(false) }
                    FocusClickSoundObserver(isCloseFocused)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isCloseFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.8f))
                            .onFocusChanged { isCloseFocused = it.isFocused }
                            .focusable()
                            .clickable { onDismiss() }
                            .testTag("btn_close_web_shortcut"),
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

                Spacer(modifier = Modifier.height(18.dp))

                // Title Field
                Text(
                    text = stringResource(R.string.web_shortcut_title_label),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                var isTitleFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isTitleFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            if (isTitleFocused) accentColor else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        cursorBrush = SolidColor(accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(initialFocusRequester)
                            .onFocusChanged { isTitleFocused = it.isFocused }
                            .focusable()
                            .testTag("input_web_shortcut_title"),
                        decorationBox = { inner ->
                            if (titleInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.web_shortcut_title_hint),
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 13.sp
                                )
                            }
                            inner()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // URL Field
                Text(
                    text = stringResource(R.string.web_shortcut_url_label),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                var isUrlFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isUrlFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            if (isUrlFocused) accentColor else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = if (isUrlFocused) accentColor else Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        cursorBrush = SolidColor(accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isUrlFocused = it.isFocused }
                            .focusable()
                            .testTag("input_web_shortcut_url"),
                        decorationBox = { inner ->
                            if (urlInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.web_shortcut_url_hint),
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 13.sp
                                )
                            }
                            inner()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Remote URL Tokens
                Text(
                    text = stringResource(R.string.web_shortcut_quick_tokens),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(quickTokens) { token ->
                        var isTokFocused by remember { mutableStateOf(false) }
                        FocusClickSoundObserver(isTokFocused)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isTokFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.65f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .onFocusChanged { isTokFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    urlInput = when {
                                        token == "https://" || token == "http://" -> {
                                            val stripped = urlInput.removePrefix("https://").removePrefix("http://")
                                            "$token$stripped"
                                        }
                                        else -> urlInput + token
                                    }
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = token,
                                color = if (isTokFocused) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category Selector
                Text(
                    text = stringResource(R.string.web_shortcut_category_label),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categoryOptions) { cat ->
                        val isSelected = selectedCategory == cat
                        var isCatFocused by remember { mutableStateOf(false) }
                        FocusClickSoundObserver(isCatFocused)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isCatFocused -> Color.White
                                        isSelected -> accentColor
                                        else -> TvSurfaceVariant.copy(alpha = 0.65f)
                                    }
                                )
                                .onFocusChanged { isCatFocused = it.isFocused }
                                .focusable()
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 12.dp)
                                .testTag("web_category_$cat"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = localizedCategoryName(cat),
                                color = if (isCatFocused || isSelected) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    var isCancelFocused by remember { mutableStateOf(false) }
                    FocusClickSoundObserver(isCancelFocused)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isCancelFocused) Color.White else TvSurfaceVariant)
                            .onFocusChanged { isCancelFocused = it.isFocused }
                            .focusable()
                            .clickable { onDismiss() }
                            .testTag("btn_cancel_web_shortcut"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            color = if (isCancelFocused) Color.Black else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    var isSaveFocused by remember { mutableStateOf(false) }
                    FocusClickSoundObserver(isSaveFocused)
                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSaveFocused) Color.White else accentColor)
                            .onFocusChanged { isSaveFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                onSave(editingApp?.packageName, titleInput, urlInput, selectedCategory)
                            }
                            .testTag("btn_save_web_shortcut"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(
                                if (editingApp != null) R.string.web_shortcut_update_btn else R.string.web_shortcut_save_btn
                            ),
                            color = Color.Black,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
