package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

interface SlotAudioPlayer {
    var isMuted: Boolean
    fun playUiTap()
    fun playSpinTick()
    fun playReelStop(reelIndex: Int)
    fun playSmallWin()
    fun playJackpot()
    fun playOutOfCoins()
    fun playCoinRefill()
    fun playRewardClaimed()
    fun playAchievementUnlocked()
    fun release()
}

/**
 * Pure Kotlin PCM sound synthesizer using Android's AudioTrack.
 * Generates crisp retro Neon Arcade sound effects at runtime without external audio files.
 */
class SlotSoundEngine : SlotAudioPlayer {

    override var isMuted: Boolean = false

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val sampleRate = 22050

    private val uiTapClip by lazy { synthesizeTone(frequencyHz = 740.0, durationMs = 20, volume = 0.18f) }
    private val spinTickClip by lazy { synthesizeTone(frequencyHz = 620.0, durationMs = 24, volume = 0.22f) }
    private val reelStopClips by lazy {
        listOf(
            synthesizeTone(frequencyHz = 330.0, durationMs = 65, volume = 0.32f),
            synthesizeTone(frequencyHz = 392.0, durationMs = 65, volume = 0.32f),
            synthesizeTone(frequencyHz = 494.0, durationMs = 75, volume = 0.36f),
        )
    }
    private val smallWinClip by lazy {
        synthesizeSequence(
            notes = listOf(523.25 to 85, 659.25 to 85, 783.99 to 165),
            volume = 0.36f,
        )
    }
    private val jackpotClip by lazy {
        synthesizeSequence(
            notes = listOf(
                523.25 to 75,
                659.25 to 75,
                783.99 to 75,
                1046.50 to 115,
                783.99 to 75,
                1046.50 to 230,
            ),
            volume = 0.42f,
        )
    }
    private val outOfCoinsClip by lazy {
        synthesizeSequence(
            notes = listOf(349.23 to 130, 261.63 to 220),
            volume = 0.32f,
        )
    }
    private val coinRefillClip by lazy {
        synthesizeSequence(
            notes = listOf(783.99 to 75, 1046.50 to 140),
            volume = 0.34f,
        )
    }
    private val rewardClaimedClip by lazy {
        synthesizeSequence(
            notes = listOf(587.33 to 75, 739.99 to 75, 880.00 to 90, 1174.66 to 180),
            volume = 0.38f,
        )
    }
    private val achievementClip by lazy {
        synthesizeSequence(
            notes = listOf(659.25 to 70, 783.99 to 70, 987.77 to 80, 1318.51 to 190),
            volume = 0.38f,
        )
    }

    override fun playUiTap() = playClip(uiTapClip)

    override fun playSpinTick() = playClip(spinTickClip)

    override fun playReelStop(reelIndex: Int) {
        val clip = reelStopClips.getOrElse(reelIndex) { reelStopClips.last() }
        playClip(clip)
    }

    override fun playSmallWin() = playClip(smallWinClip)

    override fun playJackpot() = playClip(jackpotClip)

    override fun playOutOfCoins() = playClip(outOfCoinsClip)

    override fun playCoinRefill() = playClip(coinRefillClip)

    override fun playRewardClaimed() = playClip(rewardClaimedClip)

    override fun playAchievementUnlocked() = playClip(achievementClip)

    override fun release() {
        executor.shutdownNow()
    }

    private fun playClip(samples: ShortArray) {
        if (isMuted || executor.isShutdown) return
        executor.execute {
            runCatching {
                val bufferSizeBytes = samples.size * 2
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
                    .setBufferSizeInBytes(bufferSizeBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / sampleRate
                Thread.sleep(durationMs + 30L)
                track.stop()
                track.release()
            }
        }
    }

    private fun synthesizeTone(frequencyHz: Double, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val envelope = when {
                progress < 0.08 -> progress / 0.08
                else -> 1.0 - ((progress - 0.08) / 0.92)
            }.coerceIn(0.0, 1.0)
            val angle = 2.0 * PI * frequencyHz * i / sampleRate
            val wave = 0.8 * sin(angle) + 0.2 * sin(angle * 2.0)
            out[i] = (wave * envelope * volume * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeSequence(notes: List<Pair<Double, Int>>, volume: Float): ShortArray {
        val clips = notes.map { (freq, ms) -> synthesizeTone(freq, ms, volume) }
        val total = clips.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (clip in clips) {
            clip.copyInto(result, destinationOffset = offset)
            offset += clip.size
        }
        return result
    }
}
