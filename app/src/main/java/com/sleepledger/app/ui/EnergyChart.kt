package com.sleepledger.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * The 24-hour energy curve. Drag a thumb across it to read the exact value at any
 * hour: a bubble follows your finger showing the energy level under it.
 *
 * @param onScrubHour called with the hour index (0..23) being inspected, or null
 *        when the finger lifts.
 */
@Composable
fun EnergyChart(
    curve: IntArray,
    nowHourFraction: Double,
    modifier: Modifier = Modifier,
    onScrubHour: (Int?) -> Unit = {},
) {
    val line = MaterialTheme.colorScheme.primary
    val fill = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    val grid = MaterialTheme.colorScheme.outlineVariant
    val marker = MaterialTheme.colorScheme.error
    val scrubColor = MaterialTheme.colorScheme.secondary
    val onScrub = MaterialTheme.colorScheme.onSecondary
    val surface = MaterialTheme.colorScheme.surface
    val measurer = rememberTextMeasurer()

    var scrubHour by remember { mutableStateOf<Int?>(null) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .pointerInput(curve.size) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun hourAt(x: Float): Int {
                        val frac = (x / size.width).coerceIn(0f, 1f)
                        return (frac * (curve.size - 1)).roundToInt().coerceIn(0, curve.size - 1)
                    }
                    scrubHour = hourAt(down.position.x)
                    onScrubHour(scrubHour)
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val c = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!c.pressed) break
                        scrubHour = hourAt(c.position.x)
                        onScrubHour(scrubHour)
                        c.consume()
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val n = curve.size
        val dx = if (n > 1) w / (n - 1) else w

        for (g in 0..4) {
            val y = h * g / 4f
            drawLine(grid, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }

        val path = Path()
        curve.forEachIndexed { i, v ->
            val x = i * dx
            val y = h - (v / 100f) * h
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        val area = Path().apply {
            addPath(path); lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(area, fill)
        drawPath(path, line, style = Stroke(width = 5f))

        // "now" marker
        val mx = (nowHourFraction / 23.0).coerceIn(0.0, 1.0).toFloat() * w
        drawLine(marker, Offset(mx, 0f), Offset(mx, h), strokeWidth = 3f)

        // scrub read-out
        scrubHour?.let { hr ->
            val x = hr * dx
            val y = h - (curve[hr] / 100f) * h
            drawLine(scrubColor, Offset(x, 0f), Offset(x, h), strokeWidth = 3f)
            drawCircle(scrubColor, radius = 10f, center = Offset(x, y))
            drawCircle(surface, radius = 4f, center = Offset(x, y))

            val layout = measurer.measure(
                AnnotatedString("${curve[hr]}"),
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = onScrub),
            )
            val pad = 8f
            val bw = layout.size.width + pad * 2
            val bh = layout.size.height + pad
            val bx = (x - bw / 2).coerceIn(0f, (w - bw).coerceAtLeast(0f))
            val by = (y - bh - 14f).coerceAtLeast(0f)
            drawRoundRect(
                color = scrubColor,
                topLeft = Offset(bx, by),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(10f, 10f),
            )
            drawText(layout, topLeft = Offset(bx + pad, by + pad / 2f))
        }
    }
}
