package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class ArcadeSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val sfxChannel = Channel<List<ToneNote>>(
        capacity = 2,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value || !soundEnabled) stopMusic()
        }

    @Volatile
    var vibrationEnabled: Boolean = true

    private var musicJob: Job? = null

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Throwable) {
            null
        }
    }

    init {
        scope.launch {
            for (notes in sfxChannel) {
                if (soundEnabled) {
                    playSynthesizedPcm(notes, isSquareWave = true)
                }
            }
        }
    }

    fun playUiTap() {
        if (soundEnabled) enqueueSfx(listOf(ToneNote(740.0, 22, 0.16f)))
        vibrate(10L)
    }

    fun playKeyClick(isCorrect: Boolean) {
        if (soundEnabled) {
            if (isCorrect) {
                enqueueSfx(listOf(ToneNote(980.0, 18, 0.14f)))
            } else {
                enqueueSfx(listOf(ToneNote(190.0, 50, 0.24f)))
            }
        }
        if (!isCorrect) {
            vibrate(25L)
        }
    }

    fun playWaveClear() {
        if (soundEnabled) {
            enqueueSfx(
                listOf(
                    ToneNote(523.25, 45, 0.18f),
                    ToneNote(659.25, 45, 0.18f),
                    ToneNote(783.99, 70, 0.20f)
                )
            )
        }
        vibrate(18L)
    }

    fun playLevelSuccess() {
        if (soundEnabled) {
            enqueueSfx(
                listOf(
                    ToneNote(523.25, 70, 0.22f),
                    ToneNote(659.25, 70, 0.22f),
                    ToneNote(783.99, 70, 0.22f),
                    ToneNote(1046.50, 160, 0.26f)
                )
            )
        }
        vibrate(40L)
    }

    fun playLevelUp() {
        if (soundEnabled) {
            enqueueSfx(
                listOf(
                    ToneNote(659.25, 55, 0.20f),
                    ToneNote(880.00, 55, 0.20f),
                    ToneNote(1174.66, 130, 0.24f)
                )
            )
        }
    }

    fun playLevelFail() {
        if (soundEnabled) {
            enqueueSfx(
                listOf(
                    ToneNote(330.0, 100, 0.22f),
                    ToneNote(261.63, 100, 0.22f),
                    ToneNote(196.0, 180, 0.24f)
                )
            )
        }
        vibrate(70L)
    }

    fun startMusic() {
        if (!musicEnabled || !soundEnabled) return
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val pattern = doubleArrayOf(
                220.0, 261.63, 329.63, 392.0,
                329.63, 261.63, 246.94, 329.63,
                196.0, 246.94, 293.66, 392.0,
                293.66, 246.94, 220.0, 261.63
            )
            var idx = 0
            while (isActive && musicEnabled && soundEnabled) {
                val freq = pattern[idx % pattern.size]
                playSynthesizedPcm(listOf(ToneNote(freq, 130, 0.045f)), isSquareWave = false)
                idx++
                delay(185L)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun enqueueSfx(notes: List<ToneNote>) {
        sfxChannel.trySend(notes)
    }

    private fun vibrate(durationMs: Long) {
        if (!vibrationEnabled) return
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        } catch (_: Throwable) {
            // Ignore on devices without vibrator support
        }
    }

    private fun playSynthesizedPcm(notes: List<ToneNote>, isSquareWave: Boolean) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        var cursor = 0
        for (note in notes) {
            val count = (sampleRate * note.durationMs) / 1000
            for (i in 0 until count) {
                if (cursor >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val rawWave = if (isSquareWave) {
                    val s = sin(2.0 * PI * note.frequencyHz * t)
                    if (s >= 0.0) 1.0 else -1.0
                } else {
                    sin(2.0 * PI * note.frequencyHz * t)
                }
                val env = when {
                    i < 60 -> i / 60.0
                    i > count - 120 -> ((count - i).coerceAtLeast(0)) / 120.0
                    else -> 1.0
                }
                pcm[cursor++] = (rawWave * env * note.volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }

        var track: AudioTrack? = null
        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = maxOf(minBuffer, pcm.size * 2)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = notes.sumOf { it.durationMs.toLong() } + 25L
            Thread.sleep(sleepMs)
        } catch (_: Throwable) {
            // Safe fallback on environments without audio output
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private data class ToneNote(
        val frequencyHz: Double,
        val durationMs: Int,
        val volume: Float
    )
}
