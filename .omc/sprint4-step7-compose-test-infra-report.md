# Sprint 4 — Item #7: Compose Instrumented Test Infrastructure

**Date:** 2026-04-17
**Scope:** First on-device Compose UI tests in the project. Targets `feature:recording` (the module with the richest UI and the existing testability gap).
**Status:** ✅ Complete — 5/5 instrumented tests pass on Pixel 9 Pro XL AVD.

---

## Goal

Before today only `:app` had instrumented tests, and that one test was a trivial "activity doesn't crash" smoke check. The UI itself (`SuggestionCard`, `HomeScreen`, waveform) had never been exercised on-device. This item adds the Gradle configuration, test dependencies, and first real Compose test so future Sprint work has a working template to extend.

## Changes

### `feature/recording/build.gradle.kts`
- Added `testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"` to `defaultConfig`.
- Added test-only dependencies:
  - `androidTestImplementation(platform(libs.androidx.compose.bom))`
  - `androidTestImplementation(libs.androidx.compose.ui.test.junit4)`
  - `androidTestImplementation(libs.androidx.test.ext.junit)`
  - `androidTestImplementation(libs.androidx.test.runner)`
  - `debugImplementation(libs.androidx.compose.ui.test.manifest)`

### New source set
- `feature/recording/src/androidTest/java/com/soundsnap/feature/recording/SuggestionCardInstrumentedTest.kt`

## First instrumented test: `SuggestionCardInstrumentedTest` (5 cases)

Pure Compose — `createComposeRule()` + `setContent { MaterialTheme { SuggestionCard(...) } }`. No Hilt in the test package (keeps compile + run times low; Hilt can be layered in later when a test genuinely needs DI).

| # | Test | What it asserts |
|---|---|---|
| 1 | `collapsedCard_rendersTitleAndMatchChip` | Title "Party Anthem Loop", match "27%", and `suggestion_score_chip` tag are displayed on a fresh card |
| 2 | `tappingCollapsedCard_expandsAndShowsPlayAndBookmark` | Tapping the card surfaces `suggestion_play_<id>` and `suggestion_bookmark_<id>` |
| 3 | `playButton_whenIsPlayingTrue_swapsToStopLabelAndDescription` | When `isPlaying=true`, the button label is "Stop" and `contentDescription` is "Stop Party Anthem Loop" (FR-006 acceptance) |
| 4 | `onPlayCallback_firesWithCardState` | Tapping Play emits the exact `SuggestionCardUi` to the caller — regression guard for the VM wiring |
| 5 | `tappingCardAgain_collapsesBackToHeaderOnly` | Second tap hides the expanded actions while keeping the header intact |

## Design decisions

- **No Hilt in androidTest for feature modules.** Feature-module UI tests exercise Composables directly, not the full DI graph. Adding Hilt here would cost a KSP compile + a `HiltTestApplication` per module without proving anything not already covered by the JVM `HomeScreenViewModelTest`. When an integration test *does* need DI (e.g. full HomeScreen + navigation), we'll wire it into `:app` where the existing `HiltTestRunner` already lives.
- **Pure `createComposeRule()`** (not `createAndroidComposeRule<Activity>`). Lighter, no Activity class needed in test-apk manifest, faster per-test start.
- **Test-tag-first assertions** to keep tests locale-neutral where possible. Text assertions are used only where the semantics *are* the text (e.g. Stop label swap).

## Build + run

```
./gradlew :feature:recording:compileDebugAndroidTestKotlin   →  BUILD SUCCESSFUL in 5s
./gradlew :feature:recording:connectedDebugAndroidTest        →  BUILD SUCCESSFUL in 59s
     Pixel_9_Pro_XL(AVD) - 16
     Starting 5 tests on Pixel_9_Pro_XL(AVD) - 16
     Finished 5 tests on Pixel_9_Pro_XL(AVD) - 16
     (0 skipped) (0 failed)
```

## What this unlocks

- Future UI features can TDD through instrumented tests (not just JVM unit tests). Waveform animation edge cases, accessibility nodes, talkback flows all become testable.
- The configuration is reusable — other feature modules (`favorites`, `settings`, `search`, `onboarding`) can copy the 5-line `androidTestImplementation` block and the `testInstrumentationRunner` line to gain the same harness.
- No new runtime cost; instrumented tests only run on `connectedDebugAndroidTest` / CI.

## What's still open

- Integration-level tests that span HomeScreen navigation → audio playback → favorites persistence. Those belong in `:app` with full Hilt DI; schedule alongside the Sprint 5 instrumented-test expansion.
- Baseline profile for the Compose trees exercised here — nice-to-have once `macrobenchmark` lands.

## Outcome

**Sprint 4 item #7 complete.** `feature:recording` now has a working Compose instrumented test harness and a concrete first test. Sprint 4's full carry-forward (items 1–4, 7) is done; items 5 (TFLite model — Sprint 5 scope, 200 MB+ asset strategy) and 6 (FTS + ANN — defer past 50 clips) remain deliberately deferred.
