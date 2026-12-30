package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class FeedbackHelper(private val context: Context) {

    @Suppress("DEPRECATION")
    private fun vibrator(): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    fun gentlePulse(durationMs: Long = 35L) {
        runCatching {
            val vib = vibrator() ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(
                    VibrationEffect.createOneShot(
                        durationMs,
                        VibrationEffect.DEFAULT_AMPLITUDE,
                    ),
                )
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }

    fun completionPulse() {
        runCatching {
            val vib = vibrator() ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 60L, 90L, 110L)
                val amplitudes = intArrayOf(0, 140, 0, 190)
                vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(longArrayOf(0L, 60L, 90L, 110L), -1)
            }
        }
    }

    fun playCompletionTone() {
        runCatching {
            val generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 45)
            generator.startTone(ToneGenerator.TONE_PROP_ACK, 260)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                { runCatching { generator.release() } },
                450L,
            )
        }
    }
}
