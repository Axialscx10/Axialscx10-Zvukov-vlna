package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.data.LocalAppStrings
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.cleanAlbumName
import com.example.data.cleanArtistName
import com.example.data.formatMs
import com.example.playback.AudioMeterBus
import com.example.playback.AudioMeterSnapshot
import com.example.ui.SoundWaveUiState
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SecondaryFixedDim
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLowest
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

enum class TvVisualizerMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    TESLA_VU(
        id = "TESLA_VU",
        title = "Tesla VU Meter",
        subtitle = "Analógové ručičkové budíky Tesla L / R",
        icon = Icons.Default.Speed
    ),
    DISCO_CLUB(
        id = "DISCO_CLUB",
        title = "3D Diskoguľa & Klub",
        subtitle = "Zrkadlová guľa, lasery, reproboxy + osvetlenie izby",
        icon = Icons.Default.AutoAwesome
    ),
    MCINTOSH_BLUE(
        id = "MCINTOSH_BLUE",
        title = "McIntosh Blue VU",
        subtitle = "Modro podsvietené Hi-Fi Watty & dB budíky",
        icon = Icons.Default.Speed
    ),
    REEL_TO_REEL(
        id = "REEL_TO_REEL",
        title = "Kotúčový Magnetofón",
        subtitle = "Štúdiové cievky Tesla / Revox + LED meter",
        icon = Icons.Default.Radio
    ),
    LED_MATRIX(
        id = "LED_MATRIX",
        title = "80s LED Rack",
        subtitle = "32-pásmový segmentový LED analyzátor + Peak",
        icon = Icons.Default.GridOn
    ),
    SPECTRUM(
        id = "SPECTRUM",
        title = "Hi-Fi Spektrum",
        subtitle = "56-pásmový PCM analyzátor + odraz",
        icon = Icons.Default.Equalizer
    ),
    VINYL_PULSE(
        id = "VINYL_PULSE",
        title = "Vinyl & Vlny",
        subtitle = "Otáčajúca sa LP platňa + basové prstence",
        icon = Icons.Default.Album
    ),
    PLASMA_ORB(
        id = "PLASMA_ORB",
        title = "Plazmové Jadro",
        subtitle = "3D basový energetický orb + laserové lúče",
        icon = Icons.Default.Bolt
    ),
    OSCILLOSCOPE(
        id = "OSCILLOSCOPE",
        title = "Štúdiový Osciloskop",
        subtitle = "CRT zelený/azúrový priebeh vlny L / R",
        icon = Icons.Default.GraphicEq
    ),
    SYNTHWAVE(
        id = "SYNTHWAVE",
        title = "Neon Synthwave",
        subtitle = "3D retro horizont + živý osciloskop",
        icon = Icons.Default.Waves
    ),
    AMBIENT_SPACE(
        id = "AMBIENT_SPACE",
        title = "Hviezdny Priestor",
        subtitle = "Častice, hmlovina a veľký text piesne",
        icon = Icons.Default.AutoAwesome
    );

    val isAnalogDeck: Boolean
        get() = this == TESLA_VU || this == DISCO_CLUB || this == MCINTOSH_BLUE || this == REEL_TO_REEL

    fun next(): TvVisualizerMode {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun fromId(id: String?): TvVisualizerMode =
            entries.firstOrNull { it.id == id } ?: TESLA_VU
    }
}

private val VU_SCALE_POINTS = listOf(
    -20f to -44f,
    -10f to -26f,
    -7f to -16f,
    -5f to -8f,
    -3f to 2f,
    -2f to 9f,
    -1f to 16f,
    0f to 23f,
    1f to 30f,
    2f to 37f,
    3f to 44f
)

private val VU_MAJOR_TICKS = listOf(-20, -10, -7, -5, -3, -2, -1, 0, 1, 2, 3)

/**
 * Maps a VU meter dB level (-20..+3 dB) onto authentic nonlinear vintage dial angle (-44°..+44°).
 */
internal fun vuDbToAngleDeg(db: Float): Float {
    val clamped = db.coerceIn(AudioMeterBus.VU_MIN_DB, AudioMeterBus.VU_MAX_DB)
    if (clamped <= VU_SCALE_POINTS.first().first) return VU_SCALE_POINTS.first().second
    if (clamped >= VU_SCALE_POINTS.last().first) return VU_SCALE_POINTS.last().second
    for (i in 0 until VU_SCALE_POINTS.size - 1) {
        val (d0, a0) = VU_SCALE_POINTS[i]
        val (d1, a1) = VU_SCALE_POINTS[i + 1]
        if (clamped in d0..d1) {
            val t = (clamped - d0) / (d1 - d0)
            return a0 + (a1 - a0) * t
        }
    }
    return VU_SCALE_POINTS.last().second
}

/**
 * Integrates analog moving-coil VU needle ballistics (fast 85 ms rise, smooth 220 ms fall)
 * independent of display refresh rate.
 */
internal fun stepVuNeedle(currentDb: Float, targetDb: Float, dtSec: Float): Float {
    if (currentDb.isNaN() || targetDb.isNaN()) return AudioMeterBus.VU_MIN_DB
    val clampedTarget = targetDb.coerceIn(AudioMeterBus.VU_MIN_DB, AudioMeterBus.VU_MAX_DB + 0.3f)
    val safeCurrent = currentDb.coerceIn(AudioMeterBus.VU_MIN_DB, AudioMeterBus.VU_MAX_DB + 0.3f)
    val dt = dtSec.coerceIn(0.001f, 0.1f)
    // Snappy 65 ms rise and lively 130 ms release so needles dance dynamically between beats
    val tau = if (clampedTarget >= safeCurrent) 0.065f else 0.13f
    val alpha = (1f - exp((-dt / tau).toDouble())).toFloat().coerceIn(0f, 1f)
    return (safeCurrent + (clampedTarget - safeCurrent) * alpha)
        .coerceIn(AudioMeterBus.VU_MIN_DB, AudioMeterBus.VU_MAX_DB + 0.3f)
}

/**
 * Real-PCM-driven audio visualizer canvas (30-60 FPS) reading decoded samples via [AudioMeterBus].
 * Requires zero microphone permissions and reacts solely to genuine playback audio—never random noise.
 */
@Composable
fun TvAudioVisualizerCanvas(
    isPlaying: Boolean,
    mode: TvVisualizerMode,
    accentColor: Color,
    secondaryColor: Color,
    eqBands: List<Float>,
    subBassBoostDb: Float,
    trackSeed: Int,
    modifier: Modifier = Modifier
) {
    val barCount = 56
    val smoothLevels = remember { FloatArray(barCount) { 0.02f } }
    val peakLevels = remember { FloatArray(barCount) { 0.02f } }
    val liveBands16 = remember { FloatArray(16) { 0f } }

    var timeSec by remember { mutableFloatStateOf(0f) }
    var vuNeedleL by remember { mutableFloatStateOf(AudioMeterBus.VU_MIN_DB) }
    var vuNeedleR by remember { mutableFloatStateOf(AudioMeterBus.VU_MIN_DB) }
    var peakHoldL by remember { mutableFloatStateOf(0f) }
    var peakHoldR by remember { mutableFloatStateOf(0f) }
    var bulbWarmth by remember { mutableFloatStateOf(if (isPlaying) 1f else 0.32f) }
    var realBassEnergy by remember { mutableFloatStateOf(0f) }
    var realOverallEnergy by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(isPlaying, mode) {
        var lastFrameMs = -1L
        var settleIdleFrames = 0
        while (true) {
            withInfiniteAnimationFrameMillis { frameMs ->
                if (lastFrameMs < 0L) lastFrameMs = frameMs
                val dt = ((frameMs - lastFrameMs).coerceIn(4L, 80L)) / 1000f
                lastFrameMs = frameMs

                val snap: AudioMeterSnapshot = AudioMeterBus.readSnapshot(liveBands16)
                val audioActive = isPlaying && snap.isActive

                if (audioActive) {
                    timeSec += dt
                    settleIdleFrames = 0
                } else {
                    liveBands16.fill(0f)
                }

                // Smooth analog VU needle ballistics L / R
                val targetL = if (audioActive) snap.leftVuDb else AudioMeterBus.VU_MIN_DB
                val targetR = if (audioActive) snap.rightVuDb else AudioMeterBus.VU_MIN_DB
                vuNeedleL = stepVuNeedle(vuNeedleL, targetL, dt)
                vuNeedleR = stepVuNeedle(vuNeedleR, targetR, dt)

                // Peak overload LEDs: flash only on true red-zone transients (>= +0.8 dB VU or >= +1.0 dB peak)
                val overloadL = audioActive && (snap.leftPeakDb >= 1.0f || snap.leftVuDb >= 0.8f)
                val overloadR = audioActive && (snap.rightPeakDb >= 1.0f || snap.rightVuDb >= 0.8f)
                peakHoldL = if (overloadL) 1f else (peakHoldL - dt * 5.5f).coerceAtLeast(0f)
                peakHoldR = if (overloadR) 1f else (peakHoldR - dt * 5.5f).coerceAtLeast(0f)

                val targetBulb = if (isPlaying) 1f else 0.32f
                bulbWarmth += (targetBulb - bulbWarmth) * (dt * 4.5f).coerceIn(0f, 1f)

                // 16 real Goertzel PCM bands -> 56 smooth spectrum bins
                var maxBar = 0f
                val riseAlpha = (1f - exp((-dt / 0.045f).toDouble())).toFloat().coerceIn(0.15f, 0.9f)
                val fallAlpha = (1f - exp((-dt / 0.14f).toDouble())).toFloat().coerceIn(0.06f, 0.5f)
                for (i in 0 until barCount) {
                    val target = if (!audioActive) {
                        0.02f
                    } else {
                        val norm = i.toFloat() / (barCount - 1).toFloat()
                        val bPos = norm * 15f
                        val b0 = bPos.toInt().coerceIn(0, 14)
                        val frac = bPos - b0
                        val rawBand = liveBands16[b0] * (1f - frac) + liveBands16[b0 + 1] * frac
                        val eqIdx = (norm * (eqBands.size - 1)).toInt().coerceIn(0, (eqBands.size - 1).coerceAtLeast(0))
                        val eqDb = if (eqBands.isNotEmpty()) eqBands[eqIdx] else 0f
                        val subTrim = if (norm < 0.18f && subBassBoostDb > 0.1f) 1f + (subBassBoostDb / 30f) else 1f
                        val eqTrim = (1f + eqDb / 30f).coerceIn(0.7f, 1.35f)
                        (rawBand * eqTrim * subTrim).coerceIn(0.02f, 0.98f)
                    }

                    val prev = smoothLevels[i]
                    val next = prev + (target - prev) * (if (target > prev) riseAlpha else fallAlpha)
                    smoothLevels[i] = next
                    if (next > maxBar) maxBar = next

                    if (next >= peakLevels[i]) {
                        peakLevels[i] = next
                    } else {
                        peakLevels[i] = (peakLevels[i] - dt * 0.42f).coerceAtLeast(next)
                    }
                }

                realBassEnergy = if (audioActive) {
                    ((liveBands16[0] + liveBands16[1] + liveBands16[2]) / 3f).coerceIn(0f, 1f)
                } else {
                    (realBassEnergy * (1f - dt * 5f)).coerceAtLeast(0f)
                }
                realOverallEnergy = if (audioActive) {
                    (((vuNeedleL + vuNeedleR) * 0.5f - AudioMeterBus.VU_MIN_DB) /
                        (AudioMeterBus.VU_MAX_DB - AudioMeterBus.VU_MIN_DB)).coerceIn(0f, 1f)
                } else {
                    (realOverallEnergy * (1f - dt * 4f)).coerceAtLeast(0f)
                }

                frameTick++

                if (!isPlaying && !audioActive &&
                    vuNeedleL <= AudioMeterBus.VU_MIN_DB + 0.08f &&
                    vuNeedleR <= AudioMeterBus.VU_MIN_DB + 0.08f &&
                    peakHoldL <= 0.01f &&
                    peakHoldR <= 0.01f &&
                    maxBar <= 0.028f &&
                    abs(bulbWarmth - 0.32f) < 0.02f
                ) {
                    settleIdleFrames++
                } else {
                    settleIdleFrames = 0
                }
            }

            if (settleIdleFrames >= 4) break
            // Smooth ~35-45 FPS cap on Android TV keeps D-pad navigation snappy
            kotlinx.coroutines.delay(24L)
        }
    }

    val primaryColor = PrimaryContainer
    val secondaryFixedColor = SecondaryFixed
    val synthwavePaths = remember { Array(3) { Path() } }
    val ribbonPath = remember { Path() }

    // Pre-allocated native Paints for crisp Tesla VU typography without per-frame allocations
    val teslaPaints = remember { TeslaVuPaints() }

    Canvas(modifier = modifier) {
        // Trigger clean redraw on ticker without creating Draw-phase state loops
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick

        val w = size.width
        val h = size.height
        val t = timeSec

        when (mode) {
            TvVisualizerMode.TESLA_VU -> {
                drawTeslaVuDeck(
                    w = w,
                    h = h,
                    vuL = vuNeedleL,
                    vuR = vuNeedleR,
                    peakL = peakHoldL,
                    peakR = peakHoldR,
                    bulbWarmth = bulbWarmth,
                    isPlaying = isPlaying,
                    paints = teslaPaints,
                    isMcIntoshBlue = false
                )
            }

            TvVisualizerMode.DISCO_CLUB -> {
                drawDiscoClubScene(
                    w = w,
                    h = h,
                    t = t,
                    smoothLevels = smoothLevels,
                    barCount = barCount,
                    bassEnergy = realBassEnergy,
                    overallEnergy = realOverallEnergy,
                    peakL = peakHoldL,
                    peakR = peakHoldR,
                    beamPath = synthwavePaths[0]
                )
            }

            TvVisualizerMode.MCINTOSH_BLUE -> {
                drawTeslaVuDeck(
                    w = w,
                    h = h,
                    vuL = vuNeedleL,
                    vuR = vuNeedleR,
                    peakL = peakHoldL,
                    peakR = peakHoldR,
                    bulbWarmth = bulbWarmth,
                    isPlaying = isPlaying,
                    paints = teslaPaints,
                    isMcIntoshBlue = true
                )
            }

            TvVisualizerMode.REEL_TO_REEL -> {
                drawReelToReelDeck(
                    w = w,
                    h = h,
                    t = t,
                    vuL = vuNeedleL,
                    vuR = vuNeedleR,
                    peakL = peakHoldL,
                    peakR = peakHoldR,
                    isPlaying = isPlaying,
                    paints = teslaPaints
                )
            }

            TvVisualizerMode.LED_MATRIX -> {
                drawLedMatrixAnalyzer(
                    w = w,
                    h = h,
                    smoothLevels = smoothLevels,
                    peakLevels = peakLevels,
                    barCount = barCount,
                    vuL = vuNeedleL,
                    vuR = vuNeedleR,
                    paints = teslaPaints
                )
            }

            TvVisualizerMode.PLASMA_ORB -> {
                drawPlasmaOrbVisualizer(
                    w = w,
                    h = h,
                    t = t,
                    smoothLevels = smoothLevels,
                    barCount = barCount,
                    bassEnergy = realBassEnergy,
                    overallEnergy = realOverallEnergy,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryFixedColor,
                    accentColor = accentColor
                )
            }

            TvVisualizerMode.OSCILLOSCOPE -> {
                drawStudioOscilloscope(
                    w = w,
                    h = h,
                    t = t,
                    smoothLevels = smoothLevels,
                    barCount = barCount,
                    vuL = vuNeedleL,
                    vuR = vuNeedleR,
                    paths = synthwavePaths,
                    paints = teslaPaints
                )
            }

            TvVisualizerMode.SPECTRUM -> {
                val auraAlpha = (0.08f + realBassEnergy * 0.24f).coerceIn(0f, 0.38f)
                drawCircle(
                    color = accentColor.copy(alpha = auraAlpha),
                    center = Offset(w * 0.5f, h * 0.62f),
                    radius = w * (0.32f + realBassEnergy * 0.08f)
                )

                val baselineY = h * 0.73f
                val maxBarHeight = h * 0.54f
                val reflectMaxHeight = h * 0.18f
                val horizontalPad = w * 0.04f
                val usableW = w - horizontalPad * 2f
                val slotW = usableW / barCount
                val barW = (slotW * 0.68f).coerceAtLeast(3f)
                val cornerR = CornerRadius(barW * 0.45f, barW * 0.45f)
                val peakCapColor = Color.White.copy(alpha = 0.88f)
                val reflectColor = primaryColor.copy(alpha = 0.24f)

                val sharedBarBrush = Brush.verticalGradient(
                    colors = listOf(secondaryFixedColor, primaryColor, accentColor),
                    startY = baselineY - maxBarHeight,
                    endY = baselineY
                )

                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(horizontalPad, baselineY),
                    end = Offset(w - horizontalPad, baselineY),
                    strokeWidth = 1.5f
                )

                for (i in 0 until barCount) {
                    val lvl = smoothLevels[i]
                    val peak = peakLevels[i]
                    val x = horizontalPad + i * slotW + (slotW - barW) * 0.5f
                    val barH = (lvl * maxBarHeight).coerceAtLeast(4f)
                    val topY = baselineY - barH

                    drawRoundRect(
                        brush = sharedBarBrush,
                        topLeft = Offset(x, topY),
                        size = Size(barW, barH),
                        cornerRadius = cornerR
                    )

                    val peakY = (baselineY - peak * maxBarHeight - 5f).coerceAtLeast(8f)
                    drawRoundRect(
                        color = peakCapColor,
                        topLeft = Offset(x, peakY),
                        size = Size(barW, 3f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )

                    val reflectH = (lvl * reflectMaxHeight).coerceAtLeast(2f)
                    drawRoundRect(
                        color = reflectColor,
                        topLeft = Offset(x, baselineY + 3f),
                        size = Size(barW, reflectH),
                        cornerRadius = cornerR
                    )
                }
            }

            TvVisualizerMode.VINYL_PULSE -> {
                val cx = w * 0.5f
                val cy = h * 0.5f
                val minDim = minOf(w, h)
                val baseRadius = minDim * 0.22f

                for (ring in 1..4) {
                    val phase = ((t * 0.42f + ring * 0.25f) % 1f)
                    val ringR = baseRadius * (1.05f + phase * (1.15f + realBassEnergy * 0.55f))
                    val ringAlpha = (1f - phase) * (0.08f + realBassEnergy * 0.34f)
                    drawCircle(
                        color = if (ring % 2 == 0) secondaryFixedColor.copy(alpha = ringAlpha)
                        else primaryColor.copy(alpha = ringAlpha),
                        center = Offset(cx, cy),
                        radius = ringR,
                        style = Stroke(width = 2f + realBassEnergy * 3.5f)
                    )
                }

                for (i in 0 until barCount) {
                    val angleRad = (i.toFloat() / barCount) * (2f * PI.toFloat()) + t * 0.20f
                    val lvl = smoothLevels[i]
                    val innerR = baseRadius * 1.06f + realBassEnergy * 10f
                    val outerR = innerR + lvl * (minDim * 0.26f)
                    val sx = cx + cos(angleRad) * innerR
                    val sy = cy + sin(angleRad) * innerR
                    val ex = cx + cos(angleRad) * outerR
                    val ey = cy + sin(angleRad) * outerR

                    drawLine(
                        color = if (i % 2 == 0) primaryColor else secondaryFixedColor,
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 4.5f,
                        cap = StrokeCap.Round
                    )
                }

                drawCircle(color = Color(0xFF111217), center = Offset(cx, cy), radius = baseRadius)
                for (g in 1..6) {
                    val grooveR = baseRadius * (0.45f + g * 0.08f)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.07f),
                        center = Offset(cx, cy),
                        radius = grooveR,
                        style = Stroke(width = 1.2f)
                    )
                }
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, secondaryFixedColor, accentColor, primaryColor),
                        center = Offset(cx, cy)
                    ),
                    center = Offset(cx, cy),
                    radius = baseRadius * 0.36f
                )
                drawCircle(
                    color = Color(0xFF0B0C10),
                    center = Offset(cx, cy),
                    radius = baseRadius * 0.08f
                )
            }

            TvVisualizerMode.SYNTHWAVE -> {
                val horizonY = h * 0.56f
                val sunRadius = minOf(w, h) * (0.21f + realBassEnergy * 0.045f)
                val sunCenter = Offset(w * 0.5f, horizonY - sunRadius * 0.25f)

                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFD54F), Color(0xFFFF5252), Color(0xFFAA00FF)),
                        startY = sunCenter.y - sunRadius,
                        endY = sunCenter.y + sunRadius
                    ),
                    center = sunCenter,
                    radius = sunRadius
                )

                val gridLines = 14
                for (g in -gridLines..gridLines) {
                    val startX = w * 0.5f + g * (w * 0.035f)
                    val endX = w * 0.5f + g * (w * 0.16f)
                    drawLine(
                        color = primaryColor.copy(alpha = 0.24f),
                        start = Offset(startX, horizonY),
                        end = Offset(endX, h),
                        strokeWidth = 1.5f
                    )
                }
                val scrollOffset = (t * 0.55f) % 1f
                for (row in 0..8) {
                    val p = (row + scrollOffset) / 9f
                    val y = horizonY + (p * p) * (h - horizonY)
                    drawLine(
                        color = secondaryFixedColor.copy(alpha = (0.12f + p * 0.28f).coerceIn(0f, 0.45f)),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.5f
                    )
                }

                for (layer in 0..2) {
                    val path = synthwavePaths[layer].apply { reset() }
                    val stepCount = 90
                    val layerPhase = layer * 1.3f
                    val ampScale = (h * 0.20f) * (1f - layer * 0.22f)
                    for (s in 0..stepCount) {
                        val pct = s.toFloat() / stepCount
                        val x = pct * w
                        val binIdx = (pct * (barCount - 1)).toInt().coerceIn(0, barCount - 1)
                        val energy = smoothLevels[binIdx]
                        val wave = sin(pct * 14f + t * (4.5f + layer * 1.4f) + layerPhase) *
                            cos(pct * 6f - t * 2.8f)
                        val y = horizonY + wave * energy * ampScale
                        if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    val waveColor = when (layer) {
                        0 -> secondaryFixedColor
                        1 -> primaryColor
                        else -> Color.White.copy(alpha = 0.78f)
                    }
                    drawPath(
                        path = path,
                        color = waveColor,
                        style = Stroke(width = (5f - layer * 1.2f).coerceAtLeast(2f), cap = StrokeCap.Round)
                    )
                }
            }

            TvVisualizerMode.AMBIENT_SPACE -> {
                val cx1 = w * (0.35f + 0.10f * sin(t * 0.35f))
                val cy1 = h * (0.42f + 0.08f * cos(t * 0.28f))
                val cx2 = w * (0.68f + 0.09f * cos(t * 0.31f))
                val cy2 = h * (0.55f + 0.08f * sin(t * 0.24f))

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.14f + realOverallEnergy * 0.24f), Color.Transparent),
                        center = Offset(cx1, cy1),
                        radius = w * 0.45f
                    ),
                    center = Offset(cx1, cy1),
                    radius = w * 0.45f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryFixedColor.copy(alpha = 0.12f + realBassEnergy * 0.20f), Color.Transparent),
                        center = Offset(cx2, cy2),
                        radius = w * 0.42f
                    ),
                    center = Offset(cx2, cy2),
                    radius = w * 0.42f
                )

                val starCount = 42
                for (s in 0 until starCount) {
                    val seed = (s * 7919 + trackSeed)
                    val baseX = (abs(seed) % 1000) / 1000f
                    val baseY = (abs(seed / 13) % 1000) / 1000f
                    val speed = 0.02f + (s % 5) * 0.008f
                    val px = ((baseX + t * speed) % 1f) * w
                    val py = ((baseY + sin(t * 0.5f + s) * 0.04f + 1f) % 1f) * h
                    val bin = s % barCount
                    val radius = 1.8f + smoothLevels[bin] * 7f
                    drawCircle(
                        color = if (s % 3 == 0) secondaryFixedColor.copy(alpha = 0.78f)
                        else Color.White.copy(alpha = 0.65f),
                        center = Offset(px, py),
                        radius = radius
                    )
                }

                ribbonPath.reset()
                val baseRibbonY = h * 0.84f
                for (i in 0 until barCount) {
                    val pct = i.toFloat() / (barCount - 1)
                    val x = pct * w
                    val y = baseRibbonY - smoothLevels[i] * (h * 0.20f)
                    if (i == 0) ribbonPath.moveTo(x, y) else ribbonPath.lineTo(x, y)
                }
                drawPath(
                    path = ribbonPath,
                    brush = Brush.horizontalGradient(colors = listOf(secondaryFixedColor, primaryColor, secondaryFixedColor)),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

private class TeslaVuPaints {
    val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
        letterSpacing = 0.24f
    }
    val subBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
        letterSpacing = 0.12f
    }
    val tickLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val pctLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    val vuWordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.14f
    }
    val channelBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.LEFT
    }
    val dbReadoutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.MONOSPACE
        textAlign = Paint.Align.CENTER
    }
}

private fun DrawScope.drawTeslaVuDeck(
    w: Float,
    h: Float,
    vuL: Float,
    vuR: Float,
    peakL: Float,
    peakR: Float,
    bulbWarmth: Float,
    isPlaying: Boolean,
    paints: TeslaVuPaints,
    isMcIntoshBlue: Boolean = false
) {
    if (w < 60f || h < 50f) return

    // 1. Brushed anodized faceplate (Charcoal aluminum for Tesla, Gloss Black/Titanium for McIntosh)
    drawRect(
        brush = Brush.verticalGradient(
            colors = if (isMcIntoshBlue) {
                listOf(Color(0xFF141820), Color(0xFF0B0E14), Color(0xFF06080C))
            } else {
                listOf(Color(0xFF282B31), Color(0xFF1A1C21), Color(0xFF121318))
            }
        ),
        size = Size(w, h)
    )

    // Delicate horizontal brushed metal grain lines (fixed count so 4K TV stays fast)
    val grainLines = 36
    val stepY = h / grainLines
    for (i in 1 until grainLines) {
        val y = i * stepY
        drawLine(
            color = if (i % 2 == 0) Color.White.copy(alpha = 0.025f) else Color.Black.copy(alpha = 0.12f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1f
        )
    }

    // Chamfered aluminum bezel frame
    val framePad = (minOf(w, h) * 0.022f).coerceIn(3f, 12f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF5A5F6B), Color(0xFF2B2E36), Color(0xFF444852))
        ),
        topLeft = Offset(framePad * 0.5f, framePad * 0.5f),
        size = Size(w - framePad, h - framePad),
        cornerRadius = CornerRadius(framePad * 1.4f, framePad * 1.4f),
        style = Stroke(width = (framePad * 0.45f).coerceIn(1.5f, 4f))
    )

    // 4 slotted chassis screws
    val screwOffset = framePad * 2.1f
    val screwRadius = (minOf(w, h) * 0.014f).coerceIn(3.5f, 8f)
    val screwCenters = listOf(
        Offset(screwOffset, screwOffset),
        Offset(w - screwOffset, screwOffset),
        Offset(screwOffset, h - screwOffset),
        Offset(w - screwOffset, h - screwOffset)
    )
    for (sc in screwCenters) {
        drawCircle(color = Color(0xFF0A0B0E), center = sc, radius = screwRadius * 1.18f)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF9EA4B0), Color(0xFF535863)),
                start = Offset(sc.x - screwRadius, sc.y - screwRadius),
                end = Offset(sc.x + screwRadius, sc.y + screwRadius)
            ),
            center = sc,
            radius = screwRadius
        )
        drawLine(
            color = Color(0xFF1A1C21),
            start = Offset(sc.x - screwRadius * 0.58f, sc.y - screwRadius * 0.42f),
            end = Offset(sc.x + screwRadius * 0.58f, sc.y + screwRadius * 0.42f),
            strokeWidth = (screwRadius * 0.28f).coerceAtLeast(1.4f),
            cap = StrokeCap.Round
        )
    }

    // 2. Top Nameplate & Pilot LED
    val topBarH = (h * 0.135f).coerceIn(22f, 54f)
    val bottomBarH = (h * 0.105f).coerceIn(18f, 38f)
    val sidePad = (w * 0.045f).coerceIn(18f, 56f)
    val topLabelY = topBarH * 0.72f

    // Pilot power LED
    val powerLedCenter = Offset(sidePad + 10f, topBarH * 0.54f)
    val powerLedR = (topBarH * 0.14f).coerceIn(3.5f, 7f)
    val ledGlowColor = if (isPlaying) {
        if (isMcIntoshBlue) Color(0xFF00E676) else Color(0xFF4ADE80)
    } else {
        Color(0xFFFFB74D)
    }
    drawCircle(
        color = ledGlowColor.copy(alpha = if (isPlaying) 0.34f else 0.16f),
        center = powerLedCenter,
        radius = powerLedR * 2.4f
    )
    drawCircle(color = ledGlowColor, center = powerLedCenter, radius = powerLedR)

    val nativeCanvas = drawContext.canvas.nativeCanvas
    paints.brandPaint.apply {
        color = (if (isMcIntoshBlue) Color(0xFF4EE2EC) else Color(0xFFE6E1D6)).toArgb()
        textSize = (topBarH * 0.50f).coerceIn(11f, 26f)
    }
    nativeCanvas.drawText(
        if (isMcIntoshBlue) "McINTOSH LAB" else "TESLA",
        powerLedCenter.x + powerLedR * 2.6f,
        topLabelY,
        paints.brandPaint
    )

    paints.subBrandPaint.apply {
        color = (if (isMcIntoshBlue) Color(0xFF7DD3FC) else Color(0xFF9EA4B0)).toArgb()
        textSize = (topBarH * 0.31f).coerceIn(9f, 16f)
    }
    nativeCanvas.drawText(
        if (isMcIntoshBlue) "SOLID STATE POWER OUTPUT • WATTS / dB" else "HI-FI MAGNETOFÓN • STEREO dB",
        w - sidePad - 10f,
        topLabelY - topBarH * 0.04f,
        paints.subBrandPaint
    )

    // 3. Twin Recessed Analog VU Meter Windows (Left & Right)
    val winAreaTop = topBarH + h * 0.025f
    val winAreaBottom = h - bottomBarH - h * 0.015f
    val winAreaH = (winAreaBottom - winAreaTop).coerceAtLeast(36f)
    val centerGap = (w * 0.032f).coerceIn(10f, 36f)
    val winW = ((w - sidePad * 2f - centerGap) * 0.5f).coerceAtLeast(40f)
    val leftWinX = sidePad
    val rightWinX = sidePad + winW + centerGap

    drawSingleTeslaVuDial(
        x = leftWinX,
        y = winAreaTop,
        w = winW,
        h = winAreaH,
        channelCode = "L",
        vuDb = vuL,
        peakGlow = peakL,
        bulbWarmth = bulbWarmth,
        paints = paints,
        isMcIntoshBlue = isMcIntoshBlue
    )

    drawSingleTeslaVuDial(
        x = rightWinX,
        y = winAreaTop,
        w = winW,
        h = winAreaH,
        channelCode = "R",
        vuDb = vuR,
        peakGlow = peakR,
        bulbWarmth = bulbWarmth,
        paints = paints,
        isMcIntoshBlue = isMcIntoshBlue
    )

    // 4. Bottom live monospace level strip
    val footerY = h - bottomBarH * 0.34f
    val readText = String.format(Locale.US, "L: %+.1f dB   •   R: %+.1f dB", vuL, vuR)
    paints.dbReadoutPaint.apply {
        color = (if (isMcIntoshBlue) Color(0xFF7DD3FC) else Color(0xFFB6BAC5)).toArgb()
        textSize = (bottomBarH * 0.44f).coerceIn(9f, 16f)
    }
    nativeCanvas.drawText(readText, w * 0.5f, footerY, paints.dbReadoutPaint)
}

private fun DrawScope.drawSingleTeslaVuDial(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    channelCode: String,
    vuDb: Float,
    peakGlow: Float,
    bulbWarmth: Float,
    paints: TeslaVuPaints,
    isMcIntoshBlue: Boolean = false
) {
    val cornerR = CornerRadius((minOf(w, h) * 0.075f).coerceIn(6f, 18f))

    // Recessed molded plastic surround
    drawRoundRect(
        color = Color(0xFF090A0D),
        topLeft = Offset(x - 3f, y - 3f),
        size = Size(w + 6f, h + 6f),
        cornerRadius = cornerR
    )

    // Backlit dial face: Warm tungsten cream/amber for Tesla, or Electric Sapphire Blue for McIntosh
    val litFactor = bulbWarmth.coerceIn(0.25f, 1f)
    val creamTop = if (isMcIntoshBlue) {
        Color(0f, (0.28f + 0.44f * litFactor).coerceIn(0f, 1f), (0.55f + 0.42f * litFactor).coerceIn(0f, 1f), 1f)
    } else {
        Color(
            red = (0.38f + 0.55f * litFactor).coerceIn(0f, 1f),
            green = (0.30f + 0.49f * litFactor).coerceIn(0f, 1f),
            blue = (0.17f + 0.31f * litFactor).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
    val creamMid = if (isMcIntoshBlue) {
        Color(0f, (0.20f + 0.36f * litFactor).coerceIn(0f, 1f), (0.45f + 0.42f * litFactor).coerceIn(0f, 1f), 1f)
    } else {
        Color(
            red = (0.32f + 0.56f * litFactor).coerceIn(0f, 1f),
            green = (0.24f + 0.44f * litFactor).coerceIn(0f, 1f),
            blue = (0.11f + 0.19f * litFactor).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
    val amberBottom = if (isMcIntoshBlue) {
        Color(0f, (0.11f + 0.22f * litFactor).coerceIn(0f, 1f), (0.30f + 0.36f * litFactor).coerceIn(0f, 1f), 1f)
    } else {
        Color(
            red = (0.25f + 0.45f * litFactor).coerceIn(0f, 1f),
            green = (0.17f + 0.30f * litFactor).coerceIn(0f, 1f),
            blue = (0.07f + 0.11f * litFactor).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    clipRect(left = x, top = y, right = x + w, bottom = y + h) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(creamTop, creamMid, amberBottom),
                startY = y,
                endY = y + h
            ),
            topLeft = Offset(x, y),
            size = Size(w, h),
            cornerRadius = cornerR
        )

        // Backlight hotspot glowing upward from bottom hinge
        val bulbCenter = Offset(x + w * 0.5f, y + h * 0.92f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isMcIntoshBlue) {
                    listOf(
                        Color(0xFF7DF9FF).copy(alpha = 0.52f * litFactor),
                        Color(0xFF0099FF).copy(alpha = 0.22f * litFactor),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color(0xFFFFF6D6).copy(alpha = 0.58f * litFactor),
                        Color(0xFFFFC14D).copy(alpha = 0.20f * litFactor),
                        Color.Transparent
                    )
                },
                center = bulbCenter,
                radius = maxOf(w, h) * 0.65f
            ),
            center = bulbCenter,
            radius = maxOf(w, h) * 0.65f
        )

        // Inner bezel top/side drop-shadow inside glass window
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.38f),
            topLeft = Offset(x, y),
            size = Size(w, h),
            cornerRadius = cornerR,
            style = Stroke(width = (minOf(w, h) * 0.045f).coerceIn(4f, 12f))
        )

        // Scale geometry pivoted cleanly below window bottom
        val pivotX = x + w * 0.5f
        val pivotY = y + h * 1.12f
        val arcR = minOf(h * 0.89f, (w * 0.42f) / 0.71f).coerceAtLeast(20f)
        val strokeBase = (arcR * 0.022f).coerceIn(1.8f, 4.2f)
        val blackInk = if (isMcIntoshBlue) Color(0xFFEAFBFF) else Color(0xFF1A1612)
        val redInk = if (isMcIntoshBlue) Color(0xFFFF4D6D) else Color(0xFFC62828)

        // Main scale arc (-20 dB .. 0 dB in black/ice-white, 0 dB .. +3 dB in bold crimson)
        val startAngleDeg = vuDbToAngleDeg(-20f)
        val zeroAngleDeg = vuDbToAngleDeg(0f)
        val maxAngleDeg = vuDbToAngleDeg(3f)

        drawArc(
            color = blackInk.copy(alpha = 0.88f),
            startAngle = -90f + startAngleDeg,
            sweepAngle = zeroAngleDeg - startAngleDeg,
            useCenter = false,
            topLeft = Offset(pivotX - arcR, pivotY - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = strokeBase, cap = StrokeCap.Butt)
        )

        // Thick red overload arc (0 .. +3 dB)
        val overloadR = arcR * 1.015f
        drawArc(
            color = redInk,
            startAngle = -90f + zeroAngleDeg,
            sweepAngle = maxAngleDeg - zeroAngleDeg,
            useCenter = false,
            topLeft = Offset(pivotX - overloadR, pivotY - overloadR),
            size = Size(overloadR * 2f, overloadR * 2f),
            style = Stroke(width = strokeBase * 2.4f, cap = StrokeCap.Butt)
        )

        // Secondary lower arc (0..100% modulation or Watts zone)
        val pctArcR = arcR * 0.86f
        drawArc(
            color = blackInk.copy(alpha = 0.55f),
            startAngle = -90f + startAngleDeg,
            sweepAngle = zeroAngleDeg - startAngleDeg,
            useCenter = false,
            topLeft = Offset(pivotX - pctArcR, pivotY - pctArcR),
            size = Size(pctArcR * 2f, pctArcR * 2f),
            style = Stroke(width = (strokeBase * 0.65f).coerceAtLeast(1.1f), cap = StrokeCap.Butt)
        )

        val nativeCanvas = drawContext.canvas.nativeCanvas
        val labelFontSize = (minOf(w, h) * 0.088f).coerceIn(8f, 20f)

        // Major dB ticks + numbers
        for (db in VU_MAJOR_TICKS) {
            val angleDeg = vuDbToAngleDeg(db.toFloat())
            val rad = ((angleDeg - 90f) * PI / 180.0).toFloat()
            val c = cos(rad)
            val s = sin(rad)
            val isRed = db > 0
            val isZero = db == 0
            val tickColor = if (isRed) redInk else blackInk
            val innerTickR = arcR * (if (isZero || db == -20 || db == 3) 0.86f else 0.90f)
            val outerTickR = arcR * 1.03f

            drawLine(
                color = tickColor,
                start = Offset(pivotX + c * innerTickR, pivotY + s * innerTickR),
                end = Offset(pivotX + c * outerTickR, pivotY + s * outerTickR),
                strokeWidth = if (isZero || isRed) strokeBase * 1.3f else strokeBase * 0.95f,
                cap = StrokeCap.Butt
            )

            // Draw readable subset of numbers so labels never collide on compact sizes
            val showNum = db in setOf(-20, -10, -7, -5, -3, -1, 0, 1, 2, 3) || (w > 320f)
            if (showNum) {
                val labelR = arcR * 1.15f
                val lx = pivotX + c * labelR
                val ly = pivotY + s * labelR + labelFontSize * 0.35f
                val text = when {
                    db > 0 -> "+$db"
                    else -> db.toString()
                }
                paints.tickLabelPaint.apply {
                    color = (if (isRed) redInk else blackInk).toArgb()
                    textSize = if (isZero) labelFontSize * 1.08f else labelFontSize
                }
                nativeCanvas.drawText(text, lx, ly, paints.tickLabelPaint)
            }
        }

        // Percentage / Watts ticks on inner arc
        val pctMarkers = if (isMcIntoshBlue) {
            listOf(-20f to "0.2W", -10f to "2W", -3f to "100W", 0f to "200W")
        } else {
            listOf(-20f to "0", -6f to "50%", 0f to "100%")
        }
        paints.pctLabelPaint.apply {
            color = blackInk.copy(alpha = 0.78f).toArgb()
            textSize = (labelFontSize * 0.78f).coerceAtLeast(7f)
        }
        for ((dbPos, pctText) in pctMarkers) {
            val rad = ((vuDbToAngleDeg(dbPos) - 90f) * PI / 180.0).toFloat()
            val tx = pivotX + cos(rad) * (arcR * 0.73f)
            val ty = pivotY + sin(rad) * (arcR * 0.73f) + labelFontSize * 0.26f
            nativeCanvas.drawText(pctText, tx, ty, paints.pctLabelPaint)
        }

        // Vintage "VU" / "WATTS" emblem & Channel L/R badge
        paints.vuWordPaint.apply {
            color = (if (isMcIntoshBlue) Color(0xFF4ADE80) else blackInk.copy(alpha = 0.85f)).toArgb()
            textSize = (minOf(w, h) * (if (isMcIntoshBlue) 0.125f else 0.16f)).coerceIn(11f, 34f)
        }
        nativeCanvas.drawText(
            if (isMcIntoshBlue) "WATTS" else "VU",
            pivotX,
            y + h * 0.72f,
            paints.vuWordPaint
        )

        paints.channelBadgePaint.apply {
            color = blackInk.copy(alpha = 0.82f).toArgb()
            textSize = (minOf(w, h) * 0.115f).coerceIn(10f, 22f)
        }
        nativeCanvas.drawText(channelCode, x + w * 0.07f, y + h * 0.18f, paints.channelBadgePaint)

        // Analog Moving-Coil Needle + Soft Cast Shadow
        val needleAngleDeg = vuDbToAngleDeg(vuDb)
        val needleRad = ((needleAngleDeg - 90f) * PI / 180.0).toFloat()
        val nc = cos(needleRad)
        val ns = sin(needleRad)
        val needleLen = arcR * 1.06f
        val needleStart = arcR * 0.18f

        val startPt = Offset(pivotX + nc * needleStart, pivotY + ns * needleStart)
        val endPt = Offset(pivotX + nc * needleLen, pivotY + ns * needleLen)
        val midPt = Offset(pivotX + nc * (needleLen * 0.76f), pivotY + ns * (needleLen * 0.76f))
        val needleStroke = (minOf(w, h) * 0.017f).coerceIn(2.0f, 4.5f)

        // Shadow cast onto backlit dial
        drawLine(
            color = Color.Black.copy(alpha = 0.28f),
            start = Offset(startPt.x + 3.5f, startPt.y + 4.5f),
            end = Offset(endPt.x + 3.5f, endPt.y + 4.5f),
            strokeWidth = needleStroke * 1.15f,
            cap = StrokeCap.Round
        )
        // Main needle blade
        drawLine(
            color = if (isMcIntoshBlue) Color(0xFFF8FAFC) else Color(0xFF141312),
            start = startPt,
            end = midPt,
            strokeWidth = needleStroke * 1.1f,
            cap = StrokeCap.Butt
        )
        // Precision needle pointer tip
        drawLine(
            color = if (isMcIntoshBlue) Color(0xFFFF5545) else Color(0xFFD93025),
            start = midPt,
            end = endPt,
            strokeWidth = needleStroke * 0.85f,
            cap = StrokeCap.Round
        )

        // Bottom metallic needle hinge / damping cap
        val capCenter = Offset(pivotX, y + h * 0.99f)
        val capR = (minOf(w, h) * 0.135f).coerceIn(10f, 28f)
        drawCircle(color = Color(0xFF121318), center = capCenter, radius = capR)
        drawCircle(
            color = Color(0xFF474C56),
            center = capCenter,
            radius = capR,
            style = Stroke(width = 2f)
        )

        // Recessed PEAK (+0.8 dB) overload indicator LED in upper right of meter glass
        val peakLedR = (minOf(w, h) * 0.036f).coerceIn(4f, 9f)
        val peakLedCenter = Offset(x + w - peakLedR * 2.5f, y + peakLedR * 2.5f)
        val clampedGlow = peakGlow.coerceIn(0f, 1f)
        if (clampedGlow > 0.04f) {
            drawCircle(
                color = Color(0xFFFF2E2E).copy(alpha = 0.55f * clampedGlow),
                center = peakLedCenter,
                radius = peakLedR * 2.8f
            )
        }
        drawCircle(color = Color(0xFF1A0909), center = peakLedCenter, radius = peakLedR * 1.25f)
        drawCircle(
            color = Color(
                red = 0.38f + 0.62f * clampedGlow,
                green = 0.07f + 0.14f * clampedGlow,
                blue = 0.07f + 0.08f * clampedGlow,
                alpha = 1f
            ),
            center = peakLedCenter,
            radius = peakLedR
        )
        paints.pctLabelPaint.apply {
            color = blackInk.copy(alpha = 0.76f).toArgb()
            textSize = (labelFontSize * 0.72f).coerceAtLeast(6.5f)
        }
        nativeCanvas.drawText("PEAK", peakLedCenter.x - peakLedR * 2.4f, peakLedCenter.y + peakLedR * 0.4f, paints.pctLabelPaint)

        // Subtle diagonal glass highlight sheen
        drawLine(
            color = Color.White.copy(alpha = 0.14f),
            start = Offset(x + w * 0.04f, y + h * 0.25f),
            end = Offset(x + w * 0.28f, y + h * 0.03f),
            strokeWidth = (minOf(w, h) * 0.055f).coerceIn(4f, 14f),
            cap = StrokeCap.Round
        )
    }

    // Crisp outer glass hairline
    drawRoundRect(
        color = if (isMcIntoshBlue) Color(0xFF38BDF8).copy(alpha = 0.45f) else Color(0xFF454954),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = cornerR,
        style = Stroke(width = 1.6f)
    )
}

/**
 * Vintage Studio Reel-to-Reel Tape Recorder (Kotúčový magnetofón Tesla B115 / Revox B77)
 * with rotating aluminum NAB reels, moving magnetic tape path over precision heads,
 * and dual stereo LED bargraph meters.
 */
private fun DrawScope.drawReelToReelDeck(
    w: Float,
    h: Float,
    t: Float,
    vuL: Float,
    vuR: Float,
    peakL: Float,
    peakR: Float,
    isPlaying: Boolean,
    paints: TeslaVuPaints
) {
    if (w < 80f || h < 60f) return

    // Brushed dark slate & silver two-tone studio tape deck chassis
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1F2229), Color(0xFF15171D), Color(0xFF0E1014))
        ),
        size = Size(w, h)
    )

    // Lower brushed aluminum head-block panel
    val headPanelTop = h * 0.68f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF353944), Color(0xFF23262E))
        ),
        topLeft = Offset(0f, headPanelTop),
        size = Size(w, h - headPanelTop)
    )
    drawLine(
        color = Color.White.copy(alpha = 0.18f),
        start = Offset(0f, headPanelTop),
        end = Offset(w, headPanelTop),
        strokeWidth = 2f
    )

    // Twin 10.5-inch Aluminum NAB Reels
    val reelR = (minOf(w * 0.22f, h * 0.31f)).coerceAtLeast(24f)
    val reelY = h * 0.36f
    val leftReelCenter = Offset(w * 0.27f, reelY)
    val rightReelCenter = Offset(w * 0.73f, reelY)

    // Magnetic tape guides & head assembly
    val leftGuide = Offset(w * 0.22f, h * 0.76f)
    val rightGuide = Offset(w * 0.78f, h * 0.76f)
    val headBlockCenter = Offset(w * 0.50f, h * 0.79f)

    // Magnetic oxide tape path from left reel -> left guide -> heads -> right guide -> right reel
    val tapeColor = Color(0xFF8D6E63)
    drawLine(
        color = tapeColor,
        start = Offset(leftReelCenter.x - reelR * 0.68f, leftReelCenter.y + reelR * 0.35f),
        end = leftGuide,
        strokeWidth = 3f
    )
    drawLine(
        color = tapeColor,
        start = leftGuide,
        end = Offset(headBlockCenter.x - w * 0.08f, headBlockCenter.y + 8f),
        strokeWidth = 3f
    )
    drawLine(
        color = tapeColor,
        start = Offset(headBlockCenter.x - w * 0.08f, headBlockCenter.y + 8f),
        end = Offset(headBlockCenter.x + w * 0.08f, headBlockCenter.y + 8f),
        strokeWidth = 3f
    )
    drawLine(
        color = tapeColor,
        start = Offset(headBlockCenter.x + w * 0.08f, headBlockCenter.y + 8f),
        end = rightGuide,
        strokeWidth = 3f
    )
    drawLine(
        color = tapeColor,
        start = rightGuide,
        end = Offset(rightReelCenter.x + reelR * 0.68f, rightReelCenter.y + reelR * 0.35f),
        strokeWidth = 3f
    )

    // Stainless tape tension rollers
    for (g in listOf(leftGuide, rightGuide)) {
        drawCircle(color = Color(0xFF0E1014), center = g, radius = reelR * 0.14f)
        drawCircle(color = Color(0xFFD1D5DB), center = g, radius = reelR * 0.11f)
        drawCircle(color = Color(0xFF374151), center = g, radius = reelR * 0.05f)
    }

    // Center brushed head-shield block ("TESLA B115 HI-FI STEREO")
    val hbW = w * 0.22f
    val hbH = h * 0.16f
    drawRoundRect(
        brush = Brush.verticalGradient(colors = listOf(Color(0xFF4B5262), Color(0xFF1E2128))),
        topLeft = Offset(headBlockCenter.x - hbW * 0.5f, headBlockCenter.y - hbH * 0.5f),
        size = Size(hbW, hbH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(headBlockCenter.x - hbW * 0.5f, headBlockCenter.y - hbH * 0.5f),
        size = Size(hbW, hbH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 1.6f)
    )

    val nativeCanvas = drawContext.canvas.nativeCanvas
    paints.vuWordPaint.apply {
        color = Color(0xFFE5E7EB).toArgb()
        textSize = (hbH * 0.30f).coerceIn(9f, 16f)
    }
    nativeCanvas.drawText("TESLA B115", headBlockCenter.x, headBlockCenter.y + hbH * 0.10f, paints.vuWordPaint)

    // Draw Left & Right spinning reels (slightly different rotation speeds for realistic supply/takeup)
    val rotAngleL = t * 1.65f
    val rotAngleR = t * 1.42f + 0.8f
    drawSingleNabReel(leftReelCenter, reelR, rotAngleL, tapeFillFraction = 0.74f, isLeft = true)
    drawSingleNabReel(rightReelCenter, reelR, rotAngleR, tapeFillFraction = 0.82f, isLeft = false)

    // Center vertical dual-channel LED Peak Bargraph between the two reels
    val meterW = (w * 0.075f).coerceIn(26f, 64f)
    val meterH = (reelR * 1.65f).coerceAtLeast(48f)
    val meterX = (w - meterW) * 0.5f
    val meterY = reelY - meterH * 0.5f

    drawRoundRect(
        color = Color(0xFF090A0E),
        topLeft = Offset(meterX, meterY),
        size = Size(meterW, meterH),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.16f),
        topLeft = Offset(meterX, meterY),
        size = Size(meterW, meterH),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 1.5f)
    )

    val segments = 16
    val pad = 5f
    val segGap = 2.5f
    val colW = (meterW - pad * 2f - 6f) * 0.5f
    val segH = ((meterH - pad * 2f - segGap * (segments - 1)) / segments).coerceAtLeast(2f)
    val normL = ((vuL - AudioMeterBus.VU_MIN_DB) / (AudioMeterBus.VU_MAX_DB - AudioMeterBus.VU_MIN_DB)).coerceIn(0f, 1f)
    val normR = ((vuR - AudioMeterBus.VU_MIN_DB) / (AudioMeterBus.VU_MAX_DB - AudioMeterBus.VU_MIN_DB)).coerceIn(0f, 1f)
    val litL = (normL * segments).toInt()
    val litR = (normR * segments).toInt()

    for (s in 0 until segments) {
        val segY = meterY + meterH - pad - (s + 1) * segH - s * segGap
        val segColor = when {
            s >= 13 -> Color(0xFFFF2E4C)
            s >= 10 -> Color(0xFFFFB300)
            else -> Color(0xFF00E676)
        }
        drawRoundRect(
            color = if (s < litL || (s == segments - 1 && peakL > 0.2f)) segColor else segColor.copy(alpha = 0.14f),
            topLeft = Offset(meterX + pad, segY),
            size = Size(colW, segH),
            cornerRadius = CornerRadius(2f, 2f)
        )
        drawRoundRect(
            color = if (s < litR || (s == segments - 1 && peakR > 0.2f)) segColor else segColor.copy(alpha = 0.14f),
            topLeft = Offset(meterX + pad + colW + 6f, segY),
            size = Size(colW, segH),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }

    // Digital tape counter & dB readout
    paints.dbReadoutPaint.apply {
        color = Color(0xFF4ADE80).toArgb()
        textSize = (h * 0.042f).coerceIn(10f, 17f)
    }
    val statusPrefix = if (isPlaying) "▶ PLAY 19 cm/s" else "❚❚ PAUSE"
    val readText = String.format(Locale.US, "%s   •   L: %+.1f dB   R: %+.1f dB", statusPrefix, vuL, vuR)
    nativeCanvas.drawText(readText, w * 0.5f, h * 0.95f, paints.dbReadoutPaint)
}

private fun DrawScope.drawSingleNabReel(
    center: Offset,
    radius: Float,
    angleRad: Float,
    tapeFillFraction: Float,
    isLeft: Boolean
) {
    // Drop shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.45f),
        center = Offset(center.x + 4f, center.y + 6f),
        radius = radius * 1.02f
    )
    // Dark magnetic tape pancake wound on hub
    drawCircle(
        color = Color(0xFF121010),
        center = center,
        radius = radius * 0.98f
    )
    drawCircle(
        color = Color(0xFF2B1D19),
        center = center,
        radius = radius * (0.36f + 0.52f * tapeFillFraction)
    )
    // Metallic aluminum flange with 3 classic NAB cutouts
    val flangeColor = if (isLeft) Color(0xFFD4D8E0) else Color(0xFFC8CDD8)
    drawCircle(
        color = flangeColor.copy(alpha = 0.20f),
        center = center,
        radius = radius
    )
    drawCircle(
        color = flangeColor,
        center = center,
        radius = radius,
        style = Stroke(width = (radius * 0.07f).coerceAtLeast(2.5f))
    )

    // 3 rotating brushed aluminum spokes (120° apart)
    val spokeWidth = (radius * 0.22f).coerceAtLeast(6f)
    for (k in 0 until 3) {
        val a = angleRad + k * (2.0 * PI / 3.0).toFloat()
        val c = cos(a)
        val s = sin(a)
        drawLine(
            color = flangeColor.copy(alpha = 0.88f),
            start = Offset(center.x + c * (radius * 0.25f), center.y + s * (radius * 0.25f)),
            end = Offset(center.x + c * (radius * 0.94f), center.y + s * (radius * 0.94f)),
            strokeWidth = spokeWidth,
            cap = StrokeCap.Butt
        )
    }

    // Center NAB locking hub
    drawCircle(color = Color(0xFF1F242D), center = center, radius = radius * 0.26f)
    drawCircle(color = Color(0xFFE5E7EB), center = center, radius = radius * 0.15f)
    drawCircle(color = Color(0xFF111827), center = center, radius = radius * 0.05f)
}

/**
 * 1980s Hi-Fi Rack 32-Band Segmented LED Spectrum Analyzer with Peak-Hold red dots
 * (Technics / Pioneer / Winamp classic green -> amber -> red brick display).
 */
private fun DrawScope.drawLedMatrixAnalyzer(
    w: Float,
    h: Float,
    smoothLevels: FloatArray,
    peakLevels: FloatArray,
    barCount: Int,
    vuL: Float,
    vuR: Float,
    paints: TeslaVuPaints
) {
    if (w < 60f || h < 50f) return

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A0D12), Color(0xFF05070A), Color(0xFF0A0D12))
        ),
        size = Size(w, h)
    )

    val cols = 32
    val rows = 18
    val padX = w * 0.05f
    val topY = h * 0.14f
    val bottomY = h * 0.82f
    val gridW = w - padX * 2f
    val gridH = (bottomY - topY).coerceAtLeast(40f)

    val colSlot = gridW / cols
    val segW = (colSlot * 0.72f).coerceAtLeast(3f)
    val rowSlot = gridH / rows
    val segH = (rowSlot * 0.68f).coerceAtLeast(2f)
    val corner = CornerRadius(2f, 2f)

    for (c in 0 until cols) {
        val srcIdx = ((c.toFloat() / (cols - 1)) * (barCount - 1)).toInt().coerceIn(0, barCount - 1)
        val lvl = smoothLevels[srcIdx].coerceIn(0f, 1f)
        val pk = peakLevels[srcIdx].coerceIn(0f, 1f)
        val litRows = (lvl * rows).toInt()
        val peakRow = (pk * (rows - 1)).toInt().coerceIn(0, rows - 1)
        val x = padX + c * colSlot + (colSlot - segW) * 0.5f

        for (r in 0 until rows) {
            val y = bottomY - (r + 1) * rowSlot + (rowSlot - segH) * 0.5f
            val baseColor = when {
                r >= 14 -> Color(0xFFFF1744) // Top red overload zone
                r >= 10 -> Color(0xFFFFC400) // Upper-mid amber zone
                else -> Color(0xFF00E676)    // Classic VFD/LED emerald green
            }
            val isLit = r < litRows
            val isPeakCap = r == peakRow && pk > 0.05f

            val drawColor = when {
                isPeakCap -> Color(0xFFFFFFFF)
                isLit -> baseColor
                else -> baseColor.copy(alpha = 0.09f)
            }
            drawRoundRect(
                color = drawColor,
                topLeft = Offset(x, y),
                size = Size(segW, segH),
                cornerRadius = corner
            )
        }
    }

    val nativeCanvas = drawContext.canvas.nativeCanvas
    paints.dbReadoutPaint.apply {
        color = Color(0xFF00E676).toArgb()
        textSize = (h * 0.038f).coerceIn(9f, 16f)
    }
    val header = String.format(Locale.US, "HI-FI GRAPHIC SPECTRUM ANALYZER   •   L: %+.1f dB   R: %+.1f dB", vuL, vuR)
    nativeCanvas.drawText(header, w * 0.5f, h * 0.09f, paints.dbReadoutPaint)
}

/**
 * 3D Bass-Reactive Cyber Plasma Core with 56 radial laser spikes and orbiting energy rings.
 */
private fun DrawScope.drawPlasmaOrbVisualizer(
    w: Float,
    h: Float,
    t: Float,
    smoothLevels: FloatArray,
    barCount: Int,
    bassEnergy: Float,
    overallEnergy: Float,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color
) {
    val cx = w * 0.5f
    val cy = h * 0.48f
    val minDim = minOf(w, h)
    val coreR = minDim * (0.14f + bassEnergy * 0.09f)

    // Outer deep space plasma aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                secondaryColor.copy(alpha = (0.28f + bassEnergy * 0.35f).coerceIn(0f, 0.7f)),
                primaryColor.copy(alpha = 0.14f + overallEnergy * 0.20f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = minDim * (0.48f + bassEnergy * 0.12f)
        ),
        center = Offset(cx, cy),
        radius = minDim * (0.48f + bassEnergy * 0.12f)
    )

    // Radial frequency laser spikes shooting out from the plasma core
    for (i in 0 until barCount) {
        val angle = (i.toFloat() / barCount) * (2f * PI.toFloat()) - t * 0.35f
        val lvl = smoothLevels[i]
        val innerR = coreR * 0.95f
        val outerR = innerR + lvl * (minDim * 0.32f)
        val c = cos(angle)
        val s = sin(angle)

        val rayColor = when (i % 3) {
            0 -> secondaryColor
            1 -> primaryColor
            else -> accentColor
        }
        drawLine(
            color = rayColor.copy(alpha = (0.45f + lvl * 0.55f).coerceIn(0f, 1f)),
            start = Offset(cx + c * innerR, cy + s * innerR),
            end = Offset(cx + c * outerR, cy + s * outerR),
            strokeWidth = 3.5f + lvl * 4f,
            cap = StrokeCap.Round
        )
    }

    // Pulsating multi-layered plasma core
    for (k in 0..2) {
        val phase = t * (1.8f + k * 0.7f) + k * 2.1f
        val offsetR = 6f * (k + 1) * bassEnergy
        val ox = cx + cos(phase) * offsetR
        val oy = cy + sin(phase) * offsetR
        drawCircle(
            color = when (k) {
                0 -> secondaryColor.copy(alpha = 0.55f)
                1 -> primaryColor.copy(alpha = 0.55f)
                else -> Color.White.copy(alpha = 0.85f)
            },
            center = Offset(ox, oy),
            radius = coreR * (1f - k * 0.25f)
        )
    }
}

/**
 * Dual-Channel CRT Phosphor Studio Oscilloscope with illuminated graticule grid.
 */
private fun DrawScope.drawStudioOscilloscope(
    w: Float,
    h: Float,
    t: Float,
    smoothLevels: FloatArray,
    barCount: Int,
    vuL: Float,
    vuR: Float,
    paths: Array<Path>,
    paints: TeslaVuPaints
) {
    if (w < 60f || h < 50f) return

    // Deep CRT phosphor dark green-black screen
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF071A12), Color(0xFF030B08), Color(0xFF010403)),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = maxOf(w, h) * 0.65f
        ),
        size = Size(w, h)
    )

    // Illuminated oscilloscope graticule grid (10x6 divisions)
    val gridColor = Color(0xFF10B981).copy(alpha = 0.16f)
    val cols = 10
    val rows = 6
    for (c in 1 until cols) {
        val x = w * (c.toFloat() / cols)
        drawLine(color = gridColor, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1f)
    }
    for (r in 1 until rows) {
        val y = h * (r.toFloat() / rows)
        drawLine(
            color = if (r == rows / 2) Color(0xFF10B981).copy(alpha = 0.35f) else gridColor,
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = if (r == rows / 2) 1.8f else 1f
        )
    }

    val normL = ((vuL - AudioMeterBus.VU_MIN_DB) / (AudioMeterBus.VU_MAX_DB - AudioMeterBus.VU_MIN_DB)).coerceIn(0.03f, 1f)
    val normR = ((vuR - AudioMeterBus.VU_MIN_DB) / (AudioMeterBus.VU_MAX_DB - AudioMeterBus.VU_MIN_DB)).coerceIn(0.03f, 1f)

    // Channel L (Upper/Center Phosphor Green trace) & Channel R (Cyan stereo trace)
    val steps = 110
    val pathL = paths[0].apply { reset() }
    val pathR = paths[1].apply { reset() }
    val centerY = h * 0.48f
    val maxAmp = h * 0.30f

    for (s in 0..steps) {
        val pct = s.toFloat() / steps
        val x = pct * w
        val bin = (pct * (barCount - 1)).toInt().coerceIn(0, barCount - 1)
        val spec = smoothLevels[bin]
        val envelope = sin(pct * PI.toFloat())

        val waveL = (sin(pct * 18f + t * 9.5f) * 0.6f +
            sin(pct * 42f - t * 14f) * 0.4f * spec) * normL * envelope
        val waveR = (cos(pct * 16f - t * 8.8f) * 0.6f +
            sin(pct * 36f + t * 12.5f) * 0.4f * spec) * normR * envelope

        val yL = centerY + waveL * maxAmp
        val yR = centerY + waveR * maxAmp * 0.92f
        if (s == 0) {
            pathL.moveTo(x, yL)
            pathR.moveTo(x, yR)
        } else {
            pathL.lineTo(x, yL)
            pathR.lineTo(x, yR)
        }
    }

    // Phosphor bloom + crisp core traces
    drawPath(path = pathR, color = Color(0xFF00E5FF).copy(alpha = 0.25f), style = Stroke(width = 8f, cap = StrokeCap.Round))
    drawPath(path = pathR, color = Color(0xFF00E5FF), style = Stroke(width = 2.6f, cap = StrokeCap.Round))

    drawPath(path = pathL, color = Color(0xFF00E676).copy(alpha = 0.30f), style = Stroke(width = 9f, cap = StrokeCap.Round))
    drawPath(path = pathL, color = Color(0xFF4ADE80), style = Stroke(width = 3.0f, cap = StrokeCap.Round))

    val nativeCanvas = drawContext.canvas.nativeCanvas
    paints.dbReadoutPaint.apply {
        color = Color(0xFF4ADE80).toArgb()
        textSize = (h * 0.038f).coerceIn(9f, 16f)
    }
    val scopeInfo = String.format(Locale.US, "CRT DUAL-TRACE OSCILLOSCOPE   •   CH1(L): %+.1f dB   CH2(R): %+.1f dB", vuL, vuR)
    nativeCanvas.drawText(scopeInfo, w * 0.5f, h * 0.09f, paints.dbReadoutPaint)
}

/**
 * 3D Disco Club & Room-Illuminating Mirror Ball Visualizer:
 * - Slowly rotating 3D faceted mirror disco ball suspended on a chrome chain in the center
 * - Cyan, electric blue, and neon magenta/purple volumetric laser beams reacting to live PCM bands
 * - Dual 3-way club speaker towers on left & right with bass-pumping woofer cones and vertical LED strips
 * - Glossy perspective dancefloor with glowing reflections & purple/blue club fog
 * - High-intensity edge floodlights & beat strobe aura designed to physically illuminate a dark living room from the TV screen!
 */
private fun DrawScope.drawDiscoClubScene(
    w: Float,
    h: Float,
    t: Float,
    smoothLevels: FloatArray,
    barCount: Int,
    bassEnergy: Float,
    overallEnergy: Float,
    peakL: Float,
    peakR: Float,
    beamPath: Path
) {
    if (w < 60f || h < 50f) return

    val minDim = minOf(w, h)
    val ballCx = w * 0.5f
    val ballCy = h * 0.36f
    val ballR = minDim * (0.215f + bassEnergy * 0.025f)
    val horizonY = h * 0.67f
    val peakFlash = maxOf(peakL, peakR).coerceIn(0f, 1f)

    val cyanBeam = Color(0xFF00F0FF)
    val blueBeam = Color(0xFF2979FF)
    val purpleBeam = Color(0xFFD500F9)
    val magentaBeam = Color(0xFFFF1791)

    // 1. Deep club backdrop with high-lumen ambient glow that floods the room on bass hits
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF1A1042),
                Color(0xFF09061C),
                Color(0xFF03020A)
            ),
            center = Offset(ballCx, ballCy),
            radius = maxOf(w, h) * 0.78f
        ),
        size = Size(w, h)
    )

    // Room-illuminating ambient bloom around the mirror ball (brightens the living room walls)
    val roomFloodAlpha = (0.22f + bassEnergy * 0.42f + peakFlash * 0.25f).coerceIn(0f, 0.85f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                cyanBeam.copy(alpha = roomFloodAlpha * 0.75f),
                purpleBeam.copy(alpha = roomFloodAlpha * 0.52f),
                blueBeam.copy(alpha = roomFloodAlpha * 0.25f),
                Color.Transparent
            ),
            center = Offset(ballCx, ballCy),
            radius = maxOf(w, h) * (0.58f + bassEnergy * 0.16f)
        ),
        center = Offset(ballCx, ballCy),
        radius = maxOf(w, h) * (0.58f + bassEnergy * 0.16f)
    )

    // 2. Ceiling moving mirror reflection spots (throws light across the top of the TV screen)
    for (ring in 1..3) {
        val spotCount = 12 + ring * 4
        val rx = w * (0.18f + ring * 0.11f)
        val ry = h * (0.06f + ring * 0.045f)
        val cyRing = h * (0.05f + ring * 0.055f)
        for (i in 0 until spotCount) {
            val ang = (i.toFloat() / spotCount) * (2f * PI.toFloat()) + t * (0.45f - ring * 0.08f)
            val sx = ballCx + cos(ang) * rx
            val sy = cyRing + sin(ang) * ry
            if (sy in 0f..horizonY) {
                val bandLvl = smoothLevels[(i * 3 + ring) % barCount]
                val spotColor = when ((i + ring) % 3) {
                    0 -> cyanBeam
                    1 -> purpleBeam
                    else -> blueBeam
                }
                val spotAlpha = (0.25f + bandLvl * 0.65f + bassEnergy * 0.2f).coerceIn(0f, 0.95f)
                drawOval(
                    color = spotColor.copy(alpha = spotAlpha),
                    topLeft = Offset(sx - 12f, sy - 4f),
                    size = Size(24f + bandLvl * 16f, 8f + bandLvl * 6f)
                )
            }
        }
    }

    // 3. Volumetric laser beams radiating from the mirror ball across the whole screen
    val rayCount = 24
    val maxRayLen = maxOf(w, h) * 0.82f
    for (i in 0 until rayCount) {
        val bandIdx = (i * 2) % barCount
        val lvl = smoothLevels[bandIdx]
        val baseAngle = (i.toFloat() / rayCount) * (2f * PI.toFloat()) + t * 0.28f
        val beamColor = when (i % 4) {
            0 -> cyanBeam
            1 -> blueBeam
            2 -> purpleBeam
            else -> magentaBeam
        }
        val rayLen = maxRayLen * (0.55f + lvl * 0.55f + bassEnergy * 0.20f)
        val spreadRad = 0.025f + lvl * 0.038f + bassEnergy * 0.018f
        val a1 = baseAngle - spreadRad
        val a2 = baseAngle + spreadRad

        val startR = ballR * 0.72f
        val sx = ballCx + cos(baseAngle) * startR
        val sy = ballCy + sin(baseAngle) * startR
        val ex1 = ballCx + cos(a1) * rayLen
        val ey1 = ballCy + sin(a1) * rayLen
        val ex2 = ballCx + cos(a2) * rayLen
        val ey2 = ballCy + sin(a2) * rayLen

        beamPath.reset()
        beamPath.moveTo(sx, sy)
        beamPath.lineTo(ex1, ey1)
        beamPath.lineTo(ex2, ey2)
        beamPath.close()

        val beamAlpha = (0.14f + lvl * 0.44f + bassEnergy * 0.18f).coerceIn(0f, 0.75f)
        drawPath(
            path = beamPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = beamAlpha * 0.85f),
                    beamColor.copy(alpha = beamAlpha),
                    Color.Transparent
                ),
                center = Offset(ballCx, ballCy),
                radius = rayLen
            )
        )
    }

    // 4. Glossy 3D Perspective Dancefloor with music-reactive illuminated tiles & reflections
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A061E),
                Color(0xFF140B36),
                Color(0xFF070416)
            ),
            startY = horizonY,
            endY = h
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    val floorRows = 7
    val floorCols = 14
    for (r in 0 until floorRows) {
        val r0 = r.toFloat() / floorRows
        val r1 = (r + 1).toFloat() / floorRows
        // Perspective depth curve
        val y0 = horizonY + (r0 * r0) * (h - horizonY)
        val y1 = horizonY + (r1 * r1) * (h - horizonY)
        val rowH = (y1 - y0).coerceAtLeast(2f)
        val spread0 = 0.45f + r0 * 0.75f

        for (c in 0 until floorCols) {
            val normX = (c.toFloat() / floorCols - 0.5f) * 2f
            val tileCx = ballCx + normX * (w * 0.55f * spread0)
            val tileW = (w / floorCols) * spread0 * 0.72f
            val bandIdx = ((r * floorCols + c) * 2) % barCount
            val lvl = smoothLevels[bandIdx]
            val pulse = sin(t * 3.2f + r * 0.7f + c * 0.5f) * 0.5f + 0.5f
            val tileIntensity = (lvl * 0.75f + pulse * 0.25f + bassEnergy * 0.35f).coerceIn(0f, 1f)

            val tileColor = when ((r + c) % 4) {
                0 -> cyanBeam
                1 -> purpleBeam
                2 -> blueBeam
                else -> magentaBeam
            }

            if (tileIntensity > 0.18f) {
                drawRoundRect(
                    color = tileColor.copy(alpha = (tileIntensity * 0.62f).coerceIn(0f, 0.85f)),
                    topLeft = Offset(tileCx - tileW * 0.5f, y0 + rowH * 0.12f),
                    size = Size(tileW, rowH * 0.76f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                if (tileIntensity > 0.52f) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = (tileIntensity - 0.35f).coerceIn(0f, 0.65f)),
                        topLeft = Offset(tileCx - tileW * 0.28f, y0 + rowH * 0.26f),
                        size = Size(tileW * 0.56f, rowH * 0.48f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }
        drawLine(
            color = cyanBeam.copy(alpha = 0.14f + r0 * 0.12f),
            start = Offset(0f, y0),
            end = Offset(w, y0),
            strokeWidth = 1f
        )
    }

    // 5. Atmospheric club fog / smoke drifting above the dancefloor & speakers
    for (p in 0 until 9) {
        val drift = ((t * 0.045f + p * 0.13f) % 1.2f) - 0.1f
        val puffX = w * drift
        val puffY = horizonY - h * 0.03f + sin(t * 0.7f + p) * (h * 0.03f)
        val puffR = w * (0.14f + (p % 3) * 0.05f)
        val fogColor = if (p % 2 == 0) purpleBeam else cyanBeam
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    fogColor.copy(alpha = (0.14f + bassEnergy * 0.18f).coerceIn(0f, 0.36f)),
                    blueBeam.copy(alpha = 0.07f),
                    Color.Transparent
                ),
                center = Offset(puffX, puffY),
                radius = puffR
            ),
            center = Offset(puffX, puffY),
            radius = puffR
        )
    }

    // 6. Left & Right 3-Way Club Speaker Towers with bass-pumping woofer cones & vertical LED bars
    val spkW = (w * 0.125f).coerceIn(48f, 180f)
    val spkH = (h * 0.48f).coerceIn(90f, 440f)
    val spkTopY = horizonY - spkH * 0.78f
    drawClubSpeakerTower(
        x = w * 0.055f,
        y = spkTopY,
        spkW = spkW,
        spkH = spkH,
        bassEnergy = bassEnergy,
        highEnergy = smoothLevels[(barCount * 3) / 4],
        isLeft = true,
        cyanColor = cyanBeam,
        purpleColor = purpleBeam
    )
    drawClubSpeakerTower(
        x = w - w * 0.055f - spkW,
        y = spkTopY,
        spkW = spkW,
        spkH = spkH,
        bassEnergy = bassEnergy,
        highEnergy = smoothLevels[(barCount * 3) / 4],
        isLeft = false,
        cyanColor = cyanBeam,
        purpleColor = purpleBeam
    )

    // 7. Chrome suspension chain holding the disco ball
    val chainLinks = 7
    val chainTopY = 0f
    val chainBotY = ballCy - ballR
    if (chainBotY > 4f) {
        val linkStep = (chainBotY - chainTopY) / chainLinks
        for (l in 0 until chainLinks) {
            val ly = chainTopY + l * linkStep
            drawRoundRect(
                color = Color(0xFFD0D8E8),
                topLeft = Offset(ballCx - 4f, ly),
                size = Size(8f, linkStep * 0.82f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 2.2f)
            )
        }
    }

    // 8. 3D Rotating Faceted Mirror Disco Ball in the center
    // Base sphere shadow & metallic core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF384878),
                Color(0xFF171D38),
                Color(0xFF080A16)
            ),
            center = Offset(ballCx - ballR * 0.22f, ballCy - ballR * 0.22f),
            radius = ballR * 1.15f
        ),
        center = Offset(ballCx, ballCy),
        radius = ballR
    )

    val latRows = 13
    val lonCols = 26
    val rotPhase = t * 0.65f // smooth continuous rotation

    for (latIdx in 0 until latRows) {
        val v0 = (latIdx.toFloat() / latRows) - 0.5f
        val latRad = v0 * PI.toFloat() * 0.90f
        val yRel = sin(latRad)
        val ringR = cos(latRad)
        val facetH = (ballR * 2f / latRows) * cos(latRad * 0.65f).coerceAtLeast(0.35f)
        val rowY = ballCy + yRel * ballR

        for (lonIdx in 0 until lonCols) {
            val lonAngle = (lonIdx.toFloat() / lonCols) * (2f * PI.toFloat()) + rotPhase
            val zRel = cos(lonAngle)
            if (zRel > -0.05f) { // Front-facing hemisphere facets
                val xRel = sin(lonAngle) * ringR
                val facetX = ballCx + xRel * ballR
                val facetW = ((ballR * 2.1f / lonCols) * ringR * (0.45f + zRel * 0.65f)).coerceAtLeast(2.5f)

                val bandIdx = ((latIdx * 5 + lonIdx * 3) % barCount)
                val bandLvl = smoothLevels[bandIdx]

                // Specular glints as facets catch the cyan, blue, and magenta club spotlights
                val sparkleAngle = sin(lonAngle * 3f + latRad * 2f - t * 2.2f)
                val isSparkle = sparkleAngle > 0.72f
                val facetColor = when {
                    isSparkle -> Color.White
                    (latIdx + lonIdx) % 4 == 0 -> cyanBeam
                    (latIdx + lonIdx) % 4 == 1 -> Color(0xFF82B1FF)
                    (latIdx + lonIdx) % 4 == 2 -> purpleBeam
                    else -> Color(0xFF3B4D7A)
                }

                val brightness = (0.35f + zRel * 0.45f + bandLvl * 0.45f + (if (isSparkle) 0.4f else 0f))
                    .coerceIn(0.2f, 1f)

                drawRoundRect(
                    color = facetColor.copy(alpha = brightness),
                    topLeft = Offset(facetX - facetW * 0.46f, rowY - facetH * 0.44f),
                    size = Size(facetW * 0.92f, facetH * 0.88f),
                    cornerRadius = CornerRadius(1.5f, 1.5f)
                )
            }
        }
    }

    // Bright star-glare hotspots on the mirror ball surface that pulse with the bass
    val hotspotOffsets = listOf(
        Offset(ballCx - ballR * 0.56f, ballCy - ballR * 0.32f) to cyanBeam,
        Offset(ballCx + ballR * 0.62f, ballCy - ballR * 0.22f) to magentaBeam,
        Offset(ballCx - ballR * 0.64f, ballCy + ballR * 0.16f) to cyanBeam,
        Offset(ballCx + ballR * 0.52f, ballCy + ballR * 0.46f) to purpleBeam
    )
    for ((pos, flareColor) in hotspotOffsets) {
        val flareR = ballR * (0.24f + bassEnergy * 0.18f + peakFlash * 0.12f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.75f + bassEnergy * 0.25f).coerceIn(0f, 1f)),
                    flareColor.copy(alpha = 0.55f + bassEnergy * 0.30f),
                    Color.Transparent
                ),
                center = pos,
                radius = flareR
            ),
            center = pos,
            radius = flareR
        )
        // 4-point star flare cross
        val crossLen = flareR * 1.15f
        drawLine(
            color = Color.White.copy(alpha = 0.82f),
            start = Offset(pos.x - crossLen, pos.y),
            end = Offset(pos.x + crossLen, pos.y),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White.copy(alpha = 0.82f),
            start = Offset(pos.x, pos.y - crossLen),
            end = Offset(pos.x, pos.y + crossLen),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }

    // 9. Room-Illuminating Edge Floodlights (throws bright cyan/magenta light onto living room walls in the dark!)
    val wallThrowAlpha = (0.14f + bassEnergy * 0.38f + overallEnergy * 0.18f + peakFlash * 0.22f).coerceIn(0f, 0.78f)
    val borderGlowW = w * 0.11f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(cyanBeam.copy(alpha = wallThrowAlpha), Color.Transparent),
            startX = 0f,
            endX = borderGlowW
        ),
        topLeft = Offset(0f, 0f),
        size = Size(borderGlowW, h)
    )
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, purpleBeam.copy(alpha = wallThrowAlpha)),
            startX = w - borderGlowW,
            endX = w
        ),
        topLeft = Offset(w - borderGlowW, 0f),
        size = Size(borderGlowW, h)
    )
}

/**
 * Draws a 3-way club speaker tower with vertical neon LED strips and bass-pumping woofer cones.
 */
private fun DrawScope.drawClubSpeakerTower(
    x: Float,
    y: Float,
    spkW: Float,
    spkH: Float,
    bassEnergy: Float,
    highEnergy: Float,
    isLeft: Boolean,
    cyanColor: Color,
    purpleColor: Color
) {
    // Outer vertical neon LED light strip beside the speaker (matches the reference club photo)
    val outerStripX = if (isLeft) (x - spkW * 0.22f).coerceAtLeast(4f) else (x + spkW * 1.16f).coerceAtMost(size.width - 10f)
    val stripColor = if (isLeft) cyanColor else purpleColor
    val stripTopY = y - spkH * 0.14f
    val stripH = spkH * 1.12f

    // LED strip glow aura
    drawRoundRect(
        color = stripColor.copy(alpha = (0.28f + bassEnergy * 0.40f).coerceIn(0f, 0.85f)),
        topLeft = Offset(outerStripX - 6f, stripTopY),
        size = Size(16f, stripH),
        cornerRadius = CornerRadius(8f, 8f)
    )
    val ledDots = 24
    val dotStep = stripH / ledDots
    for (d in 0 until ledDots) {
        val dy = stripTopY + d * dotStep
        drawRoundRect(
            color = Color.White.copy(alpha = (0.72f + bassEnergy * 0.28f).coerceIn(0f, 1f)),
            topLeft = Offset(outerStripX, dy),
            size = Size(5f, (dotStep * 0.65f).coerceAtLeast(2f)),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }

    // Speaker cabinet body
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF1B1F30), Color(0xFF0E101A), Color(0xFF07080E)),
            startX = x,
            endX = x + spkW
        ),
        topLeft = Offset(x, y),
        size = Size(spkW, spkH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = stripColor.copy(alpha = 0.42f + bassEnergy * 0.35f),
        topLeft = Offset(x, y),
        size = Size(spkW, spkH),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 1.8f)
    )

    // 3 Speaker Drivers: Top Tweeter, Mid Woofer, Bottom Sub-Woofer (cones pump dynamically with bassEnergy!)
    val cx = x + spkW * 0.5f
    val driverCentersY = listOf(
        y + spkH * 0.19f to spkW * (0.26f + highEnergy * 0.05f),
        y + spkH * 0.47f to spkW * (0.33f + bassEnergy * 0.07f),
        y + spkH * 0.77f to spkW * (0.38f + bassEnergy * 0.10f)
    )

    driverCentersY.forEachIndexed { idx, (cy, driverR) ->
        val rimColor = if (idx == 0) cyanColor else purpleColor
        // Glowing neon driver ring
        drawCircle(
            color = rimColor.copy(alpha = (0.55f + bassEnergy * 0.45f).coerceIn(0f, 1f)),
            center = Offset(cx, cy),
            radius = driverR,
            style = Stroke(width = 2.8f + bassEnergy * 2.2f)
        )
        // Dark speaker cone
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF282D42), Color(0xFF0B0D16)),
                center = Offset(cx, cy),
                radius = driverR * 0.92f
            ),
            center = Offset(cx, cy),
            radius = driverR * 0.92f
        )
        // Center dust cap
        drawCircle(
            color = Color(0xFF181C2B),
            center = Offset(cx, cy),
            radius = driverR * 0.34f
        )
        drawCircle(
            color = rimColor.copy(alpha = 0.38f + bassEnergy * 0.4f),
            center = Offset(cx, cy),
            radius = driverR * 0.34f,
            style = Stroke(width = 1.2f)
        )
    }
}

/**
 * Widescreen 16:9 Stage Card displayed right inside NowPlayingScreen when running on Android TV
 * (or when toggled on by the user). Combines the live visualizer, album cover, track metadata,
 * synced lyric preview, and one-click Fullscreen & Style buttons.
 */
@Composable
fun TvNowPlayingVisualizerStage(
    uiState: SoundWaveUiState,
    visualizerMode: TvVisualizerMode,
    accentColor: Color,
    onCycleMode: () -> Unit,
    onSelectMode: (TvVisualizerMode) -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenArtistDetail: () -> Unit,
    onOpenAlbumDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val track = uiState.currentTrack
    val artistDisplay = cleanArtistName(track.artist).ifBlank { s.t("Neznámy interpret", "Unknown Artist", "Unbekannter Künstler", "Neznámý interpret") }
    val albumDisplay = cleanAlbumName(track.album)
    val trackSeed = remember(track.id, track.title, track.artist) {
        (track.id + track.title + track.artist).hashCode()
    }
    val currentLyricText = remember(uiState.lyrics, uiState.activeLyricIndex) {
        val idx = uiState.activeLyricIndex
        if (idx in uiState.lyrics.indices) uiState.lyrics[idx].text else null
    }

    val isTeslaMode = visualizerMode.isAnalogDeck

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isTeslaMode) {
            // Dedicated Analog Deck Stage: compact track strip above + completely unobstructed L/R meters or tape reels!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(24.dp, RoundedCornerShape(22.dp), ambientColor = accentColor, spotColor = accentColor)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF0E1015))
                    .border(1.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceContainerLowest)
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                        ) {
                            NetImage(
                                url = track.imageUrl,
                                contentDescription = track.title,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title.ifBlank { s.noTrackPlaying },
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = artistDisplay,
                                    color = SecondaryFixed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { onOpenArtistDetail() }
                                )
                                if (albumDisplay.isNotBlank()) {
                                    Text(
                                        text = "• $albumDisplay",
                                        color = OnSurfaceVariant,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.clickable { onOpenAlbumDetail() }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (track.badge.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SurfaceContainerHigh)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = track.badge,
                                    color = SecondaryFixed,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(PrimaryContainer)
                                .clickable { onOpenFullscreen() }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = s.t("Na celú obrazovku", "Fullscreen", "Vollbild", "Na celou obrazovku"),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.t("Celá obrazovka", "Fullscreen", "Vollbild", "Celá obrazovka"),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Unobstructed Analog VU / McIntosh / Reel-to-Reel Deck
                TvAudioVisualizerCanvas(
                    isPlaying = uiState.isPlaying,
                    mode = visualizerMode,
                    accentColor = accentColor,
                    secondaryColor = SecondaryFixed,
                    eqBands = uiState.eqBands,
                    subBassBoostDb = uiState.subBassBoostDb,
                    trackSeed = trackSeed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                if (!currentLyricText.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "♪  $currentLyricText",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            // Classic full-bleed background visualizer stage for Spectrum / Vinyl / Synthwave / Space
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .shadow(24.dp, RoundedCornerShape(22.dp), ambientColor = accentColor, spotColor = accentColor)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF08090E))
                    .border(1.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
            ) {
                TvAudioVisualizerCanvas(
                    isPlaying = uiState.isPlaying,
                    mode = visualizerMode,
                    accentColor = accentColor,
                    secondaryColor = SecondaryFixed,
                    eqBands = uiState.eqBands,
                    subBassBoostDb = uiState.subBassBoostDb,
                    trackSeed = trackSeed,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF06070B).copy(alpha = 0.80f),
                                    Color(0xFF06070B).copy(alpha = 0.34f),
                                    Color(0xFF06070B).copy(alpha = 0.62f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(168.dp)
                            .shadow(18.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceContainerLowest)
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                    ) {
                        NetImage(
                            url = track.imageUrl,
                            contentDescription = track.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (track.badge.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.82f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (uiState.isPlaying) {
                                    AnimatedEqualizerBars(
                                        barColor = Primary,
                                        secondaryBarColor = SecondaryFixedDim,
                                        barWidth = 2.dp,
                                        maxHeight = 10.dp
                                    )
                                }
                                Text(
                                    text = track.badge,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SurfaceContainerHigh.copy(alpha = 0.85f))
                                    .border(1.dp, SecondaryFixed.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    .clickable { onCycleMode() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = visualizerMode.icon,
                                    contentDescription = null,
                                    tint = SecondaryFixed,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${s.t("TV VIZUALIZÁCIA", "TV VISUALIZER", "TV-VISUALISIERUNG", "TV VIZUALIZACE")}: ${visualizerMode.title.uppercase()}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(PrimaryContainer)
                                    .clickable { onOpenFullscreen() }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = s.t("Na celú obrazovku", "Fullscreen", "Vollbild", "Na celou obrazovku"),
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = s.t("Celá obrazovka", "Fullscreen", "Vollbild", "Celá obrazovka"),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = track.title.ifBlank { s.noTrackPlaying },
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = artistDisplay,
                                    color = SecondaryFixed,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { onOpenArtistDetail() }
                                )
                                if (albumDisplay.isNotBlank()) {
                                    Text(
                                        text = "• $albumDisplay",
                                        color = OnSurfaceVariant,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.clickable { onOpenAlbumDetail() }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.52f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (!currentLyricText.isNullOrBlank()) {
                                    "♪  $currentLyricText"
                                } else {
                                    "${visualizerMode.title} — ${visualizerMode.subtitle}"
                                },
                                color = if (!currentLyricText.isNullOrBlank()) Color.White else OnSurfaceVariant,
                                fontSize = 13.sp,
                                fontWeight = if (!currentLyricText.isNullOrBlank()) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5 Visualizer Style Selector Pills (scrollable for full titles on TV remote & phones)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvVisualizerMode.entries.forEach { modeItem ->
                val isSelected = modeItem == visualizerMode
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) PrimaryContainer.copy(alpha = 0.92f)
                            else SurfaceContainerHigh.copy(alpha = 0.85f)
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectMode(modeItem) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = modeItem.icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else SecondaryFixed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = modeItem.title,
                        color = if (isSelected) Color.White else OnSurface,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Fullscreen Cinema TV Visualizer Overlay.
 * Fills the entire TV screen with real-audio-reactive visuals (including unobstructed Tesla
 * analog VU meters), floating album art, synced lyrics, and remote-friendly transport controls.
 */
@Composable
fun TvFullscreenVisualizerOverlay(
    uiState: SoundWaveUiState,
    visualizerMode: TvVisualizerMode,
    accentColor: Color,
    onSelectMode: (TvVisualizerMode) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onCloseFullscreen: () -> Unit
) {
    BackHandler(onBack = onCloseFullscreen)

    val s = LocalAppStrings.current
    var showHud by remember { mutableStateOf(true) }
    val track = uiState.currentTrack
    val artistDisplay = cleanArtistName(track.artist).ifBlank { s.t("Neznámy interpret", "Unknown Artist", "Unbekannter Künstler", "Neznámý interpret") }
    val albumDisplay = cleanAlbumName(track.album)
    val trackSeed = remember(track.id, track.title, track.artist) {
        (track.id + track.title + track.artist).hashCode()
    }

    val nextTrack = remember(uiState.queue, uiState.queueIndex) {
        val nextIdx = uiState.queueIndex + 1
        if (nextIdx in uiState.queue.indices) uiState.queue[nextIdx] else null
    }

    val isTeslaMode = visualizerMode.isAnalogDeck

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05060A))
    ) {
        // When in Tesla VU mode with HUD visible, reserve clean center window so top bar & bottom HUD never cover the dials!
        val canvasPaddingModifier = if (isTeslaMode && showHud) {
            Modifier
                .fillMaxSize()
                .padding(start = 28.dp, end = 28.dp, top = 74.dp, bottom = 148.dp)
                .clip(RoundedCornerShape(18.dp))
        } else {
            Modifier.fillMaxSize()
        }

        TvAudioVisualizerCanvas(
            isPlaying = uiState.isPlaying,
            mode = visualizerMode,
            accentColor = accentColor,
            secondaryColor = SecondaryFixed,
            eqBands = uiState.eqBands,
            subBassBoostDb = uiState.subBassBoostDb,
            trackSeed = trackSeed,
            modifier = canvasPaddingModifier
        )

        if (!isTeslaMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.65f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
        }

        // Top Bar: Scrollable Mode Switcher + Clean Canvas toggle + Exit Fullscreen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showHud) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvVisualizerMode.entries.forEach { modeItem ->
                        val isSelected = modeItem == visualizerMode
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) PrimaryContainer
                                    else Color.Black.copy(alpha = 0.65f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { onSelectMode(modeItem) }
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = modeItem.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else SecondaryFixed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = modeItem.title,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                        .clickable { showHud = !showHud }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (showHud) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = SecondaryFixed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (showHud) {
                            s.t("Čistý obraz", "Clean View", "Klare Ansicht", "Čistý obraz")
                        } else {
                            s.t("Zobraziť info", "Show Info", "Info anzeigen", "Zobrazit info")
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(SurfaceContainerHigh.copy(alpha = 0.9f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                        .clickable { onCloseFullscreen() }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FullscreenExit,
                        contentDescription = s.t("Ukončiť celú obrazovku", "Exit Fullscreen", "Vollbild beenden", "Ukončit celou obrazovku"),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = s.t("Späť na prehrávač", "Back to Player", "Zurück zum Player", "Zpět na přehrávač"),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Synced Lyrics Overlay (for Tesla VU mode dock unobtrusively near bottom-above-HUD; otherwise centered)
        if (showHud && uiState.lyrics.isNotEmpty()) {
            val activeIdx = uiState.activeLyricIndex
            val currentLine = if (activeIdx in uiState.lyrics.indices) {
                uiState.lyrics[activeIdx].text
            } else {
                uiState.lyrics.firstOrNull()?.text.orEmpty()
            }
            val nextLine = if (activeIdx + 1 in uiState.lyrics.indices) {
                uiState.lyrics[activeIdx + 1].text
            } else {
                ""
            }

            if (currentLine.isNotBlank()) {
                Column(
                    modifier = if (isTeslaMode) {
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 48.dp)
                            .padding(bottom = 152.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 22.dp, vertical = 10.dp)
                    } else {
                        Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.42f))
                            .padding(horizontal = 28.dp, vertical = 16.dp)
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = currentLine,
                        color = Color.White,
                        fontSize = if (isTeslaMode) 18.sp else 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!isTeslaMode && nextLine.isNotBlank()) {
                        Text(
                            text = nextLine,
                            color = OnSurfaceVariant.copy(alpha = 0.78f),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Bottom Cinema HUD: Progress (+ Buffered bar), Album Art, Track Info, Transport Controls
        if (showHud) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 28.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        val bufFraction = uiState.bufferedProgress.coerceIn(0f, 1f)
                        if (bufFraction > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(bufFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(SecondaryFixed.copy(alpha = 0.35f))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(uiState.playbackProgress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(SecondaryFixed, PrimaryContainer)
                                    )
                                )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatMs(uiState.positionMs),
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = formatMs(uiState.durationMs),
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .shadow(16.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceContainerLowest)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                        ) {
                            NetImage(
                                url = track.imageUrl,
                                contentDescription = track.title,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = track.title,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (track.badge.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(SecondaryFixed.copy(alpha = 0.2f))
                                            .border(1.dp, SecondaryFixed.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = track.badge,
                                            color = SecondaryFixed,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = buildString {
                                    append(artistDisplay)
                                    if (albumDisplay.isNotBlank()) append(" • $albumDisplay")
                                },
                                color = SecondaryFixed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (nextTrack != null) {
                                Text(
                                    text = "${s.t("Nasleduje", "Up Next", "Als Nächstes", "Následuje")}: ${nextTrack.title} (${cleanArtistName(nextTrack.artist)})",
                                    color = OnSurfaceVariant,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable { onPreviousClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = s.t("Predchádzajúca", "Previous", "Vorheriger Titel", "Předchozí"),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .shadow(18.dp, CircleShape, spotColor = PrimaryContainer)
                                .clip(CircleShape)
                                .background(PrimaryContainer)
                                .clickable { onTogglePlayPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (uiState.isPlaying) s.t("Pozastaviť", "Pause", "Pause", "Pozastavit") else s.t("Prehrať", "Play", "Wiedergabe", "Přehrát"),
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable { onNextClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = s.t("Ďalšia", "Next", "Nächster Titel", "Další"),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
