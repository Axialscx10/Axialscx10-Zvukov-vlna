package com.example.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Pure pass-through Media3 [AudioProcessor] that taps ExoPlayer's decoded PCM stream on the audio
 * thread with zero per-buffer heap allocations and pushes stereo RMS/Peak + 16-band spectrum
 * magnitudes into [AudioMeterBus].
 */
@OptIn(UnstableApi::class)
class MeteringAudioProcessor : BaseAudioProcessor() {

    private val targetFreqsHz = floatArrayOf(
        40f, 63f, 100f, 160f, 250f, 400f, 630f, 1000f,
        1600f, 2500f, 4000f, 6300f, 8000f, 10000f, 12500f, 16000f
    )
    private val goertzelCoeffs = FloatArray(BAND_COUNT)
    private val goertzelValid = BooleanArray(BAND_COUNT)
    private val monoWindow = FloatArray(MONO_WINDOW_SIZE)
    private val leftWindow = FloatArray(MONO_WINDOW_SIZE)
    private val rightWindow = FloatArray(MONO_WINDOW_SIZE)
    private val hannWindow = FloatArray(MONO_WINDOW_SIZE)
    private val bandsOut = FloatArray(BAND_COUNT)
    private val waveLeftOut = FloatArray(AudioMeterBus.WAVEFORM_SIZE)
    private val waveRightOut = FloatArray(AudioMeterBus.WAVEFORM_SIZE)

    private var monoWritePos = 0
    private var monoFilled = 0
    private var sumSqL = 0.0
    private var sumSqR = 0.0
    private var peakL = 0f
    private var peakR = 0f
    private var frameCount = 0
    private var publishIntervalFrames = PUBLISH_INTERVAL_FRAMES

    init {
        val denom = (MONO_WINDOW_SIZE - 1).toDouble()
        for (i in 0 until MONO_WINDOW_SIZE) {
            hannWindow[i] = (0.5 * (1.0 - cos(2.0 * PI * i / denom))).toFloat()
        }
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        val encodingOk = inputAudioFormat.encoding == C.ENCODING_PCM_16BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_16BIT_BIG_ENDIAN ||
            inputAudioFormat.encoding == C.ENCODING_PCM_24BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_24BIT_BIG_ENDIAN ||
            inputAudioFormat.encoding == C.ENCODING_PCM_32BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_32BIT_BIG_ENDIAN ||
            inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT
        if (!encodingOk || inputAudioFormat.channelCount < 1 || inputAudioFormat.sampleRate <= 0) {
            return AudioProcessor.AudioFormat.NOT_SET
        }

        val sr = inputAudioFormat.sampleRate.toDouble()
        // Keep ~45 Hz publish cadence regardless of 44.1 kHz vs 192 kHz Hi-Res FLAC
        publishIntervalFrames = (inputAudioFormat.sampleRate / 45).coerceIn(PUBLISH_INTERVAL_FRAMES, 4096)
        for (b in 0 until BAND_COUNT) {
            val f = targetFreqsHz[b].toDouble()
            if (f < sr * 0.45) {
                goertzelValid[b] = true
                goertzelCoeffs[b] = (2.0 * cos(2.0 * PI * f / sr)).toFloat()
            } else {
                goertzelValid[b] = false
                goertzelCoeffs[b] = 0f
            }
        }
        resetAccumulators()
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining <= 0) return

        val startPos = inputBuffer.position()
        val endLimit = inputBuffer.limit()
        val channels = inputAudioFormat.channelCount
        val bytesPerFrame = inputAudioFormat.bytesPerFrame
        if (AudioMeterBus.meteringEnabled && channels > 0 && bytesPerFrame > 0) {
            try {
                analyzePcm(inputBuffer, channels, bytesPerFrame, inputAudioFormat.encoding)
            } catch (_: Throwable) {
                // Never allow metering math to interrupt audio playback
            } finally {
                inputBuffer.limit(endLimit)
                inputBuffer.position(startPos)
            }
        }

        val out = replaceOutputBuffer(remaining)
        out.put(inputBuffer)
        out.flip()
    }

    private fun analyzePcm(
        buf: ByteBuffer,
        channels: Int,
        bytesPerFrame: Int,
        encoding: Int
    ) {
        val startPos = buf.position()
        val endPos = buf.limit()
        val isLittleEndian = buf.order() == ByteOrder.LITTLE_ENDIAN &&
            encoding != C.ENCODING_PCM_16BIT_BIG_ENDIAN &&
            encoding != C.ENCODING_PCM_24BIT_BIG_ENDIAN &&
            encoding != C.ENCODING_PCM_32BIT_BIG_ENDIAN
        val strideBytes = (bytesPerFrame / channels).coerceAtLeast(1)

        var pos = startPos
        while (pos + bytesPerFrame <= endPos) {
            val l = readNormalizedSample(buf, pos, encoding, isLittleEndian)
            val r = if (channels >= 2 && pos + strideBytes < endPos) {
                readNormalizedSample(buf, pos + strideBytes, encoding, isLittleEndian)
            } else {
                l
            }

            val absL = abs(l)
            val absR = abs(r)
            if (absL > peakL) peakL = absL
            if (absR > peakR) peakR = absR
            sumSqL += (l * l).toDouble()
            sumSqR += (r * r).toDouble()

            leftWindow[monoWritePos] = l
            rightWindow[monoWritePos] = r
            monoWindow[monoWritePos] = (l + r) * 0.5f
            monoWritePos = (monoWritePos + 1) % MONO_WINDOW_SIZE
            if (monoFilled < MONO_WINDOW_SIZE) monoFilled++

            frameCount++
            if (frameCount >= publishIntervalFrames) {
                publishBatch()
            }
            pos += bytesPerFrame
        }
    }

    private fun readNormalizedSample(
        buf: ByteBuffer,
        offset: Int,
        encoding: Int,
        isLittleEndian: Boolean
    ): Float {
        return when (encoding) {
            C.ENCODING_PCM_16BIT, C.ENCODING_PCM_16BIT_BIG_ENDIAN -> {
                val b0 = buf.get(offset).toInt() and 0xFF
                val b1 = buf.get(offset + 1).toInt() and 0xFF
                val s = if (isLittleEndian) ((b1 shl 8) or b0).toShort() else ((b0 shl 8) or b1).toShort()
                s.toFloat() / 32768f
            }
            C.ENCODING_PCM_FLOAT -> buf.getFloat(offset).coerceIn(-2f, 2f)
            C.ENCODING_PCM_32BIT, C.ENCODING_PCM_32BIT_BIG_ENDIAN -> {
                val i = buf.getInt(offset)
                val bufIsLittle = buf.order() == ByteOrder.LITTLE_ENDIAN
                val v = if (isLittleEndian == bufIsLittle) i else Integer.reverseBytes(i)
                (v.toDouble() / 2147483648.0).toFloat()
            }
            C.ENCODING_PCM_24BIT, C.ENCODING_PCM_24BIT_BIG_ENDIAN -> {
                val b0 = buf.get(offset).toInt() and 0xFF
                val b1 = buf.get(offset + 1).toInt() and 0xFF
                val b2 = buf.get(offset + 2).toInt() and 0xFF
                var raw = if (isLittleEndian) {
                    (b2 shl 16) or (b1 shl 8) or b0
                } else {
                    (b0 shl 16) or (b1 shl 8) or b2
                }
                if ((raw and 0x800000) != 0) raw = raw or -0x1000000
                raw.toFloat() / 8388608f
            }
            else -> 0f
        }
    }

    private fun publishBatch() {
        val count = frameCount.coerceAtLeast(1)
        val rmsL = sqrt(sumSqL / count).toFloat()
        val rmsR = sqrt(sumSqR / count).toFloat()

        computeBands16()
        extractTriggeredWaveform()
        AudioMeterBus.publish(
            leftRms = rmsL,
            rightRms = rmsR,
            leftPeak = peakL,
            rightPeak = peakR,
            bands16 = bandsOut,
            waveLeft = waveLeftOut,
            waveRight = waveRightOut
        )

        sumSqL = 0.0
        sumSqR = 0.0
        peakL = 0f
        peakR = 0f
        frameCount = 0
    }

    private fun computeBands16() {
        val n = monoFilled
        if (n < 64) {
            bandsOut.fill(0f)
            return
        }
        val startIdx = (monoWritePos - n + MONO_WINDOW_SIZE) % MONO_WINDOW_SIZE
        val normScale = (n * 0.25f).coerceAtLeast(1f)
        for (b in 0 until BAND_COUNT) {
            if (!goertzelValid[b]) {
                bandsOut[b] = 0f
                continue
            }
            val coeff = goertzelCoeffs[b]
            var s0 = 0f
            var s1 = 0f
            var s2 = 0f
            var idx = startIdx
            for (k in 0 until n) {
                val sample = monoWindow[idx] * hannWindow[k]
                s0 = sample + coeff * s1 - s2
                s2 = s1
                s1 = s0
                idx++
                if (idx >= MONO_WINDOW_SIZE) idx = 0
            }
            val power = (s1 * s1 + s2 * s2 - coeff * s1 * s2).coerceAtLeast(0f)
            val amp = sqrt(power) / normScale
            // Perceptual weighting across frequency: mild boost in upper bands where musical energy rolls off
            val tiltDb = b * 0.45f
            val db = if (amp > 1e-4f) 20f * log10(amp) + tiltDb else -60f
            bandsOut[b] = ((db + 48f) / 45f).coerceIn(0f, 1f)
        }
    }

    private fun extractTriggeredWaveform() {
        val avail = monoFilled
        val outCount = AudioMeterBus.WAVEFORM_SIZE
        if (avail < outCount) {
            waveLeftOut.fill(0f)
            waveRightOut.fill(0f)
            return
        }
        val span = minOf(avail, WAVEFORM_SPAN_FRAMES)
        val windowStartOffset = minOf(avail, span + 256)
        val baseIdx = (monoWritePos - windowStartOffset + MONO_WINDOW_SIZE) % MONO_WINDOW_SIZE
        val maxSearch = (windowStartOffset - span).coerceAtLeast(0)
        var triggerOffset = maxSearch
        if (maxSearch >= 2) {
            var prev = leftWindow[baseIdx]
            for (i in 1 until maxSearch) {
                var idx = baseIdx + i
                if (idx >= MONO_WINDOW_SIZE) idx -= MONO_WINDOW_SIZE
                val curr = leftWindow[idx]
                if (prev <= 0f && curr > 0f) {
                    triggerOffset = i
                    break
                }
                prev = curr
            }
        }
        val trigStartIdx = (baseIdx + triggerOffset) % MONO_WINDOW_SIZE
        for (i in 0 until outCount) {
            val offset = (i * span) / outCount
            var idx = trigStartIdx + offset
            if (idx >= MONO_WINDOW_SIZE) idx -= MONO_WINDOW_SIZE
            waveLeftOut[i] = leftWindow[idx].coerceIn(-1f, 1f)
            waveRightOut[i] = rightWindow[idx].coerceIn(-1f, 1f)
        }
    }

    override fun onFlush() {
        resetAccumulators()
        AudioMeterBus.resetLevels()
    }

    override fun onReset() {
        resetAccumulators()
        AudioMeterBus.resetLevels()
    }

    private fun resetAccumulators() {
        monoWritePos = 0
        monoFilled = 0
        monoWindow.fill(0f)
        leftWindow.fill(0f)
        rightWindow.fill(0f)
        bandsOut.fill(0f)
        waveLeftOut.fill(0f)
        waveRightOut.fill(0f)
        sumSqL = 0.0
        sumSqR = 0.0
        peakL = 0f
        peakR = 0f
        frameCount = 0
    }

    companion object {
        private const val BAND_COUNT = 16
        private const val MONO_WINDOW_SIZE = 1024
        private const val PUBLISH_INTERVAL_FRAMES = 1024
        private const val WAVEFORM_SPAN_FRAMES = 256
    }
}
