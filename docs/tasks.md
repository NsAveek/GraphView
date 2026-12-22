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
- [x] CI green on `kmp-1.0`: library tests on desktop, Android and iOS, and all three samples build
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
