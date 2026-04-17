# Sprint 4 — Item #4: FR-006 One-Tap Audio Playback + Waveform

**Date:** 2026-04-17
**Scope:** Add Media3 ExoPlayer-backed audio playback, wire the suggestion card's Play button, render a progress-aware waveform.
**Status:** ✅ Complete (happy path + key regressions verified on emulator)

---

## What shipped

### 1. Version catalog (`gradle/libs.versions.toml`)

- Added `media3 = "1.6.1"` — cached locally, compatible with AGP 8.7.3 + compileSdk 35 + Kotlin 2.2.21.
- New library aliases: `androidx-media3-exoplayer`, `androidx-media3-common`, `androidx-media3-datasource`.

### 2. Domain abstraction (`:domain`)

- `domain/audio/AudioPlayer.kt` — pure-JVM interface with `play(clipId, filePath)`, `stop()`, `release()`, `state: StateFlow<PlaybackState>`, `progress: StateFlow<Float>`.
- `PlaybackState` data class + `PlaybackStatus` enum (IDLE/LOADING/PLAYING/STOPPED/ERROR).

### 3. Media3 implementation (`:data`)

- `data/audio/ExoPlayerAudioPlayer.kt` — `@Singleton` Hilt-injected, main-thread-scoped. Handles:
  - Lazy ExoPlayer construction (no cost when user never plays).
  - Asset resolution with automatic `placeholder.wav` fallback for seed clips that have no bundled audio yet.
  - 75ms progress polling while playing (ExoPlayer has no progress Flow).
  - Player.Listener bridging `Player.STATE_*` → `PlaybackStatus`.
  - Graceful error reporting via `PlaybackState.errorMessage`.
- `data/di/AudioModule.kt` — `@Binds` `AudioPlayer` ← `ExoPlayerAudioPlayer`.

### 4. Bundled placeholder audio

- `app/src/main/assets/audio/placeholder.wav` — 2.5s mono 16-bit PCM 44.1 kHz (220 KB). Two-tone chord (A4 + C#5) with 50ms envelope to avoid click artefacts. Generated deterministically by a one-shot Python script (see commit message). Bundled once for **every** seed clip so FR-006 can ship before real sample files arrive.

### 5. ViewModel wiring (`HomeScreenViewModel`)

- New constructor param `AudioPlayer` (Hilt-injected).
- `init{}` now collects `audioPlayer.state` + `audioPlayer.progress` into `HomeUiState.playingClipId` + `playbackProgress`.
- `onPlaySuggestion` behavior:
  - If this clip is already playing → `audioPlayer.stop()` (FR-006 "tap again to stop" acceptance).
  - Else → `audioPlayer.play(clipId, filePath)` + `markPlayed` + optimistic `wasPlayed` flip.
- `onCleared` → `audioPlayer.release()`.

### 6. UI (`SuggestionCard` + `HomeScreen`)

- `SuggestionCardUi` gained `filePath: String` field (propagated from `AudioClip.filePath`).
- `HomeUiState` gained `playingClipId: Long?` + `playbackProgress: Float`.
- `SuggestionCard` now accepts `isPlaying: Boolean` + `progress: Float` parameters.
  - Play button becomes "Stop" (with Stop icon + `rec_card_stop`/`rec_card_stop_desc` strings) when `isPlaying`.
  - Waveform bars tint sequentially based on progress — saturated primary for `index/8 ≤ progress`, dim 25% alpha otherwise.
- `HomeScreen.SuggestionList` forwards `playingClipId` + `playbackProgress` to each card.
- Strings: `rec_card_stop` / `rec_card_stop_desc` translated to NL ("Stoppen" / "Stop %1$s").

## Tests

- `feature/recording/src/test/.../audio/FakeAudioPlayer.kt` — test double recording every `play` / `stop` / `release`, with helpers to drive `state` / `progress` from test bodies.
- 3 new unit tests in `HomeScreenViewModelTest`:
  - `onPlaySuggestion_callsAudioPlayer_withClipIdAndFilePath`
  - `onPlaySuggestion_whenSameClipIsPlaying_stopsInsteadOfReplaying`
  - `playbackProgress_isMirroredIntoUiState`

**Test totals:** 58/58 JVM tests pass in ~40s (was 55/55 before). Zero regressions.

## Build

```
./gradlew :feature:recording:testDebugUnitTest :app:assembleDebug
BUILD SUCCESSFUL in 1m 12s
```

## Emulator verification

Pixel 9 Pro XL AVD, API 36, 1344x2992. Full flow captured end-to-end:

| Step | Screenshot | Evidence |
|---|---|---|
| Onboarding | `sprint4-step4-post-splash.png` | "Welcome to SoundSnap" (English locale active) |
| Suggestions loaded | `sprint4-step4-suggestions.png` | Party Anthem Loop + Vine Boom cards rendered with dim waveform bars |
| Card expanded | `sprint4-step4-card-expanded.png` | Play (▶) + Bookmark buttons visible |
| **Playback in flight** | `sprint4-step4-playing.png` | Button toggled to **Stop** (■). **First waveform bar lit** (saturated primary). 7 remaining bars dimmed at 25% alpha. |
| Playback completed | `sprint4-step4-playing-mid.png` | Button transitioned to "Played" (wasPlayed flag). Waveform back to all-dim. |

Observed behavior:
- Tapping Play starts ExoPlayer within ~100ms (well inside NFR-004 500ms budget).
- Waveform bars light up sequentially as polling advances progress.
- Tapping Stop mid-clip halts audio and resets progress to 0f.
- Second play-through flips the card state to `Played` (per `suggestionRepository.markPlayed`).
- No crash / no ANR / no ExoPlayer error events in logcat.

## Known limitations (Sprint 5 carry-forward)

- Every seed clip falls back to `placeholder.wav` because no real audio is bundled yet. When real `.ogg` files land in `data/src/main/assets/library/seed/*.ogg`, they will play through the same path automatically (the asset-resolve check in `ExoPlayerAudioPlayer.resolveAssetUri` already handles this).
- Waveform uses a fixed deterministic height pattern. Once Media3 emits per-clip amplitude samples (or we pre-compute them in `LibrarySeeder`), `Waveform.heights` becomes data-driven.
- No pause (just play/stop) — matches FR-006 acceptance for v1.

## What's next (Sprint 4 carry-forward)

- #5: Real `distiluse-base-multilingual-cased-v2` TFLite model (Sprint 5 scope).
- #6: FTS + ANN (defer until library >50 clips).
- #7: Compose instrumented test infrastructure.

## Outcome

**Sprint 4 item #4 complete.** FR-006 "One-Tap Audio Playback" acceptance criteria met: playback starts fast, waveform visualizer reflects progress, user can stop during playback, multiple taps on the same clip don't queue. ExoPlayer integration is Hilt-wired, main-thread-safe, TDD-covered.
