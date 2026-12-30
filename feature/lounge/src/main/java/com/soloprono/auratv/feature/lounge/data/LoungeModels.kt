package com.soloprono.auratv.feature.lounge.data

import androidx.annotation.StringRes
import com.soloprono.auratv.feature.lounge.R

enum class LoungeStem(
    val id: String,
    @StringRes val labelRes: Int,
    @StringRes val subtitleRes: Int,
    val defaultVolume: Float
) {
    RAIN("rain", R.string.lounge_stem_rain, R.string.lounge_stem_rain_sub, 0.55f),
    THUNDER("thunder", R.string.lounge_stem_thunder, R.string.lounge_stem_thunder_sub, 0.15f),
    FIREPLACE("fireplace", R.string.lounge_stem_fire, R.string.lounge_stem_fire_sub, 0.30f),
    OCEAN("ocean", R.string.lounge_stem_ocean, R.string.lounge_stem_ocean_sub, 0.0f),
    CAFE("cafe", R.string.lounge_stem_cafe, R.string.lounge_stem_cafe_sub, 0.20f),
    FOCUS_PAD("focus_pad", R.string.lounge_stem_focus, R.string.lounge_stem_focus_sub, 0.25f)
}

data class LoungePreset(
    val id: String,
    @StringRes val nameRes: Int,
    val backdropId: String,
    val stemVolumes: Map<LoungeStem, Float>
)

data class LoungeBackdrop(
    val id: String,
    @StringRes val titleRes: Int,
    val imageUrl: String?,
    val gradientColors: List<Long>,
    val accentHex: Long
)

enum class LoungeTimerMode(
    @StringRes val labelRes: Int,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val isSleepTimer: Boolean
) {
    OFF(R.string.lounge_timer_off, 0, 0, false),
    POMODORO_25(R.string.lounge_timer_focus25, 25, 5, false),
    POMODORO_50(R.string.lounge_timer_deep50, 50, 10, false),
    SLEEP_15(R.string.lounge_timer_sleep15, 15, 0, true),
    SLEEP_30(R.string.lounge_timer_sleep30, 30, 0, true),
    SLEEP_60(R.string.lounge_timer_sleep60, 60, 0, true)
}

object LoungeCatalog {
    val BACKDROPS = listOf(
        LoungeBackdrop(
            id = "offline_midnight_violet",
            titleRes = R.string.lounge_bg_velvet,
            imageUrl = null,
            gradientColors = listOf(0xFF1A1033, 0xFF0A0D1C, 0xFF030408),
            accentHex = 0xFFA78BFA
        ),
        LoungeBackdrop(
            id = "tokyo_rain",
            titleRes = R.string.lounge_bg_rain,
            imageUrl = "https://images.unsplash.com/photo-1515694346937-94d85e41e6f0?auto=format&fit=crop&w=1920&q=80",
            gradientColors = listOf(0xFF181230, 0xFF0B1324, 0xFF05070C),
            accentHex = 0xFF38BDF8
        ),
        LoungeBackdrop(
            id = "cabin_hearth",
            titleRes = R.string.lounge_bg_cabin,
            imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1920&q=80",
            gradientColors = listOf(0xFF2B1610, 0xFF120C0E, 0xFF050406),
            accentHex = 0xFFF59E0B
        ),
        LoungeBackdrop(
            id = "ocean_twilight",
            titleRes = R.string.lounge_bg_ocean,
            imageUrl = "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1920&q=80",
            gradientColors = listOf(0xFF0A2033, 0xFF071220, 0xFF03060C),
            accentHex = 0xFF34D399
        )
    )

    val PRESETS = listOf(
        LoungePreset(
            id = "tokyo_rain",
            nameRes = R.string.lounge_preset_tokyo,
            backdropId = "tokyo_rain",
            stemVolumes = mapOf(
                LoungeStem.RAIN to 0.65f,
                LoungeStem.THUNDER to 0.25f,
                LoungeStem.FIREPLACE to 0.0f,
                LoungeStem.OCEAN to 0.0f,
                LoungeStem.CAFE to 0.35f,
                LoungeStem.FOCUS_PAD to 0.15f
            )
        ),
        LoungePreset(
            id = "cabin_fire",
            nameRes = R.string.lounge_preset_cabin,
            backdropId = "cabin_hearth",
            stemVolumes = mapOf(
                LoungeStem.RAIN to 0.30f,
                LoungeStem.THUNDER to 0.10f,
                LoungeStem.FIREPLACE to 0.75f,
                LoungeStem.OCEAN to 0.0f,
                LoungeStem.CAFE to 0.0f,
                LoungeStem.FOCUS_PAD to 0.10f
            )
        ),
        LoungePreset(
            id = "deep_work",
            nameRes = R.string.lounge_preset_focus,
            backdropId = "offline_midnight_violet",
            stemVolumes = mapOf(
                LoungeStem.RAIN to 0.40f,
                LoungeStem.THUNDER to 0.0f,
                LoungeStem.FIREPLACE to 0.0f,
                LoungeStem.OCEAN to 0.0f,
                LoungeStem.CAFE to 0.15f,
                LoungeStem.FOCUS_PAD to 0.65f
            )
        ),
        LoungePreset(
            id = "midnight_ocean",
            nameRes = R.string.lounge_preset_ocean,
            backdropId = "ocean_twilight",
            stemVolumes = mapOf(
                LoungeStem.RAIN to 0.15f,
                LoungeStem.THUNDER to 0.0f,
                LoungeStem.FIREPLACE to 0.0f,
                LoungeStem.OCEAN to 0.80f,
                LoungeStem.CAFE to 0.0f,
                LoungeStem.FOCUS_PAD to 0.10f
            )
        ),
        LoungePreset(
            id = "study_cafe",
            nameRes = R.string.lounge_preset_study,
            backdropId = "offline_midnight_violet",
            stemVolumes = mapOf(
                LoungeStem.RAIN to 0.25f,
                LoungeStem.THUNDER to 0.0f,
                LoungeStem.FIREPLACE to 0.35f,
                LoungeStem.OCEAN to 0.0f,
                LoungeStem.CAFE to 0.60f,
                LoungeStem.FOCUS_PAD to 0.30f
            )
        )
    )
}
