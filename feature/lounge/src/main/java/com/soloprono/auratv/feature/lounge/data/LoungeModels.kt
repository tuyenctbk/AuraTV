package com.soloprono.auratv.feature.lounge.data

enum class LoungeStem(
    val id: String,
    val label: String,
    val subtitle: String,
    val defaultVolume: Float
) {
    RAIN("rain", "Midnight Rain", "Gentle rain on a quiet rooftop", 0.55f),
    THUNDER("thunder", "Distant Thunder", "Soft rolling storm in the distance", 0.15f),
    FIREPLACE("fireplace", "Cozy Fireplace", "Warm crackling wood & embers", 0.30f),
    OCEAN("ocean", "Ocean Waves", "Slow calming coastal tide", 0.0f),
    CAFE("cafe", "Cafe Ambience", "Cozy low coffee-shop room tone", 0.20f),
    FOCUS_PAD("focus_pad", "Deep Focus Hum", "Soft calming tone for study & work", 0.25f)
}

data class LoungePreset(
    val id: String,
    val name: String,
    val tagline: String,
    val backdropId: String,
    val stemVolumes: Map<LoungeStem, Float>
)

data class LoungeBackdrop(
    val id: String,
    val title: String,
    val imageUrl: String?,
    val gradientColors: List<Long>,
    val accentHex: Long
)

enum class LoungeTimerMode(val label: String, val focusMinutes: Int, val breakMinutes: Int, val isSleepTimer: Boolean) {
    OFF("Off", 0, 0, false),
    POMODORO_25("Focus 25/5", 25, 5, false),
    POMODORO_50("Deep 50/10", 50, 10, false),
    SLEEP_15("Sleep 15m", 15, 0, true),
    SLEEP_30("Sleep 30m", 30, 0, true),
    SLEEP_60("Sleep 60m", 60, 0, true)
}

object LoungeCatalog {
    val BACKDROPS = listOf(
        LoungeBackdrop(
            id = "offline_midnight_violet",
            title = "Midnight Velvet (Offline)",
            imageUrl = null,
            gradientColors = listOf(0xFF1A1033, 0xFF0A0D1C, 0xFF030408),
            accentHex = 0xFFA78BFA
        ),
        LoungeBackdrop(
            id = "tokyo_rain",
            title = "Rainy Night",
            imageUrl = "https://images.unsplash.com/photo-1515694346937-94d85e41e6f0?auto=format&fit=crop&w=1920&q=80",
            gradientColors = listOf(0xFF181230, 0xFF0B1324, 0xFF05070C),
            accentHex = 0xFF38BDF8
        ),
        LoungeBackdrop(
            id = "cabin_hearth",
            title = "Nordic Cabin Dusk",
            imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1920&q=80",
            gradientColors = listOf(0xFF2B1610, 0xFF120C0E, 0xFF050406),
            accentHex = 0xFFF59E0B
        ),
        LoungeBackdrop(
            id = "ocean_twilight",
            title = "Moonlit Pacific",
            imageUrl = "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1920&q=80",
            gradientColors = listOf(0xFF0A2033, 0xFF071220, 0xFF03060C),
            accentHex = 0xFF34D399
        )
    )

    val PRESETS = listOf(
        LoungePreset(
            id = "tokyo_rain",
            name = "Rainy Tokyo",
            tagline = "Rain + distant thunder + cafe hum",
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
            name = "Cabin Hearth",
            tagline = "Crackling fire + soft rain",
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
            name = "Deep Focus",
            tagline = "Calming focus tone + steady rain",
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
            name = "Midnight Ocean",
            tagline = "Slow coastal surf + gentle wind",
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
            name = "Lo-Fi Study",
            tagline = "Warm room tone + light hearth",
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
