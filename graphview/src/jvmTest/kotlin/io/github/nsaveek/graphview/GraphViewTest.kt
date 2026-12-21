package io.github.nsaveek.graphview

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GraphViewTest {
    private val points = listOf(GraphPoint(0, 0), GraphPoint(1, 2), GraphPoint(2, 1))
    private val modifier = Modifier.size(300.dp, 200.dp).testTag("graph")

    @Test
    fun tappingSelectsTheNearestPointAndTappingAgainClearsIt() = runComposeUiTest {
        val selected = mutableListOf<GraphPoint?>()
        setContent { GraphView(points, modifier, animationSpec = null, onPointSelected = { selected += it }) }

        repeat(2) {
            onNodeWithTag("graph").performTouchInput { click(Offset(width - 5f, height / 2f)) }
            waitForIdle()
        }
        assertEquals(listOf(points.last(), null), selected)
    }

    @Test
    fun emptyDataDrawsAndCanBeFilledLater() = runComposeUiTest {
        var data by mutableStateOf(emptyList<GraphPoint>())
        setContent { GraphView(data, modifier) }
        onNodeWithTag("graph").assertContentDescriptionEquals("Line graph, no data")

        data = points
        waitForIdle()
        onNodeWithTag("graph").assertContentDescriptionEquals("Line graph, 3 points, lowest 0, highest 2")
    }

    @Test
    fun tinySizeAndLargeRangeDoNotCrash() = runComposeUiTest {
        setContent {
            GraphView(points, Modifier.size(4.dp))
            GraphView(List(5_000) { GraphPoint(it, it * 1_000) }, modifier)
        }
        waitForIdle()
    }
}
