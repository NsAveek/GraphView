package io.github.nsaveek.graphview

import io.github.nsaveek.graphview.internal.formatFixed
import io.github.nsaveek.graphview.internal.formatValue
import io.github.nsaveek.graphview.internal.ticks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TicksTest {
    private fun labels(min: Double, max: Double, count: Int) = ticks(min, max, count).map { it.label }

    @Test
    fun usesRoundSteps() {
        assertEquals(listOf("0", "1", "2", "3", "4", "5"), labels(0.0, 5.0, 5))
        assertEquals(listOf("0", "20", "40", "60", "80"), labels(0.0, 97.0, 5))
        assertEquals(listOf("0.0", "0.1", "0.2", "0.3"), labels(0.0, 0.3, 3))
        assertEquals(listOf("-5", "0", "5"), labels(-5.0, 5.0, 2))
    }

    @Test
    fun countStaysBoundedForAnyRange() {
        for (max in listOf(1e-9, 0.7, 1000.0, 50_000.0, 1e12, 1e300)) {
            for (count in 1..8) assertTrue(ticks(0.0, max, count).size in 1..count + 1, "$max $count")
        }
        assertTrue(ticks(1e18, 1e18 + 1024, 5).size <= 6)
    }

    @Test
    fun zeroCountGivesNoTicks() = assertEquals(emptyList(), ticks(0.0, 10.0, 0))

    @Test
    fun formatsWithoutFloatingPointNoise() {
        assertEquals("0.30", formatFixed(0.1 + 0.2, 2))
        assertEquals("-1.5", formatFixed(-1.5, 1))
        assertEquals("0", formatFixed(-0.0001, 0))
        assertEquals("5", formatValue(5.0))
        assertEquals("0.1", formatValue(0.1f.toDouble()))
        assertEquals("1234.5", formatValue(1234.5))
        assertEquals("0.00012", formatValue(0.00012))
        assertEquals("0", formatValue(0.0))
    }
}
