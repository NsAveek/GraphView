# 1.0 task list

## Done
- [x] `0.x` branch for the XML version
- [x] Graph maths, with tests
- [x] Compose renderer, animation, selection, screen reader summary
- [x] iOS view controller helper
- [x] Android, iOS and desktop samples
- [x] CI and publishing workflows
- [x] README, migration table, changelog

## Before release
- [ ] CI green on `kmp-1.0`. The full Gradle build has not been run yet: it was written where Maven Central
      and Google's repository were blocked. The maths tests were run with Kotlin 2.4.21, and the drawing code
      was type-checked and rendered against stand-ins for Compose.
- [ ] Run each sample. On iOS and Android, check that a vertical scroll starting on a graph still scrolls
- [ ] Try TalkBack and VoiceOver
- [ ] Replace `docs/images/preview.png` with a recording from the samples
- [ ] Remove the old `aesthetic-graphview/` and `app/` folders. They are not part of the build, and `0.x` has them
- [ ] Merge to `master`
- [ ] Follow [publishing.md](publishing.md)

## After 1.0
- [ ] Public API check, once 1.0 fixes the API
- [ ] Screenshot tests
- [ ] Scrolling, several lines, custom axis labels
