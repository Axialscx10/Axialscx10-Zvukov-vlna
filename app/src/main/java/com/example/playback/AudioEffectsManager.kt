package com.example.playback

import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.media3.common.C
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Manages SoundWave's audio DSP pipeline attached to ExoPlayer's audio session ID.
 *
 * Architecture:
 * - On Android 9+ (API 28+), uses [DynamicsProcessing] for a true 10-band PostEQ (31 Hz..16 kHz)
 *   plus clean input gain and a soft-knee anti-clipping Limiter (no legacy BassBoost double-stacking).
 * - On older devices (API 24-27) or OEM HALs lacking DynamicsProcessing, seamlessly falls back to
 *   hardware [Equalizer] (with log-frequency Voronoi band mapping) + lazy [LoudnessEnhancer].
 * - Bypasses audio effects cleanly (releasing AudioEffect objects) whenever EQ is disabled or flat
 *   with no positive boost needed, keeping untouched FLAC bit-transparent.
 * - Preamp / Auto-Gain headroom / ReplayGain negative gain is applied ONCE cleanly via
 *   `player.volume` (0.20f..1.0f), while positive gain is applied in the DSP stage.
 */
object AudioEffectsManager {
    private val UI_TARGET_FREQS_HZ = floatArrayOf(
        31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
    )
    private val POST_EQ_CUTOFF_HZ = floatArrayOf(
        44f, 88f, 177f, 354f, 707f, 1414f, 2828f, 5657f, 11314f, 20000f
    )

    private var dynamicsProcessingHandle: Any? = null
    private var dynamicsUnsupportedForSession: Boolean = false
    private var isTvOutput: Boolean = false
    private var equalizer: Equalizer? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var currentAudioSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    private var masterEnabled: Boolean = true
    private var bandLevels: List<Float> = List(10) { 0f }
    private var preampDb: Float = 0f
    private var subBassBoostDb: Float = 0.0f
    private var spatialEnabled: Boolean = false
    private var autoGainEnabled: Boolean = true

    private var replayGainEnabled: Boolean = false
    private var replayGainMode: String = "Album Gain (Zachová dynamiku)"
    private var replayGainPreampDb: Float = 0f
    private var activeTrackRgDb: Float? = null
    private var activeAlbumRgDb: Float? = null

    private var playerVolumeListener: ((Float) -> Unit)? = null

    @Synchronized
    fun setTvOutput(isTv: Boolean) {
        if (isTvOutput != isTv) {
            isTvOutput = isTv
            if (isTv && dynamicsProcessingHandle != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    dynamicsProcessingHandle?.let { DynamicsProcessingBridge.release(it) }
                }
                dynamicsProcessingHandle = null
            }
            syncDspAttachment()
            notifyPlayerVolume()
        }
    }

    @Synchronized
    fun setPlayerVolumeListener(listener: ((Float) -> Unit)?) {
        playerVolumeListener = listener
        listener?.invoke(computePlayerVolume())
    }

    /**
     * Returns true only when active DSP processing (EQ shaping, positive preamp/ReplayGain boost,
     * sub-bass shelf, spatial virtualizer, or limiter) is needed. Flat 0 dB / disabled EQ stays
     * bypassed so audio plays cleanly through the direct mixer path.
     */
    @Synchronized
    internal fun needsDspAttachment(): Boolean {
        if (!masterEnabled) {
            return replayGainEnabled && effectiveReplayGainDb() > 0.2f
        }
        val effBands = computeEffectiveTenBands(bandLevels, subBassBoostDb, spatialEnabled)
        if (effBands.any { abs(it) > 0.05f }) return true
        if (subBassBoostDb > 0.05f) return true
        if (spatialEnabled) return true
        if (effectivePreampOffsetDb() > 0.2f) return true
        return false
    }

    @Synchronized
    fun activeEngineLabel(): String = when {
        dynamicsProcessingHandle != null -> "10-pásmový DynamicsProcessing DSP"
        equalizer != null || loudnessEnhancer != null || virtualizer != null -> "Hardvérový EQ (TV / HDMI kompatibilný)"
        else -> "Priamy čistý výstup (Bypass)"
    }

    /**
     * Computes digital volume for ExoPlayer (0.20f .. 1.0f).
     * Negative preamp / auto-gain headroom / ReplayGain attenuation is applied here ONCE.
     */
    @Synchronized
    fun computePlayerVolume(): Float {
        if (!masterEnabled && !replayGainEnabled) return 1.0f
        val offsetDb = if (masterEnabled) {
            effectivePreampOffsetDb()
        } else {
            effectiveReplayGainDb()
        }.coerceIn(-12f, 0f)
        if (offsetDb >= -0.05f) return 1.0f
        return 10.0f.pow(offsetDb / 20.0f).coerceIn(0.20f, 1.0f)
    }

    private fun notifyPlayerVolume() {
        val vol = computePlayerVolume()
        playerVolumeListener?.invoke(vol)
    }

    @Synchronized
    fun attachAudioSession(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        val sessionChanged = currentAudioSessionId != audioSessionId
        currentAudioSessionId = audioSessionId
        if (sessionChanged) {
            dynamicsUnsupportedForSession = false
            releaseEffects()
        }
        syncDspAttachment()
        notifyPlayerVolume()
    }

    @Synchronized
    fun onPlaybackResumed() {
        syncDspAttachment()
        notifyPlayerVolume()
    }

    @Synchronized
    private fun syncDspAttachment() {
        if (currentAudioSessionId == C.AUDIO_SESSION_ID_UNSET || currentAudioSessionId == 0) return
        if (!needsDspAttachment()) {
            releaseEffects()
            return
        }
        ensureEngineAttached(currentAudioSessionId)
        applyActiveSettings()
    }

    private fun ensureEngineAttached(audioSessionId: Int) {
        // On Android TV / Google TV, OEM HDMI/ARC/eARC/SPDIF audio HALs frequently construct
        // DynamicsProcessing without throwing an exception, yet output complete silence (0 PCM)
        // when DynamicsProcessing is enabled on the session. On TV we always route through the
        // hardware Equalizer fallback, which works reliably across all TV audio outputs.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !dynamicsUnsupportedForSession && !isTvOutput) {
            if (dynamicsProcessingHandle == null) {
                val created = DynamicsProcessingBridge.tryCreate(audioSessionId)
                if (created != null) {
                    // Clean up fallback EQ/Loudness before activating primary DynamicsProcessing
                    releaseFallbackEqAndLoudness()
                    dynamicsProcessingHandle = created
                } else {
                    dynamicsUnsupportedForSession = true
                }
            }
        }

        // Fallback when API < 28, on Android TV, or when OEM HAL rejects DynamicsProcessing
        if (dynamicsProcessingHandle == null) {
            if (equalizer == null && masterEnabled) {
                try {
                    equalizer = Equalizer(0, audioSessionId).apply { enabled = true }
                } catch (_: Throwable) {
                    equalizer = null
                }
            } else if (!masterEnabled) {
                releaseEqualizerOnly()
            }
            if (!isTvOutput) {
                ensureFallbackLoudnessIfNeeded(audioSessionId)
            } else {
                releaseLoudnessOnly()
            }
        }

        // Lazy Virtualizer only when explicitly turned on (disabled on TV HDMI to avoid mute bugs)
        if (masterEnabled && spatialEnabled && !isTvOutput) {
            if (virtualizer == null) {
                try {
                    @Suppress("DEPRECATION")
                    virtualizer = Virtualizer(0, audioSessionId).apply { enabled = true }
                } catch (_: Throwable) {
                    virtualizer = null
                }
            }
        } else {
            releaseVirtualizerOnly()
        }
    }

    private fun ensureFallbackLoudnessIfNeeded(audioSessionId: Int) {
        val positiveGainDb = if (masterEnabled) effectivePreampOffsetDb() else effectiveReplayGainDb()
        if (positiveGainDb > 0.2f) {
            if (loudnessEnhancer == null) {
                try {
                    loudnessEnhancer = LoudnessEnhancer(audioSessionId)
                } catch (_: Throwable) {
                    loudnessEnhancer = null
                }
            }
        } else {
            releaseLoudnessOnly()
        }
    }

    private fun applyActiveSettings() {
        val effBands = if (masterEnabled) {
            computeEffectiveTenBands(bandLevels, subBassBoostDb, spatialEnabled)
        } else {
            FloatArray(10) { 0f }
        }
        val positivePreampDb = (if (masterEnabled) effectivePreampOffsetDb() else effectiveReplayGainDb())
            .coerceAtLeast(0f)
            .coerceAtMost(9f)
        val useLimiter = masterEnabled && autoGainEnabled && (effBands.any { it > 0.2f } || positivePreampDb > 0.2f)

        val dp = dynamicsProcessingHandle
        if (dp != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val ok = DynamicsProcessingBridge.apply(
                handle = dp,
                bands10 = effBands,
                eqActive = masterEnabled && effBands.any { abs(it) > 0.05f },
                inputGainDb = positivePreampDb,
                limiterEnabled = useLimiter
            )
            if (!ok) {
                DynamicsProcessingBridge.release(dp)
                dynamicsProcessingHandle = null
                dynamicsUnsupportedForSession = true
                if (currentAudioSessionId != C.AUDIO_SESSION_ID_UNSET && currentAudioSessionId != 0) {
                    ensureEngineAttached(currentAudioSessionId)
                }
            }
        }

        if (dynamicsProcessingHandle == null) {
            applyFallbackEqualizerSettings(effBands)
            ensureFallbackLoudnessIfNeeded(currentAudioSessionId)
            applyFallbackLoudnessSettings(positivePreampDb)
        }

        applyVirtualizerSettings()
    }

    @Synchronized
    fun setMasterEnabled(enabled: Boolean) {
        masterEnabled = enabled
        syncDspAttachment()
        notifyPlayerVolume()
    }

    @Synchronized
    fun setBands(bands: List<Float>, preamp: Float) {
        bandLevels = bands
        preampDb = preamp
        syncDspAttachment()
        notifyPlayerVolume()
    }

    @Synchronized
    fun setSubBassBoost(db: Float) {
        subBassBoostDb = db.coerceIn(0f, 10f)
        syncDspAttachment()
        notifyPlayerVolume()
    }

    @Synchronized
    fun setSpatialEnabled(enabled: Boolean) {
        spatialEnabled = enabled
        syncDspAttachment()
    }

    @Synchronized
    fun setAutoGainEnabled(enabled: Boolean) {
        autoGainEnabled = enabled
        syncDspAttachment()
        notifyPlayerVolume()
    }

    @Synchronized
    fun setReplayGain(enabled: Boolean, rgPreampDb: Float, mode: String = replayGainMode) {
        replayGainEnabled = enabled
        replayGainPreampDb = rgPreampDb
        replayGainMode = mode
        syncDspAttachment()
        notifyPlayerVolume()
    }

    @Synchronized
    fun setActiveTrackReplayGain(trackDb: Float?, albumDb: Float?) {
        activeTrackRgDb = trackDb
        activeAlbumRgDb = albumDb
        if (replayGainEnabled) {
            syncDspAttachment()
            notifyPlayerVolume()
        }
    }

    private fun effectiveReplayGainDb(): Float {
        if (!replayGainEnabled) return 0f
        val isTrackMode = replayGainMode.contains("Track", ignoreCase = true) ||
            replayGainMode.contains("Skladba", ignoreCase = true)
        val tagGain = if (isTrackMode) {
            activeTrackRgDb ?: activeAlbumRgDb ?: 0f
        } else {
            activeAlbumRgDb ?: activeTrackRgDb ?: 0f
        }
        return (tagGain + replayGainPreampDb).coerceIn(-12f, 6f)
    }

    internal fun effectivePreampOffsetDb(): Float {
        val effBands = computeEffectiveTenBands(bandLevels, subBassBoostDb, spatialEnabled)
        val maxBoost = (effBands.maxOrNull() ?: 0f).coerceAtLeast(0f)
        val autoGainReduction = if (autoGainEnabled && maxBoost > 3.5f) {
            -((maxBoost - 3.5f) * 0.55f)
        } else {
            0f
        }
        return preampDb + autoGainReduction + effectiveReplayGainDb()
    }

    /**
     * Combines the 10 user EQ sliders with a clean musical Sub-Bass low-shelf (without stacking
     * Android's muddy legacy BassBoost effect) and subtle high-end air lift when Spatial is active.
     */
    internal fun computeEffectiveTenBands(
        uiBands: List<Float>,
        subBassDb: Float,
        spatial: Boolean
    ): FloatArray {
        val cleanSub = subBassDb.coerceIn(0f, 10f)
        return FloatArray(UI_TARGET_FREQS_HZ.size) { idx ->
            val subShelf = if (cleanSub > 0.05f) {
                when (idx) {
                    0 -> cleanSub * 0.85f
                    1 -> cleanSub * 0.55f
                    2 -> cleanSub * 0.20f
                    else -> 0f
                }
            } else {
                0f
            }
            val spatialAir = if (spatial && idx >= 8) 0.8f else 0f
            (uiBands.getOrElse(idx) { 0f } + subShelf + spatialAir).coerceIn(-12f, 12f)
        }
    }

    /**
     * Maps the 10 UI bands (31..16000 Hz) onto [hwCenterFreqsHz] using log-frequency Voronoi
     * buckets (or linear log2 interpolation if hardware has more bands) so every UI slider affects
     * legacy fallback hardware EQs without double bass boost.
     */
    internal fun mapUiBandsToHwBands(
        uiBands: List<Float>,
        hwCenterFreqsHz: FloatArray,
        subBassDb: Float,
        spatial: Boolean
    ): FloatArray {
        val numHw = hwCenterFreqsHz.size
        val result = FloatArray(numHw)
        if (numHw == 0) return result

        val effectiveUi = computeEffectiveTenBands(uiBands, subBassDb, spatial)

        if (numHw == 1) {
            result[0] = effectiveUi.average().toFloat()
            return result
        }

        for (i in 0 until numHw) {
            val lowBound = if (i == 0) 0f else sqrt(hwCenterFreqsHz[i - 1] * hwCenterFreqsHz[i])
            val highBound = if (i == numHw - 1) Float.MAX_VALUE else sqrt(hwCenterFreqsHz[i] * hwCenterFreqsHz[i + 1])

            var sum = 0f
            var count = 0
            for (uIdx in UI_TARGET_FREQS_HZ.indices) {
                val f = UI_TARGET_FREQS_HZ[uIdx]
                val inBucket = if (i == numHw - 1) f >= lowBound else (f >= lowBound && f < highBound)
                if (inBucket) {
                    sum += effectiveUi[uIdx]
                    count++
                }
            }
            result[i] = if (count > 0) {
                sum / count
            } else {
                interpolateLog2(hwCenterFreqsHz[i], effectiveUi)
            }
        }
        return result
    }

    private fun interpolateLog2(freqHz: Float, uiValues: FloatArray): Float {
        val safeF = freqHz.coerceAtLeast(1f)
        if (safeF <= UI_TARGET_FREQS_HZ.first()) return uiValues.first()
        if (safeF >= UI_TARGET_FREQS_HZ.last()) return uiValues.last()
        val logF = ln(safeF.toDouble())
        for (k in 0 until UI_TARGET_FREQS_HZ.size - 1) {
            val f0 = UI_TARGET_FREQS_HZ[k]
            val f1 = UI_TARGET_FREQS_HZ[k + 1]
            if (safeF in f0..f1) {
                val l0 = ln(f0.toDouble())
                val l1 = ln(f1.toDouble())
                val frac = ((logF - l0) / (l1 - l0)).toFloat().coerceIn(0f, 1f)
                return uiValues[k] * (1f - frac) + uiValues[k + 1] * frac
            }
        }
        return uiValues.last()
    }

    private fun applyFallbackEqualizerSettings(effBands10: FloatArray) {
        val eq = equalizer ?: return
        try {
            eq.enabled = masterEnabled
            val numBands = eq.numberOfBands.toInt()
            if (numBands <= 0) return
            val range = eq.bandLevelRange
            val minMb = range[0].toInt()
            val maxMb = range[1].toInt()

            val hwFreqs = FloatArray(numBands) { i ->
                (eq.getCenterFreq(i.toShort()) / 1000f).coerceAtLeast(20f)
            }
            val mappedDb = mapUiBandsToHwBands(
                uiBands = effBands10.toList(),
                hwCenterFreqsHz = hwFreqs,
                subBassDb = 0f, // already incorporated into effBands10
                spatial = false
            )
            for (i in 0 until numBands) {
                val millibels = (mappedDb[i] * 100f).roundToInt().coerceIn(minMb, maxMb).toShort()
                eq.setBandLevel(i.toShort(), millibels)
            }
        } catch (_: Throwable) {}
    }

    private fun applyVirtualizerSettings() {
        val virt = virtualizer ?: return
        try {
            val useHwVirt = masterEnabled && spatialEnabled
            virt.enabled = useHwVirt
            @Suppress("DEPRECATION")
            if (useHwVirt && virt.strengthSupported) {
                virt.setStrength(550.toShort())
            }
        } catch (_: Throwable) {}
    }

    private fun applyFallbackLoudnessSettings(positiveGainDb: Float) {
        val le = loudnessEnhancer ?: return
        try {
            if (positiveGainDb > 0.2f) {
                le.enabled = true
                val targetMb = (positiveGainDb * 100f).roundToInt().coerceIn(0, 900)
                le.setTargetGain(targetMb)
            } else {
                le.setTargetGain(0)
                le.enabled = false
            }
        } catch (_: Throwable) {}
    }

    private fun releaseEqualizerOnly() {
        try {
            equalizer?.enabled = false
            equalizer?.release()
        } catch (_: Throwable) {}
        equalizer = null
    }

    private fun releaseLoudnessOnly() {
        try {
            loudnessEnhancer?.enabled = false
            loudnessEnhancer?.release()
        } catch (_: Throwable) {}
        loudnessEnhancer = null
    }

    private fun releaseVirtualizerOnly() {
        try {
            virtualizer?.enabled = false
            virtualizer?.release()
        } catch (_: Throwable) {}
        virtualizer = null
    }

    private fun releaseFallbackEqAndLoudness() {
        releaseEqualizerOnly()
        releaseLoudnessOnly()
    }

    @Synchronized
    fun releaseEffects() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            dynamicsProcessingHandle?.let { DynamicsProcessingBridge.release(it) }
        }
        dynamicsProcessingHandle = null
        releaseFallbackEqAndLoudness()
        releaseVirtualizerOnly()
    }

    /** Test helper to reset mutable state between unit tests. */
    @Synchronized
    internal fun resetForTest() {
        releaseEffects()
        dynamicsUnsupportedForSession = false
        isTvOutput = false
        currentAudioSessionId = C.AUDIO_SESSION_ID_UNSET
        masterEnabled = true
        bandLevels = List(10) { 0f }
        preampDb = 0f
        subBassBoostDb = 0f
        spatialEnabled = false
        autoGainEnabled = false
        replayGainEnabled = false
        replayGainMode = "Album Gain (Zachová dynamiku)"
        replayGainPreampDb = 0f
        activeTrackRgDb = null
        activeAlbumRgDb = null
        playerVolumeListener = null
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private object DynamicsProcessingBridge {
        fun tryCreate(audioSessionId: Int): Any? {
            return try {
                val postEq = DynamicsProcessing.Eq(true, true, 10)
                for (i in 0 until 10) {
                    postEq.setBand(i, DynamicsProcessing.EqBand(true, POST_EQ_CUTOFF_HZ[i], 0f))
                }
                val limiter = DynamicsProcessing.Limiter(
                    /* inUse = */ true,
                    /* enabled = */ false,
                    /* linkGroup = */ 0,
                    /* attackTime = */ 2f,
                    /* releaseTime = */ 60f,
                    /* ratio = */ 4f,
                    /* threshold = */ -0.5f,
                    /* postGain = */ 0f
                )
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    /* channelCount = */ 2,
                    /* preEqInUse = */ false,
                    /* preEqBandCount = */ 0,
                    /* mbcInUse = */ false,
                    /* mbcBandCount = */ 0,
                    /* postEqInUse = */ true,
                    /* postEqBandCount = */ 10,
                    /* limiterInUse = */ true
                )
                    .setPostEqAllChannelsTo(postEq)
                    .setLimiterAllChannelsTo(limiter)
                    .setInputGainAllChannelsTo(0f)
                    .build()

                DynamicsProcessing(0, audioSessionId, config).apply {
                    enabled = true
                }
            } catch (_: Throwable) {
                null
            }
        }

        fun apply(
            handle: Any,
            bands10: FloatArray,
            eqActive: Boolean,
            inputGainDb: Float,
            limiterEnabled: Boolean
        ): Boolean {
            val dp = handle as? DynamicsProcessing ?: return false
            return try {
                dp.enabled = true
                dp.setInputGainAllChannelsTo(inputGainDb)
                for (i in 0 until 10) {
                    val gain = if (eqActive) bands10.getOrElse(i) { 0f } else 0f
                    dp.setPostEqBandAllChannelsTo(
                        i,
                        DynamicsProcessing.EqBand(eqActive, POST_EQ_CUTOFF_HZ[i], gain)
                    )
                }
                dp.setLimiterAllChannelsTo(
                    DynamicsProcessing.Limiter(
                        /* inUse = */ true,
                        /* enabled = */ limiterEnabled,
                        /* linkGroup = */ 0,
                        /* attackTime = */ 2f,
                        /* releaseTime = */ 60f,
                        /* ratio = */ 4f,
                        /* threshold = */ -0.5f,
                        /* postGain = */ 0f
                    )
                )
                true
            } catch (_: Throwable) {
                false
            }
        }

        fun release(handle: Any) {
            val dp = handle as? DynamicsProcessing ?: return
            try {
                dp.enabled = false
                dp.release()
            } catch (_: Throwable) {}
        }
    }
}
