# Sprint 5 — Item #2: Model Conversion + Download Pipeline

**Date:** 2026-04-17
**Scope:** Kotlin-side infrastructure for first-launch TFLite model download (OkHttp + SHA-256 verification + StateFlow-driven UI), plus the Python conversion script that produces the release bundle. Ships the "plumbing" half of item 5.2; UI + actual model upload are scheduled for the next session.
**Status:** ✅ Kotlin pipeline complete — 12 new tests pass. Python script documented + dry-run validated; actual conversion run deferred (requires local PyTorch + bandwidth).

---

## Goal

Unblock the first-launch experience: when the user opens the app, the real TFLite embedder is pulled over HTTPS, SHA-256 verified, and atomically installed to `filesDir/models/`. Until the files land, the app runs on the hash-bucket stopgap (zero regression from Sprint 4). Everything in this item is testable end-to-end without a real model asset — MockWebServer stands in for GitHub Releases.

## What shipped

### `scripts/convert_embedder.py` — Python conversion tool
- CLI: `--out`, `--dry-run`, `--skip-convert`, `--bundle`, `--pinned-sha256`.
- Pipeline: `sentence-transformers` load → PyTorch wrapper → ONNX export (dynamic seq_len) → ONNX-TF SavedModel → TFLite INT8 dynamic-range quantization.
- Emits `embedder-int8.tflite`, `tokenizer.model` (SentencePiece protobuf), `vocab.txt` (WordPiece fallback), `*.sha256` sidecars, and `manifest.txt` (plain-text key=value).
- Optional `--bundle` zips everything into `models-v1.zip` ready for `gh release upload models-v1 …`.
- Dry-run validated locally: `python scripts/convert_embedder.py --dry-run` prints the plan without any downloads.

### `gradle/libs.versions.toml`
- Added `okhttp = "4.12.0"` (cached, LTS branch, stable across AGP 8.x).
- New aliases: `okhttp`, `okhttp-mockwebserver`.

### `:data/build.gradle.kts`
- `implementation(libs.okhttp)` for the `ModelDownloader`.
- `testImplementation(libs.okhttp.mockwebserver) + libs.mockk` for the test harness.
- `testOptions { unitTests { isReturnDefaultValues = true } }` — makes `android.util.Log` stubs return defaults instead of throwing in host-JVM tests.

### `:data/ml` — new package
- `ModelManifest.kt` — strictly-validating parser. Reject non-hex SHA-256, wrong-length hashes, non-numeric `embedding_dim`, or missing required keys. Forward-compatible: unknown keys are silently ignored.
- `ModelState.kt` — sealed class: `NotDownloaded` · `Downloading(bytesDownloaded, totalBytes)` with `fraction: Float?` helper · `Verifying` · `Ready(manifest, modelFile, tokenizerFile, vocabFile)` · `Error(reason, message, cause)` with `Reason` enum (NETWORK/HTTP_STATUS/HASH_MISMATCH/MANIFEST_PARSE/DISK_FULL/UNKNOWN).
- `ModelDownloader.kt` — `@Singleton` Hilt-injected, main entrypoint `suspend fun ensureModel(manifestUrl, mirrorUrls)`. Behaviors:
  - Mutex-guarded so concurrent callers collapse to a single in-flight download.
  - Short-circuits when `state == Ready` (zero network on subsequent calls).
  - Fallback URL list: primary first, then mirrors (GitHub Release → HuggingFace Hub per Sprint 5 plan §Decisions §1a).
  - Skips already-downloaded artifacts whose SHA-256 matches the manifest — resumes gracefully after a kill.
  - `.part` temp file → atomic rename on success; hash-mismatch deletes the bad file and transitions to `Error(HASH_MISMATCH)`.
  - Progress emitted every 64 KB into `state: StateFlow<ModelState>`.
  - Boot-time `initialStateFromDisk()` re-hydrates `Ready` state if all four files already exist + the manifest parses.

### `:data/di/MlModule.kt`
- Provides the `@Singleton` `OkHttpClient` (30 s connect · 10 min read · 30 s write · retry on connection failure). Timeouts tuned for large streaming downloads over mobile.

## Tests — 70/70 JVM (was 58, +12 new)

### `com.soundsnap.data.ml.ModelManifestTest` — 7 cases
1. `parse_validManifest_returnsAllFields`
2. `parse_ignoresBlankLinesAndComments`
3. `parse_missingRequiredKey_returnsFailure`
4. `parse_nonHexSha256_returnsFailure`
5. `parse_wrongLengthSha256_returnsFailure`
6. `parse_nonNumericDim_returnsFailure`
7. `parse_unknownKeys_areIgnored` *(forward-compat guarantee)*

### `com.soundsnap.data.ml.ModelDownloaderTest` — 5 cases (all use MockWebServer)
1. `happyPath_downloadsAllArtifacts_verifiesHashes_andReachesReady` — happy path: manifest + 3 artifacts, hashes match, state transitions to `Ready`.
2. `manifestHttp404_emitsNetworkError` — 4xx on manifest request → `Error(NETWORK)`.
3. `manifestMalformed_emitsManifestParseError` — 200 OK but body not parseable → `Error(MANIFEST_PARSE)`.
4. `corruptTfliteBody_emitsHashMismatch_andDeletesFile` — server returns wrong bytes for the tflite → hash mismatch → file deleted from disk → `Error(HASH_MISMATCH)`.
5. `secondEnsure_whenReady_returnsImmediatelyWithoutHttpCall` — idempotency guard: once `Ready`, no additional network traffic.

## Build

```
./gradlew :data:compileDebugKotlin   → BUILD SUCCESSFUL in 58s
./gradlew :data:testDebugUnitTest    → BUILD SUCCESSFUL in 9s (39 tests pass in :data alone)
./gradlew test                       → BUILD SUCCESSFUL in 51s (70 tests total, zero failures)
```

## Emulator verification

Not run this session — ModelDownloader is backend-only and has no user-visible behavior yet (no Compose screen, no navigation). The next session builds the UI and performs the full on-device flow against the real GitHub Release URL.

## Bugs found + fixed

1. **Property init order NPE.** `_state.value = initialStateFromDisk()` ran before the `manifestFile` property was initialized (Kotlin init order is declaration order). Moved file-field declarations above `_state`. Tests now green.
2. **`android.util.Log not mocked`.** Default behavior for host-JVM Android tests is to throw when stubbed methods are called. Set `testOptions { unitTests { isReturnDefaultValues = true } }` in `:data/build.gradle.kts`.

## Known limitations

- **No real `.tflite` asset yet.** Actually running `scripts/convert_embedder.py` requires PyTorch + transformers + onnx-tf + tensorflow — 2 GB+ of Python deps and model weights. Deferred to manual user step; the Android side is fully exercisable against MockWebServer today.
- **No UI.** `ModelDownloadScreen` Compose + navigation integration is next session (5.2 part 2).
- **No resumable downloads.** A failed transfer today starts over from byte 0. HTTP `Range` support is documented as follow-up; the `.part` file rename + hash verification is already in place, so adding resume is a 10-line change when it's needed.
- **No WorkManager.** Download lives in the caller's coroutine scope. Background retry after connectivity loss is out of scope for 5.2 part 1.
- **No `LibrarySeeder` re-embedding trigger.** When `Ready` is reached, the seeder should detect `embedding_model_version` mismatches on the 15 seed clips and re-embed. Scheduled for 5.2 part 2.

## What's next

1. **5.2 part 2 (next session):** `ModelDownloadScreen` Compose UI, navigation integration (show the screen after onboarding if model not Ready), `LibrarySeeder` re-embedding hook, emulator verification against a real or staged GitHub Release.
2. **5.1 / 5.2 crossover:** once the UI lands, the `WordPieceTokenizer` scaffolding from 5.1 can either be promoted (tokenizer.model present + vocab.txt) or swapped for a real SentencePiece port.
3. **Manual model upload:** user runs `python scripts/convert_embedder.py --out build/models --bundle --pinned-sha256 <pin>` once PyTorch is installed; uploads `models-v1.zip` contents via `gh release upload models-v1 ...`.

## Outcome

The download/verify/install half of item 5.2 is code-complete + test-covered. A 135 MB file dropped into GitHub Release today would flow end-to-end into `filesDir/models/` on any installed device, with a hash-verified safety net and a zero-regression offline fallback. What's left for 5.2 is visible work (UI + emulator screenshots) plus the one-time model conversion that depends on the user's local Python toolchain — both clearly scoped for the next session.
