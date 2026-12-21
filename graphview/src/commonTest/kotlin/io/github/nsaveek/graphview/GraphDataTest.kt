package io.github.nsaveek.graphview

import io.github.nsaveek.graphview.internal.GraphData
import io.github.nsaveek.graphview.internal.GraphLayout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GraphDataTest {
    private fun points(vararg xy: Pair<Number, Number>) = xy.map { GraphPoint(it.first, it.second) }

    private fun layout(data: GraphData) =
        GraphLayout(data, left = 10f, top = 0f, right = 110f, bottom = 100f)

    @Test
    fun emptyInputIsSafe() {
        val data = GraphData.of(emptyList(), GraphType.TouchEnd)
        assertTrue(data.points.isEmpty())
        assertNull(layout(data).nearestIndex(50f))
    }

    @Test
    fun sortsByXAndDropsNonFiniteValues() {
        val data = GraphData.of(
            points(3 to 1, Double.NaN to 2, 1 to 5, 2 to Double.POSITIVE_INFINITY),
            GraphType.TouchEnd,
        )
        assertEquals(points(1 to 5, 3 to 1), data.points)
    }

    @Test
    fun touchEndFillsTheWholeWidth() {
        val layout = layout(GraphData.of(points(2 to 1, 6 to 2), GraphType.TouchEnd))
        assertEquals(10f, layout.x(2.0))
        assertEquals(110f, layout.x(6.0))
    }

    @Test
    fun exactKeepsZeroAtTheLeftEdge() {
        val layout = layout(GraphData.of(points(2 to 1, 4 to 2), GraphType.Exact))
        assertEquals(10f, layout.x(0.0))
        assertEquals(60f, layout.x(2.0))
        assertEquals(110f, layout.x(4.0))
    }

    @Test
    fun startAtLeftKeepsTheExactScaleButShiftsTheLine() {
        val layout = layout(GraphData.of(points(2 to 1, 4 to 2), GraphType.StartAtLeft))
        assertEquals(10f, layout.x(2.0))
        assertEquals(60f, layout.x(4.0))
    }

    @Test
    fun negativeXStaysInsideForEveryType() {
        for (type in GraphType.entries) {
            for (pts in listOf(points(-4 to 1, 2 to 1), points(-4 to 1, -2 to 1))) {
                val layout = layout(GraphData.of(pts, type))
                pts.forEach { assertTrue(layout.x(it.x) in 10f..110f, "$type $it") }
            }
        }
    }

    @Test
    fun negativeYStaysInsideAndBaselineIsZero() {
        val layout = layout(GraphData.of(points(0 to -5, 1 to 5), GraphType.TouchEnd))
        assertEquals(100f, layout.y(-5.0))
        assertEquals(0f, layout.y(5.0))
        assertEquals(50f, layout.baselineY)
    }

    @Test
    fun degenerateDataNeverProducesNaN() {
        val cases = listOf(points(0 to 0), points(5 to 0, 5 to 0), points(0 to 0, 1 to 0), points(-3 to -3))
        for (pts in cases) for (type in GraphType.entries) {
            val layout = layout(GraphData.of(pts, type))
            pts.forEach {
                assertTrue(layout.x(it.x) in 10f..110f, "$type $pts")
                assertTrue(layout.y(it.y) in 0f..100f, "$type $pts")
            }
        }
    }

    @Test
    fun nearestIndexPicksTheClosestPointAndClampsAtTheEnds() {
        val layout = layout(GraphData.of(points(0 to 0, 5 to 1, 10 to 2), GraphType.TouchEnd))
        assertEquals(0, layout.nearestIndex(-500f))
        assertEquals(0, layout.nearestIndex(34f))
        assertEquals(1, layout.nearestIndex(36f))
        assertEquals(2, layout.nearestIndex(500f))
    }
}
