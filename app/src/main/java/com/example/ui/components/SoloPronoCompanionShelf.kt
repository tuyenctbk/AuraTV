package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

data class SoloPronoAppEntry(
    val packageName: String,
    val title: String,
    @StringRes val subtitleRes: Int,
    val icon: ImageVector,
    val accentHex: Long
)

object SoloPronoCatalog {
    val COMPANION_APPS = listOf(
        SoloPronoAppEntry(
            packageName = "com.tdpham.dpadarcade",
            title = "Dpad Arcade",
            subtitleRes = R.string.soloprono_dpad_arcade_desc,
            icon = Icons.Default.SportsEsports,
            accentHex = 0xFF38BDF8
        ),
        SoloPronoAppEntry(
            packageName = "com.soloprono.horizontv",
            title = "Horizon TV",
            subtitleRes = R.string.soloprono_horizon_tv_desc,
            icon = Icons.Default.Cloud,
            accentHex = 0xFF10B981
        ),
        SoloPronoAppEntry(
            packageName = "com.soloprono.retrotoontv",
            title = "RetroToon TV",
            subtitleRes = R.string.soloprono_retrotoon_tv_desc,
            icon = Icons.Default.Movie,
            accentHex = 0xFFF59E0B
        )
    )
}

/**
 * Subtle, non-intrusive "More from SoloProno" discovery shelf at the bottom of Aura TV's
 * Home screen. Launches installed companion apps directly or opens their Play Store page.
 */
@Composable
fun SoloPronoCompanionShelf(
    accentColor: Color,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val installedFlags = remember(context) {
        SoloPronoCatalog.COMPANION_APPS.associate { entry ->
            val installed = runCatching {
                context.packageManager.getLaunchIntentForPackage(entry.packageName) != null ||
                    context.packageManager.getLeanbackLaunchIntentForPackage(entry.packageName) != null
            }.getOrDefault(false)
            entry.packageName to installed
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 10.dp)
            .testTag("soloprono_companion_shelf")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor.copy(alpha = 0.75f))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.soloprono_shelf_title).uppercase(),
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.soloprono_shelf_subtitle),
                color = Color.White.copy(alpha = 0.42f),
                fontSize = 10.sp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SoloPronoCatalog.COMPANION_APPS.forEach { app ->
                val isInstalled = installedFlags[app.packageName] == true
                val cardAccent = Color(app.accentHex)
                var isFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isFocused)

                val scale by animateFloatAsState(
                    targetValue = if (isFocused && !reduceMotion) 1.035f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f),
                    label = "companionCardScale"
                )
                val borderCol by animateColorAsState(
                    targetValue = if (isFocused) cardAccent else Color.White.copy(alpha = 0.12f),
                    label = "companionCardBorder"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .scale(scale)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    cardAccent.copy(alpha = if (isFocused) 0.24f else 0.10f),
                                    Color(0xCC0D1322)
                                )
                            )
                        )
                        .border(if (isFocused) 2.dp else 1.dp, borderCol, RoundedCornerShape(14.dp))
                        .onFocusChanged { isFocused = it.isFocused }
                        .focusable()
                        .clickable { openCompanionApp(context, app, isInstalled) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("soloprono_card_${app.packageName}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(cardAccent.copy(alpha = 0.18f))
                    ) {
                        Icon(
                            imageVector = app.icon,
                            contentDescription = app.title,
                            tint = cardAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = app.title,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isInstalled) stringResource(R.string.soloprono_open_badge) else stringResource(R.string.soloprono_free_badge),
                                color = if (isInstalled) Color.Black else cardAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (isInstalled) cardAccent else cardAccent.copy(alpha = 0.18f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(app.subtitleRes),
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun openCompanionApp(context: Context, entry: SoloPronoAppEntry, isInstalled: Boolean) {
    try {
        if (isInstalled) {
            val intent = context.packageManager.getLeanbackLaunchIntentForPackage(entry.packageName)
                ?: context.packageManager.getLaunchIntentForPackage(entry.packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return
            }
        }
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${entry.packageName}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (_: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=${entry.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
        }
    } catch (_: Exception) {
        Toast.makeText(context, context.getString(R.string.unable_to_launch_format, entry.title), Toast.LENGTH_SHORT).show()
    }
}
