package com.soloprono.auratv.feature.ambient.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.soloprono.auratv.core.designsystem.AuraPalette
import com.soloprono.auratv.core.designsystem.tvFocusHighlight
import com.soloprono.auratv.feature.ambient.R
import com.soloprono.auratv.feature.ambient.data.AmbientDeckSettings
import com.soloprono.auratv.feature.ambient.data.AmbientDefaultLocations
import com.soloprono.auratv.feature.ambient.data.AmbientLandscapeCollection
import com.soloprono.auratv.feature.ambient.data.AmbientLayoutMode
import com.soloprono.auratv.feature.ambient.data.AmbientLocationPreset
import com.soloprono.auratv.feature.ambient.data.ambientWeatherConditionRes
import java.text.DecimalFormat

@Composable
fun AmbientWidgetDetailDialog(
    widget: AmbientInspectWidget,
    uiState: AmbientUiState,
    accentColor: Color,
    onClose: () -> Unit
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { closeFocus.requestFocus() } }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .padding(20.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AuraPalette.DarkSurface),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .widthIn(max = 760.dp)
                    .heightIn(max = 560.dp)
                    .border(1.dp, AuraPalette.DarkBorder, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val title = when (widget) {
                            AmbientInspectWidget.WEATHER -> stringResource(R.string.ambient_detail_weather_title)
                            AmbientInspectWidget.RADAR -> stringResource(R.string.ambient_detail_radar_title, uiState.flights.size)
                            AmbientInspectWidget.CRYPTO -> stringResource(R.string.ambient_detail_crypto_title)
                            AmbientInspectWidget.HISTORY -> stringResource(R.string.ambient_detail_history_title)
                        }
                        Text(text = title, color = accentColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .focusRequester(closeFocus)
                                .tvFocusHighlight(shape = RoundedCornerShape(8.dp), focusedBorderColor = accentColor)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.ambient_close), tint = AuraPalette.TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (widget) {
                        AmbientInspectWidget.WEATHER -> {
                            val w = uiState.weather
                            if (w != null) {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        Text(
                                            text = "US AQI: ${w.aqiUs}  •  EU AQI: ${w.aqiEu}  •  PM2.5: %.1f µg/m³  •  PM10: %.1f µg/m³".format(w.pm25, w.pm10),
                                            color = AuraPalette.SunsetAmber,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    items(w.forecastDays) { day ->
                                        val isC = uiState.settings.isCelsius
                                        val maxT = if (isC) day.maxTemp else day.maxTemp * 9 / 5 + 32
                                        val minT = if (isC) day.minTemp else day.minTemp * 9 / 5 + 32
                                        val unit = if (isC) "°C" else "°F"
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(AuraPalette.DarkSurfaceElevated)
                                                .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = accentColor, addFocusable = true)
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = if (day.isToday) stringResource(R.string.ambient_today) else day.dayName, color = AuraPalette.TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.width(64.dp))
                                            Text(text = stringResource(ambientWeatherConditionRes(day.weatherCode)), color = AuraPalette.TextSecondary, modifier = Modifier.weight(1f))
                                            Text(text = "%.0f%s / %.0f%s".format(minT, unit, maxT, unit), color = accentColor, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        AmbientInspectWidget.RADAR -> {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.flights) { f ->
                                    val alt = if (uiState.settings.isAltitudeFeet) "%.0f ft".format(f.altitudeFeet) else "%.0f m".format(f.altitudeMeters)
                                    val spd = if (uiState.settings.isMph) "%.0f mph".format(f.velocityKmh * 0.621371) else "%.0f kts".format(f.velocityKnots)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AuraPalette.DarkSurfaceElevated)
                                            .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = AuraPalette.EmeraldGreen, addFocusable = true)
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Flight, contentDescription = null, tint = AuraPalette.EmeraldGreen, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(text = f.callsign, color = AuraPalette.TextPrimary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                                Text(text = "${f.originCountry} • ${f.icao24}", color = AuraPalette.TextMuted, fontSize = 11.sp)
                                            }
                                        }
                                        Text(text = "$alt • $spd • %.0f°".format(f.headingDegrees), color = AuraPalette.CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        AmbientInspectWidget.CRYPTO -> {
                            val fmt = remember { DecimalFormat("#,##0.00") }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.cryptoTickers) { t ->
                                    val c = if (t.changePercent24h >= 0) AuraPalette.EmeraldGreen else AuraPalette.CoralRed
                                    val priceStr = if (t.priceUsd < 1.0) "%.4f".format(t.priceUsd) else fmt.format(t.priceUsd)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AuraPalette.DarkSurfaceElevated)
                                            .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = AuraPalette.SunsetAmber, addFocusable = true)
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(text = "${t.symbol} / USD", color = AuraPalette.TextPrimary, fontWeight = FontWeight.Bold)
                                            Text(text = t.name, color = AuraPalette.TextMuted, fontSize = 11.sp)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(text = "$$priceStr", color = AuraPalette.TextPrimary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                            Text(text = "%+.2f%% (24h)".format(t.changePercent24h), color = c, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }

                        AmbientInspectWidget.HISTORY -> {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.historyItems) { h ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AuraPalette.DarkSurfaceElevated)
                                            .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = accentColor, addFocusable = true)
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = h.year,
                                            color = AuraPalette.SunsetAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.width(58.dp)
                                        )
                                        Text(text = h.text, color = AuraPalette.TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmbientSettingsDialog(
    settings: AmbientDeckSettings,
    accentColor: Color,
    onSelectLocation: (AmbientLocationPreset) -> Unit,
    onSelectLayout: (AmbientLayoutMode) -> Unit,
    onSelectCollection: (AmbientLandscapeCollection) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onToggleWidget: (AmbientWidgetToggle) -> Unit,
    onToggleTempUnit: () -> Unit,
    onToggleSpeedUnit: () -> Unit,
    onToggleBurnIn: () -> Unit,
    onClose: () -> Unit
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { closeFocus.requestFocus() } }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .padding(18.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AuraPalette.DarkSurface),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .widthIn(max = 820.dp)
                    .heightIn(max = 600.dp)
                    .border(1.dp, AuraPalette.DarkBorder, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.ambient_settings_title),
                            color = accentColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .focusRequester(closeFocus)
                                .tvFocusHighlight(shape = RoundedCornerShape(8.dp), focusedBorderColor = accentColor)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.ambient_close), tint = AuraPalette.TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(stringResource(R.string.ambient_section_layout), color = AuraPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AmbientLayoutMode.entries.forEach { mode ->
                            val selected = settings.layoutMode == mode
                            SelectableChip(
                                label = stringResource(mode.titleRes),
                                selected = selected,
                                accentColor = accentColor,
                                onClick = { onSelectLayout(mode) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(stringResource(R.string.ambient_section_gallery), color = AuraPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AmbientLandscapeCollection.entries.forEach { col ->
                            SelectableChip(
                                label = stringResource(col.titleRes),
                                selected = settings.landscapeCollection == col,
                                accentColor = accentColor,
                                onClick = { onSelectCollection(col) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(stringResource(R.string.ambient_section_city), color = AuraPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AmbientDefaultLocations.ALL.forEach { city ->
                            SelectableChip(
                                label = city.name,
                                selected = settings.selectedCity.id == city.id,
                                accentColor = accentColor,
                                onClick = { onSelectLocation(city) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(stringResource(R.string.ambient_section_interval), color = AuraPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(30 to "30s", 60 to "1m", 180 to "3m", 300 to "5m").forEach { (sec, label) ->
                            SelectableChip(
                                label = label,
                                selected = settings.wallpaperIntervalSec == sec,
                                accentColor = accentColor,
                                onClick = { onSelectInterval(sec) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(stringResource(R.string.ambient_section_widgets), color = AuraPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    AmbientToggleRow(stringResource(R.string.ambient_toggle_weather), settings.showWeather, accentColor) { onToggleWidget(AmbientWidgetToggle.WEATHER) }
                    AmbientToggleRow(stringResource(R.string.ambient_toggle_crypto), settings.showCrypto, accentColor) { onToggleWidget(AmbientWidgetToggle.CRYPTO) }
                    AmbientToggleRow(stringResource(R.string.ambient_toggle_radar), settings.showRadar, accentColor) { onToggleWidget(AmbientWidgetToggle.RADAR) }
                    AmbientToggleRow(stringResource(R.string.ambient_toggle_history), settings.showHistory, accentColor) { onToggleWidget(AmbientWidgetToggle.HISTORY) }
                    AmbientToggleRow(stringResource(R.string.ambient_toggle_celsius), settings.isCelsius, accentColor) { onToggleTempUnit() }
                    AmbientToggleRow(stringResource(R.string.ambient_toggle_mph), settings.isMph, accentColor) { onToggleSpeedUnit() }
                    AmbientToggleRow(stringResource(R.string.ambient_toggle_burnin), settings.burnInShiftEnabled, accentColor) { onToggleBurnIn() }
                }
            }
        }
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accentColor.copy(alpha = 0.22f) else AuraPalette.DarkSurfaceElevated)
            .tvFocusHighlight(
                shape = RoundedCornerShape(10.dp),
                focusedBorderColor = Color.White,
                unfocusedBorderColor = if (selected) accentColor else AuraPalette.DarkBorder,
                focusedScale = 1.04f
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) accentColor else AuraPalette.TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun AmbientToggleRow(
    title: String,
    checked: Boolean,
    accentColor: Color,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AuraPalette.DarkSurfaceElevated)
            .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedBorderColor = accentColor, focusedScale = 1.01f)
            .clickable { onToggle() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = AuraPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accentColor)
        )
    }
}
