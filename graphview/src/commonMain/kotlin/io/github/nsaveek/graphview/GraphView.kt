package io.github.nsaveek.graphview

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.nsaveek.graphview.internal.GraphData
import io.github.nsaveek.graphview.internal.GraphScene
import io.github.nsaveek.graphview.internal.formatValue

/**
 * A line graph with a gradient fill.
 *
 * ```
 * GraphView(
 *     points = listOf(GraphPoint(0, 0), GraphPoint(1, 2), GraphPoint(3, 4)),
 *     modifier = Modifier.fillMaxWidth().height(240.dp),
 * )
 * ```
 *
 * @param points the data, in any order. Points with NaN or infinite values are skipped.
 * @param type how the data is placed horizontally.
 * @param style colors and sizes, see [GraphDefaults.style].
 * @param animationSpec the entrance animation, or null to show the graph immediately.
 * @param selectable whether tapping or dragging sideways shows the nearest point's value.
 * @param onPointSelected called when the user selects a point, or with null when they tap it again
 * to clear it. New [points] also clear the selection, without a call.
 * @param valueLabel the text shown for a selected point.
 * @param contentDescription what screen readers announce. The default is an English summary, so
 * pass your own for other languages.
 */
@Composable
public fun GraphView(
    points: List<GraphPoint>,
    modifier: Modifier = Modifier,
    type: GraphType = GraphType.TouchEnd,
    style: GraphStyle = GraphDefaults.style(),
    animationSpec: AnimationSpec<Float>? = GraphDefaults.animationSpec,
    selectable: Boolean = true,
    onPointSelected: (GraphPoint?) -> Unit = {},
    valueLabel: (GraphPoint) -> String = ::defaultValueLabel,
    contentDescription: String? = null,
) {
    // Copying makes changes to a mutable list visible as a new key.
    val snapshot = points.toList()
    val data = remember(snapshot, type) { GraphData.of(snapshot, type) }
    val measurer = rememberTextMeasurer()
    val sceneHolder = remember { SceneHolder() }
    val currentOnPointSelected by rememberUpdatedState(onPointSelected)
    var selectedIndex by remember(data) { mutableStateOf<Int?>(null) }

    val showImmediately = animationSpec == null || LocalInspectionMode.current
    val progress = remember { Animatable(if (showImmediately) 1f else 0f) }
    LaunchedEffect(data.points.isEmpty()) {
        if (data.points.isNotEmpty() && animationSpec != null && progress.value < 1f) {
            progress.animateTo(1f, animationSpec)
        }
    }

    val selectedText = selectedIndex?.let { valueLabel(data.points[it]) }
    val description = contentDescription ?: remember(data) { describe(data) }

    val input = if (!selectable) Modifier else Modifier
        .pointerInput(data) {
            detectTapGestures { position ->
                val index = sceneHolder.scene?.layout?.nearestIndex(position.x)
                selectedIndex = if (index == selectedIndex) null else index
                currentOnPointSelected(selectedIndex?.let { data.points[it] })
            }
        }
        .pointerInput(data) {
            detectHorizontalDragGestures { change, _ ->
                val index = sceneHolder.scene?.layout?.nearestIndex(change.position.x)
                if (index != null && index != selectedIndex) {
                    selectedIndex = index
                    currentOnPointSelected(data.points[index])
                }
                change.consume()
            }
        }

    Box(
        modifier
            .defaultMinSize(minWidth = 160.dp, minHeight = 120.dp)
            .semantics {
                this.contentDescription = description
                if (selectedText != null) stateDescription = selectedText
            }
            .then(input)
            .drawWithCache {
                val scene = GraphScene.create(size, this, data, style, measurer)
                sceneHolder.scene = scene
                onDrawBehind { scene?.draw(this, progress.value, selectedIndex, selectedText) }
            },
    )
}

/** Lets gesture handlers read the latest layout without causing recomposition. */
private class SceneHolder {
    var scene: GraphScene? = null
}

private fun defaultValueLabel(point: GraphPoint): String = "${formatValue(point.x)}, ${formatValue(point.y)}"

private fun describe(data: GraphData): String {
    val points = data.points
    if (points.isEmpty()) return "Line graph, no data"
    val low = formatValue(points.minOf { it.y })
    val high = formatValue(points.maxOf { it.y })
    val count = if (points.size == 1) "1 point" else "${points.size} points"
    return "Line graph, $count, lowest $low, highest $high"
}
