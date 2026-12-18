package com.purrsi.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import com.purrsi.data.PurrsiPreferences
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight zero-asset procedural PCM synthesizer for Purrsi's organic purr and playful chirps.
 * Generates 22.05 kHz short buffers once and plays them asynchronously off the main thread.
 */
object DexPetAudio {
    private const val SAMPLE_RATE = 22050
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "PurrsiPetAudio").apply { isDaemon = true }
    }

    @Volatile private var lastPurrMs = 0L
    @Volatile private var lastChirpMs = 0L

    private val purrPcm: ShortArray by lazy { buildPurrPcm() }
    private val chirpPcm: ShortArray by lazy { buildChirpPcm(cheerful = true) }
    private val gentleChirpPcm: ShortArray by lazy { buildChirpPcm(cheerful = false) }

    fun playPurr(context: Context, volume: Float = 0.55f) {
        if (!PurrsiPreferences.isSfxEnabled(context)) return
        val now = SystemClock.uptimeMillis()
        if (now - lastPurrMs < 360L) return
        lastPurrMs = now
        playBuffer(purrPcm, volume)
    }

    fun playChirp(context: Context, cheerful: Boolean = true, volume: Float = 0.48f) {
        if (!PurrsiPreferences.isSfxEnabled(context)) return
        val now = SystemClock.uptimeMillis()
        if (now - lastChirpMs < 480L) return
        lastChirpMs = now
        playBuffer(if (cheerful) chirpPcm else gentleChirpPcm, volume)
    }

    fun fillPurrForTest(out: ShortArray) {
        val src = purrPcm
        val n = minOf(out.size, src.size)
        src.copyInto(out, 0, 0, n)
    }

    private fun playBuffer(pcm: ShortArray, volume: Float) {
        executor.execute {
            var track: AudioTrack? = null
            runCatching {
                val byteLen = pcm.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteLen)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                val clampedVol = volume.coerceIn(0.05f, 0.9f)
                track?.setVolume(clampedVol)
                track?.write(pcm, 0, pcm.size)
                track?.play()
                val durationMs = (pcm.size * 1000L) / SAMPLE_RATE + 40L
                Thread.sleep(durationMs)
            }
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    private fun buildPurrPcm(): ShortArray {
        val samples = (SAMPLE_RATE * 0.34).toInt()
        val out = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i / SAMPLE_RATE.toDouble()
            val norm = i.toDouble() / samples
            val env = sin(norm * PI).toFloat()
            // Warm feline throat fundamental (26Hz AM envelope + 54Hz/108Hz chest resonance)
            val flutter = (0.60 + 0.40 * sin(2.0 * PI * 26.0 * t)).toFloat()
            val tone = (0.65 * sin(2.0 * PI * 54.0 * t) + 0.35 * sin(2.0 * PI * 108.0 * t)).toFloat()
            out[i] = (tone * flutter * env * 0.36f * 32767f).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildChirpPcm(cheerful: Boolean): ShortArray {
        val samples = (SAMPLE_RATE * 0.18).toInt()
        val out = ShortArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val norm = i.toDouble() / samples
            val env = sin(norm * PI).toFloat()
            val f0 = if (cheerful) 560.0 else 440.0
            val f1 = if (cheerful) 840.0 else 580.0
            val freq = f0 + (f1 - f0) * sin(norm * PI * 0.78)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val wave = (0.76 * sin(phase) + 0.24 * sin(phase * 2.0)).toFloat()
            out[i] = (wave * env * 0.24f * 32767f).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }
}
