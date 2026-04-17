# Sprint 5 — Item #3b: Auto-Stop Timer

**Date:** 2026-04-17
**Scope:** FR-009 auto-stop behaviour: 27-min warning toast, 30-min "Continue recording?" dialog, 60-sec grace period after the prompt before force-stopping, 10-min extension on confirm. Back-half of item 5.3 split out per the Sprint 5 step-3 report.
**Status:** ✅ Complete — 5 new JVM tests with virtual-time assertions, UI wired, zero regressions.

---

## Goal

Close the last piece of FR-009. Recording sessions can now self-terminate per blueprint §FR-009:
> Auto-stop recording after 30 minutes (idle timeout). At 27-minute mark, show toast 'Recording will auto-stop in 3 minutes.' At 30 min, prompt 'Continue recording?' to add 10 more minutes.

## What shipped

### `feature/recording/HomeScreenViewModel.kt`
- New constructor param `autoStopConfig: AutoStopConfig = AutoStopConfig()` — all fields overridable for tests.
- New field `autoStopJob: Job?`; started in the `onRecordTap` success branch (right after `startRankingConsumer`), cancelled in `onStopTap` / `onDiscardTap` / `onCleared`.
- `startAutoStopTimer(offsetMs)` — single coroutine that (a) waits `warningAfterMs`, flips `autoStopWarningPending = true`; (b) waits the delta to `promptAfterMs`, flips `autoStopPromptVisible = true`; (c) waits `graceAfterPromptMs` — if the dialog is still visible (user didn't tap anything), force-stops via `onStopTap()`.
- `onAutoStopWarningShown()` — UI clears the one-shot toast flag after rendering.
- `onAutoStopExtend()` — clears the prompt, restarts the timer with `extensionMs` offset (user-visible "+10 min").
- `onAutoStopPromptStop()` — clears the prompt and stops immediately.
- `resetToIdle()` now also clears the two auto-stop flags so a second session starts clean.

### `feature/recording/HomeUiState.kt`
- `autoStopWarningPending: Boolean = false` — one-shot Toast trigger.
- `autoStopPromptVisible: Boolean = false` — drives the AlertDialog.

### New top-level type: `AutoStopConfig`
Data class at the bottom of `HomeScreenViewModel.kt`. Fields:
- `enabled: Boolean = true` — tests pass `false` so `advanceUntilIdle` doesn't race through 30 min of virtual time.
- `warningAfterMs` (default 27 min), `promptAfterMs` (default 30 min), `graceAfterPromptMs` (default 60 s), `extensionMs` (default 10 min).
- `init { require(...) }` invariants fail fast on nonsense config.

### `feature/recording/di/AutoStopModule.kt`
New Hilt `@Module @InstallIn(SingletonComponent::class)` providing the default `AutoStopConfig`. Needed because Hilt does not honour Kotlin default-parameter values on `@Inject` constructors — without the `@Provides`, Dagger fails the build with `MissingBinding: AutoStopConfig cannot be provided`. A future item 5.4 that wires `SettingsRepository.autoStopMinutes` into this will replace the body of `provideAutoStopConfig()`.

### `feature/recording/HomeScreen.kt`
- New imports: `Toast`, `AlertDialog`, `TextButton`, `LaunchedEffect`.
- `LaunchedEffect(state.autoStopWarningPending)` observer: when flipped to `true`, shows `Toast.LENGTH_LONG` then calls `viewModel.onAutoStopWarningShown()` to consume the flag.
- Post-Scaffold `if (state.autoStopPromptVisible) AlertDialog(...)` — non-dismissable (user must pick Extend or Stop). Confirm button → `onAutoStopExtend`, dismiss button → `onAutoStopPromptStop`.

### Strings — `feature/recording/res/values{,-nl}/strings.xml`
Five new keys × 2 locales:
- `rec_autostop_warning` · "Recording will auto-stop in 3 minutes." / "Opname stopt over 3 minuten automatisch."
- `rec_autostop_prompt_title` · "Continue recording?" / "Doorgaan met opnemen?"
- `rec_autostop_prompt_body` · 30-min explanation + instructions in both locales.
- `rec_autostop_extend` · "Extend (+10 min)" / "Verlengen (+10 min)"
- `rec_autostop_stop` · "Stop now" / "Nu stoppen"

### Test harness
- Test-default `vm(...)` passes `AutoStopConfig(enabled = false)` — all 15 pre-existing `HomeScreenViewModelTest` cases stay deterministic and don't accidentally cross an auto-stop threshold during unrelated virtual-time advancement.

## Tests — 98/98 JVM (was 93, +5 new)

All five in `HomeScreenViewModelTest` using a `fastAutoStop` config (100/200/50/300 ms) for quick virtual-time stepping:
1. `autoStopTimer_firesWarning_thenPrompt_thenAutoStops` — verifies the full cycle: `advanceTimeBy(110)` → warning flag set; `advanceTimeBy(100)` → prompt flag set; `advanceTimeBy(60)` → auto-stop fires + `isRecording = false`.
2. `onAutoStopExtend_clearsPrompt_andReschedulesTimer` — prompt appears, user extends, recording continues, a fresh warning fires after `warningAfterMs + extensionMs`.
3. `onAutoStopPromptStop_stopsRecordingImmediately` — prompt + "Stop now" tap → immediate stop.
4. `onAutoStopWarningShown_clearsTheOneShotFlag` — post-Toast VM call clears the flag so the effect fires once per transition.
5. `onStopTap_cancelsAutoStopTimer` — manual stop before the warning ever fires leaves both flags false forever.

## Build

```
./gradlew :app:assembleDebug                    → BUILD SUCCESSFUL in 10s
./gradlew :feature:recording:testDebugUnitTest   → BUILD SUCCESSFUL in 7s (20/20 in HomeScreenViewModelTest)
./gradlew test                                   → BUILD SUCCESSFUL in 16s (98/98 aggregate)
```

## Bugs found + fixed during the session

1. **Hilt missing binding for `AutoStopConfig`.** Kotlin default-parameter values on an `@Inject` constructor are ignored by Dagger — it insists on a provider. Fixed with a dedicated `AutoStopModule.provideAutoStopConfig()`.
2. **Existing tests going red** after the constructor grew a new param. The `advanceUntilIdle()` calls throughout the test class were fast-forwarding past the auto-stop threshold, firing `onStopTap` in the middle of unrelated assertions. Root cause: a test-visible 30-min virtual delay still resolves when the scheduler advances. Fixed by adding `enabled: Boolean = true` to `AutoStopConfig` and defaulting tests to `enabled = false`.
3. **Initial smoke-test screenshot captured the splash.** The emulator-verify sequence tapped before the 2-second splash cleared — classic Sprint 4 observation. Added the second sleep + retap; home renders with all four FABs (including the step-3 History FAB).

## Emulator verification

Smoke test only — the 27/30/10 timer behaviour isn't practically emulator-verifiable in a session (would take 30 real minutes). The JVM virtual-time tests above prove the sequencing; the emulator confirms the dialog + Toast don't crash at startup:

| Screen | File | Evidence |
|---|---|---|
| Home screen, post-install | `sprint5-step3b-home-no-regression.png` | "Waiting for context…", "Keep talking!", mic FAB, 4 nav FABs. No dialog overlay (auto-stop only engages after a recording starts). |

Integration-level auto-stop verification (with a recording started + a real 27-min wait, or via an adb shell debug broadcast that fast-forwards the timer) is a Sprint 5 follow-up once the `DEBUG_INJECT_TRANSCRIPT` helper is extended with a `DEBUG_FAST_FORWARD_AUTOSTOP` sibling.

## Known limitations

- **Auto-stop minutes not configurable yet.** Per FR-011 the user should be able to pick 5 / 10 / 30 min from Settings. That wiring is Sprint 5 item 5.4; the `AutoStopModule.provideAutoStopConfig()` body becomes the integration point then.
- **Prompt is non-dismissable.** Tapping outside the dialog doesn't dismiss it — user must pick Extend or Stop. Blueprint is silent on this; blocking felt safer than ambiguous silent dismissal.
- **Toast fires only once per transition.** If the user misses the 3-min warning (screen off / ear pocket), they only get the 30-min dialog.
- **No integration test for the emulator path.** Relying on JVM-level virtual-time tests + manual future verification.

## What's next

1. **5.4 Settings wiring** — pipe `SettingsRepository.autoStopMinutes` into `AutoStopModule`.
2. **5.5 Runtime permissions** — independent.
3. **5.6 Privacy surface** — independent.
4. **5.7 Kotlin deprecation sweep** — 1 session any time.

## Outcome

FR-009 "Recording Session Management" is fully shipped: sessions persist, are listable, deletable, exportable (5.3), and now **self-terminate** per the blueprint's 27/30/10 contract (5.3b). The VM is completely config-driven so the Settings-minute wiring in 5.4 is a single Hilt provider body. Zero regressions on the existing 93 tests; 5 new tests cover the full auto-stop state machine.
