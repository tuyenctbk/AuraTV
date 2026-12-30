package com.soloprono.auratv.feature.ambient.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soloprono.auratv.feature.ambient.data.AmbientCryptoTicker
import com.soloprono.auratv.feature.ambient.data.AmbientDeckSettings
import com.soloprono.auratv.feature.ambient.data.AmbientFlightState
import com.soloprono.auratv.feature.ambient.data.AmbientHistoryItem
import com.soloprono.auratv.feature.ambient.data.AmbientLandscapeCollection
import com.soloprono.auratv.feature.ambient.data.AmbientLayoutMode
import com.soloprono.auratv.feature.ambient.data.AmbientLocationPreset
import com.soloprono.auratv.feature.ambient.data.AmbientPreferences
import com.soloprono.auratv.feature.ambient.data.AmbientRepository
import com.soloprono.auratv.feature.ambient.data.AmbientWallpaperItem
import com.soloprono.auratv.feature.ambient.data.AmbientWeatherData
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AmbientInspectWidget {
    WEATHER,
    RADAR,
    CRYPTO,
    HISTORY
}

enum class AmbientWidgetToggle {
    WEATHER,
    CRYPTO,
    RADAR,
    HISTORY,
    CLOCK
}

data class AmbientUiState(
    val isRefreshing: Boolean = false,
    val isArtGalleryOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val inspectedWidget: AmbientInspectWidget? = null,
    val currentTime: String = "",
    val currentSeconds: String = "",
    val currentPeriod: String = "",
    val currentDate: String = "",
    val weather: AmbientWeatherData? = null,
    val weatherFailed: Boolean = false,
    val cryptoTickers: List<AmbientCryptoTicker> = emptyList(),
    val flights: List<AmbientFlightState> = emptyList(),
    val radarChecked: Boolean = false,
    val historyItems: List<AmbientHistoryItem> = emptyList(),
    val historyFailed: Boolean = false,
    val activeHistoryIndex: Int = 0,
    val wallpapers: List<AmbientWallpaperItem> = emptyList(),
    val wallpaperIndex: Int = 0,
    val currentWallpaper: AmbientWallpaperItem? = null,
    val settings: AmbientDeckSettings = AmbientDeckSettings(),
    val pixelShiftX: Float = 0f,
    val pixelShiftY: Float = 0f,
    val lastUpdatedTime: String? = null
)

class AmbientDeckViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = AmbientPreferences(application)
    private val repository = AmbientRepository(application)

    private val _uiState = MutableStateFlow(AmbientUiState())
    val uiState: StateFlow<AmbientUiState> = _uiState.asStateFlow()

    private var hasStarted = false
    private var clockJob: Job? = null
    private var pollingJob: Job? = null
    private var wallpaperJob: Job? = null
    private var refreshJob: Job? = null

    init {
        val loaded = preferences.load()
        val initialWallpapers = repository.getCuratedCollection(loaded.landscapeCollection)
        val now = Date()
        _uiState.value = AmbientUiState(
            settings = loaded,
            wallpapers = initialWallpapers,
            currentWallpaper = initialWallpapers.firstOrNull(),
            currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
            currentSeconds = SimpleDateFormat(":ss", Locale.getDefault()).format(now),
            currentPeriod = SimpleDateFormat("a", Locale.getDefault()).format(now),
            currentDate = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now)
        )
    }

    /**
     * Starts live telemetry polling lazily when the user opens the Ambient tab
     * or when Aura TV activates the Ambient inactivity screensaver.
     */
    fun ensureStarted(use24HourClock: Boolean = true) {
        if (hasStarted) return
        hasStarted = true
        startClockLoop(use24HourClock)
        refreshAllData()
        startPollingLoop()
        startWallpaperRotation()
    }

    fun setClock24Hour(use24Hour: Boolean) {
        if (hasStarted) {
            startClockLoop(use24Hour)
        }
    }

    private fun updateSettings(transform: (AmbientDeckSettings) -> AmbientDeckSettings) {
        _uiState.update { current ->
            val updated = transform(current.settings)
            preferences.save(updated)
            current.copy(settings = updated)
        }
    }

    private fun startClockLoop(use24Hour: Boolean) {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            val timeFmt = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm", Locale.getDefault())
            val secFmt = SimpleDateFormat(":ss", Locale.getDefault())
            val periodFmt = SimpleDateFormat("a", Locale.getDefault())
            val dateFmt = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
            var ticks = 0
            while (isActive) {
                val now = Date()
                ticks++
                val shiftX = if (_uiState.value.settings.burnInShiftEnabled) ((ticks / 120) % 5 - 2).toFloat() else 0f
                val shiftY = if (_uiState.value.settings.burnInShiftEnabled) (((ticks + 60) / 120) % 5 - 2).toFloat() else 0f
                _uiState.update {
                    it.copy(
                        currentTime = timeFmt.format(now),
                        currentSeconds = secFmt.format(now),
                        currentPeriod = if (use24Hour) "" else periodFmt.format(now),
                        currentDate = dateFmt.format(now),
                        pixelShiftX = shiftX,
                        pixelShiftY = shiftY
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun startWallpaperRotation() {
        wallpaperJob?.cancel()
        wallpaperJob = viewModelScope.launch {
            while (isActive) {
                val interval = _uiState.value.settings.wallpaperIntervalSec.coerceAtLeast(15)
                delay(interval * 1000L)
                nextWallpaper()
            }
        }
    }

    private fun startPollingLoop() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            var elapsed = 0
            while (isActive) {
                delay(10_000L)
                elapsed += 10
                val s = _uiState.value.settings
                if (elapsed % 30 == 0 && s.showCrypto) {
                    val tickers = repository.fetchCryptoTickers()
                    if (tickers.isNotEmpty()) _uiState.update { it.copy(cryptoTickers = tickers) }
                }
                if (elapsed % 30 == 0 && s.showRadar) {
                    val flights = repository.fetchOverheadFlights(s.selectedCity.latitude, s.selectedCity.longitude)
                    if (flights.isNotEmpty()) _uiState.update { it.copy(flights = flights) }
                }
                if (elapsed % 600 == 0 && s.showWeather) {
                    val w = repository.fetchWeather(s.selectedCity.latitude, s.selectedCity.longitude)
                    if (w != null) _uiState.update { it.copy(weather = w) }
                }
                if (elapsed % 30 == 0 && s.showHistory) {
                    nextHistoryItem()
                }
            }
        }
    }

    fun refreshAllData(clearCityData: Boolean = false) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    isRefreshing = true,
                    weatherFailed = false,
                    historyFailed = false,
                    weather = if (clearCityData) null else current.weather,
                    flights = if (clearCityData) emptyList() else current.flights,
                    radarChecked = if (clearCityData) false else current.radarChecked
                )
            }
            val city = _uiState.value.settings.selectedCity
            val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

            // Fetch each free public API independently so fast feeds (Open-Meteo, CoinGecko/Binance)
            // render immediately without waiting on slower endpoints (OpenSky, MuffinLabs).
            coroutineScope {
                launch {
                    val weather = repository.fetchWeather(city.latitude, city.longitude)
                    if (weather != null) {
                        _uiState.update { it.copy(weather = weather, weatherFailed = false, lastUpdatedTime = timeFmt.format(Date())) }
                    } else {
                        _uiState.update { current ->
                            current.copy(weatherFailed = current.weather == null)
                        }
                    }
                }
                launch {
                    val crypto = repository.fetchCryptoTickers()
                    if (crypto.isNotEmpty()) {
                        _uiState.update { it.copy(cryptoTickers = crypto, lastUpdatedTime = timeFmt.format(Date())) }
                    }
                }
                launch {
                    val flights = repository.fetchOverheadFlights(city.latitude, city.longitude)
                    _uiState.update { current ->
                        if (flights.isNotEmpty() || clearCityData) {
                            current.copy(flights = flights, radarChecked = true, lastUpdatedTime = timeFmt.format(Date()))
                        } else {
                            current.copy(radarChecked = true)
                        }
                    }
                }
                launch {
                    val history = repository.fetchTodayInHistory()
                    if (history.isNotEmpty()) {
                        _uiState.update { current ->
                            val safeIdx = current.activeHistoryIndex.coerceIn(0, history.lastIndex)
                            current.copy(historyItems = history, historyFailed = false, activeHistoryIndex = safeIdx)
                        }
                    } else {
                        _uiState.update { current ->
                            current.copy(historyFailed = current.historyItems.isEmpty())
                        }
                    }
                }
            }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun selectCollection(collection: AmbientLandscapeCollection) {
        val list = repository.getCuratedCollection(collection)
        updateSettings { it.copy(landscapeCollection = collection) }
        _uiState.update {
            it.copy(
                wallpapers = list,
                wallpaperIndex = 0,
                currentWallpaper = list.firstOrNull()
            )
        }
        startWallpaperRotation()
    }

    fun nextWallpaper() {
        _uiState.update { current ->
            if (current.wallpapers.isEmpty()) current
            else {
                val next = (current.wallpaperIndex + 1) % current.wallpapers.size
                current.copy(wallpaperIndex = next, currentWallpaper = current.wallpapers[next])
            }
        }
    }

    fun prevWallpaper() {
        _uiState.update { current ->
            if (current.wallpapers.isEmpty()) current
            else {
                val prev = if (current.wallpaperIndex - 1 < 0) current.wallpapers.lastIndex else current.wallpaperIndex - 1
                current.copy(wallpaperIndex = prev, currentWallpaper = current.wallpapers[prev])
            }
        }
    }

    fun selectWallpaperInterval(seconds: Int) {
        updateSettings { it.copy(wallpaperIntervalSec = seconds.coerceIn(15, 600)) }
        startWallpaperRotation()
    }

    fun selectLocation(preset: AmbientLocationPreset) {
        updateSettings { it.copy(selectedCity = preset) }
        refreshAllData(clearCityData = true)
    }

    fun selectLayoutMode(mode: AmbientLayoutMode) {
        updateSettings { it.copy(layoutMode = mode) }
    }

    fun cycleLayoutMode() {
        val next = when (_uiState.value.settings.layoutMode) {
            AmbientLayoutMode.CINEMATIC -> AmbientLayoutMode.GRID
            AmbientLayoutMode.GRID -> AmbientLayoutMode.ZEN
            AmbientLayoutMode.ZEN -> AmbientLayoutMode.CINEMATIC
        }
        selectLayoutMode(next)
    }

    fun toggleWidget(widget: AmbientWidgetToggle) {
        updateSettings { s ->
            when (widget) {
                AmbientWidgetToggle.WEATHER -> s.copy(showWeather = !s.showWeather)
                AmbientWidgetToggle.CRYPTO -> s.copy(showCrypto = !s.showCrypto)
                AmbientWidgetToggle.RADAR -> s.copy(showRadar = !s.showRadar)
                AmbientWidgetToggle.HISTORY -> s.copy(showHistory = !s.showHistory)
                AmbientWidgetToggle.CLOCK -> s.copy(showClock = !s.showClock)
            }
        }
    }

    fun toggleTempUnit() = updateSettings { it.copy(isCelsius = !it.isCelsius) }
    fun toggleSpeedUnit() = updateSettings { it.copy(isMph = !it.isMph) }
    fun toggleAltitudeUnit() = updateSettings { it.copy(isAltitudeFeet = !it.isAltitudeFeet) }
    fun toggleBurnInShift() = updateSettings { it.copy(burnInShiftEnabled = !it.burnInShiftEnabled) }

    fun openArtGallery(open: Boolean) = _uiState.update { it.copy(isArtGalleryOpen = open) }
    fun openSettings(open: Boolean) = _uiState.update { it.copy(isSettingsOpen = open) }
    fun inspectWidget(widget: AmbientInspectWidget?) = _uiState.update { it.copy(inspectedWidget = widget) }

    fun nextHistoryItem() {
        _uiState.update { current ->
            if (current.historyItems.isEmpty()) current
            else current.copy(activeHistoryIndex = (current.activeHistoryIndex + 1) % current.historyItems.size)
        }
    }

    fun prevHistoryItem() {
        _uiState.update { current ->
            if (current.historyItems.isEmpty()) current
            else {
                val prev = if (current.activeHistoryIndex - 1 < 0) current.historyItems.lastIndex else current.activeHistoryIndex - 1
                current.copy(activeHistoryIndex = prev)
            }
        }
    }
}
