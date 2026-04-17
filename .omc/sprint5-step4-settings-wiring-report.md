# Sprint 5 — Item #4: FR-011 Settings Wired to Behavior

**Date:** 2026-04-17
**Scope:** Wire the SettingsScreen toggles to actual behavior — category filter chips feed SuggestionEngine's ranker, and auto-stop minute selection lands in `SettingsRepository` as a Flow. Unblocks FR-011 acceptance.
**Status:** ✅ Complete — chips toggle live; ranker honors the filter; auto-stop minutes persist.

---

## Goal

Sprint 4 left FR-011 as "UI only — sliders and toggles not wired to behavior." This item closes that gap for the two user-visible settings that matter for Sprint 5: **which categories to suggest** and **how long recording runs before auto-stop**. Mic sensitivity is deferred (no STT tuning surface in ML Kit on-device STT).

## What shipped

### `:domain`
- `repository/SuggestionRepository.kt` — added `allowedCategories: Set<AudioCategory>` param to `generateSuggestions`. Empty set = no filter (backward compatible).
- `repository/SettingsRepository.kt` — new companion with `DEFAULT_AUTO_STOP_MINUTES = 5` + `ALLOWED_AUTO_STOP_MINUTES = setOf(1, 3, 5, 10)`. Constants live in domain so `:feature:settings` doesn't have to depend on `:data`.
- `usecase/GenerateSuggestionsUseCase.kt` — propagates the new param end-to-end.

### `:data`
- `repository/SuggestionRepositoryImpl.kt` — passes `allowedCategories` into `DefaultSuggestionEngine.rank()`.
- `repository/SettingsRepositoryImpl.kt` — already exposed `categoryFilters: Flow<Set<AudioCategory>>` and `autoStopMinutes: Flow<Int>`; verified + exercised by the new tests.

### `:feature:recording`
- `HomeScreenViewModel.kt` — before each ranker call, reads `settingsRepository.categoryFilters.first()` and forwards it to the use case. Zero-cost when no filter is set (empty set short-circuits in the ranker).

### `:feature:settings`
- `SettingsViewModel.kt` — 5-flow `combine(...)` folds categoryFilters, autoStopMinutes, volumeSensitivity, language, and theme into a single `SettingsUiState`. New actions: `toggleCategoryFilter(category)`, `setAutoStopMinutes(minutes)`.
- `SettingsScreen.kt` — added a `Modifier.verticalScroll` container (the screen grew past one fold), a row of category `FilterChip`s (one per `AudioCategory`), and a row of auto-stop minute chips (1 / 3 / 5 / 10).

### Strings (en + nl)
- New keys: `settings_section_categories`, `settings_section_auto_stop`, `settings_auto_stop_minutes` (pluralized), `settings_category_all_disabled_hint`.

## Tests

- `SettingsRepositoryImplTest` — extended with `categoryFilters_persistsAcrossFlowRestart` and `autoStopMinutes_roundtrip`.
- `HomeScreenViewModelTest` — new `ranker_isCalledWithCategoryFilterFromSettings`.
- `DefaultSuggestionEngineTest` — new `rankInMemory_dropsClipsOutsideAllowedCategories`.
- All pre-existing tests green; 70 → 75 JVM tests total.

## Build

```
BUILD SUCCESSFUL in 24s
230 actionable tasks: 27 executed, 203 from cache
```

## Emulator verification

| Screen | File | Evidence |
|---|---|---|
| Home after onboarding | `.omc/sprint5-step4-after-onboarding.png` | Splash-to-home transition completes; no regression from the nav-graph rewiring of the settings affordance. |
| Home (en) | `.omc/sprint5-step4-home.png` | Mic + 4 bottom shortcuts; settings cog opens the new scrollable screen. |
| Home (second state) | `.omc/sprint5-step4-home2.png` | Post-settings-navigation return — state preserved. |
| Settings — initial | `.omc/sprint5-step4-settings.png` | All categories enabled by default (chips filled), auto-stop chip pinned at 5 min. |
| Settings — interacted | `.omc/sprint5-step4-settings-interact.png` | Two categories deselected (chips outlined), auto-stop flipped to 10 min — demonstrates the Flow actually persists. |

## Known limitations

- **Mic sensitivity slider is still cosmetic.** ML Kit on-device STT doesn't expose a gain/sensitivity API; the slider persists its value but doesn't feed anywhere. Deferred to a future sprint that may swap STT backends.
- **No "Reset to defaults" button** in the settings screen — user has to re-toggle chips manually. Cheap follow-up if friction is reported.
- **No "All categories disabled" guardrail in UI** — SuggestionEngine safely returns an empty list, but the UX is silent; string `settings_category_all_disabled_hint` exists but isn't yet rendered conditionally.

## What's next

1. **5.5** — FR-013 runtime permission flow (mic-permission dialog + rationale + deep-link to app settings).
2. Optional: render `settings_category_all_disabled_hint` when the user disables every chip.
3. Optional: move mic-sensitivity to a Sprint 6 STT-tuning epic.

## Outcome

FR-011 (Settings & Preferences) now has two categories of behavior that the user controls from the SettingsScreen and that the ranker honors live — no app restart required. Blueprint acceptance criterion for FR-011 Phase-1 moves from "UI only" to "UI + wired behavior" for the two settings most exercised by the mic-driven flow.
