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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SpaceBar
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.data.model.AppItem
import com.example.data.model.AppType
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvSurfaceVariant

private enum class TvSearchFilter {
    ALL, TV_APPS, SIDELOADED, FAVORITES, GAMES, MEDIA
}

@Composable
fun TvSearchDialog(
    initialQuery: String,
    allApps: List<AppItem>,
    isVaultUnlocked: Boolean,
    autoHideSideloaded: Boolean,
    accentColor: Color = TvFocusGlow,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onOptionsApp: ((AppItem) -> Unit)? = null,
    onTriggerVoiceSearch: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var selectedFilter by remember { mutableStateOf(TvSearchFilter.ALL) }
    val firstKeyFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try {
            firstKeyFocusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    val visibleApps = remember(allApps, isVaultUnlocked, autoHideSideloaded) {
        allApps.filter { app ->
            if (app.isHidden && !isVaultUnlocked) return@filter false
            if (autoHideSideloaded && app.appType == AppType.SIDELOADED && !isVaultUnlocked) return@filter false
            true
        }
    }

    val matchingApps = remember(visibleApps, query, selectedFilter) {
        val q = query.trim().lowercase()
        visibleApps
            .filter { app ->
                val filterMatch = when (selectedFilter) {
                    TvSearchFilter.ALL -> true
                    TvSearchFilter.TV_APPS -> app.appType == AppType.LEANBACK
                    TvSearchFilter.SIDELOADED -> app.appType == AppType.SIDELOADED
                    TvSearchFilter.FAVORITES -> app.category.equals("Favorites", ignoreCase = true)
                    TvSearchFilter.GAMES -> app.category.equals("Games", ignoreCase = true)
                    TvSearchFilter.MEDIA -> app.category.equals("Media", ignoreCase = true) ||
                        app.category.equals("Streaming", ignoreCase = true)
                }
                if (!filterMatch) return@filter false
                if (q.isEmpty()) return@filter true
                app.label.lowercase().contains(q) ||
                    app.packageName.lowercase().contains(q) ||
                    app.category.lowercase().contains(q)
            }
            .sortedWith(
                compareBy<AppItem> { if (q.isNotEmpty() && it.label.lowercase().startsWith(q)) 0 else 1 }
                    .thenBy { if (it.category == "Favorites") 0 else 1 }
                    .thenBy { it.label.lowercase() }
            )
    }

    val keyRows = remember {
        listOf(
            listOf("A", "B", "C", "D", "E", "F"),
            listOf("G", "H", "I", "J", "K", "L"),
            listOf("M", "N", "O", "P", "Q", "R"),
            listOf("S", "T", "U", "V", "W", "X"),
            listOf("Y", "Z", "0", "1", "2", "3"),
            listOf("4", "5", "6", "7", "8", "9")
        )
    }

    val filterOptions = listOf(
        TvSearchFilter.ALL to stringResource(R.string.tv_search_filter_all),
        TvSearchFilter.TV_APPS to stringResource(R.string.tv_search_filter_tv),
        TvSearchFilter.SIDELOADED to stringResource(R.string.tv_search_filter_sideloaded),
        TvSearchFilter.FAVORITES to stringResource(R.string.tv_search_filter_favorites),
        TvSearchFilter.GAMES to stringResource(R.string.tv_search_filter_games),
        TvSearchFilter.MEDIA to stringResource(R.string.tv_search_filter_media)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 940.dp)
                .fillMaxHeight(0.88f)
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .testTag("tv_search_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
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
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.tv_search_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.tv_search_matches_format, matchingApps.size),
                                color = accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onTriggerVoiceSearch != null) {
                            var isVoiceFocused by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isVoiceFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.8f))
                                    .onFocusChanged { isVoiceFocused = it.isFocused }
                                    .focusable()
                                    .clickable { onTriggerVoiceSearch() }
                                    .testTag("btn_tv_search_voice"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = stringResource(R.string.voice_search_prompt),
                                    tint = if (isVoiceFocused) Color.Black else accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        var isApplyFocused by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isApplyFocused) Color.White else accentColor.copy(alpha = 0.22f))
                                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .onFocusChanged { isApplyFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    onQueryChange(query)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("btn_tv_search_apply"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isApplyFocused) Color.Black else accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.tv_search_apply_home),
                                color = if (isApplyFocused) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        var isCloseFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isCloseFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.8f))
                                .onFocusChanged { isCloseFocused = it.isFocused }
                                .focusable()
                                .clickable { onDismiss() }
                                .testTag("btn_close_tv_search"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = if (isCloseFocused) Color.Black else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Query Display + Quick Type Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (query.isEmpty()) stringResource(R.string.tv_search_placeholder) else query,
                        color = if (query.isEmpty()) Color.White.copy(alpha = 0.45f) else Color.White,
                        fontSize = 16.sp,
                        fontWeight = if (query.isEmpty()) FontWeight.Normal else FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tv_search_query_text")
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.tv_search_matches_format, matchingApps.size),
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filterOptions) { (filterKey, label) ->
                        val isSelected = selectedFilter == filterKey
                        var isChipFocused by remember { mutableStateOf(false) }
                        val bg by animateColorAsState(
                            targetValue = when {
                                isChipFocused -> Color.White
                                isSelected -> accentColor
                                else -> TvSurfaceVariant.copy(alpha = 0.65f)
                            },
                            label = "filterChipBg"
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(bg)
                                .border(
                                    1.dp,
                                    if (isSelected || isChipFocused) accentColor else Color.White.copy(alpha = 0.1f),
                                    RoundedCornerShape(18.dp)
                                )
                                .onFocusChanged { isChipFocused = it.isFocused }
                                .focusable()
                                .clickable { selectedFilter = filterKey }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("tv_search_filter_${filterKey.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected || isChipFocused) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Split Keyboard + Results Pane
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val isWide = maxWidth >= 620.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            RemoteKeyboardPane(
                                keyRows = keyRows,
                                accentColor = accentColor,
                                firstKeyFocusRequester = firstKeyFocusRequester,
                                onKeyPress = { ch ->
                                    query += ch.lowercase()
                                    onQueryChange(query)
                                },
                                onSpace = {
                                    if (query.isNotEmpty() && !query.endsWith(" ")) {
                                        query += " "
                                        onQueryChange(query)
                                    }
                                },
                                onBackspace = {
                                    if (query.isNotEmpty()) {
                                        query = query.dropLast(1)
                                        onQueryChange(query)
                                    }
                                },
                                onClear = {
                                    query = ""
                                    onQueryChange("")
                                },
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                            )

                            SearchResultsPane(
                                query = query,
                                matchingApps = matchingApps,
                                accentColor = accentColor,
                                onLaunchApp = {
                                    onDismiss()
                                    onLaunchApp(it)
                                },
                                onOptionsApp = onOptionsApp?.let { cb ->
                                    { app ->
                                        onDismiss()
                                        cb(app)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RemoteKeyboardPane(
                                keyRows = keyRows,
                                accentColor = accentColor,
                                firstKeyFocusRequester = firstKeyFocusRequester,
                                onKeyPress = { ch ->
                                    query += ch.lowercase()
                                    onQueryChange(query)
                                },
                                onSpace = {
                                    if (query.isNotEmpty() && !query.endsWith(" ")) {
                                        query += " "
                                        onQueryChange(query)
                                    }
                                },
                                onBackspace = {
                                    if (query.isNotEmpty()) {
                                        query = query.dropLast(1)
                                        onQueryChange(query)
                                    }
                                },
                                onClear = {
                                    query = ""
                                    onQueryChange("")
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            SearchResultsPane(
                                query = query,
                                matchingApps = matchingApps,
                                accentColor = accentColor,
                                onLaunchApp = {
                                    onDismiss()
                                    onLaunchApp(it)
                                },
                                onOptionsApp = onOptionsApp?.let { cb ->
                                    { app ->
                                        onDismiss()
                                        cb(app)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteKeyboardPane(
    keyRows: List<List<String>>,
    accentColor: Color,
    firstKeyFocusRequester: FocusRequester,
    onKeyPress: (String) -> Unit,
    onSpace: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(TvSurfaceVariant.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        keyRows.forEachIndexed { rowIndex, rowKeys ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowKeys.forEachIndexed { colIndex, keyLabel ->
                    var isKeyFocused by remember { mutableStateOf(false) }
                    val scale by animateFloatAsState(
                        targetValue = if (isKeyFocused) 1.08f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                        label = "keyScale"
                    )
                    val baseModifier = if (rowIndex == 0 && colIndex == 0) {
                        Modifier.focusRequester(firstKeyFocusRequester)
                    } else {
                        Modifier
                    }
                    Box(
                        modifier = baseModifier
                            .weight(1f)
                            .height(48.dp)
                            .scale(scale)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isKeyFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.78f))
                            .border(
                                1.dp,
                                if (isKeyFocused) Color.White else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(10.dp)
                            )
                            .onFocusChanged { isKeyFocused = it.isFocused }
                            .focusable()
                            .clickable { onKeyPress(keyLabel) }
                            .testTag("tv_key_$keyLabel"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = keyLabel,
                            color = if (isKeyFocused) Color.Black else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KeyboardActionButton(
                icon = Icons.Default.SpaceBar,
                label = stringResource(R.string.tv_search_space),
                accentColor = accentColor,
                onClick = onSpace,
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("tv_key_space")
            )
            KeyboardActionButton(
                icon = Icons.AutoMirrored.Filled.Backspace,
                label = stringResource(R.string.tv_search_backspace),
                accentColor = accentColor,
                onClick = onBackspace,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tv_key_backspace")
            )
            KeyboardActionButton(
                icon = Icons.Default.Close,
                label = stringResource(R.string.tv_search_clear),
                accentColor = accentColor,
                onClick = onClear,
                isDestructive = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tv_key_clear")
            )
        }
    }
}

@Composable
private fun KeyboardActionButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val bg = when {
        isFocused && isDestructive -> Color(0xFFEF4444)
        isFocused -> accentColor
        isDestructive -> Color(0xFFEF4444).copy(alpha = 0.16f)
        else -> TvSurfaceVariant.copy(alpha = 0.9f)
    }
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                1.dp,
                when {
                    isFocused -> Color.White
                    isDestructive -> Color(0xFFEF4444).copy(alpha = 0.4f)
                    else -> accentColor.copy(alpha = 0.3f)
                },
                RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                isFocused && isDestructive -> Color.White
                isFocused -> Color.Black
                isDestructive -> Color(0xFFFCA5A5)
                else -> accentColor
            },
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = when {
                isFocused && isDestructive -> Color.White
                isFocused -> Color.Black
                isDestructive -> Color(0xFFFCA5A5)
                else -> Color.White
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SearchResultsPane(
    query: String,
    matchingApps: List<AppItem>,
    accentColor: Color,
    onLaunchApp: (AppItem) -> Unit,
    onOptionsApp: ((AppItem) -> Unit)?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(TvSurfaceVariant.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        if (matchingApps.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.35f),
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.tv_search_no_matches, query.ifBlank { "..." }),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tv_search_results_list")
            ) {
                items(matchingApps, key = { it.packageName }) { app ->
                    SearchResultRow(
                        app = app,
                        accentColor = accentColor,
                        onLaunch = { onLaunchApp(app) },
                        onOptions = onOptionsApp?.let { cb -> { cb(app) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    app: AppItem,
    accentColor: Color,
    onLaunch: () -> Unit,
    onOptions: (() -> Unit)?
) {
    var isRowFocused by remember { mutableStateOf(false) }
    val appBitmap = remember(app.iconDrawable) {
        try {
            app.iconDrawable?.toBitmap(64, 64)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isRowFocused) accentColor.copy(alpha = 0.22f) else TvSurfaceVariant.copy(alpha = 0.45f))
            .border(
                1.dp,
                if (isRowFocused) accentColor else Color.White.copy(alpha = 0.06f),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .onFocusChanged { isRowFocused = it.isFocused }
                .focusable()
                .clickable { onLaunch() }
                .testTag("tv_search_result_${app.packageName}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                if (appBitmap != null) {
                    Image(
                        bitmap = appBitmap,
                        contentDescription = app.label,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = app.label,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = localizedCategoryName(app.category),
                        color = accentColor.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (app.fastLaunchKey != null) {
                        Text(
                            text = "[${app.fastLaunchKey}]",
                            color = Color(0xFFFBBF24),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = stringResource(R.string.shortcut_launch),
                tint = if (isRowFocused) accentColor else Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }

        if (onOptions != null) {
            Spacer(modifier = Modifier.width(6.dp))

            var isOptFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isOptFocused) accentColor else Color.White.copy(alpha = 0.08f))
                    .onFocusChanged { isOptFocused = it.isFocused }
                    .focusable()
                    .clickable { onOptions() }
                    .testTag("tv_search_options_${app.packageName}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = stringResource(R.string.shortcut_options),
                    tint = if (isOptFocused) Color.Black else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
