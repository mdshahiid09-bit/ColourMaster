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
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val voiceSemaphore = Semaphore(permits = 4)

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

    /** Light upward pop when lifting a ball from a tube. */
    fun playSelect() {
        playEffectBuffer(44100, durationMs = 55) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val freq = 470.0 + 230.0 * p
            val env = smoothAttack(i, sr, 4.0) * exp(-5.2 * p)
            (sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)) * env
        }
    }

    /** Smooth air whoosh + soft glass chime when transferring a ball. */
    fun playMove() {
        val rng = Random(101)
        playEffectBuffer(44100, durationMs = 95) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val freq = 520.0 + 220.0 * sin(p * PI * 0.65)
            val env = smoothAttack(i, sr, 6.0) * exp(-4.2 * p)
            val whoosh = (rng.nextDouble() * 2.0 - 1.0) * 0.14 * exp(-5.5 * p)
            (sin(2.0 * PI * freq * t) * 0.85 + sin(4.0 * PI * freq * t) * 0.18) * env + whoosh
        }
    }

    /** Resonant glass/water-drop pop when a ball lands inside a tube. */
    fun playDrop() {
        playEffectBuffer(44100, durationMs = 85) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val freq = 330.0 + 210.0 * sin(p * PI * 0.8) - 80.0 * p * p
            val env = smoothAttack(i, sr, 3.0) * exp(-4.8 * p)
            (sin(2.0 * PI * freq * t) + 0.30 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-3.0 * p)) * env
        }
    }

    /** Crisp tactile UI button click. */
    fun playButton() {
        playEffectBuffer(44100, durationMs = 36) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val freq = 760.0 - 240.0 * p
            val env = smoothAttack(i, sr, 2.0) * exp(-7.5 * p)
            (sin(2.0 * PI * freq * t) + 0.22 * sin(2.0 * PI * (freq * 1.5) * t)) * env
        }
    }

    /** Soft switch toggle tick. */
    fun playToggle() {
        playEffectBuffer(44100, durationMs = 42) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val freq = 580.0 + 240.0 * p
            val env = smoothAttack(i, sr, 2.5) * exp(-6.8 * p)
            sin(2.0 * PI * freq * t) * env
        }
    }

    /** Subtle tab / chip selection tap. */
    fun playTab() {
        playEffectBuffer(44100, durationMs = 30) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val freq = 520.0 + 110.0 * p
            val env = smoothAttack(i, sr, 2.0) * exp(-8.0 * p)
            sin(2.0 * PI * freq * t) * env
        }
    }

    /** Muted low double-thud when a move is invalid or locked. */
    fun playInvalid() {
        playEffectBuffer(44100, durationMs = 155) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val pulse = if (p < 0.45) exp(-7.0 * (p / 0.45)) else exp(-6.5 * ((p - 0.45) / 0.55))
            val freq = 205.0 - 55.0 * p
            val env = smoothAttack(i, sr, 4.0) * pulse
            (sin(2.0 * PI * freq * t) * 0.75 + sin(2.0 * PI * (freq * 1.48) * t) * 0.25) * env
        }
    }

    /** Sparkling 4-note ascending chime when a tube is completed. */
    fun playTubeComplete() {
        playChordSequence(
            notes = listOf(587.33, 739.99, 880.00, 1174.66),
            stepMs = 58,
            tailMs = 150,
            harmonicGain = 0.28
        )
    }

    /** Magical rising shimmer when activating a booster. */
    fun playBooster() {
        playChordSequence(
            notes = listOf(523.25, 659.25, 783.99, 1046.50),
            stepMs = 50,
            tailMs = 140,
            harmonicGain = 0.32
        )
    }

    /** Bright double-coin cling. */
    fun playCoin() {
        playChordSequence(
            notes = listOf(987.77, 1318.51),
            stepMs = 62,
            tailMs = 180,
            harmonicGain = 0.35
        )
    }

    /** Celebratory reward claim fanfare. */
    fun playReward() {
        playChordSequence(
            notes = listOf(587.33, 739.99, 987.77, 1174.66, 1479.98),
            stepMs = 55,
            tailMs = 220,
            harmonicGain = 0.30
        )
    }

    /** Lock-open click + ascending unlock chime. */
    fun playUnlock() {
        playChordSequence(
            notes = listOf(523.25, 659.25, 830.61, 1046.50),
            stepMs = 52,
            tailMs = 190,
            harmonicGain = 0.28
        )
    }

    /** Shop purchase cha-ching chime. */
    fun playPurchase() {
        playChordSequence(
            notes = listOf(783.99, 1046.50, 1567.98),
            stepMs = 56,
            tailMs = 200,
            harmonicGain = 0.34
        )
    }

    /** Encouraging upward chime when starting or advancing a level. */
    fun playLevelStart() {
        playChordSequence(
            notes = listOf(440.00, 554.37, 659.25),
            stepMs = 48,
            tailMs = 130,
            harmonicGain = 0.22
        )
    }

    /** Festive confetti popper burst + crisp paper crackle & high sparkle shimmer! */
    fun playConfetti() {
        val rng = Random(777)
        var lpState = 0.0
        var prevNoise = 0.0
        playEffectBuffer(44100, durationMs = 460) { i, n, sr ->
            val t = i.toDouble() / sr
            val p = i.toDouble() / n

            // 1) Party-popper bass thump (0..85ms)
            val popEnv = if (t < 0.095) smoothAttack(i, sr, 2.0) * exp(-36.0 * t) else 0.0
            val popFreq = 240.0 * exp(-20.0 * t) + 52.0
            val popWave = sin(2.0 * PI * popFreq * t) * popEnv * 1.15

            // 2) Crisp confetti crackle (band-passed noise + micro-flutter pops)
            val white = rng.nextDouble() * 2.0 - 1.0
            lpState += 0.35 * (white - lpState)
            val highPass = white - prevNoise
            prevNoise = white * 0.72
            val crackleGate = if ((i / 180) % 3 == 0 || rng.nextDouble() > 0.78) 1.0 else 0.35
            val crackleEnv = if (t > 0.015) exp(-4.8 * (t - 0.015)) else 0.0
            val crackle = (highPass * 0.55 + lpState * 0.35) * crackleEnv * crackleGate * 0.75

            // 3) Celebratory high sparkle chimes
            val sparkleEnv = if (t > 0.04) smoothAttack((t - 0.04) * sr, sr, 8.0) * exp(-6.2 * (t - 0.04)) else 0.0
            val sparkle = (
                sin(2.0 * PI * 1567.98 * t) * 0.30 +
                    sin(2.0 * PI * 2093.00 * t) * 0.26 +
                    sin(2.0 * PI * 2637.02 * t) * 0.22
                ) * sparkleEnv * (1.0 - 0.2 * p)

            popWave + crackle + sparkle
        }
    }

    /** Ascending crystalline bell chime for each earned star (1..3). */
    fun playStar(starIndex: Int) {
        val baseFreq = when (starIndex.coerceIn(1, 3)) {
            1 -> 1046.50 // C6
            2 -> 1318.51 // E6
            else -> 1567.98 // G6
        }
        val extraTop = if (starIndex >= 3) 2093.00 else baseFreq * 1.5
        playEffectBuffer(44100, durationMs = 230) { i, n, sr ->
            val p = i.toDouble() / n
            val t = i.toDouble() / sr
            val env = smoothAttack(i, sr, 4.0) * exp(-5.8 * p)
            val bell = sin(2.0 * PI * baseFreq * t) * 0.75 +
                sin(2.0 * PI * (baseFreq * 2.0) * t) * 0.24 * exp(-3.5 * p) +
                sin(2.0 * PI * extraTop * t) * (if (starIndex >= 3) 0.28 else 0.14) * exp(-4.2 * p)
            bell * env
        }
    }

    /** Warm uplifting 5-note victory fanfare. */
    fun playWin() {
        playChordSequence(
            notes = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51),
            stepMs = 72,
            tailMs = 280,
            harmonicGain = 0.28
        )
    }

    /** Gentle descending 3-note sigh on level failure. */
    fun playFail() {
        playChordSequence(
            notes = listOf(349.23, 293.66, 220.00),
            stepMs = 105,
            tailMs = 220,
            harmonicGain = 0.15
        )
    }

    fun startAmbientMusic() {
        if (!musicEnabled || musicVolume <= 0.01f || musicJob?.isActive == true) return
        musicJob = scope.launch {
            val chordNotes = listOf(261.63, 329.63, 392.00, 493.88, 392.00, 329.63, 293.66, 392.00)
            var idx = 0
            while (isActive && musicEnabled) {
                val freq = chordNotes[idx % chordNotes.size]
                playAmbientNoteBlocking(freqHz = freq, durationMs = 720, volumeScale = musicVolume * 0.15f)
                idx++
                delay(480L)
            }
        }
    }

    fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playChordSequence(
        notes: List<Double>,
        stepMs: Int,
        tailMs: Int,
        harmonicGain: Double
    ) {
        if (!effectsEnabled || effectsVolume <= 0.01f || notes.isEmpty()) return
        val totalMs = (notes.size - 1) * stepMs + tailMs
        playEffectBuffer(44100, durationMs = totalMs) { i, _, sr ->
            val t = i.toDouble() / sr
            var mix = 0.0
            for (idx in notes.indices) {
                val startSec = (idx * stepMs) / 1000.0
                if (t >= startSec) {
                    val localT = t - startSec
                    val noteDurSec = tailMs / 1000.0
                    if (localT <= noteDurSec) {
                        val lp = localT / noteDurSec
                        val env = smoothAttack(localT * sr, sr, 5.0) * exp(-4.8 * lp)
                        val f = notes[idx]
                        mix += (sin(2.0 * PI * f * localT) + harmonicGain * sin(2.0 * PI * (f * 2.0) * localT)) * env
                    }
                }
            }
            mix * 0.65
        }
    }

    private fun playEffectBuffer(
        sampleRate: Int,
        durationMs: Int,
        generator: (index: Int, totalSamples: Int, sampleRate: Int) -> Double
    ) {
        if (!effectsEnabled || effectsVolume <= 0.01f) return
        val scale = effectsVolume.coerceIn(0f, 1f) * 0.34f
        scope.launch {
            voiceSemaphore.withPermit {
                val numSamples = (sampleRate * durationMs / 1000).coerceAtLeast(1)
                val buffer = ShortArray(numSamples)
                val amp = Short.MAX_VALUE * scale
                for (i in 0 until numSamples) {
                    val raw = generator(i, numSamples, sampleRate)
                    val softClipped = tanh(raw * 1.15)
                    buffer[i] = (softClipped * amp)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                playPcmBuffer(sampleRate, buffer, durationMs)
            }
        }
    }

    private suspend fun playAmbientNoteBlocking(freqHz: Double, durationMs: Int, volumeScale: Float) {
        if (volumeScale <= 0.005f) return
        val sampleRate = 22050
        val numSamples = (sampleRate * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(numSamples)
        val amp = Short.MAX_VALUE * volumeScale.coerceIn(0f, 0.35f)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val p = i.toDouble() / numSamples
            val attack = (i / (sampleRate * 0.06)).coerceIn(0.0, 1.0)
            val decay = exp(-2.8 * p)
            val env = attack * decay
            val sample = (sin(2.0 * PI * freqHz * t) * 0.8 + sin(2.0 * PI * (freqHz * 2.0) * t) * 0.2) * env
            buffer[i] = (sample * amp)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        playPcmBuffer(sampleRate, buffer, durationMs)
    }

    private suspend fun playPcmBuffer(sampleRate: Int, buffer: ShortArray, durationMs: Int) {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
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
                .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            delay(durationMs.toLong() + 24L)
        } catch (_: Throwable) {
            // AudioTrack may fail transiently on backgrounded or low-memory devices; ignore safely.
        } finally {
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    private fun smoothAttack(sampleIndex: Double, sampleRate: Int, attackMs: Double): Double {
        val attackSamples = (sampleRate * attackMs / 1000.0).coerceAtLeast(1.0)
        return (sampleIndex / attackSamples).coerceIn(0.0, 1.0)
    }

    private fun smoothAttack(sampleIndex: Int, sampleRate: Int, attackMs: Double): Double {
        return smoothAttack(sampleIndex.toDouble(), sampleRate, attackMs)
    }
}
