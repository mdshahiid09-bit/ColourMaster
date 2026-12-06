package com.colourmaster.shahid.free.core.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var effectsEnabled: Boolean = true

    @Volatile
    private var effectsVolume: Float = 0.85f

    fun updateSettings(settings: AppSettings) {
        effectsEnabled = settings.soundEffectsEnabled
        effectsVolume = settings.effectsVolume
    }

    fun playSelect() = playTone(freqHz = 520.0, durationMs = 55)
    fun playMove() = playTone(freqHz = 680.0, durationMs = 85)
    fun playInvalid() = playTone(freqHz = 210.0, durationMs = 140)
    fun playBooster() = playArpeggio(listOf(523.25, 659.25, 783.99), stepMs = 55)
    fun playWin() = playArpeggio(listOf(523.25, 659.25, 783.99, 1046.50), stepMs = 80)

    private fun playArpeggio(freqs: List<Double>, stepMs: Int) {
        if (!effectsEnabled || effectsVolume <= 0.01f) return
        scope.launch {
            freqs.forEach { f ->
                playToneBlocking(f, stepMs)
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int) {
        if (!effectsEnabled || effectsVolume <= 0.01f) return
        scope.launch {
            playToneBlocking(freqHz, durationMs)
        }
    }

    private fun playToneBlocking(freqHz: Double, durationMs: Int) {
        runCatching {
            val sampleRate = 22050
            val numSamples = (sampleRate * durationMs / 1000).coerceAtLeast(1)
            val buffer = ShortArray(numSamples)
            val amp = (Short.MAX_VALUE * 0.25f * effectsVolume.coerceIn(0f, 1f))
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val envelope = exp(-4.0 * i.toDouble() / numSamples)
                val sample = sin(2.0 * PI * freqHz * t) * envelope * amp
                buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
            track.release()
        }
    }
}
