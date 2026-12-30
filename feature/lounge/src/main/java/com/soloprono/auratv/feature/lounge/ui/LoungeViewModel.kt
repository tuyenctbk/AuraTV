package com.soloprono.auratv.feature.lounge.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soloprono.auratv.core.network.AssetCacheManager
import com.soloprono.auratv.feature.lounge.audio.LoungeAudioEngine
import com.soloprono.auratv.feature.lounge.data.LoungeBackdrop
import com.soloprono.auratv.feature.lounge.data.LoungeCatalog
import com.soloprono.auratv.feature.lounge.data.LoungePreset
import com.soloprono.auratv.feature.lounge.data.LoungeStem
import com.soloprono.auratv.feature.lounge.data.LoungeTimerMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LoungeUiState(
    val isPlaying: Boolean = false,
    val isOledBlackoutActive: Boolean = false,
    val activePresetId: String = LoungeCatalog.PRESETS.first().id,
    val activeBackdrop: LoungeBackdrop = LoungeCatalog.BACKDROPS.first(),
    val masterVolume: Float = 0.8f,
    val stemVolumes: Map<LoungeStem, Float> = LoungeCatalog.PRESETS.first().stemVolumes,
    val timerMode: LoungeTimerMode = LoungeTimerMode.OFF,
    val timerRemainingSeconds: Int = 0,
    val isBreakPhase: Boolean = false
)

class LoungeViewModel(application: Application) : AndroidViewModel(application) {

    private val isLowRam = AssetCacheManager(application).isLowRamDevice()
    private val audioEngine = LoungeAudioEngine(lowRamPowerSave = isLowRam)

    private val _uiState = MutableStateFlow(LoungeUiState())
    val uiState: StateFlow<LoungeUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        val defaultPreset = LoungeCatalog.PRESETS.first()
        audioEngine.applyPreset(defaultPreset.stemVolumes)
        val initialBackdrop = LoungeCatalog.BACKDROPS.firstOrNull { it.id == defaultPreset.backdropId }
            ?: LoungeCatalog.BACKDROPS.first()
        _uiState.update { it.copy(activeBackdrop = initialBackdrop) }
    }

    fun togglePlayback() {
        if (_uiState.value.isPlaying) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        audioEngine.fadeMultiplier = 1.0f
        audioEngine.masterVolume = _uiState.value.masterVolume
        audioEngine.start()
        _uiState.update { it.copy(isPlaying = true) }
    }

    fun pausePlayback() {
        audioEngine.stop()
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun selectPreset(preset: LoungePreset) {
        audioEngine.applyPreset(preset.stemVolumes)
        val backdrop = LoungeCatalog.BACKDROPS.firstOrNull { it.id == preset.backdropId }
            ?: _uiState.value.activeBackdrop
        _uiState.update {
            it.copy(
                activePresetId = preset.id,
                stemVolumes = preset.stemVolumes,
                activeBackdrop = backdrop
            )
        }
        if (!_uiState.value.isPlaying) {
            startPlayback()
        }
    }

    fun selectBackdrop(backdrop: LoungeBackdrop) {
        _uiState.update { it.copy(activeBackdrop = backdrop) }
    }

    fun adjustStemVolume(stem: LoungeStem, delta: Float) {
        val current = _uiState.value.stemVolumes[stem] ?: 0f
        setStemVolume(stem, current + delta)
    }

    fun setStemVolume(stem: LoungeStem, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        audioEngine.setStemVolume(stem, clamped)
        _uiState.update { state ->
            state.copy(
                activePresetId = "custom",
                stemVolumes = state.stemVolumes.toMutableMap().apply { put(stem, clamped) }
            )
        }
    }

    fun adjustMasterVolume(delta: Float) {
        val clamped = (_uiState.value.masterVolume + delta).coerceIn(0.1f, 1f)
        audioEngine.masterVolume = clamped
        _uiState.update { it.copy(masterVolume = clamped) }
    }

    fun selectTimerMode(mode: LoungeTimerMode) {
        timerJob?.cancel()
        timerJob = null
        audioEngine.fadeMultiplier = 1.0f

        if (mode == LoungeTimerMode.OFF) {
            _uiState.update { it.copy(timerMode = mode, timerRemainingSeconds = 0, isBreakPhase = false) }
            return
        }

        val initialSec = mode.focusMinutes * 60
        _uiState.update { it.copy(timerMode = mode, timerRemainingSeconds = initialSec, isBreakPhase = false) }
        if (!_uiState.value.isPlaying) {
            startPlayback()
        }

        timerJob = viewModelScope.launch {
            var remaining = initialSec
            var inBreak = false
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                // Gentle 15-second fade-out for sleep timers
                if (mode.isSleepTimer && remaining in 1..15) {
                    audioEngine.fadeMultiplier = remaining / 15f
                }
                _uiState.update { it.copy(timerRemainingSeconds = remaining, isBreakPhase = inBreak) }

                if (remaining == 0) {
                    if (mode.isSleepTimer) {
                        pausePlayback()
                        audioEngine.fadeMultiplier = 1.0f
                        _uiState.update { it.copy(timerMode = LoungeTimerMode.OFF, isOledBlackoutActive = true) }
                        break
                    } else {
                        // Switch Pomodoro focus <-> break seamlessly
                        inBreak = !inBreak
                        remaining = (if (inBreak) mode.breakMinutes else mode.focusMinutes) * 60
                        _uiState.update { it.copy(timerRemainingSeconds = remaining, isBreakPhase = inBreak) }
                    }
                }
            }
        }
    }

    fun setOledBlackout(active: Boolean) {
        if (active && !_uiState.value.isPlaying) {
            startPlayback()
        }
        _uiState.update { it.copy(isOledBlackoutActive = active) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        audioEngine.release()
    }
}
