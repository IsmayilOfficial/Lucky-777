package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

interface SlotHapticPlayer {
    var isEnabled: Boolean
    fun playTap()
    fun playSpinTick()
    fun playReelLock(reelIndex: Int)
    fun playSmallWin()
    fun playJackpot()
    fun playRewardClaimed()
    fun playOutOfTokens()
}

/**
 * Tactile vibration engine for Neon Arcade feedback.
 * Uses VibrationEffect waveforms on API 26+ with safe fallback on API 24-25.
 */
class SlotHapticEngine(context: Context) : SlotHapticPlayer {

    override var isEnabled: Boolean = true

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    override fun playTap() = pulse(durationMs = 14L, amplitude = 90)

    override fun playSpinTick() = pulse(durationMs = 10L, amplitude = 60)

    override fun playReelLock(reelIndex: Int) {
        val duration = when (reelIndex) {
            0 -> 20L
            1 -> 24L
            else -> 32L
        }
        val amp = when (reelIndex) {
            0 -> 130
            1 -> 160
            else -> 210
        }
        pulse(durationMs = duration, amplitude = amp)
    }

    override fun playSmallWin() = waveform(
        timings = longArrayOf(0L, 45L, 55L, 65L),
        amplitudes = intArrayOf(0, 170, 0, 220),
    )

    override fun playJackpot() = waveform(
        timings = longArrayOf(0L, 60L, 45L, 70L, 45L, 110L),
        amplitudes = intArrayOf(0, 220, 0, 245, 0, 255),
    )

    override fun playRewardClaimed() = waveform(
        timings = longArrayOf(0L, 40L, 40L, 75L),
        amplitudes = intArrayOf(0, 160, 0, 230),
    )

    override fun playOutOfTokens() = pulse(durationMs = 70L, amplitude = 120)

    private fun pulse(durationMs: Long, amplitude: Int) {
        if (!isEnabled) return
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        }
    }

    private fun waveform(timings: LongArray, amplitudes: IntArray) {
        if (!isEnabled) return
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, -1)
            }
        }
    }
}
