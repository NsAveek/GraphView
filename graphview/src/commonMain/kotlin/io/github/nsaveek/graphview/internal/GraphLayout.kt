package io.github.nsaveek.graphview.internal

import io.github.nsaveek.graphview.GraphPoint
import io.github.nsaveek.graphview.GraphType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Clean, sorted points plus the axis ranges needed to show them. */
internal class GraphData private constructor(
    val points: List<GraphPoint>,
    val minX: Double,
    val maxX: Double,
    val minY: Double,
    val maxY: Double,
) {
    companion object {
        fun of(input: List<GraphPoint>, type: GraphType): GraphData {
            val points = input.filter { it.x.isFinite() && it.y.isFinite() }.sortedBy { it.x }
            if (points.isEmpty()) return GraphData(points, 0.0, 1.0, 0.0, 1.0)

            val first = points.first().x
            val last = points.last().x
            val exactMin = min(0.0, first)
            val exactMax = max(0.0, last)
            val (minX, maxX) = when (type) {
                GraphType.Exact -> exactMin to exactMax
                GraphType.StartAtLeft -> first to first + (exactMax - exactMin)
                GraphType.TouchEnd -> first to last
            }
            val minY = min(0.0, points.minOf { it.y })
            val maxY = max(0.0, points.maxOf { it.y })
            return GraphData(points, minX, nonEmptyEnd(minX, maxX), minY, nonEmptyEnd(minY, maxY))
        }

        /** Guarantees a range that is safe to divide by, even when all values are equal. */
        private fun nonEmptyEnd(start: Double, end: Double): Double =
            if (end > start) end else start + max(1.0, abs(start) * 1e-6)
    }
}

/** Maps data values to pixels inside the plot area. Contains no drawing code. */
internal class GraphLayout(
    val data: GraphData,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val baselineY: Float = y(0.0)

    fun x(value: Double): Float =
        (left + (value - data.minX) / (data.maxX - data.minX) * (right - left)).toFloat()

    fun y(value: Double): Float =
        (bottom - (value - data.minY) / (data.maxY - data.minY) * (bottom - top)).toFloat()

    fun nearestIndex(px: Float): Int? = data.points.indices.minByOrNull { abs(x(data.points[it].x) - px) }
}
