package io.github.nsaveek.graphview

/** One data point. Values are kept as [Double], so timestamps do not lose precision. */
public data class GraphPoint(public val x: Double, public val y: Double) {
    /** Convenience for `GraphPoint(1, 2)` or `GraphPoint(1f, 2f)`. */
    public constructor(x: Number, y: Number) : this(x.toDouble(), y.toDouble())
}

/** How the data is placed along the horizontal axis. */
public enum class GraphType {
    /** Uses the same scale as [Exact], but moves the first point to the left edge. */
    StartAtLeft,

    /** Draws points at their true position on an axis that includes zero. */
    Exact,

    /** Stretches the data so it fills the full width. */
    TouchEnd,
}
