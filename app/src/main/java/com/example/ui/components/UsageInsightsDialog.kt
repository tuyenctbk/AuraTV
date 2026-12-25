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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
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
import androidx.compose.ui.graphics.asImageBitmap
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UsageInsightsDialog(
    allApps: List<AppItem>,
    isVaultUnlocked: Boolean,
    accentColor: Color = TvFocusGlow,
    onLaunchApp: (AppItem) -> Unit,
    onResetStats: () -> Unit,
    onDismiss: () -> Unit
) {
    val visibleApps = remember(allApps, isVaultUnlocked) {
        allApps.filter { !it.isHidden || isVaultUnlocked }
    }
    val launchedApps = remember(visibleApps) {
        visibleApps
            .filter { it.launchCount > 0 }
            .sortedWith(
                compareByDescending<AppItem> { it.launchCount }
                    .thenByDescending { it.lastLaunchedTime }
                    .thenBy { it.label.lowercase() }
            )
    }
    val totalLaunches = remember(launchedApps) { launchedApps.sumOf { it.launchCount } }
    val maxLaunchCount = remember(launchedApps) { (launchedApps.firstOrNull()?.launchCount ?: 1).coerceAtLeast(1) }
    val topCategory = remember(launchedApps) {
        launchedApps
            .groupBy { it.category }
            .maxByOrNull { entry -> entry.value.sumOf { it.launchCount } }
            ?.key
    }
    val dateFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            modifier = Modifier
                .width(580.dp)
                .fillMaxHeight(0.86f)
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .testTag("usage_insights_dialog")
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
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
                                imageVector = Icons.Default.BarChart,
                                contentDescription = stringResource(R.string.usage_insights_title),
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.usage_insights_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.usage_insights_desc),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    var isCloseFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isCloseFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.65f))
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

                // Summary Metric Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InsightMetricCard(
                        label = stringResource(R.string.usage_total_launches),
                        value = totalLaunches.toString(),
                        accentColor = accentColor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_total_launches")
                    )
                    InsightMetricCard(
                        label = stringResource(R.string.usage_active_apps),
                        value = "${launchedApps.size}/${visibleApps.size}",
                        accentColor = Color(0xFF38BDF8),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_active_apps")
                    )
                    InsightMetricCard(
                        label = stringResource(R.string.usage_top_category),
                        value = if (topCategory != null) localizedCategoryName(topCategory) else "—",
                        accentColor = Color(0xFF10B981),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_top_category")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.usage_most_launched_heading),
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )

                    var isResetFocused by remember { mutableStateOf(false) }
                    val resetEnabled = totalLaunches > 0
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    !resetEnabled -> TvSurfaceVariant.copy(alpha = 0.25f)
                                    isResetFocused -> Color(0xFFEF4444)
                                    else -> Color(0xFFEF4444).copy(alpha = 0.16f)
                                }
                            )
                            .border(
                                1.dp,
                                if (resetEnabled) Color(0xFFEF4444).copy(alpha = if (isResetFocused) 1f else 0.45f)
                                else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(8.dp)
                            )
                            .onFocusChanged { isResetFocused = it.isFocused }
                            .focusable(enabled = resetEnabled)
                            .clickable(enabled = resetEnabled) { onResetStats() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("btn_reset_usage_stats"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = stringResource(R.string.usage_reset_stats_btn),
                            tint = when {
                                !resetEnabled -> Color.White.copy(alpha = 0.25f)
                                isResetFocused -> Color.Black
                                else -> Color(0xFFF87171)
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.usage_reset_stats_btn),
                            color = when {
                                !resetEnabled -> Color.White.copy(alpha = 0.3f)
                                isResetFocused -> Color.Black
                                else -> Color(0xFFFCA5A5)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (launchedApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(TvSurfaceVariant.copy(alpha = 0.25f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                tint = accentColor.copy(alpha = 0.45f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.usage_empty_state),
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("usage_ranked_list"),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(launchedApps.take(15), key = { _, app -> app.packageName }) { index, app ->
                            UsageRankRow(
                                rank = index + 1,
                                app = app,
                                maxLaunches = maxLaunchCount,
                                totalLaunches = totalLaunches,
                                accentColor = accentColor,
                                formattedLastUsed = if (app.lastLaunchedTime > 0L) {
                                    dateFormat.format(Date(app.lastLaunchedTime))
                                } else {
                                    stringResource(R.string.usage_never_launched)
                                },
                                onClick = {
                                    onDismiss()
                                    onLaunchApp(app)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightMetricCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(TvSurfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = accentColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UsageRankRow(
    rank: Int,
    app: AppItem,
    maxLaunches: Int,
    totalLaunches: Int,
    accentColor: Color,
    formattedLastUsed: String,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.015f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "usageRowScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.38f),
        label = "usageRowBg"
    )
    val fraction = (app.launchCount.toFloat() / maxLaunches.toFloat()).coerceIn(0.06f, 1f)
    val sharePct = if (totalLaunches > 0) (app.launchCount * 100) / totalLaunches else 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                1.dp,
                if (isFocused) Color.White.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(14.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            color = if (isFocused) Color.Black else accentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.width(28.dp)
        )

        val bmp = remember(app.iconDrawable) {
            try {
                app.iconDrawable?.toBitmap(64, 64)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = app.label,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    tint = if (isFocused) Color.Black else accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app.label,
                    color = if (isFocused) Color.Black else Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.usage_count_pct_format, app.launchCount, sharePct),
                    color = if (isFocused) Color.Black else accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isFocused) Color.Black.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isFocused) Color.Black else accentColor)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${localizedCategoryName(app.category)}  •  $formattedLastUsed",
                color = if (isFocused) Color.Black.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.55f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
