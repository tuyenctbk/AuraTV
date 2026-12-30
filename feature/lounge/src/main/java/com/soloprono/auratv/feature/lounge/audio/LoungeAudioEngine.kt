package com.soloprono.auratv.feature.lounge.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.soloprono.auratv.feature.lounge.data.LoungeStem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Random
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Lightweight, zero-APK-bloat real-time stereo DSP ambient mixer adapted from
 * SoundSlumber's SoundEngine & Deeply's SoundscapeEngine.
 *
 * Synthesizes 6 simultaneous stems on-device so Lo-Fi & Focus Lounge works 100% offline
 * right after install without bundling megabytes of MP3/WAV loops.
 */
class LoungeAudioEngine(
    private val lowRamPowerSave: Boolean = false
) {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val audioLock = Any()
    @Volatile
    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null

    @Volatile
    var isPlaying: Boolean = false
        private set

    @Volatile
    var masterVolume: Float = 0.8f

    @Volatile
    var fadeMultiplier: Float = 1.0f

    private val stemVolumes = ConcurrentHashMap<LoungeStem, Float>()

    init {
        LoungeStem.entries.forEach { stem ->
            stemVolumes[stem] = stem.defaultVolume
        }
    }

    fun setStemVolume(stem: LoungeStem, volume: Float) {
        stemVolumes[stem] = volume.coerceIn(0f, 1f)
    }

    fun getStemVolume(stem: LoungeStem): Float = stemVolumes[stem] ?: 0f

    fun applyPreset(volumes: Map<LoungeStem, Float>) {
        LoungeStem.entries.forEach { stem ->
            stemVolumes[stem] = (volumes[stem] ?: 0f).coerceIn(0f, 1f)
        }
    }

    fun start() = synchronized(audioLock) {
        if (isPlaying) return
        val sampleRate = if (lowRamPowerSave) 22050 else 44100
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) return
        val bufferSize = (minBuf * 2).coerceAtLeast(8192)

        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack = track
            track.play()
            isPlaying = true
            synthJob = scope.launch { runSynthesisLoop(track, sampleRate.toFloat()) }
        } catch (_: Throwable) {
            isPlaying = false
            runCatching { audioTrack?.release() }
            audioTrack = null
        }
    }

    fun stop() = synchronized(audioLock) {
        isPlaying = false
        synthJob?.cancel()
        synthJob = null
        val track = audioTrack
        audioTrack = null
        if (track != null) {
            runCatching { track.pause() }
            runCatching { track.flush() }
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun release() {
        stop()
        scope.cancel()
    }

    private suspend fun runSynthesisLoop(track: AudioTrack, sampleRate: Float) = withContext(Dispatchers.Default) {
        val frames = 1024
        val pcm = ShortArray(frames * 2) // Stereo interleaved
        val random = Random()
        var startRamp = 0f
        val rampStep = 1f / (sampleRate * 0.045f).coerceAtLeast(1f) // 45ms click-free fade-in

        // Filter states
        var brownLast = 0f
        var b0 = 0f; var b1 = 0f; var b2 = 0f; var b3 = 0f; var b4 = 0f; var b5 = 0f; var b6 = 0f
        var rainDropEnv = 0f
        var thunderPhase = 0f
        var thunderBurst = 0f
        var thunderLp = 0f
        var oceanPhase = 0f
        var oceanLp = 0f
        var cafePhase = 0f
        var focusLeftPhase = 0.0
        var focusRightPhase = 0.0
        var sampleIndex = 0L

        val twoPi = 2.0 * Math.PI
        val carrierHz = 216.0
        val beatHz = 40.0 // 40Hz Gamma Focus

        while (isPlaying && isActive) {
            val vRain = stemVolumes[LoungeStem.RAIN] ?: 0f
            val vThunder = stemVolumes[LoungeStem.THUNDER] ?: 0f
            val vFire = stemVolumes[LoungeStem.FIREPLACE] ?: 0f
            val vOcean = stemVolumes[LoungeStem.OCEAN] ?: 0f
            val vCafe = stemVolumes[LoungeStem.CAFE] ?: 0f
            val vFocus = stemVolumes[LoungeStem.FOCUS_PAD] ?: 0f

            val sum = vRain + vThunder + vFire + vOcean + vCafe + vFocus
            val agc = if (sum > 1.0f) 1.0f / sqrt(1.0f + 0.55f * (sum - 1.0f)) else 1.0f
            val gain = (masterVolume * fadeMultiplier * agc).coerceIn(0f, 1f)

            for (i in 0 until frames) {
                sampleIndex++
                val white = random.nextFloat() * 2f - 1f
                var mono = 0f

                // Pink filter shared by Rain
                val pink: Float
                if (vRain > 0.001f) {
                    b0 = 0.99886f * b0 + white * 0.0555179f
                    b1 = 0.99332f * b1 + white * 0.0750759f
                    b2 = 0.96900f * b2 + white * 0.1538520f
                    b3 = 0.86650f * b3 + white * 0.3104856f
                    b4 = 0.55000f * b4 + white * 0.5329522f
                    b5 = -0.7616f * b5 - white * 0.0168980f
                    pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362f) * 0.11f
                    b6 = white * 0.115926f

                    if (random.nextFloat() < 0.00055f) rainDropEnv = 1.0f
                    rainDropEnv *= 0.998f
                    mono += (pink * 0.72f + white * rainDropEnv * 0.35f) * vRain
                }

                // Distant soft thunder
                if (vThunder > 0.001f) {
                    thunderPhase += 1f / sampleRate
                    if (thunderPhase > 13f) {
                        thunderPhase = 0f
                        if (random.nextFloat() < 0.72f) thunderBurst = 1.0f
                    }
                    thunderBurst *= 0.99991f
                    thunderLp += 0.014f * (white * thunderBurst - thunderLp)
                    val rumble = sin(twoPi * 44.0 * sampleIndex / sampleRate).toFloat() * 0.18f
                    mono += (thunderLp * 2.8f + rumble * thunderBurst) * vThunder
                }

                // Warm fireplace crackle
                if (vFire > 0.001f) {
                    var crackle = 0f
                    if (random.nextFloat() < 0.00075f) crackle = random.nextFloat() * 0.75f + 0.2f
                    brownLast = (brownLast + 0.02f * white) / 1.02f
                    mono += (brownLast * 1.4f + crackle * 0.85f) * vFire
                }

                // Coastal ocean waves
                if (vOcean > 0.001f) {
                    oceanPhase += 0.095f / sampleRate
                    val surf = (0.5f + 0.5f * sin(twoPi * oceanPhase).toFloat())
                    val mod = surf * surf
                    oceanLp += (0.01f + 0.03f * mod) * (white - oceanLp)
                    mono += oceanLp * mod * 2.4f * vOcean
                }

                // Warm coffee shop room tone
                if (vCafe > 0.001f) {
                    cafePhase += 1f / sampleRate
                    val d1 = sin(twoPi * 110.0 * cafePhase).toFloat() * 0.11f
                    val d2 = sin(twoPi * 164.8 * cafePhase).toFloat() * 0.07f
                    val murmur = (random.nextFloat() * 0.08f - 0.04f)
                    mono += (d1 + d2 + murmur) * vCafe
                }

                var left = mono
                var right = mono

                // Stereo 40Hz Binaural Focus Pad
                if (vFocus > 0.001f) {
                    left += (sin(focusLeftPhase) * 0.22 * vFocus).toFloat()
                    right += (sin(focusRightPhase) * 0.22 * vFocus).toFloat()
                    focusLeftPhase += (twoPi * carrierHz) / sampleRate
                    focusRightPhase += (twoPi * (carrierHz + beatHz)) / sampleRate
                    if (focusLeftPhase > twoPi) focusLeftPhase -= twoPi
                    if (focusRightPhase > twoPi) focusRightPhase -= twoPi
                }

                if (startRamp < 1f) {
                    startRamp = (startRamp + rampStep).coerceAtMost(1f)
                }
                val lScaled = left * gain * startRamp
                val rScaled = right * gain * startRamp
                val lOut = (lScaled / (1f + abs(lScaled) * 0.45f)).coerceIn(-0.98f, 0.98f)
                val rOut = (rScaled / (1f + abs(rScaled) * 0.45f)).coerceIn(-0.98f, 0.98f)

                pcm[i * 2] = (lOut * 32767f).toInt().toShort()
                pcm[i * 2 + 1] = (rOut * 32767f).toInt().toShort()
            }

            if (!isPlaying || audioTrack !== track) break
            try {
                val written = track.write(pcm, 0, pcm.size)
                if (written < 0) break
            } catch (_: Throwable) {
                break
            }
        }
    }
}
