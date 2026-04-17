# Sprint 4 — Item #3: Dutch Translations (Localization)

**Date:** 2026-04-17
**Scope:** Complete Dutch localization for Sprint 3 strings (all feature-module UI + app chrome + splash).
**Verification:** Emulator (Pixel 9 Pro XL AVD, API 36, 1344x2992) with per-app locale override.
**Status:** ✅ Complete

---

## Goal

Sprint 3 shipped English-only hardcoded strings in 5 feature modules + app-level splash. This item extracts every user-visible string to `strings.xml`, supplies Dutch translations in `values-nl/`, and verifies both locales render correctly on the emulator.

## Files Created (10 strings.xml)

| Module | Path | Locale | Strings |
|---|---|---|---|
| `feature/recording` | `src/main/res/values/strings.xml` | en | 22 |
| `feature/recording` | `src/main/res/values-nl/strings.xml` | nl | 22 |
| `feature/favorites` | `src/main/res/values/strings.xml` | en | 2 |
| `feature/favorites` | `src/main/res/values-nl/strings.xml` | nl | 2 |
| `feature/settings` | `src/main/res/values/strings.xml` | en | 7 |
| `feature/settings` | `src/main/res/values-nl/strings.xml` | nl | 7 |
| `feature/search` | `src/main/res/values/strings.xml` | en | 2 |
| `feature/search` | `src/main/res/values-nl/strings.xml` | nl | 2 |
| `feature/onboarding` | `src/main/res/values/strings.xml` | en | 3 |
| `feature/onboarding` | `src/main/res/values-nl/strings.xml` | nl | 3 |

## Files Edited (existing app-level)

- `app/src/main/res/values/strings.xml` — added `splash_tagline`
- `app/src/main/res/values-nl/strings.xml` — added Dutch `splash_tagline` ("AI-gedreven geluidsuggesties")

## Kotlin Files Migrated (7)

All hardcoded user-visible strings replaced with `stringResource(R.string.xxx)`:

1. `app/src/main/java/com/soundsnap/ui/splash/SplashScreen.kt` — `splash_tagline`
2. `feature/onboarding/.../OnboardingScreen.kt` — 3 strings
3. `feature/search/.../SearchScreen.kt` — 2 strings
4. `feature/favorites/.../FavoritesScreen.kt` — 2 strings
5. `feature/settings/.../SettingsScreen.kt` — 7 strings
6. `feature/recording/.../HomeScreen.kt` — 14 strings (TopAppBar, FAB descriptions, waiting states, record button contentDescription, transcript panel)
7. `feature/recording/.../SuggestionCard.kt` — 6 strings (play/bookmark labels, accessibility descriptions) + `Polarity.chipLabel` converted to `@Composable`

## Notable Decisions

- **Polarity.chipLabel as `@Composable`** — sentiment labels live in an enum inside the ViewModel layer. Making the label a `@Composable` extension lets us call `stringResource(...)` from render code without leaking Android `Context` into the ViewModel.
- **Duration formatter kept non-localized** — `"%d:%02d".format(min, sec)` is culture-agnostic digit formatting; no string resource needed.
- **Percent display `"$matchPct%"`** — bare percent sign is universal. No `set_percent`-style indirection for this case.

## Build + Test

```
./gradlew :app:assembleFullDebug  →  BUILD SUCCESSFUL in 5s
./gradlew test                    →  55/55 unit tests pass in ~10s
```

No regressions; blocker #1 fix (item #2) still holds.

## Emulator Verification (per-app locale override)

Installed APK, then:

```
adb shell cmd locale set-app-locales com.soundsnap --locales nl-NL
adb shell am force-stop com.soundsnap
adb shell monkey -p com.soundsnap -c android.intent.category.LAUNCHER 1
```

### Dutch screenshots captured

| Screen | File | Dutch strings verified |
|---|---|---|
| Onboarding | `sprint4-step3-onboarding-nl.png` | "Welkom bij SoundSnap" · "Houd de microfoon vast, praat..." · "Aan de slag" |
| Home (waiting) | `sprint4-step3-home-nl.png` | "Wachten op context..." · "Blijf praten!" · "Tik om op te nemen" |
| Home (suggestions) | `sprint4-step3-suggestions-nl.png` | sentiment chip "positief" · "Tik om te stoppen" · cards |
| Suggestion card | `sprint4-step3-card-nl.png` | "Afspelen" / "Bladwijzer" buttons (when expanded) |
| Favorites | `sprint4-step3-favorites-nl.png` | "Nog geen favorieten" · "Tik op het hartje..." |
| Settings | `sprint4-step3-settings-nl.png` | "Instellingen" · "Taal" · "Nederlands/Engels" · "Microfoongevoeligheid" · "Afspeelvolume" |

### English regression

After flipping locale back via `set-app-locales com.soundsnap --locales en-US`:

| Screen | File | English strings verified |
|---|---|---|
| Onboarding | `sprint4-step3-regression-en-onboarding.png` | "Welcome to SoundSnap" · "Hold the mic, talk, and we'll suggest the perfect sound." · "Get Started" |

Fallback to default `values/strings.xml` works — no broken resource references after the migration.

## What's Next (Sprint 4 carry-forward)

- #4: FR-006 ExoPlayer audio playback + waveform (next)
- #5: Real `distiluse-base-multilingual-cased-v2` TFLite model (Sprint 5 scope)
- #6: FTS + ANN — defer until library >50 clips
- #7: Compose instrumented test infrastructure

## Outcome

**Sprint 4 item #3 complete.** All user-visible strings in Sprint 3 UI are translated. Dutch renders correctly on-device; English fallback preserved. Zero test regressions.
