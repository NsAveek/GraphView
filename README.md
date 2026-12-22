# GraphView

[![Maven Central](https://img.shields.io/maven-central/v/io.github.nsaveek/graphview)](https://central.sonatype.com/artifact/io.github.nsaveek/graphview)
[![CI](https://github.com/NsAveek/GraphView/actions/workflows/ci.yml/badge.svg)](https://github.com/NsAveek/GraphView/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

A simple, good-looking gradient line graph for **Compose Multiplatform**: Android, iOS and desktop.

![GraphView on light and dark backgrounds](docs/images/preview.png)

- Looks finished with no styling
- Animates in when it first appears
- Tap or drag to read a value
- Handles unsorted, negative, empty and very large data
- Announces a summary to screen readers

## Install

```kotlin
commonMain.dependencies {
    implementation("io.github.nsaveek:graphview:1.0.0")
}
```

Available from Maven Central. Needs Android 7.0 (API 24) or later, an app compiled against Android 37.1 or later (as Compose 1.13 requires), and on iOS a Kotlin version of 2.4.21 or later.

## Use

```kotlin
GraphView(
    points = listOf(GraphPoint(0, 0), GraphPoint(1, 2), GraphPoint(3, 4), GraphPoint(4, 3)),
    modifier = Modifier.fillMaxWidth().height(240.dp),
)
```

### Style it

Changing `lineColor` recolors the gradient and points too. Every part can also be set separately.

```kotlin
GraphView(
    points = points,
    style = GraphDefaults.style(
        lineColor = Color(0xFFFF7A59),
        lineWidth = 3.dp,
        showGrid = false,
    ),
)
```

### Place it

| `type` | Result |
|---|---|
| `GraphType.TouchEnd` (default) | Stretches the data to fill the width |
| `GraphType.Exact` | True positions, on an axis that includes zero |
| `GraphType.StartAtLeft` | Same scale as `Exact`, with the first point at the left edge |

### React to it

```kotlin
GraphView(
    points = temperatures,
    valueLabel = { "${it.y} °C" },
    onPointSelected = { point -> /* null when the selection is cleared */ },
)
```

Use `animationSpec = null` to turn off the animation and `selectable = false` to turn off selection.
The default screen reader summary is in English; pass `contentDescription` for other languages.

### From UIKit or SwiftUI

In your shared module's `iosMain`, `GraphViewController(state)` returns a `UIViewController`.
Assign `state.points` to update it. Set `CADisableMinimumFrameDurationOnPhone` to `true` in Info.plist.

## Using the XML `<GraphView>`?

Version 0.1.0 stays available from JitPack, and its code is on the [`0.x` branch](https://github.com/NsAveek/GraphView/tree/0.x).
Version 1.0 has a new address and package, so both can be in one app while you migrate.

| 0.x | 1.0 |
|---|---|
| `com.github.NsAveek:GraphView` (JitPack) | `io.github.nsaveek:graphview` (Maven Central) |
| `setCoordinatePoints(arrayListOf(Pair(0f, 0f)))` | `points = listOf(GraphPoint(0f, 0f))` |
| `app:graphType="START_AT_LEFT"` (default `EXACT`) | `type = GraphType.StartAtLeft` (default `TouchEnd`) |
| `app:gradientStartColor`, `app:gradientEndColor` | `gradientStartColor`, `gradientEndColor` |
| `app:lineColor`, `app:pathWidth` | `lineColor`, `lineWidth` |
| `app:circleColor`, `app:circleRadius` | `pointColor`, `pointRadius` |
| `app:drawGrids`, `app:gridColor` | `showGrid`, `gridColor` |
| `app:drawGraduations`, `app:graduationColor` | `showLabels`, `labelStyle` |
| `app:pathOnTop` (had no effect) | Removed |

In an XML layout, host it with a `ComposeView`.

## Run the samples

- Android: `./gradlew :sample:android:installDebug`
- Desktop: `./gradlew :sample:desktop:run`
- iOS: open `sample/ios/iosApp.xcodeproj` in Xcode

## License

[Apache 2.0](LICENSE). Copyright 2020 Aveek.
