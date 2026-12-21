package io.github.nsaveek.graphview.internal

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.nsaveek.graphview.GraphStyle

private const val MAX_INTERVALS = 8

/** Everything that can be prepared once per size, so animating and selecting only redraw. */
internal class GraphScene(
    val layout: GraphLayout,
    private val style: GraphStyle,
    private val measurer: TextMeasurer,
    private val xTicks: List<MeasuredTick>,
    private val yTicks: List<MeasuredTick>,
    private val pointsVisible: Boolean,
) {
    private val line = Path()
    private val fill = Path()
    private val offsets = layout.data.points.map { Offset(layout.x(it.x), layout.y(it.y)) }

    init {
        offsets.forEachIndexed { index, point ->
            if (index == 0) {
                line.moveTo(point.x, point.y)
                fill.moveTo(point.x, layout.baselineY)
            } else {
                line.lineTo(point.x, point.y)
            }
            fill.lineTo(point.x, point.y)
        }
        offsets.lastOrNull()?.let {
            fill.lineTo(it.x, layout.baselineY)
            fill.close()
        }
    }

    fun draw(scope: DrawScope, progress: Float, selectedIndex: Int?, selectedText: String?): Unit = with(scope) {
        if (style.showGrid) drawGrid()
        if (style.showLabels) drawLabels()

        val overhang = maxOf(style.pointRadius.toPx(), style.lineWidth.toPx())
        val revealedTo = layout.left - overhang + (layout.right - layout.left + 2 * overhang) * progress
        clipRect(left = 0f, top = 0f, right = revealedTo.coerceIn(0f, size.width), bottom = size.height) {
            drawPath(
                path = fill,
                brush = Brush.verticalGradient(
                    colors = listOf(style.gradientStartColor, style.gradientEndColor),
                    startY = layout.top,
                    endY = layout.bottom,
                ),
            )
            drawPath(
                path = line,
                color = style.lineColor,
                style = Stroke(style.lineWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            if (pointsVisible) {
                offsets.forEach { drawCircle(style.pointColor, style.pointRadius.toPx(), it) }
            }
        }
        if (selectedIndex != null && selectedText != null) drawSelection(offsets[selectedIndex], selectedText)
    }

    private fun DrawScope.drawGrid() {
        val stroke = 1.dp.toPx()
        yTicks.forEach {
            val y = layout.y(it.value)
            drawLine(style.gridColor, Offset(layout.left, y), Offset(layout.right, y), stroke)
        }
        xTicks.forEach {
            val x = layout.x(it.value)
            drawLine(style.gridColor, Offset(x, layout.top), Offset(x, layout.bottom), stroke)
        }
    }

    private fun DrawScope.drawLabels() {
        val gap = LABEL_GAP.toPx()
        yTicks.forEach {
            val y = layout.y(it.value) - it.text.size.height / 2f
            drawText(it.text, topLeft = Offset(layout.left - gap - it.text.size.width, y))
        }
        xTicks.forEach {
            val x = layout.x(it.value) - it.text.size.width / 2f
            drawText(it.text, topLeft = Offset(clampInside(x, it.text.size.width.toFloat(), size.width), layout.bottom + gap))
        }
    }

    private fun DrawScope.drawSelection(point: Offset, label: String) {
        val radius = style.pointRadius.toPx()
        drawLine(style.lineColor, Offset(point.x, layout.top), Offset(point.x, layout.bottom), 1.dp.toPx())
        drawCircle(style.pointColor.copy(alpha = 0.3f), radius * 2.5f, point)
        drawCircle(style.pointColor, radius * 1.3f, point)

        val text = measurer.measure(label, style.tooltipTextStyle)
        val padding = 6.dp.toPx()
        val gap = radius * 2.5f + 4.dp.toPx()
        val box = Size(text.size.width + 2 * padding, text.size.height + 2 * padding)
        val above = point.y - gap - box.height
        val topLeft = Offset(
            x = clampInside(point.x - box.width / 2, box.width, size.width),
            y = clampInside(if (above >= 0f) above else point.y + gap, box.height, size.height),
        )
        drawRoundRect(style.tooltipColor, topLeft, box, CornerRadius(padding))
        drawText(text, topLeft = topLeft + Offset(padding, padding))
    }

    companion object {
        /** Returns null when the space is too small to draw anything useful. */
        fun create(size: Size, density: Density, data: GraphData, style: GraphStyle, measurer: TextMeasurer): GraphScene? =
            with(density) {
                val edge = maxOf(style.pointRadius.toPx(), style.lineWidth.toPx()) + 2.dp.toPx()
                val gap = LABEL_GAP.toPx()
                val labelHeight = if (style.showLabels) measurer.measure("0", style.labelStyle).size.height.toFloat() else 0f

                val top = maxOf(edge, labelHeight / 2)
                val bottom = size.height - if (style.showLabels) labelHeight + gap else edge
                if (bottom <= top) return null

                val yIntervals = if (labelHeight > 0f) ((bottom - top) / (labelHeight * 2.5f)).toInt() else 5
                val yTicks = measure(axisTicks(data, data.minY, data.maxY, yIntervals.coerceIn(1, MAX_INTERVALS)), style, measurer)

                val left = if (style.showLabels) (yTicks.maxOfOrNull { it.text.size.width } ?: 0) + gap + edge else edge
                val right = size.width - edge
                if (right <= left) return null

                val spacing = (right - left) / data.points.size.coerceAtLeast(1)
                GraphScene(
                    layout = GraphLayout(data, left, top, right, bottom),
                    style = style,
                    measurer = measurer,
                    xTicks = fitXTicks(data, right - left, 2 * gap, style, measurer),
                    yTicks = yTicks,
                    pointsVisible = style.showPoints && (spacing >= style.pointRadius.toPx() * 3 || data.points.size == 1),
                )
            }

        /** Uses as many labels as fit side by side without touching. */
        private fun fitXTicks(
            data: GraphData,
            width: Float,
            gap: Float,
            style: GraphStyle,
            measurer: TextMeasurer,
        ): List<MeasuredTick> {
            for (intervals in MAX_INTERVALS downTo 1) {
                val candidates = measure(axisTicks(data, data.minX, data.maxX, intervals), style, measurer)
                val widest = candidates.maxOfOrNull { it.text.size.width } ?: 0
                if (!style.showLabels || candidates.size * (widest + gap) <= width) return candidates
            }
            return emptyList()
        }

        /** Without data there is no real axis, so there is nothing truthful to label. */
        private fun axisTicks(data: GraphData, min: Double, max: Double, intervals: Int): List<Tick> =
            if (data.points.isEmpty()) emptyList() else ticks(min, max, intervals)

        private fun measure(ticks: List<Tick>, style: GraphStyle, measurer: TextMeasurer) =
            ticks.map { MeasuredTick(it.value, measurer.measure(it.label, style.labelStyle)) }
    }
}

internal class MeasuredTick(val value: Double, val text: TextLayoutResult)

private val LABEL_GAP = 4.dp

private fun clampInside(start: Float, length: Float, available: Float): Float =
    start.coerceIn(0f, (available - length).coerceAtLeast(0f))
