package com.example.charging

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.util.Log
import com.example.model.ChargingSoundTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * High-tech Sci-Fi Synthesizer and Audio Alert Engine for Charging & Battery Events.
 * Zero external asset dependencies - uses Android PCM synthesis and ToneGenerator.
 */
class ChargingAudioEngine private constructor(private val context: Context) {

    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    fun playChargingPlugSound(theme: ChargingSoundTheme, volumePercent: Int = 80) {
        if (theme == ChargingSoundTheme.MUTE || volumePercent <= 0) return

        coroutineScope.launch {
            try {
                when (theme) {
                    ChargingSoundTheme.CYBER_WARP -> {
                        // Futuristic ascending 4-tone quantum chime (C5 -> E5 -> G5 -> C6)
                        playSynthesizedArpeggio(
                            frequencies = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f),
                            toneDurationMs = 70,
                            volume = volumePercent / 100f
                        )
                    }
                    ChargingSoundTheme.SCI_FI_ENGINE -> {
                        // Rising low-to-high frequency sweep (150Hz -> 650Hz) simulating reactor spin-up
                        playSynthesizedSweep(
                            startFreq = 180f,
                            endFreq = 720f,
                            durationMs = 280,
                            volume = volumePercent / 100f
                        )
                    }
                    ChargingSoundTheme.CRYSTAL_BELL -> {
                        // Dual harmonic chime (880Hz + 1320Hz)
                        playSynthesizedChime(
                            baseFreq = 880f,
                            harmonicFreq = 1320f,
                            durationMs = 320,
                            volume = volumePercent / 100f
                        )
                    }
                    ChargingSoundTheme.PULSE_CHIME -> {
                        // Double short high-tech beeps
                        try {
                            val toneGen = ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, volumePercent)
                            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
                            kotlinx.coroutines.delay(110)
                            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                            toneGen.release()
                        } catch (e: Exception) {
                            playSynthesizedArpeggio(floatArrayOf(880f, 1760f), 60, volumePercent / 100f)
                        }
                    }
                    ChargingSoundTheme.MUTE -> {}
                }
            } catch (e: Exception) {
                Log.w(TAG, "Audio synthesis failed gracefully: ${e.message}")
            }
        }
    }

    fun playFullBatteryAlert(volumePercent: Int = 85) {
        if (volumePercent <= 0) return
        coroutineScope.launch {
            try {
                // Triumphant 3-chord cyber fanfare (F5 -> A5 -> C6 -> E6)
                playSynthesizedArpeggio(
                    frequencies = floatArrayOf(698.46f, 880.00f, 1046.50f, 1318.51f),
                    toneDurationMs = 120,
                    volume = volumePercent / 100f
                )
            } catch (e: Exception) {
                Log.w(TAG, "Full battery alert sound failed: ${e.message}")
            }
        }
    }

    fun playHighTempWarning(volumePercent: Int = 90) {
        if (volumePercent <= 0) return
        coroutineScope.launch {
            try {
                // Urgent 3-burst warning pulses (900Hz / 450Hz alternation)
                for (i in 0 until 3) {
                    playSynthesizedChime(baseFreq = 950f, harmonicFreq = 475f, durationMs = 110, volume = volumePercent / 100f)
                    kotlinx.coroutines.delay(140)
                }
            } catch (e: Exception) {
                Log.w(TAG, "High temp sound warning failed: ${e.message}")
            }
        }
    }

    private fun playSynthesizedArpeggio(frequencies: FloatArray, toneDurationMs: Int, volume: Float) {
        val sampleRate = 44100
        val totalSamplesPerTone = (sampleRate * toneDurationMs) / 1000
        val totalSamples = totalSamplesPerTone * frequencies.size
        val buffer = ShortArray(totalSamples)

        var sampleIndex = 0
        for (freq in frequencies) {
            val angularFreq = 2.0 * PI * freq / sampleRate
            for (i in 0 until totalSamplesPerTone) {
                val envelope = when {
                    i < totalSamplesPerTone * 0.1f -> i / (totalSamplesPerTone * 0.1f)
                    i > totalSamplesPerTone * 0.7f -> (totalSamplesPerTone - i) / (totalSamplesPerTone * 0.3f)
                    else -> 1.0f
                }
                // Fundamental + subtle 2nd harmonic for richness
                val sampleValue = (sin(angularFreq * i) * 0.75 + sin(angularFreq * 2.0 * i) * 0.25) * envelope * volume * Short.MAX_VALUE
                buffer[sampleIndex++] = sampleValue.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        playPcmBuffer(buffer, sampleRate)
    }

    private fun playSynthesizedSweep(startFreq: Float, endFreq: Float, durationMs: Int, volume: Float) {
        val sampleRate = 44100
        val totalSamples = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(totalSamples)

        var phase = 0.0
        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples
            val currentFreq = startFreq + (endFreq - startFreq) * progress
            val envelope = when {
                progress < 0.15 -> progress / 0.15
                progress > 0.8 -> (1.0 - progress) / 0.2
                else -> 1.0
            }
            phase += 2.0 * PI * currentFreq / sampleRate
            val sampleValue = sin(phase) * envelope * volume * Short.MAX_VALUE
            buffer[i] = sampleValue.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        playPcmBuffer(buffer, sampleRate)
    }

    private fun playSynthesizedChime(baseFreq: Float, harmonicFreq: Float, durationMs: Int, volume: Float) {
        val sampleRate = 44100
        val totalSamples = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples
            val envelope = kotlin.math.exp(-progress * 4.0) // smooth bell-like exponential decay
            val val1 = sin(2.0 * PI * baseFreq * i / sampleRate) * 0.65
            val val2 = sin(2.0 * PI * harmonicFreq * i / sampleRate) * 0.35
            val sample = (val1 + val2) * envelope * volume * Short.MAX_VALUE
            buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        playPcmBuffer(buffer, sampleRate)
    }

    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            val minBufSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = maxOf(minBufSize, buffer.size * 2)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .build()

            track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((buffer.size * 1000L) / sampleRate + 50)
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack playback error: ${e.message}")
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (ignored: Exception) {}
        }
    }

    companion object {
        private const val TAG = "ChargingAudioEngine"

        @Volatile
        private var instance: ChargingAudioEngine? = null

        fun getInstance(context: Context): ChargingAudioEngine {
            return instance ?: synchronized(this) {
                instance ?: ChargingAudioEngine(context.applicationContext).also { instance = it }
            }
        }
    }
}
