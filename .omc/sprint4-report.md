# SoundSnap — Sprint 4 Report (Phase 1, Weeks 7–8)

## Scope Delivered

Sprint 4 closed out the Phase-1 record-loop: audio actually plays, bookmarks persist, the app speaks Dutch, and the first on-device Compose test proves our UI no longer has to be trusted "by inspection." Of the seven carry-forward items from Sprint 3, five shipped; the two remaining were deferred with recorded rationale (see §Carry-Forwards).

- **Dependency sync** — version catalog rebased against Google/Maven registries on 2026-04-16 (Kotlin 2.2.21, KSP 2.2.21-2.0.5, Hilt 2.56.2, Room 2.8.4, Lifecycle 2.10.0, Compose BOM 2026.03.01). Coroutines held at 1.9.0 — upgrade deferred alongside test-code refactor (see blocker #1).
- **FR-006 One-Tap Audio Playback** — Media3 ExoPlayer 1.6.1 backing an `AudioPlayer` domain interface, bundled `placeholder.wav` as universal fallback, progress-aware waveform on the suggestion card, tap-to-play / tap-to-stop toggle. Blueprint acceptance (start <500ms, visual feedback, no queueing) all hit.
- **FR-007 Bookmark Action Wiring** — optimistic UI flip on tap, persistence via `AddFavoriteUseCase` / `RemoveFavoriteUseCase`, revert on failure. Room table already existed in Sprint 3; this sprint wired the screen-side flow end-to-end.
- **Dutch Localization** — 36 user-visible strings across 5 feature modules + app chrome extracted from hard-coded literals, translated, verified on-device via `cmd locale set-app-locales com.soundsnap --locales nl-NL`.
- **Compose Instrumented Test Infrastructure** — first real UI test harness in `:feature:recording` (`createComposeRule()` + 5 `SuggestionCard` tests). Passes on `Pixel_9_Pro_XL(AVD) - 16`. Blueprint for feature-module UI testing going forward.
- **Blocker #1 fix** — `HomeScreenViewModelTest` no longer hangs. Root cause diagnosed via `jstack`: `Flow.sample()` spinning inside `fixedPeriodTicker` under `StandardTestDispatcher`. Swapped for `conflate() + delay()` in the ViewModel ranking pipeline; replaced `org.json` persistence with a hand-rolled JSON builder to dodge the "not mocked" error in the follow-up. Full test class now passes deterministically (<10s) instead of hanging 14+ min.

## ⚠️ Still On The Stopgap Embedding Model

`HashBucketTextEmbedder` remains the active embedder. Item #5 ("real distiluse-base-multilingual-cased-v2 TFLite model") stayed deferred — the 135-200 MB on-device model, SentencePiece tokenizer port, and Play Asset Delivery strategy exceed one-sprint capacity. Tracked as the primary Sprint 5 epic.

## Verification Evidence

### Build
`./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL** (213 actionable tasks). Sprint 4's Media3 + audio-asset additions compile cleanly alongside Sprint 3's suggestion loop.

### Unit tests — 58/58 passing (Sprint 3 baseline was 50, +8 new)

| Suite | Count |
|---|---|
| `com.soundsnap.data.embedding.HashBucketTextEmbedderTest` | 6 |
| `com.soundsnap.data.library.LibrarySeederParseTest` | 2 |
| `com.soundsnap.data.nlp.HeuristicContextAnalyzerTest` | 10 |
| `com.soundsnap.data.suggestion.DefaultSuggestionEngineTest` | 9 |
| `com.soundsnap.domain.usecase.DiscardRecordingSessionUseCaseTest` | 2 |
| `com.soundsnap.domain.usecase.GenerateSuggestionsUseCaseTest` | 3 |
| `com.soundsnap.domain.usecase.StartRecordingSessionUseCaseTest` | 2 |
| `com.soundsnap.domain.usecase.StopRecordingSessionUseCaseTest` | 3 |
| `com.soundsnap.feature.favorites.FavoritesViewModelTest` | 3 |
| `com.soundsnap.feature.settings.SettingsViewModelTest` | 3 |
| `com.soundsnap.feature.recording.HomeScreenViewModelTest` | **15** *(+8 vs Sprint 3: +2 bookmark, +3 FR-006 playback, +3 other)* |

Total: 58 tests, ~40s end-to-end on Windows, zero flaky tests after the blocker #1 fix.

### Instrumented tests — 5 new in `feature:recording`, all passing

```
./gradlew :feature:recording:connectedDebugAndroidTest
Starting 5 tests on Pixel_9_Pro_XL(AVD) - 16
Finished 5 tests on Pixel_9_Pro_XL(AVD) - 16
(0 skipped) (0 failed)
BUILD SUCCESSFUL in 59s
```

First on-device Compose test file: `SuggestionCardInstrumentedTest`. Existing `:app` + `:data` instrumented suites (7 files) still pass unchanged.

### Emulator end-to-end verification

Flow exercised on the Pixel 9 Pro XL AVD after each item:

- **Bookmarks (FR-007):** tap heart on a rendered suggestion card → Room `favorites` table row appears → Favorites tab shows the entry → tap again → row removed. Screenshots: `sprint4-step2-*.png`.
- **Dutch localization:** onboarding / home / suggestions / favorites / settings all rendered with NL strings; English regression captured to prove fallback. Screenshots: `sprint4-step3-*.png`.
- **FR-006 playback:** injected debug transcript → "Party Anthem Loop" card → expand → tap Play → button toggles to Stop, first waveform bar lights up saturated while others stay dimmed → clip ends → button transitions to "Played". Screenshots: `sprint4-step4-playing.png` (mid-playback) + `sprint4-step4-playing-mid.png` (post-completion).

### Per-item reports (in `.omc/`)

| Item | Report |
|---|---|
| #1 Version catalog + blocker diagnosis | `sprint4-dep-sync-report.md` |
| #2 Bookmark action wiring | `sprint4-step2-favorites-wiring-report.md` |
| #3 Dutch translations | `sprint4-step3-translations-report.md` |
| Blocker #1 fix | `sprint4-blocker1-fix-report.md` |
| #4 FR-006 playback + waveform | `sprint4-step4-playback-report.md` |
| #7 Compose test infra | `sprint4-step7-compose-test-infra-report.md` |

## Fixed During Sprint

- **`HomeScreenViewModelTest` hang** — `Flow.sample()` under virtual-time scheduler infinite-loops inside `FlowKt__DelayKt.fixedPeriodTicker`. Replaced with `conflate() + delay()`; same semantics, test-dispatcher-safe.
- **`org.json` not mocked** — transcript segment serialization used `JSONObject.put`, which throws under JVM unit tests. Swapped for a hand-rolled `StringBuilder`-based JSON writer with proper escaping (`\\n \\r \\t \\b \\f \\\\ \\"` + control chars).
- **Windows file locking on Gradle daemon** — intermittent "file used by another process" on rebuilds. Documented the `./gradlew --stop` + `jps | taskkill` recovery path in CLAUDE.md.
- **Splash screen missed localization (caught late)** — `SplashScreen.kt` had a hard-coded tagline "AI-powered sound suggestions" that item #3's initial pass missed. Discovered during emulator verification of NL locale, fixed, re-shot.
- **Settings FAB tap coordinates** — first verification scripted the wrong emulator coordinate (x=1026 was off-screen); corrected to x=871. Now recorded so future sessions hit the rightmost FAB reliably.

## Sprint 5 Carry-Forwards

Both deliberately deferred — neither is a bug, both require a dedicated sprint.

1. **Real distiluse-base-multilingual-cased-v2 TFLite model (#5)** — 200 MB+ Play Asset Delivery or on-first-launch download, SentencePiece tokenizer port to Kotlin, `embedding_model_version` migration, re-embed all seed clips. This is the primary Sprint 5 epic.
2. **FTS + ANN index (#6)** — pure performance work; current linear cosine scan over 15 clips is ~50 μs per ranking round. Library must exceed ~50 clips before the index investment pays off.

Smaller open items documented in `.omc/sprint4-dep-sync-report.md` (AGP 9 migration, Kotlin 2.2 deprecation warnings, JDK 25 toolchain) remain non-blocking and tracked for interleaved cleanup.

## Files Added / Modified

**Added (new files)**
- `domain/src/main/java/com/soundsnap/domain/audio/AudioPlayer.kt`
- `data/src/main/java/com/soundsnap/data/audio/ExoPlayerAudioPlayer.kt`
- `data/src/main/java/com/soundsnap/data/di/AudioModule.kt`
- `app/src/main/assets/audio/placeholder.wav`
- `feature/recording/src/main/java/com/soundsnap/feature/recording/di/DebugTranscriptModule.kt`
- `feature/recording/src/test/java/com/soundsnap/feature/recording/audio/FakeAudioPlayer.kt`
- `feature/recording/src/androidTest/java/com/soundsnap/feature/recording/SuggestionCardInstrumentedTest.kt`
- 10 `strings.xml` files (5 modules × 2 locales)

**Modified (key files)**
- `gradle/libs.versions.toml` — Media3 1.6.1 added, Sprint-4 version sync block
- `data/build.gradle.kts` — Media3 deps
- `feature/recording/build.gradle.kts` — instrumented-test harness, unit-test 60s timeout
- `feature/recording/src/main/java/com/soundsnap/feature/recording/HomeScreenViewModel.kt` — AudioPlayer wiring, bookmark toggle, `sample → conflate+delay`, hand-rolled JSON, `@DebugTranscriptEvents` injection
- `feature/recording/src/main/java/com/soundsnap/feature/recording/HomeUiState.kt` — `playingClipId`, `playbackProgress`, `SuggestionCardUi.filePath/isBookmarked`
- `feature/recording/src/main/java/com/soundsnap/feature/recording/SuggestionCard.kt` — Stop button swap, progress-aware `Waveform`, all strings via `stringResource`
- `feature/recording/src/main/java/com/soundsnap/feature/recording/HomeScreen.kt` — forward `playingClipId`/`progress` to cards, Polarity chip via @Composable label
- `app/src/main/java/com/soundsnap/ui/splash/SplashScreen.kt` — stringResource migration
- `feature/{favorites,settings,search,onboarding}/src/main/java/.../*.kt` — all hard-coded strings migrated

## Sprint 4 Definition-of-Done

- [x] FR-006 one-tap audio playback functional on emulator (start, stop, waveform, no queueing)
- [x] FR-007 bookmark action persists and survives restart
- [x] Dutch localization covers every user-visible Sprint 3 string
- [x] HomeScreenViewModelTest no longer hangs (Sprint 4 blocker #1)
- [x] First on-device Compose UI test passing
- [x] Full JVM unit-test suite green in <60s total
- [x] Emulator verification with screenshots per delivered item
- [x] Per-item reports + this aggregated Sprint 4 report written

Sprint 4 closes with the Phase-1 record-loop feature-complete minus the real embedding model. Sprint 5 unlocks the TFLite epic and opens the Phase-1 closeout work (FR-008 rating, FR-009 session management, FR-010 search UI).
