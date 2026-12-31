package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight offline chiptune synthesizer using AudioTrack.
 * Generates crisp retro square/triangle/noise sound effects with zero external audio assets.
 */
class RetroSoundEngine {
    private val sampleRate = 22050
    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    var isMusicMuted: Boolean = false

    @Volatile
    private var musicZoneKey: String = "VILLAGE"

    private var musicThread: Thread? = null
    private var musicRunning: Boolean = false

    fun startMusicLoop(zoneKey: String) {
        musicZoneKey = zoneKey
        if (musicRunning) return
        musicRunning = true
        musicThread = Thread {
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(sampleRate)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                musicRunning = false
                return@Thread
            }
            var step = 0
            try {
                track.play()
                while (musicRunning && !Thread.currentThread().isInterrupted) {
                    if (isMuted || isMusicMuted) {
                        Thread.sleep(220L)
                        continue
                    }
                    val pattern = when (musicZoneKey) {
                        "VILLAGE" -> floatArrayOf(392f, 493.88f, 587.33f, 493.88f, 329.63f, 392f, 493.88f, 392f)
                        "WOODS" -> floatArrayOf(329.63f, 392f, 493.88f, 523.25f, 440f, 392f, 329.63f, 293.66f)
                        "CAVERN" -> floatArrayOf(293.66f, 440f, 523.25f, 587.33f, 440f, 349.23f, 329.63f, 261.63f)
                        else -> floatArrayOf(220f, 261.63f, 293.66f, 261.63f, 196f, 246.94f, 220f, 164.81f)
                    }
                    val freq = pattern[step % pattern.size]
                    step++
                    val noteMs = if (musicZoneKey == "VILLAGE") 420 else 360
                    val samples = generateSoftArpeggio(freq, noteMs, 0.055f)
                    track.write(samples, 0, samples.size)
                }
            } catch (_: Throwable) {
            } finally {
                musicRunning = false
                try {
                    track.stop()
                } catch (_: Throwable) {
                }
                track.release()
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun setMusicZone(zoneKey: String) {
        musicZoneKey = zoneKey
    }

    fun stopMusic() {
        musicRunning = false
        musicThread?.interrupt()
        musicThread = null
    }

    private fun generateSoftArpeggio(freq: Float, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val data = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            phase += 2.0 * PI * freq / sampleRate
            val env = (sin(t * PI)).toFloat().coerceIn(0f, 1f)
            val tri = (2.0 / PI * kotlin.math.asin(sin(phase))).toFloat()
            data[i] = (tri * volume * env * Short.MAX_VALUE).toInt().toShort()
        }
        return data
    }

    fun playSpell() = playAsync {
        writePcm(generateSweep(620f, 1180f, 130, 0.20f, Wave.TRIANGLE))
    }

    fun playCrit() = playAsync {
        writePcm(generateNotes(listOf(523f to 40, 784f to 75), 0.26f, Wave.SQUARE))
    }

    fun playSlash() = playAsync {
        val tone = generateSweep(
            startFreq = 520f,
            endFreq = 160f,
            durationMs = 90,
            volume = 0.22f,
            wave = Wave.NOISE_MIX
        )
        writePcm(tone)
    }

    fun playHit() = playAsync {
        writePcm(generateSweep(240f, 80f, 85, 0.28f, Wave.SQUARE))
    }

    fun playPlayerHurt() = playAsync {
        writePcm(generateSweep(190f, 65f, 150, 0.30f, Wave.SQUARE))
    }

    fun playCoin() = playAsync {
        writePcm(generateNotes(listOf(988f to 55, 1319f to 95), 0.20f, Wave.SQUARE))
    }

    fun playHeal() = playAsync {
        writePcm(
            generateNotes(
                listOf(523f to 70, 659f to 70, 784f to 70, 1047f to 130),
                0.20f,
                Wave.TRIANGLE
            )
        )
    }

    fun playChest() = playAsync {
        writePcm(
            generateNotes(
                listOf(440f to 80, 554f to 80, 659f to 80, 880f to 210),
                0.24f,
                Wave.SQUARE
            )
        )
    }

    fun playLevelUp() = playAsync {
        writePcm(
            generateNotes(
                listOf(523f to 85, 659f to 85, 784f to 85, 659f to 65, 1047f to 250),
                0.24f,
                Wave.SQUARE
            )
        )
    }

    fun playUnlock() = playAsync {
        writePcm(generateNotes(listOf(330f to 80, 440f to 80, 660f to 140), 0.22f, Wave.SQUARE))
    }

    fun playExplosion() = playAsync {
        writePcm(generateSweep(180f, 42f, 260, 0.32f, Wave.NOISE_MIX))
    }

    fun playDash() = playAsync {
        writePcm(generateSweep(300f, 580f, 70, 0.14f, Wave.TRIANGLE))
    }

    fun playClick() = playAsync {
        writePcm(generateNotes(listOf(660f to 35), 0.12f, Wave.SQUARE))
    }

    fun playVictory() = playAsync {
        writePcm(
            generateNotes(
                listOf(
                    523f to 110, 659f to 110, 784f to 110,
                    1047f to 180, 784f to 90, 1047f to 340
                ),
                0.25f,
                Wave.SQUARE
            )
        )
    }

    fun release() {
        stopMusic()
        executor.shutdownNow()
    }

    private fun playAsync(block: () -> Unit) {
        if (isMuted || executor.isShutdown) return
        try {
            executor.execute {
                try {
                    block()
                } catch (_: Throwable) {
                    // Ignore transient audio device errors
                }
            }
        } catch (_: Throwable) {
        }
    }

    private enum class Wave { SQUARE, TRIANGLE, NOISE_MIX }

    private fun generateSweep(
        startFreq: Float,
        endFreq: Float,
        durationMs: Int,
        volume: Float,
        wave: Wave
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val data = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1f - t).coerceIn(0f, 1f)
            val raw = sampleWave(phase, wave)
            data[i] = (raw * volume * env * Short.MAX_VALUE).toInt().toShort()
        }
        return data
    }

    private fun generateNotes(
        notes: List<Pair<Float, Int>>,
        volume: Float,
        wave: Wave
    ): ShortArray {
        val total = notes.sumOf { (sampleRate * it.second) / 1000 }
        val data = ShortArray(total)
        var idx = 0
        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                phase += 2.0 * PI * freq / sampleRate
                val env = (1f - t * 0.65f).coerceIn(0f, 1f)
                data[idx++] = (sampleWave(phase, wave) * volume * env * Short.MAX_VALUE)
                    .toInt().toShort()
            }
        }
        return data
    }

    private fun sampleWave(phase: Double, wave: Wave): Float = when (wave) {
        Wave.SQUARE -> if (sin(phase) >= 0.0) 0.7f else -0.7f
        Wave.TRIANGLE -> (2.0 / PI * kotlin.math.asin(sin(phase))).toFloat()
        Wave.NOISE_MIX -> {
            val noise = Random.nextFloat() * 2f - 1f
            val sq = if (sin(phase) >= 0.0) 0.6f else -0.6f
            noise * 0.65f + sq * 0.35f
        }
    }

    private fun writePcm(samples: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(minBuf, samples.size * 2)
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
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L / sampleRate) + 25L
            Thread.sleep(sleepMs)
        } finally {
            try {
                track.stop()
            } catch (_: Throwable) {
            }
            track.release()
        }
    }
}
