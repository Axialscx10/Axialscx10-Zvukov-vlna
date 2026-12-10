package com.example.playback

import android.os.SystemClock
import kotlin.math.log10

data class AudioMeterSnapshot(
    val leftVuDb: Float = AudioMeterBus.VU_MIN_DB,
    val rightVuDb: Float = AudioMeterBus.VU_MIN_DB,
    val leftPeakDb: Float = AudioMeterBus.VU_MIN_DB,
    val rightPeakDb: Float = AudioMeterBus.VU_MIN_DB,
    val isActive: Boolean = false
)

/**
 * Lock-free / low-contention audio level telemetry bus fed directly by ExoPlayer's decoded PCM
 * stream via [MeteringAudioProcessor]. Requires no RECORD_AUDIO permission and works reliably
 * across Android TV HDMI, Bluetooth, headphones, and car stereos.
 */
object AudioMeterBus {
    const val VU_MIN_DB = -20f
    const val VU_MAX_DB = 3f
    const val WAVEFORM_SIZE = 128

    /**
     * Calibrated for modern mastered music (-8.5 dBFS RMS ≈ 0.376 maps to 0 VU) so normal
     * vocal/instrument passages dance dynamically between -7 and 0 VU and only real drum/chorus
     * transients push into the +1..+3 dB red zone.
     */
    const val REFERENCE_OFFSET_DB = 8.5f
    private const val STALE_TIMEOUT_MS = 350L

    private val lock = Any()
    private val bands = FloatArray(16)
    private val waveformL = FloatArray(WAVEFORM_SIZE)
    private val waveformR = FloatArray(WAVEFORM_SIZE)

    @Volatile
    private var leftVuDb: Float = VU_MIN_DB

    @Volatile
    private var rightVuDb: Float = VU_MIN_DB

    @Volatile
    private var leftPeakDb: Float = VU_MIN_DB

    @Volatile
    private var rightPeakDb: Float = VU_MIN_DB

    @Volatile
    private var lastUpdateElapsedMs: Long = 0L

    @Volatile
    var meteringEnabled: Boolean = true

    /** Converts linear RMS [0..1+] to VU dB where -8.5 dBFS (~0.3758) maps to 0 VU. */
    fun rmsToVuDb(rms: Float): Float {
        if (rms.isNaN() || rms < 0.0008f) return VU_MIN_DB
        return (20f * log10(rms) + REFERENCE_OFFSET_DB).coerceIn(VU_MIN_DB, VU_MAX_DB + 0.5f)
    }

    /** Converts instantaneous peak [0..1+] to peak overload dB (-0.8 dBFS ≈ +0.4 dB flashes PEAK LED on true transients). */
    fun peakToOverloadDb(peak: Float): Float {
        if (peak.isNaN() || peak < 0.0008f) return VU_MIN_DB
        return (20f * log10(peak) + 1.2f).coerceIn(VU_MIN_DB, VU_MAX_DB + 0.5f)
    }

    fun publish(
        leftRms: Float,
        rightRms: Float,
        leftPeak: Float,
        rightPeak: Float,
        bands16: FloatArray,
        waveLeft: FloatArray? = null,
        waveRight: FloatArray? = null
    ) {
        val lVu = rmsToVuDb(leftRms)
        val rVu = rmsToVuDb(rightRms)
        val lPk = maxOf(lVu, peakToOverloadDb(leftPeak))
        val rPk = maxOf(rVu, peakToOverloadDb(rightPeak))
        val now = elapsedRealtimeSafe()

        synchronized(lock) {
            leftVuDb = lVu
            rightVuDb = rVu
            leftPeakDb = lPk
            rightPeakDb = rPk
            val count = minOf(bands.size, bands16.size)
            for (i in 0 until count) {
                bands[i] = bands16[i].coerceIn(0f, 1f)
            }
            if (waveLeft != null && waveRight != null) {
                val wCount = minOf(waveformL.size, minOf(waveLeft.size, waveRight.size))
                for (i in 0 until wCount) {
                    waveformL[i] = waveLeft[i].coerceIn(-1f, 1f)
                    waveformR[i] = waveRight[i].coerceIn(-1f, 1f)
                }
            }
            lastUpdateElapsedMs = now
        }
    }

    fun readSnapshot(bandsOut: FloatArray? = null): AudioMeterSnapshot {
        val now = elapsedRealtimeSafe()
        synchronized(lock) {
            val age = now - lastUpdateElapsedMs
            val active = lastUpdateElapsedMs > 0L && age in 0L..STALE_TIMEOUT_MS
            if (!active) {
                if (bandsOut != null) {
                    bandsOut.fill(0f)
                }
                return AudioMeterSnapshot(isActive = false)
            }
            if (bandsOut != null) {
                val count = minOf(bandsOut.size, bands.size)
                System.arraycopy(bands, 0, bandsOut, 0, count)
                if (bandsOut.size > count) {
                    bandsOut.fill(0f, count, bandsOut.size)
                }
            }
            return AudioMeterSnapshot(
                leftVuDb = leftVuDb,
                rightVuDb = rightVuDb,
                leftPeakDb = leftPeakDb,
                rightPeakDb = rightPeakDb,
                isActive = true
            )
        }
    }

    fun readBands16(out: FloatArray) {
        readSnapshot(out)
    }

    /**
     * Copies the latest zero-crossing-aligned stereo PCM waveform snapshot ([-1f..1f])
     * into pre-allocated caller buffers. Returns true when playback metering is active.
     */
    fun readWaveform(leftOut: FloatArray, rightOut: FloatArray): Boolean {
        val now = elapsedRealtimeSafe()
        synchronized(lock) {
            val age = now - lastUpdateElapsedMs
            val active = lastUpdateElapsedMs > 0L && age in 0L..STALE_TIMEOUT_MS
            if (!active) {
                leftOut.fill(0f)
                rightOut.fill(0f)
                return false
            }
            val lCount = minOf(leftOut.size, waveformL.size)
            System.arraycopy(waveformL, 0, leftOut, 0, lCount)
            if (leftOut.size > lCount) leftOut.fill(0f, lCount, leftOut.size)

            val rCount = minOf(rightOut.size, waveformR.size)
            System.arraycopy(waveformR, 0, rightOut, 0, rCount)
            if (rightOut.size > rCount) rightOut.fill(0f, rCount, rightOut.size)
            return true
        }
    }

    fun resetLevels() {
        synchronized(lock) {
            leftVuDb = VU_MIN_DB
            rightVuDb = VU_MIN_DB
            leftPeakDb = VU_MIN_DB
            rightPeakDb = VU_MIN_DB
            bands.fill(0f)
            waveformL.fill(0f)
            waveformR.fill(0f)
            lastUpdateElapsedMs = 0L
        }
    }

    private fun elapsedRealtimeSafe(): Long = try {
        SystemClock.elapsedRealtime()
    } catch (_: Throwable) {
        System.currentTimeMillis()
    }
}
