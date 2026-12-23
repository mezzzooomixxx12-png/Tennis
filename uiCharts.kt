package com.tennistracker.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ChartSlice(val label: String, val value: Int, val color: Color)
data class BarEntry(val label: String, val you: Int, val opp: Int)

@Composable
fun DonutChart(
    data: List<ChartSlice>,
    modifier: Modifier = Modifier,
    centerText: String = "",
    centerSubtext: String = ""
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(data) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().aspectRatio(1f)) {
            val total = data.sumOf { it.value.toDouble() }.toFloat()
            if (total <= 0f) return@Canvas

            val strokeWidth = size.minDimension * 0.22f
            val radius = (size.minDimension - strokeWidth) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            var startAngle = -90f
            data.forEach { slice ->
                if (slice.value == 0) return@forEach
                val sweep = (slice.value / total) * 360f * anim.value
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (centerText.isNotEmpty()) {
                Text(
                    centerText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (centerSubtext.isNotEmpty()) {
                Text(
                    centerSubtext,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PairedBarChart(
    entries: List<BarEntry>,
    modifier: Modifier = Modifier
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(entries) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }

    Column(modifier = modifier) {
        entries.forEach { entry ->
            val maxVal = maxOf(entry.you, entry.opp, 1).toFloat()
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(entry.label, style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${entry.you} : ${entry.opp}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                    val w = size.width
                    val h = size.height
                    val half = w / 2f
                    val youW = (entry.you / maxVal) * (half - 4f) * anim.value
                    val oppW = (entry.opp / maxVal) * (half - 4f) * anim.value

                    // Your bar (right-aligned in left half)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(TennisGreen, TennisGreenDark),
                            startX = half - youW, endX = half
                        ),
                        topLeft = Offset(half - youW, 0f),
                        size = Size(youW, h),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f)
                    )
                    // Opp bar (left-aligned in right half)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(ClayOrange, AccentRed),
                            startX = half + 4f, endX = half + 4f + oppW
                        ),
                        topLeft = Offset(half + 4f, 0f),
                        size = Size(oppW, h),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f)
                    )
                }
            }
        }
    }
}