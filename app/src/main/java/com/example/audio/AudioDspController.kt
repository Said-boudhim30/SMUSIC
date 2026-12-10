package com.example.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.media.audiofx.Visualizer
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Manages real Android AudioEffect DSP (Equalizer, BassBoost, Virtualizer) and Visualizer
 * attached to Media3 ExoPlayer's audioSessionId.
 */
class AudioDspController(private val context: Context) {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var visualizer: Visualizer? = null
    private var currentSessionId: Int = 0

    private val _spectrumBins = MutableStateFlow(List(32) { 0.12f })
    val spectrumBins: StateFlow<List<Float>> = _spectrumBins.asStateFlow()

    private val _hardwareVisualizerActive = MutableStateFlow(false)
    val hardwareVisualizerActive: StateFlow<Boolean> = _hardwareVisualizerActive.asStateFlow()

    private var lastBandsDb: List<Float> = List(10) { 0f }
    private var lastPreampDb: Float = 0f
    private var lastEqEnabled: Boolean = true
    private var lastBassStrength: Int = 250
    private var lastVirtualizerStrength: Int = 200

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
        releaseEffects()
        currentSessionId = audioSessionId

        runCatching {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = lastEqEnabled
            }
            applyEqualizerBands(lastBandsDb, lastPreampDb, lastEqEnabled)
        }

        runCatching {
            bassBoost = BassBoost(0, audioSessionId).apply {
                if (strengthSupported) setStrength(lastBassStrength.toShort())
                enabled = lastEqEnabled && lastBassStrength > 0
            }
        }

        runCatching {
            virtualizer = Virtualizer(0, audioSessionId).apply {
                if (strengthSupported) setStrength(lastVirtualizerStrength.toShort())
                enabled = lastEqEnabled && lastVirtualizerStrength > 0
            }
        }

        tryAttachVisualizer()
    }

    fun tryAttachVisualizer() {
        if (currentSessionId <= 0) return
        val hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasMicPermission) {
            _hardwareVisualizerActive.value = false
            return
        }
        runCatching {
            visualizer?.release()
            val v = Visualizer(currentSessionId)
            val sizes = Visualizer.getCaptureSizeRange()
            if (sizes.size >= 2) {
                v.captureSize = 512.coerceIn(sizes[0], sizes[1])
            }
            v.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(
                        visualizer: Visualizer?,
                        waveform: ByteArray?,
                        samplingRate: Int
                    ) {}

                    override fun onFftDataCapture(
                        visualizer: Visualizer?,
                        fft: ByteArray?,
                        samplingRate: Int
                    ) {
                        if (fft == null || fft.size < 64) return
                        val bins = MutableList(32) { idx ->
                            val re = fft.getOrNull(idx * 2 + 2)?.toFloat() ?: 0f
                            val im = fft.getOrNull(idx * 2 + 3)?.toFloat() ?: 0f
                            val mag = hypot(re, im) / 96f
                            mag.coerceIn(0.06f, 1.0f)
                        }
                        _spectrumBins.value = bins
                    }
                },
                Visualizer.getMaxCaptureRate() / 2,
                false,
                true
            )
            v.enabled = true
            visualizer = v
            _hardwareVisualizerActive.value = true
        }.onFailure {
            _hardwareVisualizerActive.value = false
        }
    }

    fun applySettings(settings: com.example.data.AppSettings) {
        lastBandsDb = settings.eqBandsDb
        lastPreampDb = settings.preampDb
        lastEqEnabled = settings.eqEnabled
        lastBassStrength = settings.bassBoostStrength
        lastVirtualizerStrength = settings.virtualizerStrength

        applyEqualizerBands(settings.eqBandsDb, settings.preampDb, settings.eqEnabled)
        runCatching {
            bassBoost?.let {
                if (it.strengthSupported) it.setStrength(settings.bassBoostStrength.toShort())
                it.enabled = settings.eqEnabled && settings.bassBoostStrength > 0
            }
        }
        runCatching {
            virtualizer?.let {
                if (it.strengthSupported) it.setStrength(settings.virtualizerStrength.toShort())
                it.enabled = settings.eqEnabled && settings.virtualizerStrength > 0
            }
        }
    }

    private fun applyEqualizerBands(bands10Db: List<Float>, preampDb: Float, enabled: Boolean) {
        val eq = equalizer ?: return
        runCatching {
            eq.enabled = enabled
            val numBands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minMb = range[0].toInt()
            val maxMb = range[1].toInt()
            for (b in 0 until numBands) {
                val mappedIdx = ((b.toFloat() / numBands.coerceAtLeast(1)) * bands10Db.size)
                    .toInt()
                    .coerceIn(0, bands10Db.lastIndex)
                val targetDb = bands10Db[mappedIdx] + (preampDb * 0.5f)
                val targetMb = (targetDb * 100f).toInt().coerceIn(minMb, maxMb)
                eq.setBandLevel(b.toShort(), targetMb.toShort())
            }
        }
    }

    /**
     * Provides smooth playback-synchronized spectrum energy shaped by the active EQ curve
     * when hardware Visualizer isn't active or permission is not yet granted.
     */
    fun updateFallbackSpectrum(positionMs: Long, isPlaying: Boolean, bpm: Int) {
        if (_hardwareVisualizerActive.value) return
        if (!isPlaying) {
            _spectrumBins.value = _spectrumBins.value.map { (it * 0.85f).coerceAtLeast(0.06f) }
            return
        }
        val t = positionMs / 1000.0
        val beatFreq = bpm / 60.0
        val pulse = 0.5 + 0.5 * sin(2.0 * PI * beatFreq * t)
        val bins = List(32) { idx ->
            val eqIdx = (idx * 10 / 32).coerceIn(0, lastBandsDb.lastIndex)
            val eqBoost = 1f + (lastBandsDb[eqIdx] / 24f)
            val wave = abs(sin(t * (2.4 + idx * 0.31) + idx * 0.45)).toFloat()
            val energy = (0.18f + 0.52f * wave * (0.65f + 0.35f * pulse.toFloat())) * eqBoost
            energy.coerceIn(0.08f, 1.0f)
        }
        _spectrumBins.value = bins
    }

    fun releaseEffects() {
        runCatching { visualizer?.enabled = false; visualizer?.release() }
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        visualizer = null
        equalizer = null
        bassBoost = null
        virtualizer = null
        currentSessionId = 0
        _hardwareVisualizerActive.value = false
    }
}
