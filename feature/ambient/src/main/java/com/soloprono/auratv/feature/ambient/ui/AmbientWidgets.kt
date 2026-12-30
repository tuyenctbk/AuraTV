package com.soloprono.auratv.feature.ambient.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.core.designsystem.tvFocusHighlight
import com.soloprono.auratv.feature.ambient.R
import com.soloprono.auratv.feature.ambient.data.AmbientCryptoTicker
import com.soloprono.auratv.feature.ambient.data.AmbientDeckSettings
import com.soloprono.auratv.feature.ambient.data.AmbientFlightState
import com.soloprono.auratv.feature.ambient.data.AmbientHistoryItem
import com.soloprono.auratv.feature.ambient.data.AmbientWeatherData
import com.soloprono.auratv.feature.ambient.data.ambientWeatherConditionRes
import java.text.DecimalFormat
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private fun formatRoundedTemp(temp: Double): String {
    val r = temp.roundToInt()
    return (if (r == 0) 0 else r).toString()
}

@Composable
fun AmbientClockWidget(
    currentTime: String,
    currentSeconds: String,
    currentPeriod: String,
    currentDate: String,
    settings: AmbientDeckSettings,
    lastUpdatedTime: String?,
    accentColor: Color,
    reduceMotion: Boolean,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
        val cardGlass = Color(0x9E070B14)
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(cardGlass)
            .tvFocusHighlight(
                shape = RoundedCornerShape(18.dp),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = AuraPalette.GlassBorder,
                focusedScale = 1.02f,
                reduceMotion = reduceMotion
            )
            .clickable { onOpenSettings() }
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = accentColor, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${settings.selectedCity.name}, ${settings.selectedCity.country}",
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            Text(
                text = stringResource(settings.layoutMode.titleRes).uppercase(),
                color = AuraPalette.SunsetAmber,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = currentTime,
                color = AuraPalette.TextPrimary,
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.5).sp
            )
            Column(modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)) {
                if (currentPeriod.isNotBlank()) {
                    Text(
                        text = currentPeriod,
                        color = accentColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = currentSeconds,
                    color = AuraPalette.TextSecondary,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentDate,
                color = AuraPalette.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            if (lastUpdatedTime != null) {
                Text(
                    text = stringResource(R.string.ambient_synced_format, lastUpdatedTime),
                    color = AuraPalette.TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun AmbientWeatherAqiWidget(
    weather: AmbientWeatherData?,
    isCelsius: Boolean,
    isMph: Boolean,
    accentColor: Color,
    reduceMotion: Boolean,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
    isOfflineFallback: Boolean = false
) {
        val cardGlass = Color(0x9E070B14)
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(cardGlass)
            .tvFocusHighlight(
                shape = RoundedCornerShape(18.dp),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = AuraPalette.GlassBorder,
                focusedScale = 1.02f,
                reduceMotion = reduceMotion
            )
            .clickable { onInspect() }
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        if (weather == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isOfflineFallback) {
                        stringResource(R.string.ambient_weather_offline)
                    } else {
                        stringResource(R.string.ambient_loading_weather)
                    },
                    color = AuraPalette.TextSecondary,
                    fontSize = 12.sp
                )
            }
        } else {
            val condition = stringResource(ambientWeatherConditionRes(weather.weatherCode))
            val aqiColor = when {
                weather.aqiUs <= 50 -> AuraPalette.EmeraldGreen
                weather.aqiUs <= 100 -> AuraPalette.SunsetAmber
                else -> AuraPalette.CoralRed
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = weatherCodeIcon(weather.weatherCode, weather.isDay),
                        contentDescription = condition,
                        tint = if (weather.isDay) AuraPalette.SunsetAmber else accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.ambient_weather_title).uppercase(),
                        color = AuraPalette.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(aqiColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(aqiColor))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "AQI ${weather.aqiUs}",
                        color = aqiColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val temp = if (isCelsius) weather.currentTemp else weather.currentTemp * 9 / 5 + 32
            val unit = if (isCelsius) "°C" else "°F"
            val wind = if (isMph) weather.windSpeed * 0.621371 else weather.windSpeed
            val windUnit = if (isMph) "mph" else "km/h"
            val hi = if (isCelsius) weather.dailyMax else weather.dailyMax * 9 / 5 + 32
            val lo = if (isCelsius) weather.dailyMin else weather.dailyMin * 9 / 5 + 32

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = formatRoundedTemp(temp),
                            color = AuraPalette.TextPrimary,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = unit,
                            color = accentColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                        )
                    }
                    Text(text = condition, color = AuraPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = accentColor, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.ambient_humidity_format, weather.humidity), color = AuraPalette.TextSecondary, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Air, contentDescription = null, tint = AuraPalette.TextSecondary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "%.0f %s".format(wind, windUnit), color = AuraPalette.TextSecondary, fontSize = 11.sp)
                    }
                    Text(
                        text = "H: ${formatRoundedTemp(hi)}° • L: ${formatRoundedTemp(lo)}°",
                        color = AuraPalette.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            if (weather.forecastDays.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x15FFFFFF))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weather.forecastDays.take(5).forEach { day ->
                        val maxT = if (isCelsius) day.maxTemp else day.maxTemp * 9 / 5 + 32
                        val minT = if (isCelsius) day.minTemp else day.minTemp * 9 / 5 + 32
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (day.isToday) stringResource(R.string.ambient_today) else day.dayName,
                                color = AuraPalette.TextSecondary,
                                fontSize = 9.sp
                            )
                            Icon(
                                imageVector = weatherCodeIcon(day.weatherCode, true),
                                contentDescription = null,
                                tint = if (day.weatherCode <= 1) AuraPalette.SunsetAmber else accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${formatRoundedTemp(maxT)}°/${formatRoundedTemp(minT)}°",
                                color = AuraPalette.TextPrimary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AmbientCryptoTickerWidget(
    tickers: List<AmbientCryptoTicker>,
    reduceMotion: Boolean,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier
) {
        val cardGlass = Color(0x9E070B14)
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(cardGlass)
            .tvFocusHighlight(
                shape = RoundedCornerShape(18.dp),
                focusedBorderColor = AuraPalette.SunsetAmber,
                unfocusedBorderColor = AuraPalette.GlassBorder,
                focusedScale = 1.015f,
                reduceMotion = reduceMotion
            )
            .clickable { onInspect() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CurrencyBitcoin, contentDescription = null, tint = AuraPalette.SunsetAmber, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.ambient_crypto_title).uppercase(),
                    color = AuraPalette.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Text(text = "CoinGecko • Binance", color = AuraPalette.SunsetAmber.copy(alpha = 0.85f), fontSize = 10.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        val formatter = remember { DecimalFormat("#,##0.00") }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            tickers.take(8).forEach { ticker ->
                val isPos = ticker.changePercent24h >= 0
                val trendColor = if (isPos) AuraPalette.EmeraldGreen else AuraPalette.CoralRed
                val priceStr = if (ticker.priceUsd < 1.0) "%.4f".format(ticker.priceUsd) else formatter.format(ticker.priceUsd)

                Column(
                    modifier = Modifier
                        .width(136.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x22182234))
                        .border(1.dp, AuraPalette.DarkBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = ticker.symbol, color = AuraPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isPos) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = trendColor,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "%+.1f%%".format(ticker.changePercent24h),
                                color = trendColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$$priceStr",
                            color = AuraPalette.TextPrimary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (ticker.sparkline.size >= 2) {
                            Canvas(modifier = Modifier.size(34.dp, 16.dp)) {
                                val path = Path()
                                val step = size.width / (ticker.sparkline.size - 1)
                                ticker.sparkline.forEachIndexed { idx, pt ->
                                    val x = idx * step
                                    val y = (1f - pt) * (size.height - 2f) + 1f
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path, color = trendColor, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AmbientFlightRadarWidget(
    flights: List<AmbientFlightState>,
    centerLat: Double,
    centerLon: Double,
    isAltitudeFeet: Boolean,
    isKnots: Boolean,
    reduceMotion: Boolean,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
    hasCheckedAirspace: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_radar")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (reduceMotion) 0f else 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep"
    )

        val cardGlass = Color(0x9E070B14)
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(cardGlass)
            .tvFocusHighlight(
                shape = RoundedCornerShape(18.dp),
                focusedBorderColor = AuraPalette.EmeraldGreen,
                unfocusedBorderColor = AuraPalette.GlassBorder,
                focusedScale = 1.02f,
                reduceMotion = reduceMotion
            )
            .clickable { onInspect() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Radar, contentDescription = null, tint = AuraPalette.EmeraldGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.ambient_radar_title).uppercase(),
                    color = AuraPalette.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = stringResource(R.string.ambient_aircraft_active, flights.size),
                color = AuraPalette.EmeraldGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF091017))
                    .border(1.dp, AuraPalette.EmeraldGreen.copy(alpha = 0.45f), CircleShape)
            ) {
                Canvas(modifier = Modifier.size(88.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.width / 2f
                    drawCircle(AuraPalette.EmeraldGreen.copy(alpha = 0.18f), radius * 0.35f, center, style = Stroke(1f))
                    drawCircle(AuraPalette.EmeraldGreen.copy(alpha = 0.24f), radius * 0.70f, center, style = Stroke(1f))
                    drawCircle(AuraPalette.EmeraldGreen.copy(alpha = 0.32f), radius * 0.96f, center, style = Stroke(1f))
                    rotate(degrees = sweepAngle, pivot = center) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                0f to Color.Transparent,
                                0.8f to Color.Transparent,
                                1f to AuraPalette.EmeraldGreen.copy(alpha = 0.38f),
                                center = center
                            ),
                            radius = radius * 0.95f,
                            center = center
                        )
                    }
                    val rad = Math.toRadians(sweepAngle.toDouble())
                    drawLine(
                        color = AuraPalette.EmeraldGreen,
                        start = center,
                        end = Offset(center.x + radius * 0.95f * cos(rad).toFloat(), center.y + radius * 0.95f * sin(rad).toFloat()),
                        strokeWidth = 1.6f
                    )
                    val maxPlot = radius * 0.84f
                    flights.take(8).forEachIndexed { i, f ->
                        val dx = (((f.longitude - centerLon) / 1.69) * maxPlot).toFloat()
                        val dy = (-((f.latitude - centerLat) / 1.3) * maxPlot).toFloat()
                        val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                        val sc = if (dist > maxPlot && dist > 0f) maxPlot / dist else 1f
                        drawCircle(
                            color = if (i == 0) AuraPalette.CyanAccent else AuraPalette.EmeraldGreen,
                            radius = if (i == 0) 3.4f else 2.5f,
                            center = Offset(center.x + dx * sc, center.y + dy * sc)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            val nearest = flights.firstOrNull()
            Column(modifier = Modifier.weight(1f)) {
                if (nearest != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Flight,
                            contentDescription = null,
                            tint = AuraPalette.CyanAccent,
                            modifier = Modifier.size(14.dp).rotate(nearest.headingDegrees.toFloat())
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = nearest.callsign,
                            color = AuraPalette.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(text = nearest.originCountry, color = AuraPalette.TextSecondary, fontSize = 11.sp, maxLines = 1)
                    Spacer(modifier = Modifier.height(6.dp))
                    val altText = if (isAltitudeFeet) "%.0f ft".format(nearest.altitudeFeet) else "%.0f m".format(nearest.altitudeMeters)
                    val speedText = if (isKnots) "%.0f kts".format(nearest.velocityKnots) else "%.0f km/h".format(nearest.velocityKmh)
                    Text(
                        text = "$altText • $speedText • %.0f°".format(nearest.headingDegrees),
                        color = AuraPalette.EmeraldGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = if (hasCheckedAirspace) {
                            stringResource(R.string.ambient_radar_clear)
                        } else {
                            stringResource(R.string.ambient_radar_scanning)
                        },
                        color = AuraPalette.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AmbientHistoryWidget(
    items: List<AmbientHistoryItem>,
    activeIndex: Int,
    accentColor: Color,
    reduceMotion: Boolean,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
    isOfflineFallback: Boolean = false
) {
    val item = items.getOrNull(activeIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)))
        val cardGlass = Color(0x9E070B14)
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(cardGlass)
            .tvFocusHighlight(
                shape = RoundedCornerShape(18.dp),
                focusedBorderColor = accentColor,
                unfocusedBorderColor = AuraPalette.GlassBorder,
                focusedScale = 1.02f,
                reduceMotion = reduceMotion
            )
            .clickable { onInspect() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoStories, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.ambient_history_title).uppercase(),
                    color = AuraPalette.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            if (items.isNotEmpty()) {
                Text(text = "${activeIndex + 1}/${items.size}", color = AuraPalette.TextMuted, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedContent(
            targetState = item,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "history_item"
        ) { active ->
            if (active != null) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = active.year,
                            color = AuraPalette.SunsetAmber,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(if (active.isBirth) R.string.ambient_history_birth else R.string.ambient_history_event),
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = active.text,
                        color = AuraPalette.TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = if (isOfflineFallback) {
                        stringResource(R.string.ambient_history_offline)
                    } else {
                        stringResource(R.string.ambient_history_loading)
                    },
                    color = AuraPalette.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun weatherCodeIcon(code: Int, isDay: Boolean): ImageVector {
    return when (code) {
        0, 1 -> if (isDay) Icons.Default.WbSunny else Icons.Default.NightsStay
        2, 3, 45, 48 -> Icons.Default.Cloud
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> Icons.Default.WaterDrop
        71, 73, 75, 77, 85, 86 -> Icons.Default.AcUnit
        95, 96, 99 -> Icons.Default.Thunderstorm
        else -> Icons.Default.Cloud
    }
}
