package com.soloprono.auratv.core.storage

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HubSettings(
    val mediaCacheCapMb: Int = DEFAULT_CACHE_CAP_MB,
    val showSoloPronoShelf: Boolean = true,
    val ambientScreensaverFallbackEnabled: Boolean = true
) {
    companion object {
        const val DEFAULT_CACHE_CAP_MB = 250
        val ALLOWED_CACHE_CAPS_MB = listOf(50, 150, 250, 500)
    }
}

class HubPreferences(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<HubSettings> = _settings.asStateFlow()

    companion object {
        private const val PREFS_NAME = "aura_hub_preferences"
        private const val KEY_CACHE_CAP_MB = "media_cache_cap_mb"
        private const val KEY_SHOW_SOLOPRONO_SHELF = "show_soloprono_shelf"
        private const val KEY_AMBIENT_SCREENSAVER = "ambient_screensaver_fallback"
    }

    fun load(): HubSettings {
        val cap = prefs.getInt(KEY_CACHE_CAP_MB, HubSettings.DEFAULT_CACHE_CAP_MB).coerceIn(50, 1024)
        return HubSettings(
            mediaCacheCapMb = cap,
            showSoloPronoShelf = prefs.getBoolean(KEY_SHOW_SOLOPRONO_SHELF, true),
            ambientScreensaverFallbackEnabled = prefs.getBoolean(KEY_AMBIENT_SCREENSAVER, true)
        )
    }

    fun setMediaCacheCapMb(capMb: Int) {
        val clamped = capMb.coerceIn(50, 1024)
        prefs.edit().putInt(KEY_CACHE_CAP_MB, clamped).apply()
        _settings.value = _settings.value.copy(mediaCacheCapMb = clamped)
    }

    fun setShowSoloPronoShelf(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_SOLOPRONO_SHELF, show).apply()
        _settings.value = _settings.value.copy(showSoloPronoShelf = show)
    }
}
