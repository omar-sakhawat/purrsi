package com.purrsi.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.mutableStateOf
import com.purrsi.data.AmbientSoundscape
import com.purrsi.ui.skin.DexSkin
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural Focus & Theme Soundscape Synthesizer.
 * Generates seamless Soft Rain, Brown Noise, Night Zen, Hearth Fire, Ocean Surf, and Cyber Hum
 * directly in DSP PCM16 at 22.05 kHz with zero asset bloat and a unified single-pass DSP kernel.
 */
object FocusSoundscapeEngine {

    private const val SAMPLE_RATE = 22050
    private const val CHUNK_SAMPLES = 2048

    val activeSoundscape = mutableStateOf(AmbientSoundscape.OFF)

    @Volatile
    private var targetMode: AmbientSoundscape = AmbientSoundscape.OFF

    @Volatile
    private var workerThread: Thread? = null

    fun recommendedForSkin(skin: DexSkin): AmbientSoundscape = when (skin) {
        DexSkin.EMBER -> AmbientSoundscape.HEARTH_CRACKLE
        DexSkin.OCEAN -> AmbientSoundscape.OCEAN_SURF
        DexSkin.CYBER, DexSkin.HOLO, DexSkin.SYNTHWAVE, DexSkin.MATRIX, DexSkin.ARCADE -> AmbientSoundscape.SYNTH_HUM
        DexSkin.SAKURA, DexSkin.GLASS -> AmbientSoundscape.SOFT_RAIN
        DexSkin.NOIR, DexSkin.GOLD -> AmbientSoundscape.NIGHT_ZEN
        DexSkin.NOTHING, DexSkin.BRUTAL -> AmbientSoundscape.BROWN_NOISE
    }

    @Synchronized
    fun setSoundscape(mode: AmbientSoundscape) {
        targetMode = mode
        activeSoundscape.value = mode
        if (mode == AmbientSoundscape.OFF) {
            workerThread?.interrupt()
            workerThread = null
            return
        }
        val existing = workerThread
        if (existing != null && existing.isAlive) {
            return
        }
        val thread = Thread({ runSynthesisLoop() }, "DexSoundscapeDSP").apply {
            isDaemon = true
            start()
        }
        workerThread = thread
    }

    @Synchronized
    fun stop() {
        setSoundscape(AmbientSoundscape.OFF)
    }

    val isPlaying: Boolean
        get() = targetMode != AmbientSoundscape.OFF

    fun fillBufferForTest(pcm: ShortArray, mode: AmbientSoundscape) {
        val state = DspKernelState()
        val rng = Random(42L)
        for (i in pcm.indices) {
            val sampleFloat = state.nextSample(mode, rng)
            pcm[i] = (sampleFloat * 32767f).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private class DspKernelState {
        private var brownState = 0f
        private var pinkB0 = 0f
        private var pinkB1 = 0f
        private var pinkB2 = 0f
        private var transientEnv = 0f
        private var phase1 = 0.0
        private var phase2 = 0.0
        private var phase3 = 0.0
        private var lfoPhase = 0.0

        fun nextSample(mode: AmbientSoundscape, rng: Random): Float {
            val white = rng.nextFloat() * 2f - 1f
            return when (mode) {
                AmbientSoundscape.BROWN_NOISE -> {
                    brownState = (brownState + 0.024f * white) / 1.024f
                    (brownState * 3.1f).coerceIn(-0.9f, 0.9f) * 0.30f
                }

                AmbientSoundscape.SOFT_RAIN -> {
                    val pink = stepPinkNoise(white)
                    if (rng.nextFloat() < 0.0014f) transientEnv = 0.18f + rng.nextFloat() * 0.14f
                    transientEnv *= 0.988f
                    (pink + white * transientEnv).coerceIn(-0.9f, 0.9f) * 0.34f
                }

                AmbientSoundscape.NIGHT_ZEN -> {
                    phase1 = (phase1 + 2.0 * PI * 110.0 / SAMPLE_RATE) % (2.0 * PI)
                    phase2 = (phase2 + 2.0 * PI * 164.81 / SAMPLE_RATE) % (2.0 * PI)
                    phase3 = (phase3 + 2.0 * PI * 220.0 / SAMPLE_RATE) % (2.0 * PI)
                    lfoPhase = (lfoPhase + 2.0 * PI * 0.14 / SAMPLE_RATE) % (2.0 * PI)
                    val breath = (0.72 + 0.28 * sin(lfoPhase)).toFloat()
                    brownState = (brownState + 0.015f * white) / 1.015f
                    val chord = (0.50 * sin(phase1) + 0.30 * sin(phase2) + 0.20 * sin(phase3)).toFloat()
                    (chord * 0.14f * breath + brownState * 0.16f).coerceIn(-0.9f, 0.9f)
                }

                AmbientSoundscape.HEARTH_CRACKLE -> {
                    brownState = (brownState + 0.028f * white) / 1.028f
                    if (rng.nextFloat() < 0.0018f) transientEnv = 0.34f + rng.nextFloat() * 0.28f
                    transientEnv *= 0.945f
                    val pop = if (transientEnv > 0.02f) white * transientEnv else 0f
                    (brownState * 1.9f * 0.22f + pop * 0.38f).coerceIn(-0.9f, 0.9f)
                }

                AmbientSoundscape.OCEAN_SURF -> {
                    val pink = stepPinkNoise(white)
                    lfoPhase = (lfoPhase + 2.0 * PI * 0.11 / SAMPLE_RATE) % (2.0 * PI)
                    val swell = (0.36 + 0.64 * (0.5 + 0.5 * sin(lfoPhase))).toFloat()
                    brownState = (brownState + 0.018f * white) / 1.018f
                    ((pink * 1.25f + brownState * 0.45f) * swell * 0.36f).coerceIn(-0.9f, 0.9f)
                }

                AmbientSoundscape.SYNTH_HUM -> {
                    phase1 = (phase1 + 2.0 * PI * 65.41 / SAMPLE_RATE) % (2.0 * PI)
                    phase2 = (phase2 + 2.0 * PI * 98.00 / SAMPLE_RATE) % (2.0 * PI)
                    phase3 = (phase3 + 2.0 * PI * 130.81 / SAMPLE_RATE) % (2.0 * PI)
                    lfoPhase = (lfoPhase + 2.0 * PI * 0.09 / SAMPLE_RATE) % (2.0 * PI)
                    val shimmer = (0.78 + 0.22 * sin(lfoPhase)).toFloat()
                    brownState = (brownState + 0.012f * white) / 1.012f
                    val pad = (0.55 * sin(phase1) + 0.28 * sin(phase2) + 0.17 * sin(phase3)).toFloat()
                    (pad * 0.15f * shimmer + brownState * 0.12f).coerceIn(-0.9f, 0.9f)
                }

                AmbientSoundscape.OFF -> 0f
            }
        }

        private fun stepPinkNoise(white: Float): Float {
            pinkB0 = 0.99765f * pinkB0 + white * 0.0990460f
            pinkB1 = 0.96300f * pinkB1 + white * 0.2965164f
            pinkB2 = 0.57000f * pinkB2 + white * 1.0526913f
            return (pinkB0 + pinkB1 + pinkB2 + white * 0.1848f) * 0.09f
        }
    }

    private fun runSynthesisLoop() {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(CHUNK_SAMPLES * 2)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            track.play()

            val pcm = ShortArray(CHUNK_SAMPLES)
            val state = DspKernelState()
            var fadeGain = 0f
            val rng = Random(System.nanoTime())

            while (!Thread.currentThread().isInterrupted) {
                val mode = targetMode
                if (mode == AmbientSoundscape.OFF) break

                for (i in 0 until CHUNK_SAMPLES) {
                    if (fadeGain < 1f) fadeGain = (fadeGain + 0.00008f).coerceAtMost(1f)
                    val sampleFloat = state.nextSample(mode, rng)
                    pcm[i] = (sampleFloat * fadeGain * 32767f).toInt().coerceIn(-32767, 32767).toShort()
                }

                val written = track.write(pcm, 0, CHUNK_SAMPLES)
                if (written < 0) break
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (_: Throwable) {
            // Safe fallback on headless JVM / restricted audio devices
        } finally {
            runCatching {
                track?.pause()
                track?.flush()
                track?.release()
            }
        }
    }
}
