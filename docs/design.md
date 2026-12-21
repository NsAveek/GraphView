# GraphView 1.0 design

**Goal:** the simplest good-looking gradient line graph for Compose Multiplatform. It does not try to match
the number of chart types in Vico or Koala Plot.

## Versions

| Version | Contents | Where |
|---|---|---|
| 0.1.0 | Android XML view | `0.x` branch, JitPack |
| 1.0.0 | Compose rewrite: Android, iOS, desktop | Maven Central |
| 1.1 and later | Scrolling, several lines, custom axis labels | Maven Central |
| If people ask | Native SwiftUI renderer, as a separate artifact with the same version number | Same repo |

## Approach

One Compose renderer for every platform. The alternatives were native renderers over shared maths (two
renderers to maintain) and sharing only the maths (no graph on iOS).

## Structure

- `GraphView.kt`: public composable, animation, gestures, semantics
- `GraphStyle.kt`: style and defaults
- `GraphPoint.kt`: data and `GraphType`
- `internal/GraphLayout.kt`, `internal/Ticks.kt`: maths only, no Compose
- `internal/GraphScene.kt`: text measuring and drawing, prepared once per size
- `iosMain/GraphViewController.kt`: UIKit wrapper

## Decisions

- Values are `Double`: `Float` is only accurate to about two minutes for a timestamp in seconds.
- Labels keep true X values in every type. In 0.1.0, `START_AT_LEFT` and `TOUCH_END` moved the line but not the labels.
- The Y axis always includes zero, as in 0.1.0.
- Points are hidden when they would overlap.
- Kotlin stays on 2.4.21 so iOS users are not forced onto 2.5.
- Minimum Android API is 24, matching JetBrains' current library template.
