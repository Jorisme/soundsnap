# SoundSnap — Sprint 5 Plan (Phase 1, Weeks 9–10)

**Drafted:** 2026-04-17
**Sprint theme:** "Make it real" — replace the stopgap embedder with the real TFLite model, close the remaining Phase-1 acceptance gaps (FR-009, FR-011, FR-013, FR-014), and clear Kotlin 2.2 deprecation debt.

## Carry-forward from Sprint 4

| Item | Source | Disposition |
|---|---|---|
| #5 Real `distiluse-base-multilingual-cased-v2` TFLite model | `sprint4-dep-sync-report.md` §Sprint 5 backlog | **Sprint 5 primary epic** (items 5.1 + 5.2) |
| #6 FTS + ANN index | `sprint4-dep-sync-report.md` §Sprint 5 backlog | **Deferred past Sprint 5** — reassess when library >50 clips |
| Kotlin 2.2 deprecation warnings | `sprint4-dep-sync-report.md` §3 | **Sprint 5 item 5.7** (small, interleaved) |
| AGP 9.0 migration | `sprint4-dep-sync-report.md` §2 | **Deferred to Sprint 6** — requires Hilt 2.57+ + Compose Compiler + KSP2 patch audit |
| JDK 25 toolchain | `sprint4-dep-sync-report.md` §4 | **Blocked** on Kotlin 2.3.x release |

## Blueprint acceptance gaps still open

Phase-1 FRs that Sprint 4 left partial or unstarted:

| FR | Status after Sprint 4 | What's missing |
|---|---|---|
| FR-004 Semantic Audio Matching | ⚠️ Stopgap embedder | Real TFLite model (items 5.1 + 5.2) |
| FR-009 Recording Session Management | ⚠️ Persists only | No history list, no session detail screen, no auto-stop timeout, no export (item 5.3) |
| FR-011 Settings & Preferences | ⚠️ UI only | Sliders / toggles not wired to behavior — no category filters, no auto-stop config, no mic-sensitivity → STT mapping (item 5.4) |
| FR-013 Permission Handling | ⚠️ Crashes without RECORD_AUDIO | Runtime permission flow + graceful fallback + re-request from settings (item 5.5) |
| FR-014 Privacy & Data Handling | ⚠️ Implicit | "Your data" settings screen, clear-cache button, privacy-policy surface, written acceptance (item 5.6) |
| FR-016 Offline Mode | ✅ Implicit | Already offline-first; no work needed unless an explicit "offline" indicator is wanted later |
| FR-010 Playback History | P2 | Unblocks once 5.3 lands |
| FR-008 Suggestion Rating | P2 | Post-Phase-1 |
| FR-012 Manual Search | P2 | Post-Phase-1 |

## Sprint 5 items (proposed order)

### 5.0 Project git-initialisatie — **prerequisite, first session of Sprint 5**

Het project is nu geen git-repo, wat item 5.2's GitHub-Release hosting blokkeert en tegelijk `/step-report`'s git-diff pad breekt. Eerst op orde brengen:

- `git init` + `.gitignore` voor `build/`, `.gradle/`, `local.properties`, `.omc/*.png`, `/app/build/outputs/apk/`.
- Eerste commit met de huidige codebase (Sprint 1–4 complete): één grote commit of één per sprint — kies bij de uitvoering; aanbeveling is **één commit per sprint** (4 commits) zodat de history niet een grote "initial" blob is.
- GitHub repo aanmaken (public), push.
- Creëer een lege `models-v1` release alvast, alleen als placeholder. Wordt in 5.2 gevuld met de échte `.tflite`.
- Verifieer dat `/step-report` nu de git-diff-pad neemt (dogfood).

**Deps:** None. Blocker voor 5.2.
- Add `org.tensorflow:tensorflow-lite` + `tensorflow-lite-support` deps to version catalog; verify versions on Maven Central.
- Create `TFLiteTextEmbedder` class in `:data` with the same `TextEmbedder` contract as the stopgap.
- Port a minimal SentencePiece tokenizer to Kotlin (or use Google's `SentencePieceTokenizerJni` wrapper if it fits minSdk 26).
- Hilt feature-flag in `EmbeddingModule`: prefer TFLite if `assets/model/embedder.tflite` + `assets/model/tokenizer.model` exist at app start; else fall back to `HashBucketTextEmbedder` (current behavior preserved).
- Add `embedding_model_version: String` column to `audio_clips` + Room migration; re-embed all clips on model switch.
- Tests: `TFLiteTextEmbedderTest` with a tiny fake model file (or mark `@Ignore` if the real model isn't bundled yet — hard-rule: no fabricated success).

**Risk:** SentencePiece port + TFLite inference setup can exceed one session. Budget two full sessions for this item.

### 5.2 TFLite model conversion + first-launch download — **primary epic, week 10**

**Delivery strategy:** Option C — first-launch HTTPS download to app filesystem (decided at kickoff; see §Decisions).

- Write `scripts/convert_embedder.py` (stand-alone, not checked into build). Pipeline: HuggingFace → ONNX → TFLite → INT8 quantization → strip unused ops. Document the exact PyTorch + transformers + tflite-convert versions.
- Host the resulting `.tflite` + `tokenizer.model` + SHA-256 manifest on **GitHub Releases** (primary) with an optional **HuggingFace Hub mirror** for redundancy. Decision locked at kickoff (see §Decisions).
  - Primary URL: `https://github.com/<owner>/soundsnap/releases/download/models-v1/embedder-int8.tflite` + sibling `embedder-int8.tflite.sha256` + `tokenizer.model`.
  - Mirror: `<owner>/soundsnap-distiluse-tflite-int8` on HuggingFace with identical SHA-256. `ModelDownloader` takes a fallback URL list and picks the first host returning HTTP 200 with a matching hash.
  - Release-body manifest (plain-text): `version`, `created_at`, `sha256` per artifact, `embedding_dim`, `tokenizer_vocab_size`. Read by `ModelDownloader` as a second-line verification.
  - Apache 2.0 licence note in the release body + the app's "About" screen — distiluse-base-multilingual-cased-v2 redistribution is allowed, credit required.
- New `:data/ml` module:
  - `ModelDownloader` — resumable HTTPS download via OkHttp, writes to `filesDir/models/embedder-int8.tflite.part` → atomic rename on success.
  - `ModelManifest` parsing + SHA-256 verification.
  - `ModelState` StateFlow: `NOT_DOWNLOADED | DOWNLOADING(progress) | READY | ERROR(reason)`.
- New Compose screen `ModelDownloadScreen`: progress bar, retry button, offline-fallback message ("Using lite matching until online"). Wedged into navigation post-onboarding, skipped on re-launch if model is READY.
- Offline fallback: if model is NOT_READY at app start, `EmbeddingModule` keeps binding `HashBucketTextEmbedder`. Switchover happens seamlessly once download completes (next ranking tick picks up the TFLite embedder).
- Re-index: when model transitions to READY, `LibrarySeeder` re-computes all clip embeddings via `TFLiteTextEmbedder` and bumps `embedding_model_version`.
- Verification: spot-check 3 NL + 3 EN queries against the blueprint's expected top-3 clips; document any regressions vs. stopgap.

**Risks:**
- Model conversion depends on Python toolchain that may not be on the dev machine. First checkpoint: run `python scripts/convert_embedder.py --dry-run` end-to-end before touching the app.
- Download path ties us to a live internet connection at first launch; blueprint §FR-016 (Offline Mode) means we **must** ship with the hash-bucket embedder as a functional fallback.
- SHA-256 verification is non-negotiable (supply-chain integrity).

### 5.3 FR-009 session history — **week 9, parallel with 5.1**
- Add `/history` Compose route + `HistoryScreen`.
- `HistoryViewModel` + `HistoryRepository` reading from existing `recording_sessions` table, grouped by day.
- Session detail screen: transcript (from already-persisted JSON segments), suggestions shown, playback count.
- Delete-session action (soft delete or cascade).
- Auto-stop timeout: 30 min default, 27-min warning toast, 30-min "Continue?" dialog with +10 min extension (per blueprint).
- Export: single session → share sheet with two targets — (a) JSON (full schema: transcript segments, suggestions, playback events, timestamps), (b) plain-text transcript (concatenated segments, one paragraph per `isFinal`, readable without tools). Decided at kickoff.

**Deps:** None external. Sessions already persist correctly since Sprint 3.

### 5.4 FR-011 settings wiring — **week 9**
- `SettingsRepository` already exists; wire these to real behavior:
  - `micSensitivity` → pass into `StartRecordingSessionUseCase` → affect STT (low = higher confidence threshold, high = more permissive).
  - `playbackVolume` → pass into `AudioPlayer.setVolume()` (add to interface).
  - `categoryFilters` → `Set<AudioCategory>` filter applied in `SuggestionEngine` before ranking.
  - `autoStopMinutes` → used by FR-009 auto-stop timer (item 5.3).
- Category-filter chips in Settings UI (multi-select with "All on by default").

**Deps:** Integrates with 5.3 (auto-stop timer). Start after 5.3's timer code lands.

### 5.5 FR-013 runtime permissions — **week 9**

**Denial UX:** Option b — **modal dialog on first mic-FAB tap** (decided at kickoff). Blocks the flow until the user either grants or explicitly dismisses; clearer than a passive banner.

- Replace any direct `RECORD_AUDIO` assumption with `ActivityResultContracts.RequestPermission` in `HomeScreen`.
- First tap on the mic FAB without permission → **modal `AlertDialog`** explaining why mic access is needed → system permission prompt → on deny, stay on the modal with a "Try again" button.
- If permanently denied (user checked "Don't ask again"), modal swaps "Try again" for "Open system settings" which deep-links to the app's permission screen.
- Settings screen: add "Microphone permission: granted / denied [Re-request]" row as a secondary re-entry path.
- Tests: Compose instrumented test that stubs the permission result with `GrantPermissionRule` (happy path) + a manual test path for the deny flow.

**Deps:** None.

### 5.6 FR-014 privacy surface — **week 10**

**Privacy-policy copy:** Option c — generic AVG/GDPR boilerplate as a starting draft (decided at kickoff). Refine once a stakeholder or legal reviewer weighs in; ship the boilerplate behind a "Laatst bijgewerkt: 2026-04-17" footer so users know it's version-stamped.

- New "Your data" section in Settings:
  - Number of sessions stored · total transcript size · total favorites · total clips cached.
  - "Clear transcripts" button (deletes all `recording_sessions` rows; keeps favorites + clips).
  - "Reset app" button (nuke Room db, re-seed library, back to onboarding).
- Privacy policy rendered from `assets/privacy-policy-{nl,en}.md`. First version drafted from the following AVG boilerplate skeleton:
  1. **Welke data verzamelt SoundSnap?** Locaal: transcripten, favorites, afspeelgeschiedenis. Nooit: ruwe audio, persoonsgegevens, locatie.
  2. **Waar staat de data?** Alleen op dit toestel, in een lokale Room-database. Niks leaves the device unless the user explicitly shares a session export (item 5.3).
  3. **Hoe lang?** Transcripten 90 dagen default-retentie (per blueprint §Privacy). Favorieten + afspeelgeschiedenis onbeperkt tot user ze wist.
  4. **Rechten:** inzage ("Your data" panel), verwijderen ("Clear transcripts" / "Reset app"), dataportabiliteit (JSON export via item 5.3).
  5. **Verwerker:** alleen het toestel. Geen cloud backend. Geen derde partij.
  6. **Contact + klachtrecht:** contactadres + verwijzing naar AP (Autoriteit Persoonsgegevens).
- Copy FR-014 acceptance line verbatim in onboarding + Settings: "Audio is streamed directly to on-device ML Kit STT and never stored."
- Mark the policy draft as "boilerplate — niet door jurist gereviewed" in a yellow banner until item 5.6.1 (legal review) lands in a future sprint.

**Deps:** None.

### 5.7 Kotlin 2.2 deprecation sweep — **1 session, any time**
Per `sprint4-dep-sync-report.md` §3:
- `hiltViewModel` → move import to `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel`.
- `Icons.Filled.VolumeUp` → `Icons.AutoMirrored.Filled.VolumeUp`.
- `Room.fallbackToDestructiveMigration()` → overloaded form with explicit `dropAllTables: Boolean` arg.
- `@param:` targets on the ~5 `@Inject` / `@ApplicationContext` properties flagged by KT-73255.
- `kotlinOptions { jvmTarget = "17" }` → `compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }` across all modules' `build.gradle.kts`.

Zero functional change expected. Green test suite is the success criterion.

## Dependency graph

```
5.0 git init + GitHub repo  ──▶  5.2 Model delivery (needs GitHub Release URL)
                                        ▲
5.1 TFLite scaffolding  ────────────────┘
                                        │
5.3 Session history  ──▶  5.4 Settings wiring (category filters, auto-stop)
                         │
5.5 Permissions ─────────┘
5.6 Privacy
5.7 Kotlin cleanup (parallel, any time)
```

## Sprint 5 Definition-of-Done

- [ ] `TFLiteTextEmbedder` in production path OR documented blocker if model delivery plan isn't viable
- [ ] Session history UI live; auto-stop timer works per blueprint (27-min warning, 30-min prompt)
- [ ] Settings sliders + toggles actually change app behavior
- [ ] Runtime permission flow doesn't crash on denial
- [ ] "Your data" privacy panel shows real counts + deletes work
- [ ] Zero Kotlin 2.2 deprecation warnings in debug build
- [ ] All Phase-1 FRs marked ✅ in blueprint acceptance table (FR-004 real, FR-009 complete, FR-011 wired, FR-013 robust, FR-014 surfaced)
- [ ] JVM test suite green (est. +20 tests for new surfaces)
- [ ] Instrumented test suite green (est. +3 permission / settings wiring tests)
- [ ] Emulator-verified screenshots per item, aggregated in `sprint5-report.md`

## Decisions made at kickoff (2026-04-17)

| # | Question | Decision | Impact |
|---|---|---|---|
| 1 | Model delivery (5.2) | **Option C — first-launch HTTPS download** to `filesDir/models/`, SHA-256 verified | No Play Store dependency. Requires `ModelDownloader` + progress UI + offline fallback to `HashBucketTextEmbedder`. |
| 1a | Model hosting (5.2 sub) | **GitHub Release primary + HuggingFace Hub mirror** | Primary URL pattern `github.com/<owner>/soundsnap/releases/download/models-v1/...`. Mirror is identical SHA-256 on HuggingFace; `ModelDownloader` tries primary first, falls back on 4xx/5xx. Blocks item 5.2 until 5.0 (git init + GitHub repo) is done. |
| 2 | Permission-denied UX (5.5) | **Option b — modal dialog on first mic-FAB tap** | Blocks flow until explicit grant/dismiss. Clearer than passive banner. Modal also handles "permanently denied" state by swapping the primary button to "Open system settings". |
| 3 | Privacy-policy copy (5.6) | **Option c — generic AVG boilerplate** as starting draft | Skeleton drafted inline in item 5.6 (six numbered sections). Shown behind a "niet door jurist gereviewed" banner; full legal review is a post-Sprint-5 follow-up. |
| 4 | Session export (5.3) | **Option c — JSON + plain-text transcript** | Two share-sheet targets: machine-readable JSON with the full schema, human-readable text with the `isFinal`-segments concatenated. CSV explicitly rejected. |

## No open decisions

All kickoff questions resolved. Action-ready — next session can start with item 5.0 (git init) or pick a non-TFLite item in parallel (5.3 session history or 5.7 Kotlin cleanup are independent).

## Out of scope for Sprint 5

- FR-008 Suggestion Rating (P2, post-Phase-1)
- FR-010 Playback History (P2, post-Phase-1; overlaps with 5.3 session history but blueprint separates them)
- FR-012 Manual Search (P2, post-Phase-1)
- FTS + ANN index (still deferred until library >50 clips)
- AGP 9.0 / Hilt 2.57 migration (Sprint 6)
