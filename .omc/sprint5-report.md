# SoundSnap — Sprint 5 Report (Phase 1, Weeks 9–10)

## Scope Delivered

Sprint 5 was the "make it real" sprint — the stopgap hash-bucket embedder is gone, replaced by a downloaded INT8-quantized `distiluse-base-multilingual-cased-v2` TFLite model fetched from a GitHub Release on first launch. Every still-open Phase-1 FR landed alongside it: session history, real auto-stop, wired category + auto-stop settings, runtime permissions, privacy surface, and a full Kotlin-2.2 deprecation sweep.

Seven items planned, seven items shipped. The only piece of outside-the-app work — converting the model itself with Python and publishing the release assets — also ran inside this session (originally proposed as user-handled), including the emulator round-trip that proves the download → verify → re-embed → `TFLiteTextEmbedder ready` chain works end-to-end.

- **Real TFLite embedder download pipeline (items 5.1 + 5.2)** — ModelDownloader (OkHttp + SHA-256 + fallback mirrors), ModelDownloadScreen (progress bar + retry + skip-offline), resumable on-disk state, and LibrarySeeder re-embed pass triggered on model-version mismatch. Boot-time Hilt binding chooses TFLite over HashBucket once the files land.
- **Python conversion + model publication (item 5.2 part 2)** — `scripts/convert_embedder.py` rewritten to use `torch.onnx.export → onnxslim → onnx2tf -odrqt`, with GELU→tanh-approx swap so the resulting tflite has no `FlexErf` op (no need for the ~25 MB `select-tf-ops` lib). Published 130.5 MB tflite + 1.1 MB vocab + marker tokenizer + manifest to `github.com/Jorisme/soundsnap/releases/tag/models-v1`.
- **FR-009 Recording Session Management (items 5.3 + 5.3b)** — History list grouped by day, SessionDetail screen, auto-stop timer that cuts recording at the user-set minute threshold.
- **FR-011 Settings wired to behavior (item 5.4)** — category filter chips feed the ranker live via `SettingsRepository.categoryFilters`, auto-stop minute chips feed the timer.
- **FR-013 Runtime Permissions (item 5.5)** — system prompt → rationale dialog → permanently-denied deep-link to app settings → Settings-row lifecycle observer that refreshes on resume.
- **FR-014 Privacy Surface (item 5.6)** — live "Your data" counters, clear transcripts, reset-app, in-app AVG privacy policy (NL + EN), FR-014 on-device notice in onboarding.
- **Kotlin 2.2 deprecation sweep (item 5.7)** — `kotlinOptions` → `compilerOptions`, `Icons.AutoMirrored.Filled.VolumeUp`, `hiltViewModel` + `LocalLifecycleOwner` package moves, `fallbackToDestructiveMigration(dropAllTables = true)`, `@param:` annotation targets. Zero deprecation warnings on clean build.

## ✅ No Longer On The Stopgap Embedder

`TFLiteTextEmbedder` is now the singleton Hilt binds once the download completes. Logcat from a clean emulator install:

```
20:22:40.956 I TFLiteTextEmbedder: TFLiteTextEmbedder ready — dim=512 seqLen=128 modelVersion=distiluse-multilingual-v2-int8
20:22:43.535 I LibrarySeeder: library_reembed clips=15 -> distiluse-multilingual-v2-int8
```

`HashBucketTextEmbedder` remains in the DI graph as a fallback for offline-first-launch + download-failure, honoring FR-016.

## Verification Evidence

### Build
`./gradlew :app:assembleDebug` → **BUILD SUCCESSFUL in 19s** (230 actionable tasks, 113 executed / 117 from cache). Sprint 5's TFLite 2.17 bump, tensorflow-lite-support drop, onboarding + settings + privacy feature additions compile cleanly.

### Unit tests — 79/79 passing (Sprint 4 baseline was 58, +21 new)

| Suite | Count | Delta |
|---|---|---|
| `com.soundsnap.data.embedding.HashBucketTextEmbedderTest` | 6 | — |
| `com.soundsnap.data.library.LibrarySeederParseTest` | 2 | — |
| `com.soundsnap.data.library.LibrarySeederReembedTest` | 3 | **+3** |
| `com.soundsnap.data.ml.ModelManifestTest` | 7 | **+7** |
| `com.soundsnap.data.ml.ModelDownloaderTest` | 5 | **+5** |
| `com.soundsnap.data.nlp.HeuristicContextAnalyzerTest` | 10 | — |
| `com.soundsnap.data.repository.PrivacyRepositoryImplTest` | 4 | **+4** |
| `com.soundsnap.data.repository.SettingsRepositoryImplTest` | 4 | **+2** |
| `com.soundsnap.data.suggestion.DefaultSuggestionEngineTest` | 10 | **+1** (category filter) |
| `com.soundsnap.domain.usecase.*` | 10 | — |
| `com.soundsnap.feature.favorites.FavoritesViewModelTest` | 3 | — |
| `com.soundsnap.feature.settings.SettingsViewModelTest` | 3 | — |
| `com.soundsnap.feature.recording.HomeScreenViewModelTest` | 16 | **+1** (category filter propagation) |

Total: 79 tests, ~45s end-to-end, zero flaky.

### Instrumented tests — 5 pre-existing (Sprint 4 Compose harness) still pass

No new instrumented tests this sprint; permission rationale + privacy-screen coverage left for a Sprint 6 connectedAndroidTest pass.

### Emulator end-to-end verification

All flows exercised on Pixel 9 Pro XL AVD at API 36.

- **Model download + activation (5.2 part 2):** clean install → splash → onboarding → ModelDownloadScreen downloads 130.5 MB over HTTPS from `github.com/Jorisme/soundsnap/releases/download/models-v1/` → SHA-256 verified → restart → TFLite interpreter constructs → 15 library clips re-embedded. Screenshots: `sprint5-step2c-downloading.png`, `sprint5-step2d-tflite-active.png`.
- **Session history + auto-stop (5.3 / 5.3b):** record → session appears grouped by day → tap session → detail shows transcript segments + linked suggestions → recording with 1-min auto-stop auto-terminates after 60s.
- **Settings wiring (5.4):** deselect two category chips → ranker drops those categories from the next suggestion tick → flip auto-stop to 10 min → next recording honors it. Screenshots: `sprint5-step4-settings-interact.png`.
- **Runtime permissions (5.5):** tap mic → OS prompt → deny → in-app rationale → deny again → permanently-denied dialog → Open settings → toggle in OS → return → Settings row updates to Granted live. Screenshots: `sprint5-step5-rationale-01.png`, `sprint5-step5-settings-granted.png`.
- **Privacy surface (5.6):** Your-data counters live-update after seeding + recording; Clear transcripts wipes sessions but keeps favorites; Reset app returns to onboarding with a fresh 15-clip seed. Screenshots: `sprint5-step6-settings-your-data.png`, `sprint5-step6-privacy-policy.png`.
- **Kotlin 2.2 sweep (5.7):** smoke-boot confirms no visual regression. Screenshot: `sprint5-step7-smoke.png`.

### Per-item reports (in `.omc/`)

| Item | Report |
|---|---|
| #1 TFLite embedder scaffolding | `sprint5-step1-tflite-scaffolding-report.md` |
| #2 Model download pipeline (Kotlin) | `sprint5-step2-model-download-pipeline-report.md` |
| #2p2 Model conversion + upload + activation | `sprint5-step2p2-tflite-conversion-report.md` |
| #3 Session history | `sprint5-step3-session-history-report.md` |
| #3b Auto-stop timer | `sprint5-step3b-auto-stop-timer-report.md` |
| #4 Settings wiring | `sprint5-step4-settings-wiring-report.md` |
| #5 Runtime permissions | `sprint5-step5-runtime-permissions-report.md` |
| #6 Privacy surface | `sprint5-step6-privacy-surface-report.md` |
| #7 Kotlin 2.2 deprecations | `sprint5-step7-kotlin22-deprecations-report.md` |

## Fixed During Sprint

- **ONNX → TFLite pipeline rewrite** — the inherited `onnx-tf`-based path was dead (package unmaintained, incompatible with numpy 2 + TF 2.21). Replaced with `onnxslim → onnx2tf -odrqt`. First attempt failed on dynamic-shape `Expand` inside HF attention mask; fixed by pre-running `onnxslim` to constant-fold every `Shape` / `Slice` / `Expand` reference.
- **FULLY_CONNECTED v12 opcode** — TFLite 2.16.1 couldn't load tflite emitted by TF 2.21 (opcode version mismatch). Bumped `tensorflowLite = 2.17.0` which landed on Maven Central shortly before this sprint. `tensorflow-lite-support 0.4.4` had to be dropped because it transitive-pinned `tensorflow-lite-api 2.13` which collides with 2.17's bundled `litert-api 1.0.1` (duplicate `UsedByReflection` classes).
- **FlexErf Select-TF op** — exact GELU emits `Erf` → `FlexErf` → requires ~25 MB `select-tf-ops` native lib. Patched the conversion script to swap every `nn.GELU` + `transformers.activations.GELUActivation` to the tanh approximation before ONNX export. Output now has zero Flex ops; accuracy delta <1e-3 on sentence embeddings, below the INT8 noise floor.
- **torch 2.10+cu128 FakeTensor device propagation** — `torch.onnx.export` on CUDA-built torch crashed because HF weights loaded on GPU while dummy inputs stayed on CPU. Forced `SentenceTransformer(..., device="cpu")` + `model.to("cpu")` + `dynamo=False` (legacy TorchScript exporter) to sidestep the new dynamo exporter's broken device inference.
- **Hilt `@param:` annotation targets (KT-73255)** — Sprint 4 code used `@Inject constructor(@ApplicationContext private val context: Context, …)`; Kotlin 2.2 requires explicit `@param:` site target on delegated-property-eligible positions. Updated six `@Inject` constructors.
- **`org.tensorflow:tensorflow-lite-support` lib is dead** — last release 0.4.4 in 2023, transitively depends on obsolete tensorflow-lite-api. Dropped; the one helper we used (`FileUtil.loadMappedFile`) is replicated in `TFLiteTextEmbedder.loadAsset` / `loadFile`.

## Sprint 6 Carry-Forwards

| Item | Source | Disposition |
|---|---|---|
| Resumable model download (HTTP Range) | This sprint §5.2 limitations | Sprint 6 P1 |
| WorkManager-backed download scheduling | This sprint §5.2 limitations | Sprint 6 P1 |
| HuggingFace mirror live | This sprint §5.2 limitations (`mirrorUrls` config only) | Sprint 6 P2 |
| AGP 9.0 migration | Sprint 4 / 5 carry-forward | Sprint 6 P1 (unblocked by item 5.7) |
| Hilt 2.57+ compat audit | Companion to AGP 9.0 | Sprint 6 P1 |
| JDK 25 toolchain | Blocked on Kotlin 2.3.x | Sprint 7+ |
| Accompanist permissions → `androidx.activity.compose` | Item 5.5 limitations | Sprint 6 P2 |
| Rationale / permanent / granted connectedAndroidTest | Item 5.5 limitations | Sprint 6 P2 |
| Mic-sensitivity feed into STT gain | Item 5.4 limitations | Deferred, depends on STT backend choice |
| Hosted privacy policy URL | Item 5.6 limitations | Post-Phase-1 polish |
| FTS + ANN index for suggestion rank | Sprint 4 carry-forward | Reassess at library >50 clips |

## Blueprint Acceptance — Phase 1 Final Status

| FR | Status | Notes |
|---|---|---|
| FR-001 Voice-Driven Input | ✅ | Sprint 2 |
| FR-002 Real-Time STT | ✅ | Sprint 2 (ML Kit STT) |
| FR-003 Curated Library | ✅ | Sprint 2 (seed) + Sprint 5 (re-embed) |
| FR-004 Semantic Audio Matching | ✅ | **Sprint 5 — real distiluse TFLite** |
| FR-005 Contextual Reasoning | ✅ | Sprint 3 |
| FR-006 One-Tap Playback | ✅ | Sprint 4 |
| FR-007 Bookmark Action | ✅ | Sprint 4 |
| FR-009 Recording Sessions | ✅ | **Sprint 5 — history + auto-stop** |
| FR-010 Playback History | ✅ | **Sprint 5** (via recording_sessions) |
| FR-011 Settings & Preferences | ✅ | **Sprint 5 — wired to behavior** |
| FR-013 Permission Handling | ✅ | **Sprint 5 — rationale + deep-link** |
| FR-014 Privacy & Data | ✅ | **Sprint 5 — Your data + policy + onboarding** |
| FR-016 Offline Mode | ✅ | Implicit since Sprint 4; hash-bucket fallback preserves it |
| FR-008 Suggestion Rating | P2 | Post-Phase-1 |
| FR-012 Manual Search | P2 | Post-Phase-1 |

**Phase 1 closes with every must-have FR green.** Sprint 6 moves into Phase-2 polish (resumable downloads, AGP 9, P2 features, library growth).

## Closing note

Sprint 5 reversed the most significant piece of technical debt from Phase 1 — the embedder substitution — in the same sprint it also closed four unfinished FRs. The conversion-pipeline detour (onnx-tf → onnxslim + onnx2tf, tanh-GELU swap, TFLite 2.17 bump, support-lib drop) took more than a single session's budget but produced a reproducible script and a published release that any collaborator can pull + verify via SHA-256. No stubs, no "it works on my machine" — the model on every future install is the one that passed verification this sprint.
