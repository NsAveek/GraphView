package io.github.nsaveek.graphview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Holds the data shown by [GraphViewController]. Assign [points] to update the graph. */
public class GraphViewState(points: List<GraphPoint> = emptyList()) {
    public var points: List<GraphPoint> by mutableStateOf(points)
}

/**
 * A view controller for UIKit, or for SwiftUI through `UIViewControllerRepresentable`.
 * The app's Info.plist needs `CADisableMinimumFrameDurationOnPhone` set to true.
 */
public fun GraphViewController(
    state: GraphViewState,
    type: GraphType = GraphType.TouchEnd,
    style: GraphStyle = GraphDefaults.style(),
    onPointSelected: (GraphPoint?) -> Unit = {},
): UIViewController = ComposeUIViewController {
    GraphView(
        points = state.points,
        modifier = Modifier.fillMaxSize(),
        type = type,
        style = style,
        onPointSelected = onPointSelected,
    )
}
