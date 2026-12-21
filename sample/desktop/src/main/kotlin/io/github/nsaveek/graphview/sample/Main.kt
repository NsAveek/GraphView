package io.github.nsaveek.graphview.sample

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "GraphView") {
        App()
    }
}
