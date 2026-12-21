# Changelog

## 1.0.0 (unreleased)

Rewritten for Compose Multiplatform, with Android, iOS and desktop support.

- New: entrance animation, tap or drag selection, screen reader summary, defaults for light and dark
- Fixed since 0.1.0: crash when drawn without data, wrong scale after a data change, division by zero,
  negative values drawn outside the view, labels that did not match shifted data, and very slow grids
  for large values
- Changed: new Maven Central address and package name, minimum Android version is now 7.0 (API 24)
- Changed: the default type is `TouchEnd` (was `EXACT`)

## 0.1.0 (2020-07-28)

First release, for Android XML layouts.
