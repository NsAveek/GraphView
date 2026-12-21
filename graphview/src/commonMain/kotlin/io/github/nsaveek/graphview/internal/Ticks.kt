package io.github.nsaveek.graphview.internal

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

internal class Tick(val value: Double, val label: String)

private const val TOLERANCE = 1e-9

/** Evenly spaced ticks on a 1, 2 or 5 step. Returns at most [maxIntervals] + 1 ticks, whatever the range. */
internal fun ticks(min: Double, max: Double, maxIntervals: Int): List<Tick> {
    if (maxIntervals < 1 || !(max > min)) return emptyList()
    val rawStep = max / maxIntervals - min / maxIntervals
    var exponent = floor(log10(rawStep)).toInt()
    val fraction = rawStep / 10.0.pow(exponent)
    val multiple = when {
        fraction <= 1 + TOLERANCE -> 1
        fraction <= 2 + TOLERANCE -> 2
        fraction <= 5 + TOLERANCE -> 5
        else -> {
            exponent++
            1
        }
    }
    val step = multiple * 10.0.pow(exponent)
    val first = ceil(min / step - TOLERANCE)
    val count = (floor(max / step + TOLERANCE) - first).toInt().coerceIn(-1, maxIntervals) + 1
    return List(count) { index ->
        val value = (first + index) * step
        Tick(value, formatFixed(value, maxOf(0, -exponent)))
    }
}

/** Common Kotlin has no `String.format`, so this rounds to a fixed number of decimals by hand. */
internal fun formatFixed(value: Double, decimals: Int): String {
    val scaled = round(abs(value) * 10.0.pow(decimals))
    if (decimals > MAX_DECIMALS || !(scaled < MAX_EXACT)) return value.toString()
    val digits = scaled.toLong().toString().padStart(decimals + 1, '0')
    val sign = if (value < 0 && scaled > 0) "-" else ""
    val whole = digits.dropLast(decimals)
    return if (decimals == 0) sign + whole else "$sign$whole.${digits.takeLast(decimals)}"
}

/** Formats to six significant digits and trims trailing zeros. */
internal fun formatValue(value: Double): String {
    if (value == 0.0) return "0"
    val decimals = (5 - floor(log10(abs(value))).toInt()).coerceIn(0, MAX_DECIMALS)
    val text = formatFixed(value, decimals)
    return if ('.' in text && 'E' !in text) text.trimEnd('0').trimEnd('.') else text
}

private const val MAX_DECIMALS = 12
private const val MAX_EXACT = 9e15
