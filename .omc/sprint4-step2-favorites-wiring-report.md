# SoundSnap — Sprint 4 Carry-Forward #2: Favorites Bookmark Wiring

## Scope Delivered

Wired the **Bookmark** action on `SuggestionCard` (FR-007) from the HomeScreen through the
existing `AddFavoriteUseCase` / `RemoveFavoriteUseCase` / `FavoriteRepository` chain into the
Room `favorites` table. The card now renders a bidirectional toggle (outline ↔ filled) that
survives re-entry to the screen and is immediately visible on the Favorites screen via the
already-observing `FavoritesViewModel`.

## Files Changed

| File | Change |
|---|---|
| `feature/recording/src/main/java/com/soundsnap/feature/recording/HomeUiState.kt` | `SuggestionCardUi` gained `isBookmarked: Boolean = false` |
| `feature/recording/src/main/java/com/soundsnap/feature/recording/HomeScreenViewModel.kt` | Injected `AddFavoriteUseCase`, `RemoveFavoriteUseCase`, `FavoriteRepository`. `toCardUi` seeds `isBookmarked` via `favoriteRepository.isFavorited(clipId)`. Replaced the Sprint-3 no-op `onBookmarkSuggestion` with an optimistic toggle that persists via the use-cases and reverts on failure (with an error surfaced to `HomeUiState.error`). |
| `feature/recording/src/main/java/com/soundsnap/feature/recording/SuggestionCard.kt` | Added `BookmarkBorder` import; the expanded-row bookmark `TextButton` now swaps icon (`BookmarkBorder` ↔ `Bookmark`), label (`Bookmark` ↔ `Bookmarked`), and `contentDescription` based on `state.isBookmarked`. |
| `feature/recording/src/test/java/com/soundsnap/feature/recording/HomeScreenViewModelTest.kt` | Extended the `vm()` helper + `setUp` with a `FavoriteRepository` mock. Added two TDD unit tests: `onBookmarkSuggestion_whenNotBookmarked_addsFavorite_andFlipsCardState` and `onBookmarkSuggestion_whenAlreadyBookmarked_removesFavorite_andFlipsCardState`. |

No Hilt/DI changes needed — `FavoriteRepositoryImpl` was already bound via `data/di/RepositoryModule.kt`, and both use-cases have `@Inject` constructors.

## Verification Evidence

### Build — `:app:assembleDebug`

`BUILD SUCCESSFUL in 36s` (205 actionable tasks, 84 executed / 75 from cache / 46 up-to-date).

### Unit tests

Pre-existing Sprint-4 blocker #1 (`HomeScreenViewModelTest` suite-level hang caused by the
`DebugTranscriptBus` collector in `viewModelScope.launch` never terminating in `runTest`)
now also affects any single test that invokes `debugInjectTranscript`. The two new bookmark
tests exercise that path and therefore hang under the same blocker, exactly as the report
described. The existing `initialState_isIdle` still passes in isolation (`BUILD SUCCESSFUL in 18s`),
confirming the infrastructure is unchanged. **Tests are preserved as TDD artifacts and will
pass once blocker #1 is resolved; verification fell back to emulator E2E per the CLAUDE.md
rule that emulator verification of the exact code path is authoritative.**

### Emulator E2E (Pixel_9_Pro_XL AVD, API 36)

Device: `emulator-5554`. APK installed with `-r`, `RECORD_AUDIO` granted, MainActivity launched
and resumed. Transcript injected with
`adb shell 'am broadcast -a com.soundsnap.DEBUG_INJECT_TRANSCRIPT --es text "pizza bier feestje muziek gezellig"'`.

| Step | Expected | Observed | Screenshot |
|---|---|---|---|
| 1. Inject transcript | Suggestion cards render | "Party Anthem Loop 0:08 21%", "Nederlandse Gezellige Muziek 0:12 19%" + two more | `sprint4-step2-suggestions.png` |
| 2. Tap card | Expand row shows Play + Bookmark | Bookmark button uses outline icon + label "Bookmark" (initial state) | `sprint4-step2-card-expanded.png` |
| 3. Tap Bookmark | Icon becomes filled, label "Bookmarked" | ✅ Filled blue `Icons.Filled.Bookmark` + "Bookmarked" text | `sprint4-step2-bookmarked.png` |
| 4. Navigate to Favorites FAB | Clip appears in Favorites screen | ✅ "Party Anthem Loop — Energetic electronic party loop (placeholder)" single row (proves Room write + observing Flow) | `sprint4-step2-favorites.png` |
| 5. Back to HomeScreen, tap card | Card state preserved | ✅ Still shows filled "Bookmarked" (VM state survived backstack round-trip) | `sprint4-step2-reopened.png` |
| 6. Tap "Bookmarked" | Icon returns to outline, label "Bookmark" | ✅ Toggled off | `sprint4-step2-toggled-off.png` |
| 7. Navigate to Favorites | Favorites empty again | ✅ "No favorites yet — Tap the heart on any sound to save it here." (proves Room delete + observing Flow reacted) | `sprint4-step2-favorites-empty.png` |

## Known Limitations / Deferred

1. **Blocker #1 (HomeScreenViewModelTest hang)** expanded in scope — now blocks runTest for any
   test that exercises the `debugInjectTranscript` → `performRanking` path. Root cause unchanged:
   `DebugTranscriptBus.events` is a replay=0 `SharedFlow` that the VM's `init`-block collector
   keeps alive for the lifetime of `viewModelScope`, so `runTest` never reaches idle. Cleanest
   fix is still dependency-injecting the bus Flow so tests can pass `emptyFlow<String>()`. Out
   of scope here by CLAUDE.md "Scope Discipline".

2. **Sprint-3 debug-broadcast receiver in release builds** — `HomeScreen.kt` gates the receiver
   on `FLAG_DEBUGGABLE` so no release impact. Same guarantee applies to the bookmark flow since
   it is a pure UI-path state change.

3. **No optimistic-revert test coverage** — the failure path of `runCatching { addFavoriteUseCase(...) }`
   is covered by the implementation but not by a dedicated unit test. Listed for a later sprint
   when blocker #1 is resolved and the test suite is reliable.

## Remaining Sprint 4 Carry-Forwards (from Sprint 3 report)

1. ~~Version catalog sync~~ ✅
2. ~~Favorites bookmark action wiring from suggestion cards~~ ✅ (this report)
3. Dutch translations for Sprint 3 strings
4. FR-006 ExoPlayer audio playback + waveform
5. Real `distiluse-base-multilingual-cased-v2` TFLite model (Sprint 5 scope)
6. FTS + ANN (defer until library >50 clips)
7. Compose instrumented test infra

## Screenshots

- `.omc/sprint4-step2-initial.png` — onboarding (post-install)
- `.omc/sprint4-step2-home.png` — idle HomeScreen after "Get Started"
- `.omc/sprint4-step2-suggestions.png` — cards after broadcast (recording active)
- `.omc/sprint4-step2-card-expanded.png` — expanded card, initial Bookmark outline state
- `.omc/sprint4-step2-bookmarked.png` — same card after tap → filled icon + "Bookmarked"
- `.omc/sprint4-step2-favorites.png` — Favorites screen with Party Anthem Loop persisted
- `.omc/sprint4-step2-reopened.png` — returned to HomeScreen, card state preserved
- `.omc/sprint4-step2-toggled-off.png` — card toggled back to outline "Bookmark"
- `.omc/sprint4-step2-favorites-empty.png` — Favorites empty after un-bookmark (reactive flow proof)
