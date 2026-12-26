package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.data.model.AppItem
import com.example.data.model.AppType
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant

private enum class VisibilityFilter {
    ALL, VISIBLE, HIDDEN, TV_APPS, SIDELOADED
}

@Composable
fun AppVisibilityDialog(
    allApps: List<AppItem>,
    accentColor: Color = TvFocusGlow,
    onToggleVisibility: (AppItem) -> Unit,
    onUnhideAll: (() -> Unit)? = null,
    onHideSideloaded: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(VisibilityFilter.ALL) }

    val hiddenCount = remember(allApps) { allApps.count { it.isHidden } }
    val visibleCount = remember(allApps, hiddenCount) { allApps.size - hiddenCount }
    val tvCount = remember(allApps) { allApps.count { it.appType == AppType.LEANBACK } }
    val sideloadedCount = remember(allApps) { allApps.count { it.appType == AppType.SIDELOADED } }
    val visibleSideloadedCount = remember(allApps) { allApps.count { it.appType == AppType.SIDELOADED && !it.isHidden } }

    val filteredApps = remember(allApps, searchQuery, selectedFilter) {
        allApps.filter { app ->
            val matchesFilter = when (selectedFilter) {
                VisibilityFilter.ALL -> true
                VisibilityFilter.VISIBLE -> !app.isHidden
                VisibilityFilter.HIDDEN -> app.isHidden
                VisibilityFilter.TV_APPS -> app.appType == AppType.LEANBACK
                VisibilityFilter.SIDELOADED -> app.appType == AppType.SIDELOADED
            }
            if (!matchesFilter) return@filter false
            if (searchQuery.isBlank()) true
            else app.label.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .width(560.dp)
                .fillMaxHeight(0.86f)
                .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("app_visibility_dialog")
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_visibility_manager),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.total_hidden_summary, allApps.size, hiddenCount),
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }

                    var isCloseFocused by remember { mutableStateOf(false) }
                    val closeScale by animateFloatAsState(
                        targetValue = if (isCloseFocused) 1.1f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                        label = "visCloseScale"
                    )
                    Box(
                        modifier = Modifier
                            .scale(closeScale)
                            .size(40.dp)
                            .clip(RoundedCornerShape(20.dp))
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

                Spacer(modifier = Modifier.height(12.dp))

                // Search Filter
                var isSearchFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSearchFocused) TvSurfaceVariant else TvSurfaceVariant.copy(alpha = 0.4f))
                        .border(1.dp, if (isSearchFocused) accentColor else Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = if (isSearchFocused) accentColor else Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        cursorBrush = SolidColor(accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isSearchFocused = it.isFocused }
                            .focusable()
                            .testTag("visibility_search_input"),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    stringResource(R.string.filter_apps_hint),
                                    color = Color.White.copy(alpha = 0.35f),
                                    fontSize = 13.sp
                                )
                            }
                            innerTextField()
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        var isClearFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (isClearFocused) accentColor else Color.Transparent)
                                .onFocusChanged { isClearFocused = it.isFocused }
                                .focusable()
                                .clickable { searchQuery = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = if (isClearFocused) Color.Black else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Filter Chips Row
                val filterChips = listOf(
                    Triple(VisibilityFilter.ALL, stringResource(R.string.filter_all), allApps.size),
                    Triple(VisibilityFilter.VISIBLE, stringResource(R.string.filter_visible), visibleCount),
                    Triple(VisibilityFilter.HIDDEN, stringResource(R.string.filter_hidden), hiddenCount),
                    Triple(VisibilityFilter.TV_APPS, stringResource(R.string.filter_tv_apps), tvCount),
                    Triple(VisibilityFilter.SIDELOADED, stringResource(R.string.filter_sideloaded), sideloadedCount)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filterChips, key = { it.first.name }) { (filter, label, count) ->
                        VisibilityFilterChip(
                            label = label,
                            count = count,
                            isSelected = selectedFilter == filter,
                            accentColor = accentColor,
                            onClick = { selectedFilter = filter },
                            modifier = Modifier.testTag("vis_filter_${filter.name.lowercase()}")
                        )
                    }
                }

                // Bulk Actions Bar
                if (onUnhideAll != null || onHideSideloaded != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onUnhideAll != null) {
                            BulkActionButton(
                                icon = Icons.Default.Visibility,
                                label = stringResource(R.string.bulk_unhide_all, hiddenCount),
                                enabled = hiddenCount > 0,
                                tintColor = Color(0xFF10B981),
                                onClick = onUnhideAll,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_bulk_unhide_all")
                            )
                        }
                        if (onHideSideloaded != null) {
                            BulkActionButton(
                                icon = Icons.Default.VisibilityOff,
                                label = stringResource(R.string.bulk_hide_sideloaded, visibleSideloadedCount),
                                enabled = visibleSideloadedCount > 0,
                                tintColor = Color(0xFFF59E0B),
                                onClick = onHideSideloaded,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_bulk_hide_sideloaded")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Apps List
                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                tint = accentColor.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.visibility_empty_filter),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            AppVisibilityItem(
                                app = app,
                                accentColor = accentColor,
                                onToggle = { onToggleVisibility(app) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisibilityFilterChip(
    label: String,
    count: Int,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
        label = "visChipScale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color.White
            isSelected -> accentColor
            else -> TvSurfaceVariant.copy(alpha = 0.55f)
        },
        label = "visChipBg"
    )
    val contentColor = if (isFocused || isSelected) Color.Black else Color.White

    Row(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                1.dp,
                if (isFocused) accentColor else if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(16.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = count.toString(),
            color = contentColor.copy(alpha = if (isFocused || isSelected) 0.7f else 0.55f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun BulkActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tintColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> TvSurfaceVariant.copy(alpha = 0.22f)
            isFocused -> tintColor
            else -> tintColor.copy(alpha = 0.14f)
        },
        label = "bulkBg"
    )
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                1.dp,
                if (enabled) tintColor.copy(alpha = if (isFocused) 1f else 0.4f) else Color.White.copy(alpha = 0.06f),
                RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(enabled = enabled)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                !enabled -> Color.White.copy(alpha = 0.25f)
                isFocused -> Color.Black
                else -> tintColor
            },
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = when {
                !enabled -> Color.White.copy(alpha = 0.3f)
                isFocused -> Color.Black
                else -> Color.White
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AppVisibilityItem(
    app: AppItem,
    accentColor: Color = TvFocusGlow,
    onToggle: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.35f),
        label = "visItemBg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, if (isFocused) Color.White.copy(alpha = 0.6f) else Color.Transparent, RoundedCornerShape(12.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onToggle() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val appBitmap = remember(app.iconDrawable) {
            try {
                app.iconDrawable?.toBitmap(64, 64)?.asImageBitmap()
            } catch (e: Exception) {
                null
            }
        }

        if (appBitmap != null) {
            Image(
                bitmap = appBitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(TvSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                color = if (isFocused) Color.Black else Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (app.isHidden) stringResource(R.string.hidden_stealth_vault) else stringResource(R.string.visible_on_grid),
                color = if (isFocused) Color.Black.copy(alpha = 0.7f) else (if (app.isHidden) Color(0xFFEF4444) else Color(0xFF10B981)),
                fontSize = 11.sp
            )
        }

        Icon(
            imageVector = if (app.isHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            contentDescription = if (app.isHidden) stringResource(R.string.hidden_stealth_vault) else stringResource(R.string.visible_on_grid),
            tint = if (isFocused) Color.Black else (if (app.isHidden) Color(0xFFEF4444) else Color(0xFF10B981)),
            modifier = Modifier.size(22.dp)
        )
    }
}
