package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AppItem
import com.soloprono.auratv.core.designsystem.tvButtonFocus
import com.example.data.model.AppType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SpotlightBanner(
    app: AppItem,
    accentColor: Color,
    reduceMotion: Boolean,
    onLaunch: (AppItem) -> Unit,
    onOptions: ((AppItem) -> Unit)? = null,
    isPinned: Boolean = false,
    onTogglePin: ((AppItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(20.dp)
    val dateFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(140.dp)
            .clip(shape)
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.5f),
                        accentColor.copy(alpha = 0.2f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = shape
            )
            .background(Color(0xFF070B14))
            .testTag("spotlight_banner")
    ) {
        AnimatedContent(
            targetState = app,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.985f, animationSpec = tween(220, easing = FastOutSlowInEasing))) togetherWith
                        fadeOut(tween(150))
                }
            },
            label = "spotlightTransition"
        ) { currentApp ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Wide cinema-grade right-side backdrop artwork
                val backdropData: Any? = currentApp.customBannerPath?.takeIf { it.isNotEmpty() }
                    ?: currentApp.bannerDrawable

                if (backdropData != null) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(backdropData)
                            .crossfade(!reduceMotion)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                    )
                } else {
                    // Ambient radial glow fallback
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.28f),
                                    Color(0xFF1E1B4B).copy(alpha = 0.32f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.78f, size.height * 0.45f),
                                radius = size.width * 0.5f
                            )
                        )
                    }
                }

                // Multi-stop horizontal cinema scrim for effortless readability + crisp action buttons
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                0.0f to Color(0xFF060A13).copy(alpha = 0.98f),
                                0.42f to Color(0xFF060A13).copy(alpha = 0.92f),
                                0.68f to Color(0xFF060A13).copy(alpha = 0.72f),
                                0.88f to Color(0xFF060A13).copy(alpha = 0.52f),
                                1.0f to Color(0xFF060A13).copy(alpha = 0.46f)
                            )
                        )
                )

                // Subtle bottom vignette + ambient accent glow rim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.68f to Color.Transparent,
                                1.0f to Color(0xFF050810).copy(alpha = 0.72f)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.85f),
                                    accentColor.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Accent left rail
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(4.dp)
                        .fillMaxHeight(0.72f)
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                        .background(accentColor)
                )

                // Foreground metadata + quick actions
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // App icon thumbnail
                    val iconBmp = remember(currentApp.iconDrawable) {
                        try {
                            currentApp.iconDrawable?.let { d ->
                                val w = d.intrinsicWidth.coerceIn(48, 128)
                                val h = d.intrinsicHeight.coerceIn(48, 128)
                                val bmp = android.graphics.Bitmap.createBitmap(
                                    w, h, android.graphics.Bitmap.Config.ARGB_8888
                                )
                                val canvas = android.graphics.Canvas(bmp)
                                val drawCopy = d.constantState?.newDrawable()?.mutate() ?: d
                                drawCopy.setBounds(0, 0, canvas.width, canvas.height)
                                drawCopy.draw(canvas)
                                bmp.asImageBitmap()
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBmp != null) {
                            Image(
                                bitmap = iconBmp,
                                contentDescription = currentApp.label,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(11.dp))
                            )
                        } else {
                            Icon(
                                imageVector = when (currentApp.appType) {
                                    AppType.LEANBACK -> Icons.Default.Tv
                                    AppType.WEB_SHORTCUT -> Icons.Default.Language
                                    else -> Icons.Default.Android
                                },
                                contentDescription = currentApp.label,
                                tint = accentColor,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SpotlightPill(
                                text = localizedCategoryName(currentApp.category).uppercase(),
                                backgroundColor = accentColor.copy(alpha = 0.24f),
                                textColor = accentColor
                            )
                            val showAppTypePill = !(currentApp.appType == AppType.LEANBACK &&
                                currentApp.category.equals("TV Apps", ignoreCase = true))
                            if (showAppTypePill) {
                                SpotlightPill(
                                    text = localizedAppTypeName(currentApp.appType).uppercase(),
                                    backgroundColor = Color.White.copy(alpha = 0.12f),
                                    textColor = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            if (isPinned) {
                                SpotlightPill(
                                    text = stringResource(R.string.spotlight_pinned_badge),
                                    backgroundColor = Color(0xFFF59E0B).copy(alpha = 0.25f),
                                    textColor = Color(0xFFFBBF24)
                                )
                            }
                            if (currentApp.fastLaunchKey != null) {
                                SpotlightPill(
                                    text = "[${currentApp.fastLaunchKey}]",
                                    backgroundColor = Color(0xFFF59E0B).copy(alpha = 0.25f),
                                    textColor = Color(0xFFFBBF24)
                                )
                            }
                            if (currentApp.launchCount > 0) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF10B981).copy(alpha = 0.2f))
                                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("spotlight_launch_count_badge"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = stringResource(R.string.launch_count_format, currentApp.launchCount),
                                        color = Color(0xFF6EE7B7),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = currentApp.label,
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.3.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val metaParts = buildList {
                            if (currentApp.appType == AppType.WEB_SHORTCUT && !currentApp.shortcutUrl.isNullOrBlank()) {
                                add(currentApp.shortcutUrl)
                            } else if (currentApp.versionName.isNotBlank()) {
                                add("v${currentApp.versionName}")
                            }
                            if (currentApp.lastLaunchedTime > 0L) {
                                add(stringResource(R.string.spotlight_last_used, dateFormat.format(Date(currentApp.lastLaunchedTime))))
                            }
                        }
                        Text(
                            text = metaParts.joinToString("  •  "),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Quick Action Buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        var isLaunchFocused by remember { mutableStateOf(false) }
                        val launchBg by animateColorAsState(
                            targetValue = if (isLaunchFocused) Color.White else accentColor,
                            animationSpec = tween(if (reduceMotion) 0 else 140),
                            label = "spotlightLaunchBg"
                        )
                        Row(
                            modifier = Modifier
                                .tvButtonFocus(
                                    isFocused = isLaunchFocused,
                                    shape = RoundedCornerShape(12.dp),
                                    glowColor = accentColor,
                                    focusedBorderColor = Color.White,
                                    focusedScale = 1.07f,
                                    elevation = 14.dp,
                                    reduceMotion = reduceMotion
                                )
                                .background(launchBg)
                                .onFocusChanged { isLaunchFocused = it.isFocused }
                                .focusable()
                                .clickable { onLaunch(currentApp) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("spotlight_launch_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = stringResource(R.string.shortcut_launch),
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.shortcut_launch),
                                color = Color.Black,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (onOptions != null) {
                            var isOptFocused by remember { mutableStateOf(false) }
                            val optBg by animateColorAsState(
                                targetValue = if (isOptFocused) accentColor else Color(0xCC0B101D),
                                animationSpec = tween(if (reduceMotion) 0 else 140),
                                label = "spotlightOptBg"
                            )
                            Row(
                                modifier = Modifier
                                    .tvButtonFocus(
                                        isFocused = isOptFocused,
                                        shape = RoundedCornerShape(10.dp),
                                        glowColor = accentColor,
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
                                        focusedScale = 1.06f,
                                        elevation = 12.dp,
                                        reduceMotion = reduceMotion
                                    )
                                    .background(optBg)
                                    .onFocusChanged { isOptFocused = it.isFocused }
                                    .focusable()
                                    .clickable { onOptions(currentApp) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                    .testTag("spotlight_options_btn"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = stringResource(R.string.shortcut_options),
                                    tint = if (isOptFocused) Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.shortcut_options),
                                    color = if (isOptFocused) Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (onTogglePin != null) {
                            var isPinFocused by remember { mutableStateOf(false) }
                            val pinBg by animateColorAsState(
                                targetValue = when {
                                    isPinFocused -> accentColor
                                    isPinned -> Color(0xFFF59E0B).copy(alpha = 0.28f)
                                    else -> Color(0xCC0B101D)
                                },
                                animationSpec = tween(if (reduceMotion) 0 else 140),
                                label = "spotlightPinBg"
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(40.dp)
                                    .tvButtonFocus(
                                        isFocused = isPinFocused,
                                        shape = RoundedCornerShape(10.dp),
                                        glowColor = accentColor,
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = if (isPinned) Color(0xFFF59E0B).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.28f),
                                        focusedScale = 1.07f,
                                        elevation = 12.dp,
                                        reduceMotion = reduceMotion
                                    )
                                    .background(pinBg)
                                    .onFocusChanged { isPinFocused = it.isFocused }
                                    .focusable()
                                    .clickable { onTogglePin(currentApp) }
                                    .padding(horizontal = 10.dp)
                                    .testTag("spotlight_pin_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = if (isPinned) stringResource(R.string.unpin_from_spotlight) else stringResource(R.string.pin_to_spotlight),
                                    tint = when {
                                        isPinFocused -> Color.Black
                                        isPinned -> Color(0xFFFBBF24)
                                        else -> Color.White
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotlightPill(
    text: String,
    backgroundColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun QuickLaunchRow(
    apps: List<AppItem>,
    accentColor: Color,
    accentColorHex: String,
    usePaletteExtraction: Boolean,
    reduceMotion: Boolean,
    showBadges: Boolean = true,
    onLaunch: (AppItem) -> Unit,
    onOptions: ((AppItem) -> Unit)? = null,
    onFocused: (AppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (apps.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.quick_launch_header).uppercase(),
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_launch_row")
        ) {
            items(items = apps, key = { "quick_${it.packageName}" }) { app ->
                AppCard(
                    app = app,
                    cardRatio = "16:9",
                    showLabels = true,
                    reduceMotion = reduceMotion,
                    onLaunch = onLaunch,
                    onOptions = onOptions,
                    accentColorHex = accentColorHex,
                    usePaletteExtraction = usePaletteExtraction,
                    showBadges = showBadges,
                    onFocused = onFocused,
                    modifier = Modifier.width(156.dp)
                )
            }
        }
    }
}
