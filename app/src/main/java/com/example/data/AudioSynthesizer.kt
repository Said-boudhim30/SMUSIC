package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.sin

/**
 * Generates clean, musical 16-bit PCM WAV loops in the app's internal audio cache
 * so bundled tracks play real, rich multi-harmonic audio through Media3 ExoPlayer
 * and respond immediately to the 10-band Equalizer and Visualizer even completely offline.
 */
object AudioSynthesizer {
    private const val SAMPLE_RATE = 22050
    private const val CHANNELS = 2

    data class SynthPreset(
        val fileName: String,
        val rootHz: Double,
        val chordRatios: List<Double>,
        val arpPattern: List<Double>,
        val tempoBpm: Double,
        val warmth: Double
    )

    private val PRESETS = listOf(
        SynthPreset("track_morning_canopy.wav", 220.0, listOf(1.0, 1.2, 1.5, 1.8), listOf(1.0, 1.5, 1.8, 2.0), 84.0, 0.8),
        SynthPreset("track_terracotta_dusk.wav", 196.0, listOf(1.0, 1.25, 1.5, 1.875), listOf(1.25, 1.5, 2.0, 1.875), 92.0, 0.7),
        SynthPreset("track_sage_rain.wav", 174.61, listOf(1.0, 1.189, 1.498, 1.782), listOf(1.0, 1.498, 2.0, 1.782), 72.0, 0.9),
        SynthPreset("track_midnight_modular.wav", 146.83, listOf(1.0, 1.2, 1.5, 2.0), listOf(1.0, 1.5, 2.0, 2.4), 116.0, 0.5),
        SynthPreset("track_atlas_breeze.wav", 246.94, listOf(1.0, 1.25, 1.5, 1.875), listOf(1.0, 1.25, 1.5, 2.0), 98.0, 0.75),
        SynthPreset("track_velvet_vinyl.wav", 164.81, listOf(1.0, 1.189, 1.498, 1.782), listOf(1.189, 1.498, 1.782, 2.0), 80.0, 0.85),
        SynthPreset("track_radio_lounge.wav", 207.65, listOf(1.0, 1.25, 1.5, 1.875), listOf(1.0, 1.5, 1.875, 2.5), 104.0, 0.7),
        SynthPreset("track_podcast_intro.wav", 261.63, listOf(1.0, 1.25, 1.5), listOf(1.0, 1.25, 1.5, 2.0), 90.0, 0.8)
    )

    suspend fun ensureBundledAudioReady(context: Context): Map<String, String> = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "smusic_audio").apply { mkdirs() }
        val result = mutableMapOf<String, String>()
        for (preset in PRESETS) {
            val outFile = File(dir, preset.fileName)
            if (!outFile.exists() || outFile.length() < 1024L) {
                writeMusicalWav(outFile, preset, durationSeconds = 12)
            }
            result[preset.fileName] = Uri.fromFile(outFile).toString()
        }
        result
    }

    private fun writeMusicalWav(file: File, preset: SynthPreset, durationSeconds: Int) {
        val totalFrames = SAMPLE_RATE * durationSeconds
        val dataBytes = totalFrames * CHANNELS * 2
        val pcm = ByteArray(44 + dataBytes)

        // WAV RIFF Header
        writeAscii(pcm, 0, "RIFF")
        writeIntLE(pcm, 4, 36 + dataBytes)
        writeAscii(pcm, 8, "WAVE")
        writeAscii(pcm, 12, "fmt ")
        writeIntLE(pcm, 16, 16) // PCM chunk size
        writeShortLE(pcm, 20, 1) // PCM format
        writeShortLE(pcm, 22, CHANNELS)
        writeIntLE(pcm, 24, SAMPLE_RATE)
        writeIntLE(pcm, 28, SAMPLE_RATE * CHANNELS * 2)
        writeShortLE(pcm, 32, CHANNELS * 2)
        writeShortLE(pcm, 34, 16) // Bits per sample
        writeAscii(pcm, 36, "data")
        writeIntLE(pcm, 40, dataBytes)

        val stepSeconds = 60.0 / preset.tempoBpm / 2.0
        val fadeSamples = SAMPLE_RATE / 4

        var offset = 44
        for (i in 0 until totalFrames) {
            val t = i.toDouble() / SAMPLE_RATE
            val stepIndex = (t / stepSeconds).toInt() % preset.arpPattern.size
            val localStepT = (t % stepSeconds) / stepSeconds
            val arpEnv = sin(PI * localStepT).coerceAtLeast(0.0)

            // Pad chord
            var pad = 0.0
            for ((idx, ratio) in preset.chordRatios.withIndex()) {
                val freq = preset.rootHz * ratio * 0.5
                val detune = if (idx % 2 == 0) 0.998 else 1.002
                pad += sin(2.0 * PI * freq * detune * t) * 0.14
            }

            // Warm sub-bass pulse
            val subFreq = preset.rootHz * 0.25
            val sub = sin(2.0 * PI * subFreq * t) * 0.22

            // Plucky melodic arpeggio
            val arpFreq = preset.rootHz * preset.arpPattern[stepIndex]
            val arp = (sin(2.0 * PI * arpFreq * t) + 0.35 * sin(4.0 * PI * arpFreq * t)) * arpEnv * 0.18

            // Gentle stereo width
            val panL = 0.85 + 0.15 * sin(2.0 * PI * 0.25 * t)
            val panR = 0.85 - 0.15 * sin(2.0 * PI * 0.25 * t)

            val masterEnv = when {
                i < fadeSamples -> i.toDouble() / fadeSamples
                i > totalFrames - fadeSamples -> (totalFrames - i).toDouble() / fadeSamples
                else -> 1.0
            }

            val sampleL = ((pad + sub + arp * panL) * masterEnv * 26000.0).toInt().coerceIn(-32767, 32767)
            val sampleR = ((pad + sub + arp * panR) * masterEnv * 26000.0).toInt().coerceIn(-32767, 32767)

            pcm[offset++] = (sampleL and 0xFF).toByte()
            pcm[offset++] = ((sampleL shr 8) and 0xFF).toByte()
            pcm[offset++] = (sampleR and 0xFF).toByte()
            pcm[offset++] = ((sampleR shr 8) and 0xFF).toByte()
        }

        FileOutputStream(file).use { it.write(pcm) }
    }

    private fun writeAscii(buf: ByteArray, offset: Int, text: String) {
        for (i in text.indices) {
            buf[offset + i] = text[i].code.toByte()
        }
    }

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value shr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value shr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }
}
