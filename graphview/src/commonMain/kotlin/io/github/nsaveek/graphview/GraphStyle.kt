package io.github.nsaveek.graphview

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Colors and sizes for a [GraphView]. Create one with [GraphDefaults.style]. */
@Immutable
@ConsistentCopyVisibility
public data class GraphStyle internal constructor(
    val lineColor: Color,
    val lineWidth: Dp,
    val gradientStartColor: Color,
    val gradientEndColor: Color,
    val showPoints: Boolean,
    val pointColor: Color,
    val pointRadius: Dp,
    val showGrid: Boolean,
    val gridColor: Color,
    val showLabels: Boolean,
    val labelStyle: TextStyle,
    val tooltipColor: Color,
    val tooltipTextStyle: TextStyle,
)

public object GraphDefaults {
    private val Teal = Color(0xFF30D6AF)
    private val Slate = Color(0xFF6B7785)

    /** Plays once, when the graph first has data. */
    public val animationSpec: AnimationSpec<Float> = tween(durationMillis = 900, easing = FastOutSlowInEasing)

    /**
     * The default look, which works on light and dark backgrounds. Changing only [lineColor]
     * also recolors the gradient and points to match.
     *
     * Points are hidden automatically when there are too many to tell apart.
     */
    public fun style(
        lineColor: Color = Teal,
        lineWidth: Dp = 2.dp,
        gradientStartColor: Color = lineColor.copy(alpha = 0.45f),
        gradientEndColor: Color = lineColor.copy(alpha = 0f),
        showPoints: Boolean = true,
        pointColor: Color = lineColor,
        pointRadius: Dp = 3.dp,
        showGrid: Boolean = true,
        gridColor: Color = Slate.copy(alpha = 0.25f),
        showLabels: Boolean = true,
        labelStyle: TextStyle = TextStyle(color = Slate, fontSize = 11.sp),
        tooltipColor: Color = Color(0xFF26323D),
        tooltipTextStyle: TextStyle = TextStyle(color = Color.White, fontSize = 12.sp),
    ): GraphStyle = GraphStyle(
        lineColor = lineColor,
        lineWidth = lineWidth,
        gradientStartColor = gradientStartColor,
        gradientEndColor = gradientEndColor,
        showPoints = showPoints,
        pointColor = pointColor,
        pointRadius = pointRadius,
        showGrid = showGrid,
        gridColor = gridColor,
        showLabels = showLabels,
        labelStyle = labelStyle,
        tooltipColor = tooltipColor,
        tooltipTextStyle = tooltipTextStyle,
    )
}
