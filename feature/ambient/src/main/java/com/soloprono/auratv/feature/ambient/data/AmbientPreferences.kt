package com.soloprono.auratv.feature.ambient.data

import android.content.Context

class AmbientPreferences(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("aura_ambient_deck_prefs", Context.MODE_PRIVATE)

    fun load(): AmbientDeckSettings {
        val defaults = AmbientDeckSettings()
        if (!prefs.contains("layout_mode")) return defaults

        val layoutMode = prefs.getString("layout_mode", defaults.layoutMode.name)
            ?.let { runCatching { AmbientLayoutMode.valueOf(it) }.getOrNull() }
            ?: defaults.layoutMode

        val cityId = prefs.getString("city_id", defaults.selectedCity.id) ?: defaults.selectedCity.id
        val selectedCity = AmbientDefaultLocations.ALL.firstOrNull { it.id == cityId } ?: defaults.selectedCity

        val collection = prefs.getString("landscape_collection", defaults.landscapeCollection.name)
            ?.let { runCatching { AmbientLandscapeCollection.valueOf(it) }.getOrNull() }
            ?: defaults.landscapeCollection

        return AmbientDeckSettings(
            layoutMode = layoutMode,
            selectedCity = selectedCity,
            isCelsius = prefs.getBoolean("is_celsius", defaults.isCelsius),
            isMph = prefs.getBoolean("is_mph", defaults.isMph),
            isAltitudeFeet = prefs.getBoolean("is_alt_feet", defaults.isAltitudeFeet),
            showWeather = prefs.getBoolean("show_weather", defaults.showWeather),
            showCrypto = prefs.getBoolean("show_crypto", defaults.showCrypto),
            showRadar = prefs.getBoolean("show_radar", defaults.showRadar),
            showHistory = prefs.getBoolean("show_history", defaults.showHistory),
            showClock = prefs.getBoolean("show_clock", defaults.showClock),
            landscapeCollection = collection,
            wallpaperIntervalSec = prefs.getInt("wallpaper_interval_sec", defaults.wallpaperIntervalSec).coerceIn(15, 600),
            burnInShiftEnabled = prefs.getBoolean("burn_in_shift", defaults.burnInShiftEnabled)
        )
    }

    fun save(settings: AmbientDeckSettings) {
        prefs.edit()
            .putString("layout_mode", settings.layoutMode.name)
            .putString("city_id", settings.selectedCity.id)
            .putBoolean("is_celsius", settings.isCelsius)
            .putBoolean("is_mph", settings.isMph)
            .putBoolean("is_alt_feet", settings.isAltitudeFeet)
            .putBoolean("show_weather", settings.showWeather)
            .putBoolean("show_crypto", settings.showCrypto)
            .putBoolean("show_radar", settings.showRadar)
            .putBoolean("show_history", settings.showHistory)
            .putBoolean("show_clock", settings.showClock)
            .putString("landscape_collection", settings.landscapeCollection.name)
            .putInt("wallpaper_interval_sec", settings.wallpaperIntervalSec)
            .putBoolean("burn_in_shift", settings.burnInShiftEnabled)
            .apply()
    }
}
