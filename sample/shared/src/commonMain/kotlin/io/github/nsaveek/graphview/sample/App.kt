package io.github.nsaveek.graphview.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nsaveek.graphview.GraphDefaults
import io.github.nsaveek.graphview.GraphPoint
import io.github.nsaveek.graphview.GraphType
import io.github.nsaveek.graphview.GraphView

private val points = listOf(
    GraphPoint(3, 0), GraphPoint(4, 2), GraphPoint(6, 4), GraphPoint(7, 3),
    GraphPoint(8, 5), GraphPoint(9, 4), GraphPoint(10, 2),
)

private val temperatures = listOf(-4, -2, 3, 9, 14, 18, 21, 20, 15, 9, 2, -3)
    .mapIndexed { month, degrees -> GraphPoint(month + 1, degrees) }

@Composable
fun App() {
    val dark = isSystemInDarkTheme()
    val textColor = if (dark) Color.White else Color(0xFF26323D)
    var run by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (dark) Color(0xFF121212) else Color.White)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(
            text = "GraphView: tap here to replay",
            modifier = Modifier.clickable { run++ },
            style = TextStyle(color = textColor, fontSize = 20.sp),
        )
        key(run) {
            Example("Defaults", textColor) { GraphView(points, it) }
            Example("GraphType.Exact", textColor) { GraphView(points, it, type = GraphType.Exact) }
            Example("GraphType.StartAtLeft", textColor) { GraphView(points, it, type = GraphType.StartAtLeft) }
            Example("Custom color and label, with negative values", textColor) {
                GraphView(
                    points = temperatures,
                    modifier = it,
                    style = GraphDefaults.style(lineColor = Color(0xFFFF7A59)),
                    valueLabel = { point -> "${point.y.toInt()} °C" },
                )
            }
        }
    }
}

@Composable
private fun Example(title: String, textColor: Color, graph: @Composable (Modifier) -> Unit) {
    BasicText(title, style = TextStyle(color = textColor, fontSize = 14.sp))
    graph(Modifier.fillMaxWidth().height(200.dp))
}
