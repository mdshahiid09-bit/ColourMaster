package com.colourmaster.shahid.free.core.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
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

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var musicVolume: Float = 0.6f

    private var musicJob: Job? = null

    fun updateSettings(settings: AppSettings) {
        effectsEnabled = settings.soundEffectsEnabled
        effectsVolume = settings.effectsVolume
        val wasMusicEnabled = musicEnabled
        musicEnabled = settings.musicEnabled
        musicVolume = settings.musicVolume
        if (wasMusicEnabled && !musicEnabled) {
            stopAmbientMusic()
        }
    }

    fun playSelect() = playTone(freqHz = 560.0, durationMs = 55)
    fun playMove() = playTone(freqHz = 720.0, durationMs = 80)
    fun playDrop() = playTone(freqHz = 440.0, durationMs = 70)
    fun playButton() = playTone(freqHz = 620.0, durationMs = 40)
    fun playInvalid() = playTone(freqHz = 195.0, durationMs = 150)
    fun playTubeComplete() = playArpeggio(listOf(587.33, 739.99, 880.0), stepMs = 60)
    fun playBooster() = playArpeggio(listOf(523.25, 659.25, 783.99), stepMs = 55)
    fun playCoin() = playArpeggio(listOf(987.77, 1318.51), stepMs = 50)
    fun playWin() = playArpeggio(listOf(523.25, 659.25, 783.99, 1046.50, 1318.51), stepMs = 75)
    fun playFail() = playArpeggio(listOf(349.23, 293.66, 220.0), stepMs = 95)

    fun startAmbientMusic() {
        if (!musicEnabled || musicVolume <= 0.01f || musicJob?.isActive == true) return
        musicJob = scope.launch {
            val chordNotes = listOf(261.63, 329.63, 392.00, 493.88, 392.00, 329.63)
            var idx = 0
            while (isActive && musicEnabled) {
                val freq = chordNotes[idx % chordNotes.size]
                playToneBlocking(freqHz = freq, durationMs = 650, volumeScale = musicVolume * 0.16f)
                idx++
                delay(450L)
            }
        }
    }

    fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playArpeggio(freqs: List<Double>, stepMs: Int) {
        if (!effectsEnabled || effectsVolume <= 0.01f) return
        scope.launch {
            freqs.forEach { f ->
                playToneBlocking(f, stepMs, effectsVolume * 0.25f)
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int) {
        if (!effectsEnabled || effectsVolume <= 0.01f) return
        scope.launch {
            playToneBlocking(freqHz, durationMs, effectsVolume * 0.25f)
        }
    }

    private fun playToneBlocking(freqHz: Double, durationMs: Int, volumeScale: Float) {
        runCatching {
            val sampleRate = 22050
            val numSamples = (sampleRate * durationMs / 1000).coerceAtLeast(1)
            val buffer = ShortArray(numSamples)
            val amp = (Short.MAX_VALUE * volumeScale.coerceIn(0f, 0.4f))
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val envelope = exp(-3.5 * i.toDouble() / numSamples)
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
            Thread.sleep(durationMs.toLong() + 18L)
            track.release()
        }
    }
}
