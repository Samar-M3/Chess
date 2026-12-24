package com.samar.animechess.settings

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundCue {
    MOVE,
    CAPTURE,
    CHECK,
    GAME_OVER,
    BUTTON
}

/**
 * Lightweight zero-asset sound synthesizer and haptic feedback manager.
 * Produces crisp, restrained wooden/stone audio ticks on a background thread
 * and strictly respects the user's sound and vibration settings.
 */
class GameFeedbackManager(context: Context) {

    private val appContext = context.applicationContext
    private val audioExecutor = Executors.newSingleThreadExecutor()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playCue(cue: SoundCue, settings: GameSettings) {
        if (settings.soundEnabled) {
            playToneAsync(cue)
        }
        if (settings.vibrationEnabled) {
            vibrate(cue)
        }
    }

    fun release() {
        audioExecutor.shutdownNow()
    }

    private fun playToneAsync(cue: SoundCue) {
        audioExecutor.execute {
            runCatching {
                val samples = synthesizeSamples(cue)
                val minBuffer = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(samples.size * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE
                Thread.sleep(durationMs + 25L)
                track.release()
            }
        }
    }

    private fun synthesizeSamples(cue: SoundCue): ShortArray {
        val (durationMs, freqStart, freqEnd, amplitude, decay) = when (cue) {
            SoundCue.MOVE -> ToneParams(48, 320.0, 175.0, 0.34, 48.0)
            SoundCue.CAPTURE -> ToneParams(72, 260.0, 110.0, 0.48, 34.0)
            SoundCue.CHECK -> ToneParams(160, 587.0, 784.0, 0.30, 14.0)
            SoundCue.GAME_OVER -> ToneParams(320, 440.0, 293.66, 0.32, 7.5)
            SoundCue.BUTTON -> ToneParams(28, 420.0, 310.0, 0.16, 70.0)
        }

        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val envelope = exp(-t * decay)
            val harmonic = if (cue == SoundCue.CHECK || cue == SoundCue.GAME_OVER) {
                0.7 * sin(phase) + 0.3 * sin(phase * 2.0)
            } else {
                0.85 * sin(phase) + 0.15 * sin(phase * 1.9)
            }
            val value = (harmonic * envelope * amplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = value.toShort()
        }
        return out
    }

    private fun vibrate(cue: SoundCue) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        runCatching {
            val durationMs = when (cue) {
                SoundCue.MOVE -> 16L
                SoundCue.CAPTURE -> 32L
                SoundCue.CHECK -> 48L
                SoundCue.GAME_OVER -> 80L
                SoundCue.BUTTON -> 10L
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = when (cue) {
                    SoundCue.BUTTON -> 55
                    SoundCue.MOVE -> 80
                    SoundCue.CAPTURE -> 140
                    SoundCue.CHECK -> 185
                    SoundCue.GAME_OVER -> 220
                }
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amp))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }

    private data class ToneParams(
        val durationMs: Int,
        val freqStart: Double,
        val freqEnd: Double,
        val amplitude: Double,
        val decay: Double
    )

    private companion object {
        const val SAMPLE_RATE = 22050
    }
}
