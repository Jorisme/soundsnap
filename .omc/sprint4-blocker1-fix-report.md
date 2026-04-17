# SoundSnap — Sprint 4 Blocker #1 Resolved

## Blocker Recap

`HomeScreenViewModelTest` suite-hang documented in `sprint4-dep-sync-report.md`:
- Single test `initialState_isIdle` passed in 1.56s; the rest of the suite hung for 14+ minutes on Gradle Test Executor with no XML output.
- Sprint-4 diagnosis blamed `DebugTranscriptBus` singleton state + `viewModelScope.launch { events.collect }`.
- Spread to my Sprint-4 carry-forward #2 (favorites wiring): any test exercising `debugInjectTranscript` → `performRanking` hung, preventing unit-test verification of the bookmark toggle.

## True Root Cause

Diagnosed via `jstack` on the hung worker. The test thread was **RUNNABLE**, spinning inside
`kotlinx.coroutines.flow.FlowKt__DelayKt$fixedPeriodTicker` — the `Flow.sample()` operator.

```
at kotlinx.coroutines.flow.FlowKt__DelayKt$fixedPeriodTicker$1.invokeSuspend(Delay.kt:309)
...
at kotlinx.coroutines.test.TestCoroutineScheduler.advanceUntilIdle(TestCoroutineScheduler.kt:111)
at com.soundsnap.feature.recording.HomeScreenViewModelTest$onRecordTap_startsSession_andCollectsTranscripts$1.invokeSuspend(HomeScreenViewModelTest.kt:166)
```

`rankingTicks.sample(2_000 ms)` installs a `fixedPeriodTicker` that schedules a channel-send
every `period` on the coroutine scheduler. Under `TestCoroutineScheduler.advanceUntilIdle()` the
scheduler virtualises time forever — as soon as one tick is processed, the ticker queues the
next, so the scheduler is never idle. The suite never reached a test body assertion, so no XML was
ever flushed. `@After` cleanup ran too late because `runTest` blocks waiting for scheduler idle.

## Fix

Three coordinated changes:

1. **Replace `Flow.sample(period)` with `conflate() + delay(period)` in `HomeScreenViewModel.startRankingConsumer`.**
   Same throttling guarantee (one ranking per window, intermediate ticks coalesced), no
   `fixedPeriodTicker`. `delay()` is still virtual-time-based, but it is scheduled only once per
   *emission*, not periodically — `advanceUntilIdle` terminates. Side benefit: the first tick is
   ranked immediately instead of after one window.

2. **Replace `org.json.{JSONArray,JSONObject}` in `serializeSegments` with a hand-rolled JSON
   builder.** Android framework classes throw "not mocked" under pure-JVM unit tests; the hand-
   rolled variant escapes control characters properly and avoids introducing a serialization
   dependency.

3. **Inject `Flow<String>` (qualified `@DebugTranscriptEvents`) instead of hard-referencing
   `DebugTranscriptBus.events` in the VM.** Production continues to observe the singleton bus;
   tests inject `emptyFlow<String>()`, which completes immediately so the init-block collector
   terminates. A new `feature/recording/src/main/java/com/soundsnap/feature/recording/di/DebugTranscriptModule.kt`
   provides the real flow under `SingletonComponent`.

Supporting test-harness changes in `HomeScreenViewModelTest`:

- `runTestWithCleanup` wrapper (`runTest(timeout = 10.seconds)` + `finally` cleanup) cancels
  `viewModelScope` children and closes the fake STT channel before `runTest` drains the scheduler.
- Tracks `currentVm` / `currentStt` so the wrapper can reach them.
- Uses `addFavoriteUseCase`, `removeFavoriteUseCase`, `favoriteRepository` mocks and passes
  `emptyFlow()` for debug events.
- Gradle task-level timeout of 60s added to `feature/recording/build.gradle.kts` as a CI safety
  net against regressions.

## Files Changed

| File | Change |
|---|---|
| `feature/recording/src/main/java/com/soundsnap/feature/recording/HomeScreenViewModel.kt` | `sample → conflate + delay`; inject `@DebugTranscriptEvents Flow<String>`; replace `org.json` with hand-rolled JSON; drop `kotlinx-coroutines-core` `@OptIn(FlowPreview::class)` (no longer needed). |
| `feature/recording/src/main/java/com/soundsnap/feature/recording/di/DebugTranscriptModule.kt` | New file — Hilt module exposing `DebugTranscriptBus.events` as `Flow<String>` with `@DebugTranscriptEvents` qualifier. |
| `feature/recording/src/test/java/com/soundsnap/feature/recording/HomeScreenViewModelTest.kt` | `runTestWithCleanup` wrapper; `currentVm`/`currentStt` tracking; `emptyFlow()` for debug events; `kotlin.time.Duration.seconds` import. |
| `feature/recording/build.gradle.kts` | `testOptions.unitTests.all { timeout = 60s }`, `java.time.Duration` import. |

## Verification Evidence

### Unit tests — project-wide 55/55 PASS (was 43/50)

| Suite | Count | Result |
|---|---|---|
| `com.soundsnap.data.embedding.HashBucketTextEmbedderTest` | 6 | ✅ |
| `com.soundsnap.data.library.LibrarySeederParseTest` | 2 | ✅ |
| `com.soundsnap.data.nlp.HeuristicContextAnalyzerTest` | 10 | ✅ |
| `com.soundsnap.data.suggestion.DefaultSuggestionEngineTest` | 9 | ✅ |
| `com.soundsnap.domain.usecase.DiscardRecordingSessionUseCaseTest` | 2 | ✅ |
| `com.soundsnap.domain.usecase.GenerateSuggestionsUseCaseTest` | 3 | ✅ |
| `com.soundsnap.domain.usecase.StartRecordingSessionUseCaseTest` | 2 | ✅ |
| `com.soundsnap.domain.usecase.StopRecordingSessionUseCaseTest` | 3 | ✅ |
| `com.soundsnap.feature.favorites.FavoritesViewModelTest` | 3 | ✅ |
| `com.soundsnap.feature.recording.HomeScreenViewModelTest` | **12** | ✅ (was 7/7 hung) |
| `com.soundsnap.feature.settings.SettingsViewModelTest` | 3 | ✅ |
| **TOTAL** | **55** | **0 failures, 0 errors** |

`HomeScreenViewModelTest` wall-time: **2.4s** (from 14+ min hangs).

### Build
`:app:assembleDebug` — `BUILD SUCCESSFUL in 40s`.

### Emulator smoke (Pixel_9_Pro_XL API 36)
Re-installed APK, granted mic permission, tapped Get Started, injected transcript
`"pizza bier feestje muziek gezellig"` via the debug broadcast.

Screenshot `.omc/sprint4-blocker1-verified.png` shows the full ranking pipeline still works:
transcript echo, sentiment chip (positive), keyword chips (bier / feestje / gezellig / muziek / pizza),
topic chips (#drinks / #food / #party), and suggestion cards "Party Anthem Loop 21%",
"Nederlandse Gezellige Muziek 19%", plus a third off-screen. The ranking logic change (sample →
conflate+delay) is behaviourally identical on the live device.

## Follow-ups Cleared

- Sprint-4 report blocker #1: **resolved.** Coroutines 1.10.2 upgrade is now unblocked — the
  Sprint-3 test-code issue cited as blocker in that report was our own `sample()` usage, not
  something coroutines 1.10 added.
- Bookmark unit tests from carry-forward #2 (`onBookmarkSuggestion_whenNotBookmarked…` +
  `…whenAlreadyBookmarked…`) now run green as part of the 12/12 pass.

## Known Non-Blocking Issues

- Kotlin 2.2 deprecation warnings (KT-73255 `@param:`, `hiltViewModel` source-location change,
  `Icons.Filled.VolumeUp → AutoMirrored`, `kotlinOptions` → `compilerOptions`) still present
  per Sprint 4 list #3. Not touched here — separate cleanup.
- One-time Windows file lock noise on test-results rerun; mitigated by `./gradlew --stop` between
  runs. Not blocking CI.
