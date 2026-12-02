package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.roundToInt

/**
 * Perhitungan progres bar loading mengikuti timestamp putar video (dalam detik).
 * Tabel titik tetap (detik -> progres):
 * 0.0 -> 0.00, 0.6 -> 0.10, 2.2 -> 0.34, 3.6 -> 0.52,
 * 5.2 -> 0.70, 6.6 -> 0.86, 7.6 -> 0.97, 8.2 -> 1.00.
 */
object LoadingProgressMath {
    const val VIEWBOX_WIDTH = 1200f
    const val VIEWBOX_HEIGHT = 300f
    const val FILL_START_X = 256f
    const val FILL_SPAN_X = 806f
    const val SLANT_DELTA_X = 22f
    const val FILL_VISIBLE_MIN_PROGRESS = 0.004f
    const val EDGE_LINE_MAX_PROGRESS = 0.995f

    private val keyframeTimesSec = floatArrayOf(0.0f, 0.6f, 2.2f, 3.6f, 5.2f, 6.6f, 7.6f, 8.2f)
    private val keyframeProgress = floatArrayOf(0.00f, 0.10f, 0.34f, 0.52f, 0.70f, 0.86f, 0.97f, 1.00f)

    fun computeProgressFromSeconds(seconds: Float): Float {
        if (seconds <= keyframeTimesSec.first()) return 0f
        if (seconds >= keyframeTimesSec.last()) return 1f
        for (i in 1 until keyframeTimesSec.size) {
            val tEnd = keyframeTimesSec[i]
            if (seconds <= tEnd) {
                val tStart = keyframeTimesSec[i - 1]
                val pStart = keyframeProgress[i - 1]
                val pEnd = keyframeProgress[i]
                val fraction = (seconds - tStart) / (tEnd - tStart)
                return (pStart + (pEnd - pStart) * fraction).coerceIn(0f, 1f)
            }
        }
        return 1f
    }

    fun computeProgressFromMillis(positionMs: Long, isCompleted: Boolean = false): Float {
        if (isCompleted) return 1f
        val seconds = (positionMs.coerceAtLeast(0L) / 1000f)
        return computeProgressFromSeconds(seconds)
    }

    fun computePercent(progress: Float): Int {
        return (progress.coerceIn(0f, 1f) * 100f).roundToInt().coerceIn(0, 100)
    }

    fun computeFillBoundaryX(progress: Float): Float {
        return FILL_START_X + FILL_SPAN_X * progress.coerceIn(0f, 1f)
    }
}

private val BarPinkLight = Color(0xFFFFB3D9)
private val BarPinkAccent = Color(0xFFFF5CAB)
private val BarPinkMid = Color(0xFFE0227F)
private val BarPinkDeep = Color(0xFF9C1058)
private val BarStrokePink = Color(0xFFFF8CC6)
private val BarStrokeMid = Color(0xFFB8548F)
private val BarWingTop = Color(0xFF4A1D48)
private val BarWingBottom = Color(0xFF1C0A1B)
private val BarBgDark = Color(0xFF12060F)
private val BarTrackFill = Color(0xFF0D0510)
private val BarGemHighlight = Color(0xFFFFD0E8)
private val BarGemMid = Color(0xFFFF4FA3)
private val BarGemDark = Color(0xFFA3125F)
private val BarGlowColor = Color(0xFFFF2F95)

@Composable
fun StartupLoadingBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val percent = LoadingProgressMath.computePercent(clamped)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f)
            .semantics {
                contentDescription = "Bar progres loading $percent persen"
            }
            .testTag("startup_loading_bar"),
    ) {
        val scale = size.width / LoadingProgressMath.VIEWBOX_WIDTH
        withTransform({
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawLoadingBarFrame()
            if (clamped >= LoadingProgressMath.FILL_VISIBLE_MIN_PROGRESS) {
                drawLoadingBarFillAndEdge(clamped)
            }
        }
    }
}

private fun DrawScope.drawLoadingBarFrame() {
    val frameStrokeBrush = Brush.horizontalGradient(
        0.0f to BarStrokePink,
        0.5f to BarStrokeMid,
        1.0f to BarStrokePink,
        startX = 146f,
        endX = 1070f,
    )
    val wingBrush = Brush.verticalGradient(
        0.0f to BarWingTop,
        1.0f to BarWingBottom,
        startY = 55f,
        endY = 140f,
    )
    val gemBrush = Brush.radialGradient(
        0.0f to BarGemHighlight,
        0.45f to BarGemMid,
        1.0f to BarGemDark,
        center = Offset(166f + 48f * 0.4f, 114f + 72f * 0.3f),
        radius = 58f,
    )

    // Soft radial pink aura behind diamond medallion (cx=190, cy=150)
    withTransform({
        scale(scaleX = 1.27f, scaleY = 1f, pivot = Offset(190f, 150f))
    }) {
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to BarGlowColor.copy(alpha = 0.35f),
                0.55f to BarGlowColor.copy(alpha = 0.16f),
                1.0f to Color.Transparent,
                center = Offset(190f, 150f),
                radius = 78f,
            ),
            radius = 78f,
            center = Offset(190f, 150f),
        )
    }

    // Left and mirrored right bat wings
    drawSuccubusWing(wingBrush)
    withTransform({
        translate(left = 380f, top = 0f)
        scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
    }) {
        drawSuccubusWing(wingBrush)
    }

    // Vertical spikes above & below medallion
    val spikesPath = Path().apply {
        moveTo(190f, 48f)
        lineTo(204f, 130f)
        lineTo(190f, 150f)
        lineTo(176f, 130f)
        close()
        moveTo(190f, 252f)
        lineTo(204f, 170f)
        lineTo(190f, 150f)
        lineTo(176f, 170f)
        close()
    }
    drawPath(path = spikesPath, color = BarWingBottom)
    drawPath(
        path = spikesPath,
        color = BarStrokePink,
        style = Stroke(width = 2.5f, join = StrokeJoin.Round),
    )

    // 5 top & bottom gothic ticks along the bar
    val ticksPath = Path().apply {
        val centers = floatArrayOf(420f, 540f, 660f, 780f, 900f)
        for (cx in centers) {
            moveTo(cx - 9f, 108f)
            lineTo(cx, 92f)
            lineTo(cx + 9f, 108f)
            close()
            moveTo(cx - 9f, 192f)
            lineTo(cx, 208f)
            lineTo(cx + 9f, 192f)
            close()
        }
    }
    drawPath(path = ticksPath, color = BarBgDark)
    drawPath(
        path = ticksPath,
        color = BarStrokePink,
        style = Stroke(width = 2.5f, join = StrokeJoin.Round),
    )

    // Outer hex track frame
    val outerBarPath = Path().apply {
        moveTo(250f, 150f)
        lineTo(290f, 108f)
        lineTo(1030f, 108f)
        lineTo(1070f, 150f)
        lineTo(1030f, 192f)
        lineTo(290f, 192f)
        close()
    }
    drawPath(path = outerBarPath, color = BarTrackFill)
    drawPath(
        path = outerBarPath,
        brush = frameStrokeBrush,
        style = Stroke(width = 5f, join = StrokeJoin.Round),
    )

    // Inner bevel line
    val innerBevelPath = Path().apply {
        moveTo(262f, 150f)
        lineTo(296f, 118f)
        lineTo(1024f, 118f)
        lineTo(1058f, 150f)
        lineTo(1024f, 182f)
        lineTo(296f, 182f)
        close()
    }
    drawPath(
        path = innerBevelPath,
        color = BarStrokePink.copy(alpha = 0.35f),
        style = Stroke(width = 2f),
    )

    // Succubus curved tail & heart-spade tip
    val tailPath = Path().apply {
        moveTo(1070f, 150f)
        cubicTo(1104f, 150f, 1100f, 196f, 1126f, 196f)
        cubicTo(1152f, 196f, 1148f, 166f, 1148f, 146f)
    }
    drawPath(
        path = tailPath,
        color = BarPinkAccent,
        style = Stroke(width = 10f, cap = StrokeCap.Round),
    )

    val spadeTipPath = Path().apply {
        moveTo(1148f, 96f)
        cubicTo(1176f, 116f, 1190f, 132f, 1172f, 146f)
        cubicTo(1163f, 152f, 1153f, 148f, 1148f, 141f)
        cubicTo(1143f, 148f, 1133f, 152f, 1124f, 146f)
        cubicTo(1106f, 132f, 1120f, 116f, 1148f, 96f)
        close()
    }
    drawPath(path = spadeTipPath, color = BarWingBottom)
    drawPath(
        path = spadeTipPath,
        color = BarStrokePink,
        style = Stroke(width = 3f, join = StrokeJoin.Round),
    )

    // Medallion circles
    drawCircle(
        color = BarBgDark,
        radius = 44f,
        center = Offset(190f, 150f),
    )
    drawCircle(
        brush = frameStrokeBrush,
        radius = 44f,
        center = Offset(190f, 150f),
        style = Stroke(width = 5f),
    )
    drawCircle(
        color = BarStrokePink.copy(alpha = 0.4f),
        radius = 37f,
        center = Offset(190f, 150f),
        style = Stroke(width = 2f),
    )

    // Diamond gem & facet lines
    val diamondPath = Path().apply {
        moveTo(190f, 114f)
        lineTo(214f, 150f)
        lineTo(190f, 186f)
        lineTo(166f, 150f)
        close()
    }
    drawPath(path = diamondPath, brush = gemBrush)
    drawPath(
        path = diamondPath,
        color = BarGemHighlight,
        style = Stroke(width = 2.5f, join = StrokeJoin.Round),
    )

    val facetPath = Path().apply {
        moveTo(190f, 114f)
        lineTo(202f, 150f)
        lineTo(190f, 186f)
        moveTo(166f, 150f)
        lineTo(214f, 150f)
    }
    drawPath(
        path = facetPath,
        color = Color.White.copy(alpha = 0.4f),
        style = Stroke(width = 2f),
    )
}

private fun DrawScope.drawSuccubusWing(wingBrush: Brush) {
    val wingBody = Path().apply {
        moveTo(156f, 128f)
        cubicTo(118f, 78f, 66f, 52f, 16f, 56f)
        cubicTo(38f, 76f, 44f, 98f, 36f, 120f)
        cubicTo(56f, 114f, 74f, 122f, 84f, 140f)
        cubicTo(102f, 124f, 128f, 126f, 156f, 140f)
        close()
    }
    drawPath(path = wingBody, brush = wingBrush)
    drawPath(
        path = wingBody,
        color = BarStrokePink,
        style = Stroke(width = 3f, join = StrokeJoin.Round),
    )

    val veins = Path().apply {
        moveTo(150f, 132f)
        cubicTo(112f, 100f, 70f, 84f, 40f, 80f)
        moveTo(150f, 138f)
        cubicTo(118f, 124f, 92f, 124f, 84f, 140f)
    }
    drawPath(
        path = veins,
        color = BarStrokePink.copy(alpha = 0.5f),
        style = Stroke(width = 2f),
    )
}

private fun DrawScope.drawLoadingBarFillAndEdge(progress: Float) {
    val xe = LoadingProgressMath.computeFillBoundaryX(progress)
    val xTop = xe + LoadingProgressMath.SLANT_DELTA_X
    val xBottom = xe - LoadingProgressMath.SLANT_DELTA_X

    val innerClipPath = Path().apply {
        moveTo(256f, 150f)
        lineTo(292f, 118f)
        lineTo(1028f, 118f)
        lineTo(1062f, 150f)
        lineTo(1028f, 182f)
        lineTo(292f, 182f)
        close()
    }

    val slantClipPath = Path().apply {
        moveTo(0f, 0f)
        lineTo(xTop, 0f)
        lineTo(xBottom, LoadingProgressMath.VIEWBOX_HEIGHT)
        lineTo(0f, LoadingProgressMath.VIEWBOX_HEIGHT)
        close()
    }

    val combinedFillClip = Path.combine(
        operation = PathOperation.Intersect,
        path1 = innerClipPath,
        path2 = slantClipPath,
    )

    val fillBrush = Brush.verticalGradient(
        0.0f to BarPinkLight,
        0.22f to BarPinkAccent,
        0.70f to BarPinkMid,
        1.0f to BarPinkDeep,
        startY = 118f,
        endY = 182f,
    )

    clipPath(combinedFillClip) {
        drawPath(path = innerClipPath, brush = fillBrush)

        // Top gloss band
        val glossPath = Path().apply {
            moveTo(292f, 118f)
            lineTo(1028f, 118f)
            lineTo(1040f, 129f)
            lineTo(280f, 129f)
            close()
        }
        drawPath(path = glossPath, color = Color.White.copy(alpha = 0.35f))

        // Wavy ribbon across fill (`M270,158 q36,-14 72,0 t72,0 ...` x 10)
        val wavePath = Path().apply {
            var currentX = 270f
            val baseY = 158f
            moveTo(currentX, baseY)
            for (segment in 0 until 11) {
                val ctrlY = if (segment % 2 == 0) baseY - 14f else baseY + 14f
                quadraticTo(
                    x1 = currentX + 36f,
                    y1 = ctrlY,
                    x2 = currentX + 72f,
                    y2 = baseY,
                )
                currentX += 72f
            }
        }
        drawPath(
            path = wavePath,
            color = BarGemHighlight.copy(alpha = 0.55f),
            style = Stroke(width = 2.5f),
        )

        // Three mini hearts along bottom curve
        val heartXs = floatArrayOf(420f, 640f, 860f)
        for (hx in heartXs) {
            withTransform({
                translate(left = hx, top = 166f)
                scale(scaleX = 0.9f, scaleY = 0.9f, pivot = Offset.Zero)
            }) {
                val heart = Path().apply {
                    moveTo(0f, 2f)
                    cubicTo(-6f, -4f, -12f, -1f, -8f, 5f)
                    lineTo(0f, 12f)
                    lineTo(8f, 5f)
                    cubicTo(12f, -1f, 6f, -4f, 0f, 2f)
                    close()
                }
                drawPath(path = heart, color = BarGemHighlight.copy(alpha = 0.6f))
            }
        }
    }

    // Slanted bright cut edge line (`0.004 <= p < 0.995`)
    if (progress < LoadingProgressMath.EDGE_LINE_MAX_PROGRESS) {
        clipPath(innerClipPath) {
            drawLine(
                color = Color.White.copy(alpha = 0.8f),
                start = Offset(xTop, 112f),
                end = Offset(xBottom, 188f),
                strokeWidth = 3f,
            )
        }
    }
}
