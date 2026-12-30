package com.soloprono.auratv.feature.lounge

import com.soloprono.auratv.feature.lounge.audio.LoungeAudioEngine
import com.soloprono.auratv.feature.lounge.data.LoungeCatalog
import com.soloprono.auratv.feature.lounge.data.LoungeStem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoungeAudioEngineTest {

    @Test
    fun `audio engine clamps stem volumes and applies curated presets`() {
        val engine = LoungeAudioEngine(lowRamPowerSave = true)
        engine.setStemVolume(LoungeStem.RAIN, 1.8f)
        assertEquals(1.0f, engine.getStemVolume(LoungeStem.RAIN), 0.001f)
        engine.setStemVolume(LoungeStem.RAIN, -0.5f)
        assertEquals(0.0f, engine.getStemVolume(LoungeStem.RAIN), 0.001f)

        val tokyo = LoungeCatalog.PRESETS.first { it.id == "tokyo_rain" }
        engine.applyPreset(tokyo.stemVolumes)
        assertEquals(0.65f, engine.getStemVolume(LoungeStem.RAIN), 0.001f)
        assertTrue(LoungeCatalog.BACKDROPS.any { it.imageUrl == null })
        engine.release()
    }
}
