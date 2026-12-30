package com.example.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StorageInfo
import com.example.ui.theme.TvFocusGlow
import com.example.ui.theme.TvPrimary
import com.example.ui.theme.TvSurfaceVariant
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HeaderBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    storageInfo: StorageInfo,
    showStorageWidget: Boolean,
    showClockWidget: Boolean,
    isVaultUnlocked: Boolean,
    onOpenVaultModal: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: (() -> Unit)? = null,
    onTriggerVoiceSearch: (() -> Unit)? = null,
    onOpenTvSearch: (() -> Unit)? = null,
    onOpenStorageSettings: (() -> Unit)? = null,
    onOpenNetworkSettings: (() -> Unit)? = null,
    accentColor: Color = TvPrimary,
    reduceMotion: Boolean = false,
    use24HourClock: Boolean = true,
    showNetworkWidget: Boolean = true,
    isGuestModeEnabled: Boolean = false,
    onOpenGuestExit: (() -> Unit)? = null,
    sleepTimerRemainingSeconds: Int? = null,
    onClickSleepTimer: (() -> Unit)? = null,
    isNightDimActive: Boolean = false,
    isQuickPanelOpen: Boolean = false,
    onToggleQuickPanel: (() -> Unit)? = null,
    onSearchFocusChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var currentTimeStr by remember { mutableStateOf("") }
    var currentDateStr by remember { mutableStateOf("") }

    val context = LocalContext.current
    var batteryLevel by remember { mutableIntStateOf(-1) }
    var isBatteryLow by remember { mutableStateOf(false) }
    var networkStatus by remember { mutableStateOf(NetworkTransportState.OFFLINE) }

    DisposableEffect(context, showNetworkWidget) {
        if (!showNetworkWidget) {
            onDispose { }
        } else {
            val cm = try {
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            } catch (_: Exception) {
                null
            }

            val mainHandler = Handler(Looper.getMainLooper())
            fun refreshNetworkState(lostNetwork: Network? = null) {
                val state = try {
                    val active = cm?.activeNetwork
                    if (active == null || (lostNetwork != null && active == lostNetwork)) {
                        NetworkTransportState.OFFLINE
                    } else {
                        val caps = cm.getNetworkCapabilities(active)
                        when {
                            caps == null -> NetworkTransportState.OFFLINE
                            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkTransportState.ETHERNET
                            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransportState.WIFI
                            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> NetworkTransportState.OTHER
                            else -> NetworkTransportState.OFFLINE
                        }
                    }
                } catch (_: Exception) {
                    NetworkTransportState.OFFLINE
                }
                mainHandler.post { networkStatus = state }
            }

            refreshNetworkState()

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = refreshNetworkState()
                override fun onLost(network: Network) = refreshNetworkState(lostNetwork = network)
                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) = refreshNetworkState()
            }

            try {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                cm?.registerNetworkCallback(request, callback)
            } catch (_: Exception) {
            }

            onDispose {
                mainHandler.removeCallbacksAndMessages(null)
                try {
                    cm?.unregisterNetworkCallback(callback)
                } catch (_: Exception) {
                }
            }
        }
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    if (level >= 0 && scale > 0) {
                        val pct = (level * 100) / scale
                        batteryLevel = pct
                        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                        isBatteryLow = pct in 1..20 && !isCharging
                    }
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val stickyIntent = try {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        } catch (_: Exception) {
            null
        }
        if (stickyIntent != null) {
            val level = stickyIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = stickyIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val status = stickyIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            if (level >= 0 && scale > 0) {
                val pct = (level * 100) / scale
                batteryLevel = pct
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                isBatteryLow = pct in 1..20 && !isCharging
            }
        }
        onDispose {
            try { context.unregisterReceiver(receiver) } catch (e: Exception) {}
        }
    }

    LaunchedEffect(use24HourClock) {
        val pattern = if (use24HourClock) "HH:mm" else "h:mm a"
        val timeFormat = SimpleDateFormat(pattern, Locale.getDefault())
        val dateFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        while (true) {
            val now = Date()
            currentTimeStr = timeFormat.format(now)
            currentDateStr = dateFormat.format(now)
            delay(15_000L)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Branding & Storage Widget
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = stringResource(R.string.app_brand_aura),
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                text = stringResource(R.string.app_brand_tv),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            if (showStorageWidget && storageInfo.totalBytes > 0) {
                Spacer(modifier = Modifier.width(14.dp))
                var isStorageFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isStorageFocused)
                val storageScale by animateFloatAsState(
                    targetValue = if (isStorageFocused && !reduceMotion) 1.07f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                    label = "storageScale"
                )
                val storageBg by animateColorAsState(
                    targetValue = if (isStorageFocused) accentColor else TvSurfaceVariant.copy(alpha = 0.62f),
                    label = "storageBg"
                )
                val storageBorder by animateColorAsState(
                    targetValue = if (isStorageFocused) Color.White.copy(alpha = 0.7f) else accentColor.copy(alpha = 0.25f),
                    label = "storageBorder"
                )
                val storageClickable = !isGuestModeEnabled && onOpenStorageSettings != null
                Row(
                    modifier = Modifier
                        .scale(storageScale)
                        .clip(RoundedCornerShape(10.dp))
                        .background(storageBg)
                        .border(1.dp, storageBorder, RoundedCornerShape(10.dp))
                        .onFocusChanged { isStorageFocused = it.isFocused }
                        .focusable(enabled = storageClickable)
                        .clickable(enabled = storageClickable) {
                            onOpenStorageSettings?.invoke()
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                        .testTag("header_storage_badge"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = stringResource(R.string.open_storage_settings_desc),
                        tint = if (isStorageFocused) Color.Black else accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.storage_free_format, storageInfo.freeGb()),
                        color = if (isStorageFocused) Color.Black else Color.White.copy(alpha = 0.92f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (showNetworkWidget) {
                Spacer(modifier = Modifier.width(8.dp))
                val (netIcon, netLabel, netTint) = when (networkStatus) {
                    NetworkTransportState.ETHERNET -> Triple(Icons.Default.SettingsEthernet, stringResource(R.string.network_ethernet), Color(0xFF38BDF8))
                    NetworkTransportState.WIFI -> Triple(Icons.Default.Wifi, stringResource(R.string.network_wifi), Color(0xFF10B981))
                    NetworkTransportState.OTHER -> Triple(Icons.Default.Wifi, stringResource(R.string.network_online), Color(0xFF10B981))
                    NetworkTransportState.OFFLINE -> Triple(Icons.Default.WifiOff, stringResource(R.string.network_offline), Color(0xFFF87171))
                }
                var isNetFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isNetFocused)
                val netScale by animateFloatAsState(
                    targetValue = if (isNetFocused && !reduceMotion) 1.07f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                    label = "netScale"
                )
                val netBg by animateColorAsState(
                    targetValue = when {
                        isNetFocused -> netTint
                        networkStatus == NetworkTransportState.OFFLINE -> Color(0xFFEF4444).copy(alpha = 0.16f)
                        else -> TvSurfaceVariant.copy(alpha = 0.62f)
                    },
                    label = "netBg"
                )
                val netClickable = !isGuestModeEnabled && onOpenNetworkSettings != null
                Row(
                    modifier = Modifier
                        .scale(netScale)
                        .clip(RoundedCornerShape(10.dp))
                        .background(netBg)
                        .border(
                            width = 1.dp,
                            color = if (isNetFocused) Color.White.copy(alpha = 0.7f) else netTint.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .onFocusChanged { isNetFocused = it.isFocused }
                        .focusable(enabled = netClickable)
                        .clickable(enabled = netClickable) {
                            onOpenNetworkSettings?.invoke()
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                        .testTag("header_network_badge"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = netIcon,
                        contentDescription = stringResource(R.string.open_network_settings_desc),
                        tint = if (isNetFocused) Color.Black else netTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = netLabel,
                        color = when {
                            isNetFocused -> Color.Black
                            networkStatus == NetworkTransportState.OFFLINE -> Color(0xFFFCA5A5)
                            else -> Color.White.copy(alpha = 0.92f)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Center: Real-time Search Field with smooth animations
        var isSearchFocused by remember { mutableStateOf(false) }
        val animatedWidth by animateDpAsState(
            targetValue = if (isSearchFocused) 356.dp else 292.dp,
            animationSpec = spring(dampingRatio = 0.74f, stiffness = 360f),
            label = "searchWidth"
        )
        val animatedBgColor by animateColorAsState(
            targetValue = if (isSearchFocused) TvSurfaceVariant else Color.White.copy(alpha = 0.08f),
            label = "searchBg"
        )
        val animatedBorderColor by animateColorAsState(
            targetValue = if (isSearchFocused) accentColor else Color.White.copy(alpha = 0.15f),
            label = "searchBorder"
        )
        val animatedBorderWidth by animateDpAsState(
            targetValue = if (isSearchFocused) 2.dp else 1.dp,
            label = "searchBorderWidth"
        )

        Row(
            modifier = Modifier
                .width(animatedWidth)
                .height(42.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(animatedBgColor)
                .border(
                    width = animatedBorderWidth,
                    color = animatedBorderColor,
                    shape = RoundedCornerShape(21.dp)
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = if (isSearchFocused) accentColor else Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(accentColor),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged {
                        isSearchFocused = it.isFocused
                        onSearchFocusChanged?.invoke(it.isFocused)
                    }
                    .focusable()
                    .testTag("search_input"),
                decorationBox = { innerTextField ->
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_hint),
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 13.sp
                        )
                    }
                    innerTextField()
                }
            )

            if (searchQuery.isNotEmpty()) {
                var isClearFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isClearFocused)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isClearFocused) accentColor else Color.Transparent)
                        .onFocusChanged { isClearFocused = it.isFocused }
                        .focusable()
                        .clickable { onSearchQueryChange("") }
                        .testTag("btn_clear_search"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.clear),
                        tint = if (isClearFocused) Color.Black else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else if (onTriggerVoiceSearch != null) {
                var isMicFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isMicFocused)
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = stringResource(R.string.cd_voice_search),
                    tint = if (isMicFocused) Color.White else accentColor,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(20.dp)
                        .onFocusChanged { isMicFocused = it.isFocused }
                        .focusable()
                        .clickable { onTriggerVoiceSearch() }
                        .testTag("btn_voice_search")
                )
            }

            if (onOpenTvSearch != null) {
                Spacer(modifier = Modifier.width(6.dp))
                var isKbFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isKbFocused)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isKbFocused) accentColor else Color.White.copy(alpha = 0.1f))
                        .onFocusChanged { isKbFocused = it.isFocused }
                        .focusable()
                        .clickable { onOpenTvSearch() }
                        .testTag("btn_open_tv_search"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = stringResource(R.string.tv_search_open_desc),
                        tint = if (isKbFocused) Color.Black else accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Right: Sleep Timer Pill, Night Dim Badge, Clock, Low Battery Indicator & Quick Action Buttons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            if (isNightDimActive) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                        .testTag("header_night_dim_badge"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NightsStay,
                        contentDescription = stringResource(R.string.night_dim_title),
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.night_dim_badge),
                        color = Color(0xFFFBBF24),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            if (sleepTimerRemainingSeconds != null && sleepTimerRemainingSeconds > 0) {
                val mins = sleepTimerRemainingSeconds / 60
                val secs = sleepTimerRemainingSeconds % 60
                val timerText = String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
                var isTimerFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isTimerFocused)
                val timerScale by animateFloatAsState(
                    targetValue = if (isTimerFocused && !reduceMotion) 1.07f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                    label = "sleepTimerScale"
                )
                Row(
                    modifier = Modifier
                        .scale(timerScale)
                        .minimumInteractiveComponentSize()
                        .height(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(if (isTimerFocused) accentColor else accentColor.copy(alpha = 0.18f))
                        .border(
                            1.dp,
                            if (isTimerFocused) Color.White else accentColor.copy(alpha = 0.55f),
                            RoundedCornerShape(17.dp)
                        )
                        .onFocusChanged { isTimerFocused = it.isFocused }
                        .focusable(enabled = onClickSleepTimer != null)
                        .clickable(enabled = onClickSleepTimer != null) { onClickSleepTimer?.invoke() }
                        .padding(horizontal = 10.dp)
                        .testTag("header_sleep_timer_pill"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = stringResource(R.string.sleep_timer_pill_desc),
                        tint = if (isTimerFocused) Color.Black else accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = timerText,
                        color = if (isTimerFocused) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            // Low Battery Indicator Badge (Appears only when battery is low)
            if (isBatteryLow && batteryLevel > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEF4444).copy(alpha = 0.25f))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BatteryAlert,
                        contentDescription = stringResource(R.string.cd_low_battery),
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$batteryLevel%",
                        color = Color(0xFFF87171),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            if (showClockWidget && currentTimeStr.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = currentTimeStr,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentDateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
            }

            if (onToggleQuickPanel != null) {
                var isQuickPanelBtnFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isQuickPanelBtnFocused)
                val qpScale by animateFloatAsState(
                    targetValue = if (isQuickPanelBtnFocused && !reduceMotion) 1.07f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                    label = "quickPanelBtnScale"
                )
                val qpBg by animateColorAsState(
                    targetValue = when {
                        isQuickPanelBtnFocused -> Color.White
                        isQuickPanelOpen -> accentColor
                        else -> Color.White.copy(alpha = 0.1f)
                    },
                    label = "quickPanelBtnBg"
                )
                Row(
                    modifier = Modifier
                        .scale(qpScale)
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(qpBg)
                        .border(
                            width = 1.dp,
                            color = if (isQuickPanelBtnFocused || isQuickPanelOpen) accentColor else Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(19.dp)
                        )
                        .onFocusChanged { isQuickPanelBtnFocused = it.isFocused }
                        .focusable()
                        .clickable { onToggleQuickPanel() }
                        .padding(horizontal = 10.dp)
                        .testTag("btn_quick_panel"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = stringResource(R.string.quick_panel_title),
                        tint = if (isQuickPanelBtnFocused || isQuickPanelOpen) Color.Black else accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isQuickPanelOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (isQuickPanelBtnFocused || isQuickPanelOpen) Color.Black else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            if (isGuestModeEnabled) {
                var isGuestExitFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isGuestExitFocused)
                val guestScale by animateFloatAsState(
                    targetValue = if (isGuestExitFocused && !reduceMotion) 1.07f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                    label = "guestExitScale"
                )
                Row(
                    modifier = Modifier
                        .scale(guestScale)
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(if (isGuestExitFocused) Color.White else accentColor.copy(alpha = 0.2f))
                        .border(
                            width = 1.dp,
                            color = if (isGuestExitFocused) Color.White else accentColor.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(19.dp)
                        )
                        .onFocusChanged { isGuestExitFocused = it.isFocused }
                        .focusable()
                        .clickable { onOpenGuestExit?.invoke() }
                        .padding(horizontal = 12.dp)
                        .testTag("btn_guest_mode_exit"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ChildCare,
                        contentDescription = stringResource(R.string.guest_exit_title),
                        tint = if (isGuestExitFocused) Color.Black else accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.guest_mode_active_badge),
                        color = if (isGuestExitFocused) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isGuestExitFocused) Color.Black else accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                }

                if (onOpenHelp != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            } else {
                // Vault Lock Status Button
                var isVaultBtnFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isVaultBtnFocused)
                val vaultScale by animateFloatAsState(
                    targetValue = if (isVaultBtnFocused && !reduceMotion) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                    label = "vaultScale"
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .scale(vaultScale)
                        .clip(CircleShape)
                        .background(if (isVaultBtnFocused) accentColor else Color.White.copy(alpha = 0.1f))
                        .border(
                            width = 1.dp,
                            color = if (isVaultBtnFocused) Color.White.copy(alpha = 0.65f) else (if (isVaultUnlocked) Color(0xFF10B981).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f)),
                            shape = CircleShape
                        )
                        .onFocusChanged { isVaultBtnFocused = it.isFocused }
                        .focusable()
                        .clickable { onOpenVaultModal() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = stringResource(R.string.stealth_vault_label),
                        tint = if (isVaultBtnFocused) Color.Black else (if (isVaultUnlocked) Color(0xFF10B981) else Color.White),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))
            }

            // Help Legend Button
            if (onOpenHelp != null) {
                var isHelpFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isHelpFocused)
                val helpScale by animateFloatAsState(
                    targetValue = if (isHelpFocused && !reduceMotion) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                    label = "helpScale"
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .scale(helpScale)
                        .clip(CircleShape)
                        .background(if (isHelpFocused) accentColor else Color.White.copy(alpha = 0.1f))
                        .border(
                            width = 1.dp,
                            color = if (isHelpFocused) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f),
                            shape = CircleShape
                        )
                        .onFocusChanged { isHelpFocused = it.isFocused }
                        .focusable()
                        .clickable { onOpenHelp() }
                        .testTag("btn_help_legend"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = stringResource(R.string.remote_guide),
                        tint = if (isHelpFocused) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (!isGuestModeEnabled) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            if (!isGuestModeEnabled) {
                // Settings Button
                var isSettingsFocused by remember { mutableStateOf(false) }
                FocusClickSoundObserver(isSettingsFocused)
                val settingsScale by animateFloatAsState(
                    targetValue = if (isSettingsFocused && !reduceMotion) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                    label = "settingsScale"
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .scale(settingsScale)
                        .clip(CircleShape)
                        .background(if (isSettingsFocused) accentColor else Color.White.copy(alpha = 0.1f))
                        .border(
                            width = 1.dp,
                            color = if (isSettingsFocused) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f),
                            shape = CircleShape
                        )
                        .onFocusChanged { isSettingsFocused = it.isFocused }
                        .focusable()
                        .clickable { onOpenSettings() }
                        .testTag("btn_settings"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings_title),
                        tint = if (isSettingsFocused) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private enum class NetworkTransportState {
    WIFI, ETHERNET, OTHER, OFFLINE
}
