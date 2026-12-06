package com.colourmaster.shahid.free.core.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings

class HapticManager(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile
    private var enabled: Boolean = true

    @Volatile
    private var intensity: Float = 0.8f

    @Volatile
    private var distinctPatterns: Boolean = true

    fun updateSettings(settings: AppSettings) {
        enabled = settings.vibrationEnabled
        intensity = settings.hapticIntensity
        distinctPatterns = settings.distinctSuccessErrorHaptics
    }

    fun vibrateLight() = vibrateOneShot(18L, 0.5f)
    fun vibrateSuccess() = vibrateOneShot(32L, 0.85f)

    fun vibrateInvalid() {
        if (!enabled || vibrator?.hasVibrator() != true) return
        if (!distinctPatterns) {
            vibrateOneShot(45L, 0.9f)
            return
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = (255 * intensity.coerceIn(0.1f, 1f)).toInt().coerceIn(1, 255)
                val effect = VibrationEffect.createWaveform(
                    longArrayOf(0L, 28L, 40L, 42L),
                    intArrayOf(0, amp, 0, amp),
                    -1
                )
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0L, 28L, 40L, 42L), -1)
            }
        }
    }

    private fun vibrateOneShot(durationMs: Long, scale: Float) {
        if (!enabled || vibrator?.hasVibrator() != true) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = (255 * intensity * scale).toInt().coerceIn(1, 255)
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amp))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    }
}
