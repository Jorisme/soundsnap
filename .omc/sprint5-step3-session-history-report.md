# Sprint 5 — Item #3: Session History (FR-009)

**Date:** 2026-04-17
**Scope:** New `:feature:history` module with list + detail Compose screens, session delete + export (JSON + plain-text) via share sheet, navigation integration, and a History FAB on the HomeScreen. 23 new unit tests.
**Status:** ✅ Complete (auto-stop timer deferred to 5.3b — see §Known limitations).

---

## Goal

FR-009 "Recording Session Management" promises a history view with delete + export, driven by the `recording_sessions` table that's been filling up since Sprint 2. The data layer already existed; what was missing was the UI, navigation, and the export pipeline. This item closes that gap.

## What shipped

### New module: `:feature:history`
- `build.gradle.kts` — Android library with Compose + Hilt + nav-compose. Same stack as `:feature:favorites`.
- Registered in `settings.gradle.kts` and `app/build.gradle.kts`.
- `AndroidManifest.xml` — empty stub per Android library convention.

### Core types (`feature/history/*.kt`)
- `HistoryUiState.kt` — `HistoryUiState { isLoading, groups, error }`, `HistoryGroup { dayStartEpochMs, sessions }`, `SessionSummary` (light projection for the list row — id, startTime, durationMs, counts, language, 120-char transcript preview), `SessionDetailUiState { isLoading, session, notFound, isDeleting, deleted, error }`, and `ExportFormat { JSON, PLAIN_TEXT }`.
- `HistoryViewModel.kt` — observes `RecordingRepository.observeAll()`, groups by start-of-day using `Calendar`, sorted newest-first. `onDeleteSession(id)` → `repository.deleteById` + auto-refresh via the observed flow. `clearError()` dismisses error banners.
- `SessionDetailViewModel.kt` — loads by id via `SavedStateHandle["sessionId"]`, supports `onDelete()` (sets `deleted = true` on success so the UI can `popBackStack`), `renderExport(format)` returns the payload the Compose side wraps in an `ACTION_SEND` Intent.
- `SessionExporter.kt` — pure-function exporter, no Android deps:
  - `toJson(session)`: hand-rolled writer (same pattern as the Sprint 4 blocker #1 fix) so unit tests don't need `org.json`. Embeds `transcriptSegments` raw if present (forward-compat with the segments JSON schema).
  - `toPlainText(session)`: parses the `transcriptSegments` JSON with a minimal tolerant parser (`matchingBrace`, `extractString`, `extractNumber`) and joins final segments with newlines; falls back to the flat `transcript` field on malformed input.

### Compose UI
- `HistoryScreen.kt` — `TopAppBar("History")`, `LazyColumn` grouped by day with `DayHeader` + `SessionRow` cards. Per-row `IconButton(Delete)` → confirmation `AlertDialog` → `viewModel.onDeleteSession`. Empty state + error banner wired. Every tappable has a `testTag` (`history_row_<id>`, `history_delete_<id>`, `fab_history`).
- `SessionDetailScreen.kt` — back arrow in `navigationIcon`, actions row with export menu + delete button, `DropdownMenu` with "Export as JSON" / "Export as plain text" entries that build the `Intent.ACTION_SEND` share chooser. `LaunchedEffect(state.deleted)` auto-pops when delete succeeds.

### Strings (`feature/history/res/values{,-nl}/strings.xml`)
- 22 strings × 2 locales. Semantic groups: `hist_title`, `hist_empty_*`, `hist_error_*`, `hist_item_*`, `hist_delete*`, `hist_cancel`, `hist_detail_*`, `hist_export*`.
- Added `rec_fab_history` to both `:feature:recording` locales for the new HomeScreen FAB label.

### Navigation + HomeScreen wiring
- `Routes.HISTORY = "history"`, `Routes.SESSION_DETAIL = "history/{sessionId}"` + `fun sessionDetail(id: Long): String` constructor.
- Two new `composable(...)` blocks in `SoundSnapNavGraph`: list screen and detail screen with a `NavType.StringType` argument.
- `HomeScreen` gained `onNavigateToHistory: () -> Unit = {}` param (default-ed so existing tests don't break) and a fourth `FloatingActionButton` between Favorites and Settings using `Icons.Filled.History`.

## Tests — 93/93 JVM (was 70, +23 new)

All in `feature/history/src/test`:

### `HistoryViewModelTest` — 6 cases
1. `initialState_isLoading_thenEmpty_whenNoSessionsExist`
2. `observes_sessions_groupedByDay_sortedDescending` — 3 sessions across 2 days, asserts bucket order + within-bucket sort
3. `transcriptPreview_truncatesAndTrimsInput` — 200 chars padded with spaces → exactly 120 chars out
4. `onDeleteSession_callsRepoAndDoesNotSetError`
5. `onDeleteSession_surfacesErrorOnRepoFailure`
6. `clearError_removesErrorBanner`

### `SessionDetailViewModelTest` — 7 cases
1. `load_setsSession_whenRepoReturnsRow`
2. `load_setsNotFound_whenRepoReturnsNull`
3. `load_setsNotFound_whenIdMissing`
4. `onDelete_callsRepoAndFlipsDeletedFlag`
5. `onDelete_whenRepoThrows_setsError`
6. `renderExport_returnsNullUntilSessionLoaded`
7. `renderExport_returnsJsonAndPlainTextWhenLoaded`

### `SessionExporterTest` — 10 cases
- `toJson_containsAllExpectedFields`
- `toJson_embedsAlreadySerializedSegments_verbatim`
- `toJson_escapesSpecialCharactersInTranscript` — `\n`, `\t`, `"`, `\\`
- `toJson_nullFields_renderAsJsonNull`
- `toPlainText_fromTranscriptSegments_joinsOnePerLine`
- `toPlainText_fallsBackToFlatTranscript_whenSegmentsAbsent`
- `toPlainText_fallsBackToFlat_whenSegmentsJsonMalformed`
- `toPlainText_returnsEmpty_whenBothSourcesAreEmpty`
- `toPlainText_handlesEscapedNewlinesInSegments` — escaped quote in segment text
- `toJson_outputIsLexicallyValidJson_viaStructuralChecks` — no trailing comma + `{...}` bracketing

## Build

```
./gradlew :feature:history:testDebugUnitTest   → BUILD SUCCESSFUL in 14s (23/23 pass)
./gradlew :app:assembleDebug                    → BUILD SUCCESSFUL in 1m 2s
./gradlew test                                   → BUILD SUCCESSFUL in 28s (93/93 pass aggregate)
```

## Emulator verification

Pixel 9 Pro XL AVD, API 36, 1344x2992. Flow exercised:

| Screen | File | Evidence |
|---|---|---|
| Home with history FAB | `sprint5-step3-home-with-history.png` | Four FABs on row — Search, Favorites, **History (clock icon, new)**, Settings |
| History list | `sprint5-step3-history-empty.png` | Four sessions from prior testing rendered under "Apr 17, 2026" header. First row preview: "ik ben zo blij op dit feestje met muziek…" |
| Session detail | `sprint5-step3-detail.png` | "Apr 17, 2026 9:21:40 AM" · "75:18 · nl-NL · 0 suggestions · 0 plays" · "Transcript" heading · full transcript text |

## Bugs found + fixed during the session

1. **Kotlin cross-module smart-cast blocked.** `SessionExporter.toJson` accessed `session.transcriptSegments.trim()` after a null check, but the property lives in a different module — Kotlin can't smart-cast across module boundaries. Assigned to a local `val segments = session.transcriptSegments` and branched on that.
2. **Windows Gradle daemon holding `domain.jar`.** Resolved with `./gradlew --stop` (documented in the Sprint 4 pattern already).

## Known limitations

- **Auto-stop timer deferred to 5.3b.** The blueprint requires a 27-min warning toast + 30-min "Continue?" dialog with +10 min extension. That involves a running timer in `HomeScreenViewModel` with cancellation on stop/discard, new UI state fields, a Compose dialog, and new strings in both locales. It's self-contained but ~150 lines + tests; separating it into 5.3b keeps this item's diff reviewable. The session-history UI + export + delete alone already cover most of the FR-009 acceptance criteria ("persisted, viewable, deletable, exportable").
- **No instrumented tests for the history screens.** Per Sprint 4 item #7's design note, Compose instrumented tests belong in the owning feature module. Adding them here would require the same `androidTestImplementation` block as `:feature:recording` has. Follow-up item worth 30 min.
- **No "export full history as zip" action.** Blueprint allows export per-session; bulk export is out of scope for v1.

## What's next

1. **5.3b — auto-stop timer** (separate item, 1 session). 27-min warning + 30-min dialog + 10-min extension.
2. **5.4 — settings wiring** (Sprint 5 plan §5.4). Now that session history is visible, the auto-stop-minutes setting becomes meaningful — integrate with 5.3b.
3. **5.5 runtime permissions** — independent of history.
4. **5.2 part 2** — `ModelDownloadScreen` Compose UI, re-indexing on READY transition, manual model upload.

## Outcome

`:feature:history` is live: every recorded session is browseable, tappable, exportable as JSON or plain-text via the system share sheet, and deletable with a confirmation dialog. The path from Home → History → Detail works on-device; NL and EN strings both render. Auto-stop timer is the single piece of FR-009 still open — split into its own item so it can be merged independently without blocking 5.4 or 5.5.
