package com.tennistracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PlaystyleRadarChart(
    labels: List<String>,          // short tactical labels e.g. "SHOT FREQUENCY"
    primaryValues: List<Float>,    // 0f..10f
    primaryLabelValues: List<String>, // display numbers e.g. "99" or "8"
    secondaryValues: List<Float>? = null, // comparison polygon 0f..10f
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val n = labels.size
            if (n < 3) return@Canvas
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (size.minDimension / 2f) * 0.58f
            val stepAngle = (2.0 * PI / n).toFloat()

            fun pointAt(index: Int, fraction: Float): Offset {
                val angle = -PI.toFloat() / 2f + index * stepAngle
                val r = maxRadius * fraction.coerceIn(0f, 1f)
                return Offset(
                    center.x + cos(angle) * r,
                    center.y + sin(angle) * r
                )
            }

            // 1. Background faint hex rings (20%..100%)
            val ringFractions = listOf(0.2f, 0.4f, 0.6f, 0.8f, 1.0f)
            ringFractions.forEach { frac ->
                val path = Path()
                for (i in 0 until n) {
                    val p = pointAt(i, frac)
                    if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = GridLine.copy(alpha = if (frac == 1f) 0.55f else 0.25f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // 2. Axis spokes
            for (i in 0 until n) {
                val p = pointAt(i, 1f)
                drawLine(
                    color = GridLine.copy(alpha = 0.35f),
                    start = center,
                    end = p,
                    strokeWidth = 1.dp.toPx()
                )
            }

            // 3. Dashed inner reference circle (like screenshot)
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = maxRadius * 0.42f,
                center = center,
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
            )

            // 4. Secondary comparison polygon (Teal, like dark green in screenshot)
            if (secondaryValues != null && secondaryValues.size == n) {
                val path = Path()
                for (i in 0 until n) {
                    val p = pointAt(i, secondaryValues[i] / 10f)
                    if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = AccentTealDark.copy(alpha = 0.55f),
                    style = Stroke(
                        width = 2.2.dp.toPx(),
                        join = StrokeJoin.Round,
                        cap = StrokeCap.Round
                    )
                )
                drawPath(
                    path = path,
                    brush = Brush.radialGradient(
                        colors = listOf(AccentTeal.copy(alpha = 0.35f), AccentTealDark.copy(alpha = 0.15f)),
                        center = center,
                        radius = maxRadius
                    )
                )
            }

            // 5. Primary polygon (Red/Coral)
            val primaryPath = Path()
            for (i in 0 until n) {
                val p = pointAt(i, primaryValues.getOrElse(i) { 0f } / 10f)
                if (i == 0) primaryPath.moveTo(p.x, p.y) else primaryPath.lineTo(p.x, p.y)
            }
            primaryPath.close()

            drawPath(
                path = primaryPath,
                brush = Brush.radialGradient(
                    colors = listOf(AccentRed.copy(alpha = 0.55f), AccentCoral.copy(alpha = 0.25f)),
                    center = center,
                    radius = maxRadius
                )
            )
            drawPath(
                path = primaryPath,
                color = AccentRed,
                style = Stroke(
                    width = 2.8.dp.toPx(),
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )

            // Vertex dots
            for (i in 0 until n) {
                val p = pointAt(i, primaryValues.getOrElse(i) { 0f } / 10f)
                drawCircle(color = AccentRed, radius = 5.dp.toPx(), center = p)
                drawCircle(color = Color.White, radius = 2.2.dp.toPx(), center = p)
            }

            // 6. Axis labels + values outside perimeter
            for (i in 0 until n) {
                val labelPos = pointAt(i, 1.22f)
                val valuePos = pointAt(i, 1.36f)

                val labelLayout = textMeasurer.measure(
                    text = labels[i],
                    style = TextStyle(
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        textAlign = TextAlign.Center
                    )
                )
                drawText(
                    textLayoutResult = labelLayout,
                    topLeft = Offset(
                        labelPos.x - labelLayout.size.width / 2f,
                        labelPos.y - labelLayout.size.height / 2f
                    )
                )

                val valueLayout = textMeasurer.measure(
                    text = primaryLabelValues.getOrElse(i) { "" },
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )
                drawText(
                    textLayoutResult = valueLayout,
                    topLeft = Offset(
                        valuePos.x - valueLayout.size.width / 2f,
                        valuePos.y - valueLayout.size.height / 2f
                    )
                )
            }
        }
    }
}
