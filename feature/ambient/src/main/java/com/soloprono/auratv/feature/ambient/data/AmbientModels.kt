package com.soloprono.auratv.feature.ambient.data

import androidx.annotation.StringRes
import com.soloprono.auratv.feature.ambient.R
import java.util.TimeZone
import kotlin.math.abs

enum class AmbientLayoutMode(@StringRes val titleRes: Int) {
    CINEMATIC(R.string.ambient_layout_cinematic),
    GRID(R.string.ambient_layout_grid),
    ZEN(R.string.ambient_layout_zen)
}

enum class AmbientLandscapeCollection(@StringRes val titleRes: Int) {
    OFFLINE_STARTER(R.string.ambient_col_starter),
    MOUNTAINS(R.string.ambient_col_mountains),
    COASTAL(R.string.ambient_col_coastal),
    FOREST(R.string.ambient_col_forest),
    NORDIC_AURORA(R.string.ambient_col_aurora),
    DESERT_CANYONS(R.string.ambient_col_desert),
    LAKES(R.string.ambient_col_lakes),
    GOLDEN_HOUR(R.string.ambient_col_golden),
    AERIAL(R.string.ambient_col_aerial)
}

data class AmbientLocationPreset(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

object AmbientDefaultLocations {
    val NEW_YORK = AmbientLocationPreset("nyc", "New York", "USA", 40.7128, -74.0060)
    val LONDON = AmbientLocationPreset("lon", "London", "UK", 51.5074, -0.1278)
    val TOKYO = AmbientLocationPreset("tyo", "Tokyo", "Japan", 35.6762, 139.6503)
    val PARIS = AmbientLocationPreset("par", "Paris", "France", 48.8566, 2.3522)
    val SAN_FRANCISCO = AmbientLocationPreset("sfo", "San Francisco", "USA", 37.7749, -122.4194)
    val SINGAPORE = AmbientLocationPreset("sin", "Singapore", "SG", 1.3521, 103.8198)
    val SYDNEY = AmbientLocationPreset("syd", "Sydney", "Australia", -33.8688, 151.2093)
    val BERLIN = AmbientLocationPreset("ber", "Berlin", "Germany", 52.5200, 13.4050)
    val HO_CHI_MINH = AmbientLocationPreset("sgn", "Ho Chi Minh", "Vietnam", 10.8231, 106.6297)

    val ALL = listOf(NEW_YORK, LONDON, TOKYO, PARIS, SAN_FRANCISCO, SINGAPORE, SYDNEY, BERLIN, HO_CHI_MINH)

    fun defaultForTimeZone(timeZone: TimeZone = TimeZone.getDefault()): AmbientLocationPreset {
        val tzId = timeZone.id
        return when {
            tzId.contains("Ho_Chi_Minh", ignoreCase = true) || tzId.contains("Saigon", ignoreCase = true) -> HO_CHI_MINH
            tzId.contains("Tokyo", ignoreCase = true) -> TOKYO
            tzId.contains("Singapore", ignoreCase = true) -> SINGAPORE
            tzId.contains("Sydney", ignoreCase = true) || tzId.startsWith("Australia/", ignoreCase = true) -> SYDNEY
            tzId.contains("London", ignoreCase = true) -> LONDON
            tzId.contains("Paris", ignoreCase = true) -> PARIS
            tzId.contains("Berlin", ignoreCase = true) -> BERLIN
            tzId.contains("Los_Angeles", ignoreCase = true) || tzId.contains("Pacific", ignoreCase = true) -> SAN_FRANCISCO
            tzId.contains("New_York", ignoreCase = true) -> NEW_YORK
            else -> {
                val approxLon = (timeZone.rawOffset / 3_600_000.0) * 15.0
                ALL.minByOrNull { abs(it.longitude - approxLon) } ?: LONDON
            }
        }
    }
}

data class AmbientDayForecast(
    val isToday: Boolean = false,
    val dayName: String = "",
    val weatherCode: Int = 0,
    val maxTemp: Double = 0.0,
    val minTemp: Double = 0.0
)

data class AmbientWeatherData(
    val currentTemp: Double,
    val apparentTemp: Double,
    val humidity: Int,
    val windSpeed: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val aqiUs: Int = 0,
    val aqiEu: Int = 0,
    val pm25: Double = 0.0,
    val pm10: Double = 0.0,
    val dailyMax: Double = 0.0,
    val dailyMin: Double = 0.0,
    val forecastDays: List<AmbientDayForecast> = emptyList()
)

data class AmbientCryptoTicker(
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val changePercent24h: Double,
    val high24h: Double,
    val low24h: Double,
    val sparkline: List<Float> = emptyList()
)

data class AmbientFlightState(
    val icao24: String,
    val callsign: String,
    val originCountry: String,
    val altitudeMeters: Double,
    val altitudeFeet: Double,
    val velocityKmh: Double,
    val velocityKnots: Double,
    val headingDegrees: Double,
    val latitude: Double,
    val longitude: Double,
    val verticalRate: Double
)

data class AmbientHistoryItem(
    val year: String,
    val text: String,
    val isBirth: Boolean = false
)

/**
 * Supports both built-in procedural offline starter artworks (zero APK bloat, instant offline display)
 * and streamed high-res artworks cached locally under the user's 250 MB cap.
 */
data class AmbientWallpaperItem(
    val id: String,
    val title: String,
    val collection: AmbientLandscapeCollection,
    val imageUrl: String?,
    val author: String,
    val offlineGradientColors: List<Long> = emptyList()
) {
    val isOfflineStarter: Boolean get() = imageUrl.isNullOrBlank()
}

data class AmbientDeckSettings(
    val layoutMode: AmbientLayoutMode = AmbientLayoutMode.CINEMATIC,
    val selectedCity: AmbientLocationPreset = AmbientDefaultLocations.defaultForTimeZone(),
    val isCelsius: Boolean = true,
    val isMph: Boolean = false,
    val isAltitudeFeet: Boolean = true,
    val showWeather: Boolean = true,
    val showCrypto: Boolean = false,
    val showRadar: Boolean = true,
    val showHistory: Boolean = true,
    val showClock: Boolean = true,
    val landscapeCollection: AmbientLandscapeCollection = AmbientLandscapeCollection.MOUNTAINS,
    val wallpaperIntervalSec: Int = 60,
    val burnInShiftEnabled: Boolean = true
)

@StringRes
fun ambientWeatherConditionRes(weatherCode: Int): Int {
    return when (weatherCode) {
        0 -> R.string.ambient_weather_clear
        1 -> R.string.ambient_weather_mainly_clear
        2 -> R.string.ambient_weather_partly_cloudy
        3 -> R.string.ambient_weather_overcast
        45, 48 -> R.string.ambient_weather_foggy
        51, 53, 55 -> R.string.ambient_weather_drizzle
        61, 63, 65 -> R.string.ambient_weather_rain
        71, 73, 75, 77, 85, 86 -> R.string.ambient_weather_snow
        80, 81, 82 -> R.string.ambient_weather_showers
        95, 96, 99 -> R.string.ambient_weather_storm
        else -> R.string.ambient_weather_partly_cloudy
    }
}
