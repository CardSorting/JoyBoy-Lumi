package com.lumi.joy.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * High-performance 8-bit Chiptune Audio Synthesizer for LUMI-JOY.
 * Directly synthesizes authentic Game Boy audio channels (Square wave, Pulse wave, Triangle wave, Noise)
 * using low-latency native Android AudioTrack.
 */
class ChiptuneAudioSynthesizer {

    private val sampleRate = 44100
    private val scope = CoroutineScope(Dispatchers.Default)

    enum class SoundFx {
        BOOT_JINGLE,
        BUTTON_TICK,
        CARTRIDGE_INSERT,
        CARTRIDGE_EJECT,
        VOICE_START_CHIME,
        VOICE_STOP_CHIME,
        JUMP,
        COIN,
        LASER,
        EXPLOSION,
        POWERUP,
        GAME_OVER,
        VICTORY_FANFARE,
        REWIND_TAPE
    }

    /**
     * Plays a preset 8-bit chiptune sound effect asynchronously.
     */
    fun play(fx: SoundFx) {
        scope.launch {
            try {
                val pcm = when (fx) {
                    SoundFx.BOOT_JINGLE -> synthesizeBootJingle()
                    SoundFx.BUTTON_TICK -> synthesizeButtonTick()
                    SoundFx.CARTRIDGE_INSERT -> synthesizeCartridgeInsert()
                    SoundFx.CARTRIDGE_EJECT -> synthesizeCartridgeEject()
                    SoundFx.VOICE_START_CHIME -> synthesizeVoiceStartChime()
                    SoundFx.VOICE_STOP_CHIME -> synthesizeVoiceStopChime()
                    SoundFx.JUMP -> synthesizeJumpSound()
                    SoundFx.COIN -> synthesizeCoinSound()
                    SoundFx.LASER -> synthesizeLaserSound()
                    SoundFx.EXPLOSION -> synthesizeExplosionSound()
                    SoundFx.POWERUP -> synthesizePowerupSound()
                    SoundFx.GAME_OVER -> synthesizeGameOverSound()
                    SoundFx.VICTORY_FANFARE -> synthesizeVictoryFanfare()
                    SoundFx.REWIND_TAPE -> synthesizeRewindSound()
                }
                playPcm(pcm)
            } catch (e: Exception) {
                // Ignore audio playback error
            }
        }
    }

    private fun playPcm(pcmData: ShortArray) {
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = pcmData.size.coerceAtLeast(minBufferSize)

        val audioTrack = AudioTrack.Builder()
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
            .setBufferSizeInBytes(bufferSize * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(pcmData, 0, pcmData.size)
        audioTrack.play()
        
        // Auto-release after playing
        scope.launch {
            kotlinx.coroutines.delay((pcmData.size.toFloat() / sampleRate * 1000).toLong() + 50)
            audioTrack.release()
        }
    }

    // MARK: - Chiptune Waveform Generators

    private fun synthesizeBootJingle(): ShortArray {
        // Iconic Nintendo/GameBoy dual-tone ding (523Hz C5 -> 1046Hz C6)
        val duration = 0.6f
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)

        val half = totalSamples / 2
        for (i in 0 until half) {
            val freq = 523.25
            val sample = squareWave(i, freq, duty = 0.5) * envelope(i, half)
            buffer[i] = (sample * 16000).toInt().toShort()
        }
        for (i in half until totalSamples) {
            val freq = 1046.50
            val sample = squareWave(i, freq, duty = 0.5) * envelope(i - half, half)
            buffer[i] = (sample * 18000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeButtonTick(): ShortArray {
        val totalSamples = (sampleRate * 0.015f).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val freq = 880.0
            val sample = squareWave(i, freq, duty = 0.25) * envelope(i, totalSamples)
            buffer[i] = (sample * 8000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeCartridgeInsert(): ShortArray {
        // Heavy mechanical snap: low thud + metallic scrape
        val totalSamples = (sampleRate * 0.08f).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val noise = (Random.nextDouble(-1.0, 1.0) * 0.7).toFloat()
            val pulse = squareWave(i, 140.0, duty = 0.5).toFloat() * 0.5f
            val sample = (noise + pulse) * envelope(i, totalSamples)
            buffer[i] = (sample * 16000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeCartridgeEject(): ShortArray {
        val totalSamples = (sampleRate * 0.06f).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val sample = squareWave(i, 320.0, duty = 0.125) * envelope(i, totalSamples)
            buffer[i] = (sample * 12000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeVoiceStartChime(): ShortArray {
        // Ascending chime D5 (587Hz) -> A5 (880Hz)
        val totalSamples = (sampleRate * 0.18f).toInt()
        val buffer = ShortArray(totalSamples)
        val half = totalSamples / 2
        for (i in 0 until half) {
            val sample = sin(2 * PI * 587.33 * i / sampleRate).toFloat() * envelope(i, half)
            buffer[i] = (sample * 14000).toInt().toShort()
        }
        for (i in half until totalSamples) {
            val sample = sin(2 * PI * 880.0 * (i - half) / sampleRate).toFloat() * envelope(i - half, half)
            buffer[i] = (sample * 16000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeVoiceStopChime(): ShortArray {
        // Descending chime E5 (659Hz) -> A4 (440Hz)
        val totalSamples = (sampleRate * 0.18f).toInt()
        val buffer = ShortArray(totalSamples)
        val half = totalSamples / 2
        for (i in 0 until half) {
            val sample = sin(2 * PI * 659.25 * i / sampleRate).toFloat() * envelope(i, half)
            buffer[i] = (sample * 14000).toInt().toShort()
        }
        for (i in half until totalSamples) {
            val sample = sin(2 * PI * 440.0 * (i - half) / sampleRate).toFloat() * envelope(i - half, half)
            buffer[i] = (sample * 14000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeJumpSound(): ShortArray {
        // Fast pitch slide upward 150Hz -> 600Hz
        val totalSamples = (sampleRate * 0.15f).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples
            val freq = 150.0 + progress * 450.0
            val sample = squareWave(i, freq, duty = 0.5) * envelope(i, totalSamples)
            buffer[i] = (sample * 14000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeCoinSound(): ShortArray {
        // 8-bit classic 2-tone ping (B5 987Hz -> E6 1318Hz)
        val totalSamples = (sampleRate * 0.22f).toInt()
        val buffer = ShortArray(totalSamples)
        val split = (totalSamples * 0.25).toInt()
        for (i in 0 until split) {
            val sample = squareWave(i, 987.77, duty = 0.5) * envelope(i, split)
            buffer[i] = (sample * 15000).toInt().toShort()
        }
        for (i in split until totalSamples) {
            val sample = squareWave(i - split, 1318.51, duty = 0.5) * envelope(i - split, totalSamples - split)
            buffer[i] = (sample * 18000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeLaserSound(): ShortArray {
        // Fast downward pitch sweep 900Hz -> 100Hz
        val totalSamples = (sampleRate * 0.12f).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples
            val freq = 900.0 - progress * 800.0
            val sample = squareWave(i, freq, duty = 0.25) * envelope(i, totalSamples)
            buffer[i] = (sample * 16000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeExplosionSound(): ShortArray {
        // Noise channel with exponential decay
        val totalSamples = (sampleRate * 0.35f).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val noise = Random.nextDouble(-1.0, 1.0).toFloat()
            val sample = noise * envelope(i, totalSamples)
            buffer[i] = (sample * 18000).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizePowerupSound(): ShortArray {
        // 4-step ascending arpeggio (C4, E4, G4, C5)
        val notes = listOf(261.63, 329.63, 392.00, 523.25)
        val noteSamples = (sampleRate * 0.08f).toInt()
        val buffer = ShortArray(noteSamples * notes.size)
        notes.forEachIndexed { index, freq ->
            val offset = index * noteSamples
            for (i in 0 until noteSamples) {
                val sample = squareWave(i, freq, duty = 0.5) * envelope(i, noteSamples)
                buffer[offset + i] = (sample * 16000).toInt().toShort()
            }
        }
        return buffer
    }

    private fun synthesizeGameOverSound(): ShortArray {
        // Descending chromatic sad trombone
        val notes = listOf(392.00, 370.00, 349.23, 311.13)
        val noteSamples = (sampleRate * 0.18f).toInt()
        val buffer = ShortArray(noteSamples * notes.size)
        notes.forEachIndexed { index, freq ->
            val offset = index * noteSamples
            for (i in 0 until noteSamples) {
                val sample = squareWave(i, freq, duty = 0.5) * envelope(i, noteSamples)
                buffer[offset + i] = (sample * 15000).toInt().toShort()
            }
        }
        return buffer
    }

    private fun synthesizeVictoryFanfare(): ShortArray {
        // Upbeat victory chords (C5, G4, C5, E5, G5)
        val notes = listOf(523.25, 392.00, 523.25, 659.25, 783.99)
        val noteSamples = (sampleRate * 0.12f).toInt()
        val buffer = ShortArray(noteSamples * notes.size)
        notes.forEachIndexed { index, freq ->
            val offset = index * noteSamples
            for (i in 0 until noteSamples) {
                val sample = squareWave(i, freq, duty = 0.5) * envelope(i, noteSamples)
                buffer[offset + i] = (sample * 18000).toInt().toShort()
            }
        }
        return buffer
    }

    private fun synthesizeRewindSound(): ShortArray {
        // Fast oscillating reverse tape effect
        val totalSamples = (sampleRate * 0.25f).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples
            val freq = 400.0 + sin(progress * 40 * PI) * 300.0
            val sample = squareWave(i, freq, duty = 0.25) * envelope(i, totalSamples)
            buffer[i] = (sample * 14000).toInt().toShort()
        }
        return buffer
    }

    // MARK: - Waveform Math Helpers

    private fun squareWave(sampleIndex: Int, frequency: Double, duty: Double = 0.5): Float {
        val period = sampleRate / frequency
        val pos = (sampleIndex % period) / period
        return if (pos < duty) 1.0f else -1.0f
    }

    private fun envelope(sampleIndex: Int, totalSamples: Int): Float {
        val decay = 1.0f - (sampleIndex.toFloat() / totalSamples)
        return decay.coerceIn(0.0f, 1.0f)
    }
}
