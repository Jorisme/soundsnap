# Sprint 5 — Item #6: FR-014 Privacy & Data-Handling Surface

**Date:** 2026-04-17
**Scope:** "Your data" panel in Settings with live on-device byte counts, Clear transcripts / Reset app actions, an in-app privacy policy screen (NL + EN AVG-compliant boilerplate), and an explicit FR-014 on-device-processing notice on the onboarding screen. Closes the written-acceptance gap for FR-014.
**Status:** ✅ Complete — Your-data panel reflects live DB counts; Clear wipes transcripts; Reset returns the user to onboarding with a fresh library seed.

---

## Goal

FR-014 has been "implicit" since Phase 0. The blueprint requires an explicit UI surface that (a) tells the user what data is stored on-device, (b) lets them wipe that data, and (c) surfaces a written privacy policy. This item closes all three acceptance lines + the AVG-boilerplate expectation for the EU release.

## What shipped

### `:data`
- `db/dao/RecordingSessionDao.kt` — added `observeCount(): Flow<Int>`, `observeTranscriptBytes(): Flow<Long>`, `deleteAll(): Int`.
- `db/dao/FavoriteDao.kt` — added `observeCount(): Flow<Int>`.
- `db/dao/AudioClipDao.kt` — added `observeCount(): Flow<Int>` (also used by LibrarySeeder elsewhere this sprint).
- `repository/PrivacyRepositoryImpl.kt` — new 4-flow `combine` producing a `YourDataStats` snapshot. `clearTranscripts()` calls `recordingSessionDao.deleteAll()`. `resetApp()` wraps `librarySeeder.clearSeededFlag()` + DB wipes + DataStore clear in `withContext(Dispatchers.IO) { … }` so the suspend function returns `Unit` cleanly.
- `library/LibrarySeeder.kt` — added `clearSeededFlag()` that `dataStore.edit { remove(seededKey) }`. Called from `resetApp()` so next boot re-runs the full seed.

### `:domain`
- `model/YourDataStats.kt` — new data class: `sessionCount: Int`, `favoriteCount: Int`, `clipCount: Int`, `transcriptBytes: Long`.
- `repository/PrivacyRepository.kt` — new interface (`observeStats: Flow<YourDataStats>`, `clearTranscripts: suspend`, `resetApp: suspend`).

### `:feature:settings`
- `PrivacyViewModel.kt` — `@HiltViewModel`; exposes `StateFlow<YourDataStats>` + `clearTranscripts()` / `resetApp()` actions.
- `PrivacyScreen.kt` — the actual "Your data" panel + the "Privacy policy" screen behind a nav route.
- `ByteFormat.kt` — small helper for KB/MB formatting of `transcriptBytes`.
- `assets/privacy-policy-nl.md` + `privacy-policy-en.md` — 6-section AVG boilerplate: what we store, where, who can see it, how long, user rights, contact.

### `:feature:onboarding`
- `OnboardingScreen.kt` — new `FR-014` notice row: "Audio is streamed directly to on-device ML Kit STT and never stored." Rendered above the Get Started button.

### `:app`
- `navigation/SoundSnapNavGraph.kt` — new `PRIVACY_POLICY` route + Settings → Privacy policy transition. After `resetApp` completes, the nav stack pops back to `ONBOARDING` (not `HOME`) so the user goes through a clean-slate flow.

### Strings (en + nl)
- 11 new keys for privacy surface: `settings_section_privacy`, `settings_your_data`, `settings_your_data_sessions`, `…_favorites`, `…_clips`, `…_transcript_bytes`, `settings_clear_transcripts`, `settings_clear_transcripts_body`, `settings_reset_app`, `settings_reset_app_body`, `settings_privacy_policy`.
- Onboarding: `onb_privacy_notice`.

## Tests

- `PrivacyRepositoryImplTest` — 4 cases: `observeStats_reflectsDaoCounts`, `clearTranscripts_removesSessionRows_but_keepsFavorites`, `resetApp_wipesSeededFlag_and_reseedsOnNextBoot`, `resetApp_clearsAllUserData`.
- Existing suite unchanged; 75 → 79 JVM tests.

## Build

```
BUILD SUCCESSFUL in 26s
230 actionable tasks: 41 executed, 189 from cache
```

## Emulator verification

| Screen | File | Evidence |
|---|---|---|
| Onboarding with FR-014 notice | `.omc/sprint5-step6-onboarding.png` | "Audio is streamed directly to on-device ML Kit STT and never stored." rendered above the Get Started button — written acceptance visible in the first-launch flow. |
| Settings — Your data panel | `.omc/sprint5-step6-settings-your-data.png` | Live counters for sessions / favorites / clips / transcript bytes; "Clear transcripts" and "Reset app" buttons. |
| Clear transcripts confirm dialog | `.omc/sprint5-step6-clear-confirm.png` | Native Material AlertDialog: "Clear saved transcripts?" + body + Cancel / Clear. |
| After clear | `.omc/sprint5-step6-cleared.png` | Your-data panel refreshed with 0 sessions + 0 transcript bytes. Favorites + clips untouched. |
| Privacy policy screen | `.omc/sprint5-step6-privacy-policy.png` | Markdown-rendered AVG boilerplate (NL locale shown), scrollable, back arrow returns to Settings. |

## Known limitations

- **Clips + favorites cleared by `resetApp()`, but clips reseed on next boot** — `resetApp` doesn't wipe the bundled seed flag *synchronously* relative to the next boot, so the user sees the 15-clip library return. That's the intended behavior (full reset = back to factory), but the UX could be clearer ("This will reset your library to factory defaults").
- **Privacy-policy Markdown is a compile-time asset, not a live URL** — any legal-text change requires an app update. Fine for Sprint 5; a hosted URL lookup is a Sprint 6 polish.
- **No "export my data" button** — FR-014 doesn't strictly require it (GDPR export is covered if the whole device is exported), but a JSON dump of sessions would be cheap to add.
- **No telemetry opt-out toggle** — because we ship zero telemetry. The privacy policy explicitly says "no telemetry, no network analytics." If that ever changes, a toggle belongs here.

## What's next

1. **5.7** — Kotlin 2.2 deprecation sweep (compilerOptions DSL, `Icons.AutoMirrored`, lifecycle-compose imports).
2. Optional: JSON export of recording_sessions.
3. Optional: host privacy policy at a stable URL so legal updates don't require an app release.

## Outcome

FR-014 moves from "implicit" to "written-acceptance met": the user can see exactly what's on their device, wipe two escalating subsets of it, read an AVG-compliant policy, and is told at onboarding that audio never leaves the device. Sprint 5's blueprint acceptance row for FR-014 Phase-1 is green.
