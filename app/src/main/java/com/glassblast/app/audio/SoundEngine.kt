package com.glassblast.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Procedural crystal-glass sound synthesiser.
 *
 * The original game built every sound from Web Audio oscillators with exponential ramps; this is a
 * faithful port that renders the same oscillator graphs (waveform, frequency sweep, gain envelope and
 * start offsets) into PCM and plays them through AudioTrack.
 */
class SoundEngine {
    private val handler = Handler(Looper.getMainLooper())
    private var vibrator: Vibrator? = null

    @Volatile
    private var enabled = true

    @Volatile
    private var hapticsEnabled = true

    fun init(context: Context) {
        val appContext = context.applicationContext
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    fun setHapticsEnabled(enabled: Boolean) {
        this.hapticsEnabled = enabled
    }

    fun vibrate(pattern: LongArray) {
        if (!hapticsEnabled) return
        val device = vibrator ?: return
        if (!device.hasVibrator()) return
        try {
            device.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (_: Throwable) {
            // Ignore on devices without the requested effect support
        }
    }

    fun playClick() {
        play(
            render(
                listOf(
                    Tone(
                        start = 0.0,
                        stop = 0.065,
                        f0 = 680.0,
                        f1 = 920.0,
                        freqRamp = 0.045,
                        expFreq = true,
                        wave = Wave.SINE,
                        amp = 0.08,
                        decayEnd = 0.06,
                    ),
                ),
            ),
        )
    }

    fun playPickup() {
        play(
            render(
                listOf(
                    Tone(
                        start = 0.0,
                        stop = 0.085,
                        f0 = 520.0,
                        f1 = 840.0,
                        freqRamp = 0.07,
                        expFreq = true,
                        wave = Wave.TRIANGLE,
                        amp = 0.11,
                        decayEnd = 0.08,
                    ),
                ),
            ),
        )
        vibrate(longArrayOf(10))
    }

    fun playPlace(cellCount: Int) {
        val base = 260.0 + min(cellCount, 6) * 28
        play(
            render(
                listOf(
                    Tone(
                        start = 0.0,
                        stop = 0.14,
                        f0 = base,
                        f1 = base * 0.65,
                        freqRamp = 0.11,
                        expFreq = true,
                        wave = Wave.SINE,
                        amp = 0.16,
                        decayEnd = 0.13,
                    ),
                    Tone(
                        start = 0.0,
                        stop = 0.14,
                        f0 = base * 2.5,
                        f1 = base * 2.1,
                        freqRamp = 0.08,
                        expFreq = true,
                        wave = Wave.TRIANGLE,
                        amp = 0.16,
                        decayEnd = 0.13,
                    ),
                ),
            ),
        )
        vibrate(longArrayOf(18))
    }

    fun playInvalid() {
        play(
            render(
                listOf(
                    Tone(
                        start = 0.0,
                        stop = 0.11,
                        f0 = 190.0,
                        f1 = 140.0,
                        freqRamp = 0.09,
                        expFreq = false,
                        wave = Wave.SAWTOOTH,
                        amp = 0.06,
                        decayEnd = 0.1,
                    ),
                ),
            ),
        )
    }

    fun playBlast(linesCleared: Int, streak: Int) {
        // Pitch shifts higher with streak & multi-line clears
        val semitoneBoost = min(streak * 2 + (linesCleared - 1) * 3, 14)
        val root = 523.25 * 2.0.pow(semitoneBoost / 12.0) // C5 upward
        val chord = listOf(1.0, 1.25, 1.5, 2.0, 2.5)

        val tones = chord.take(min(2 + linesCleared, 5)).mapIndexed { idx, ratio ->
            Tone(
                start = idx * 0.032,
                stop = idx * 0.032 + 0.36,
                f0 = root * ratio,
                f1 = root * ratio * 1.04,
                freqRamp = 0.28,
                expFreq = true,
                wave = if (idx % 2 == 0) Wave.SINE else Wave.TRIANGLE,
                amp = 0.14 / (1 + idx * 0.15),
                decayEnd = 0.34,
            )
        }
        play(render(tones))
        vibrate(if (linesCleared >= 2) longArrayOf(25, 35, 45) else longArrayOf(25, 20, 25))
    }

    fun playBottleCollect() {
        val notes = listOf(880.0, 1174.66, 1567.98)
        val tones = notes.mapIndexed { idx, freq ->
            Tone(
                start = idx * 0.055,
                stop = idx * 0.055 + 0.3,
                f0 = freq,
                f1 = freq,
                freqRamp = 0.0,
                expFreq = true,
                wave = Wave.SINE,
                amp = 0.14,
                decayEnd = 0.28,
            )
        }
        play(render(tones))
        vibrate(longArrayOf(20, 30, 35))
    }

    fun playLevelClear() {
        val fanfare = listOf(523.25, 659.25, 783.99, 1046.5, 1318.51)
        val tones = fanfare.mapIndexed { idx, freq ->
            Tone(
                start = idx * 0.075,
                stop = idx * 0.075 + 0.44,
                f0 = freq,
                f1 = freq,
                freqRamp = 0.0,
                expFreq = true,
                wave = Wave.TRIANGLE,
                amp = 0.15,
                decayEnd = 0.42,
            )
        }
        play(render(tones))
        vibrate(longArrayOf(30, 40, 30, 50))
    }

    fun playAchievementChime(tier: Int) {
        val notes = when {
            tier >= 4 -> listOf(587.33, 739.99, 880.0, 1174.66)
            tier == 3 -> listOf(523.25, 659.25, 783.99, 1046.5)
            tier == 2 -> listOf(523.25, 659.25, 783.99)
            else -> listOf(523.25, 659.25)
        }
        val tones = notes.mapIndexed { idx, freq ->
            Tone(
                start = idx * 0.045,
                stop = idx * 0.045 + 0.32,
                f0 = freq,
                f1 = freq,
                freqRamp = 0.0,
                expFreq = true,
                wave = Wave.SINE,
                amp = 0.08,
                decayEnd = 0.3,
            )
        }
        play(render(tones))
    }

    fun playGameOver() {
        val notes = listOf(440.0, 392.0, 349.23, 293.66)
        val tones = notes.mapIndexed { idx, freq ->
            Tone(
                start = idx * 0.11,
                stop = idx * 0.11 + 0.36,
                f0 = freq,
                f1 = freq,
                freqRamp = 0.0,
                expFreq = true,
                wave = Wave.SINE,
                amp = 0.12,
                decayEnd = 0.34,
            )
        }
        play(render(tones))
        vibrate(longArrayOf(60, 40, 80))
    }

    /* ------------------------------------------------------------------ */
    /*  Synthesis                                                          */
    /* ------------------------------------------------------------------ */

    private enum class Wave { SINE, TRIANGLE, SAWTOOTH }

    private data class Tone(
        val start: Double,
        val stop: Double,
        val f0: Double,
        val f1: Double,
        val freqRamp: Double,
        val expFreq: Boolean,
        val wave: Wave,
        val amp: Double,
        val decayEnd: Double,
    )

    private fun waveValue(wave: Wave, phase: Double): Double = when (wave) {
        Wave.SINE -> sin(phase)
        Wave.TRIANGLE -> (2.0 / PI) * asin(sin(phase).coerceIn(-1.0, 1.0))
        Wave.SAWTOOTH -> 2.0 * (phase / (2.0 * PI) - floor(0.5 + phase / (2.0 * PI)))
    }

    private fun render(tones: List<Tone>): FloatArray {
        if (tones.isEmpty()) return FloatArray(0)
        val totalSeconds = tones.maxOf { it.stop }
        val total = (totalSeconds * SAMPLE_RATE).toInt() + 1
        val mix = FloatArray(total)

        for (tone in tones) {
            var phase = 0.0
            val startSample = (tone.start * SAMPLE_RATE).toInt().coerceAtLeast(0)
            val stopSample = (tone.stop * SAMPLE_RATE).toInt().coerceAtMost(total - 1)
            val steps = tone.decayEnd * SAMPLE_RATE

            for (i in startSample..stopSample) {
                val local = i / SAMPLE_RATE.toDouble() - tone.start
                if (local < 0) continue

                val freq = if (tone.freqRamp <= 0.0 || local >= tone.freqRamp) {
                    tone.f1
                } else {
                    val t = local / tone.freqRamp
                    if (tone.expFreq) {
                        tone.f0 * (tone.f1 / tone.f0).pow(t)
                    } else {
                        tone.f0 + (tone.f1 - tone.f0) * t
                    }
                }

                phase += 2.0 * PI * freq / SAMPLE_RATE
                if (phase > 2.0 * PI) phase -= 2.0 * PI

                // Exponential decay to 0.001 exactly like gain.exponentialRampToValueAtTime
                val gain = if (steps <= 0 || local >= tone.decayEnd) {
                    0.0
                } else {
                    tone.amp * (0.001 / tone.amp).pow(local / tone.decayEnd)
                }

                mix[i] += (waveValue(tone.wave, phase) * gain).toFloat()
            }
        }

        // Soft clip
        for (i in mix.indices) {
            mix[i] = mix[i].coerceIn(-1f, 1f)
        }
        return mix
    }

    private fun play(samples: FloatArray) {
        if (!enabled || samples.isEmpty()) return

        val pcm = ShortArray(samples.size) { index ->
            (samples[index].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SAMPLE_RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size * 2)
                .build()
        } catch (_: Throwable) {
            null
        } ?: return

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
        } catch (_: Throwable) {
            track.release()
            return
        }

        val durationMs = (samples.size * 1000L / SAMPLE_RATE) + 150
        handler.postDelayed({
            try {
                track.stop()
            } catch (_: Throwable) {
                // Already completed
            }
            track.release()
        }, durationMs)
    }

    private companion object {
        const val SAMPLE_RATE = 44100
    }
}

val soundEngine = SoundEngine()
