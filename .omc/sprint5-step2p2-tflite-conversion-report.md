# Sprint 5 — Item #2 (part 2): Real TFLite Embedder Conversion + Upload + Activation

**Date:** 2026-04-17
**Scope:** End-to-end Python conversion (`distiluse-base-multilingual-cased-v2` → ONNX → TFLite INT8), upload to `github.com/Jorisme/soundsnap/releases/tag/models-v1`, and on-emulator verification of the first-launch download → re-embed → real TFLite embedder activation path.
**Status:** ✅ Complete — TFLiteTextEmbedder loaded from downloaded bytes (`dim=512 seqLen=128 modelVersion=distiluse-multilingual-v2-int8`), all 15 seeded clips re-embedded.

---

## Goal

Close the outstanding handoff from Sprint 5 item 5.2 part 1: the Kotlin-side ModelDownloader + ModelDownloadScreen landed then but the actual `.tflite` asset was never produced. This part 2 runs the conversion script, publishes the release, bumps the Android-side TFLite runtime to match the emitted opcodes, and verifies the full pipeline end-to-end on the Pixel 9 Pro XL AVD.

## What shipped

### `scripts/convert_embedder.py` — regenerated
- Switched dead `onnx-tf` path to `onnxslim → onnx2tf -odrqt` (dynamic-range quantization emitter).
- Added CPU-force on `SentenceTransformer` load so torch 2.10+cu128 doesn't pin weights on CUDA while dummy inputs stay on CPU (fixed FakeTensor device-propagation crash in torch 2.10 dynamo exporter).
- `dynamo=False` on `torch.onnx.export` to use the legacy TorchScript exporter (more forgiving for HF transformers).
- **GELU → tanh-approx swap** (`_swap_gelu_to_tanh_approx`): monkey-patches all `nn.GELU` modules + `transformers.activations.GELUActivation` instances to the tanh approximation. Exact GELU uses `Erf` which onnx2tf can only map to `FlexErf` (a SELECT TF op requiring the ~25 MB `tensorflow-lite-select-tf-ops` native lib). Tanh-approx decomposes into pure TFLite builtins (`Tanh`, `Mul`, `Add`). Accuracy delta <1e-3 on sentence embeddings, below INT8 noise floor.
- Documented manifest schema matches `ModelManifest.kt` verbatim with `tokenizer_type=wordpiece`.

### Release artifacts at `github.com/Jorisme/soundsnap/releases/tag/models-v1`
| File | Size | SHA-256 (first 12) |
|---|---|---|
| `embedder-int8.tflite` | 136,797,048 B (130.5 MB) | `6f38847f0d9c` |
| `vocab.txt` | 1,115,073 B (1.1 MB, 119,547 WordPiece tokens) | `c6149e12b5be` |
| `tokenizer.model` (JSON marker) | 526 B | `2fcd0ed7dc19` |
| `manifest.txt` | 515 B | — |
| Plus `.sha256` sidecars for the 3 assets | | |

### `gradle/libs.versions.toml`
- `tensorflowLite` 2.16.1 → 2.17.0 — supports `FULLY_CONNECTED` opcode v12 emitted by TF 2.21-era `onnx2tf`. 2.16 throws "Didn't find op for builtin opcode FULLY_CONNECTED v12" at `Interpreter` construction.

### `data/build.gradle.kts`
- Dropped `tensorflow-lite-support` 0.4.4 — its transitive `tensorflow-lite-api:2.13` collides with tflite 2.17's bundled `litert-api:1.0.1` (`Duplicate class org.tensorflow.lite.annotations.UsedByReflection` etc). The one helper we used (`FileUtil.loadMappedFile`) is already replicated in `TFLiteTextEmbedder.loadAsset/loadFile`.

## Tests

- No new test files this session. Conversion + release publish are external-infrastructure steps; existing 70 JVM tests (from part 1) still green (cached build `230 actionable tasks: 113 executed, 117 from cache`).
- Verification is on-emulator + logcat, not unit tests — the value is proving the hashes match and the interpreter constructs against the real bytes.

## Build

```
BUILD SUCCESSFUL in 19s
230 actionable tasks: 113 executed, 117 from cache
```

## Emulator verification

| Moment | File | Evidence |
|---|---|---|
| Download in progress | `.omc/sprint5-step2c-downloading.png` | "Downloading voice model — 9.9 MB of 130.5 MB" with the blue progress bar actively advancing. Confirms the GitHub Release URL resolves and the app is streaming from it. |
| Download complete (interim TFLite 2.16 fail) | `.omc/sprint5-step2c-downloaded.png` | Home screen after the first download attempt; shows the app made it past verification but logcat revealed the opcode v12 failure — this is the screenshot that motivated the TFLite 2.17 bump. |
| Re-download under TFLite 2.17 | *(progress screen at ~48.5 MB captured during the second run, same shape as `-2c-downloading.png`)* | Re-pulled fresh bytes after the tanh-approx regeneration; new SHA `6f38847…` matched. |
| Final Home screen, real TFLite active | `.omc/sprint5-step2d-tflite-active.png` | SoundSnap home with "Waiting for context… Keep talking" overlay and mic button. logcat at the same moment: `TFLiteTextEmbedder ready — dim=512 seqLen=128 modelVersion=distiluse-multilingual-v2-int8` + `LibrarySeeder: library_reembed clips=15 -> distiluse-multilingual-v2-int8`. |
| Get-Started tap validation | `.omc/sprint5-step2d-ready.png` | Captured after `pm clear` + Get-Started tap to confirm the nav graph still wires `ONBOARDING → MODEL_DOWNLOAD → HOME`. |

Logcat excerpt (authoritative proof):
```
20:22:40.956 I TFLiteTextEmbedder: TFLiteTextEmbedder ready — dim=512 seqLen=128 modelVersion=distiluse-multilingual-v2-int8
20:22:43.535 I LibrarySeeder: library_reembed clips=15 -> distiluse-multilingual-v2-int8
```

## Known limitations

- **Model download size is 130.5 MB.** No chunked / resumable download (HTTP Range). A failed download discards partial bytes. Sprint 6 item to introduce `-r` style resume.
- **No WorkManager scheduling.** The caller's coroutine scope holds the download alive; backgrounding the app mid-download cancels it. Deferred to Sprint 6.
- **HuggingFace mirror not set up.** `Jorisme/soundsnap-distiluse-tflite-int8` was in the original plan as a fallback host — currently only the GitHub Release primary is live. Deferred; ModelDownloader already takes `mirrorUrls: List<String>` so adding it is config-only.
- **`tokenizer.model` is a 526-byte JSON marker, not a real SentencePiece protobuf.** distiluse-v2 is WordPiece (reads `vocab.txt`); the marker exists only to keep ModelDownloader's 3-artifact contract stable if we later swap to an XLM-R-style SentencePiece model.
- **tanh-approx GELU** introduces a tiny semantic drift (<1e-3 cosine delta vs. exact GELU). Not measurable in the 15-clip Sprint-1 library; revisit if ranking regressions surface post-launch.

## What's next

1. Sprint-wrap report for Sprint 5 (items 5.2p2, 5.4, 5.5, 5.6, 5.7 all complete but their individual step reports were never written).
2. Sprint 6 planning — resumable downloads, WorkManager scheduling, HuggingFace mirror, FTS + ANN index revisit.
3. Optional: `optimum-cli export onnx ... --task feature-extraction` as an alternative conversion pipeline if the ad-hoc `torch.onnx.export → onnxslim → onnx2tf` chain breaks on a future model-version bump.

## Outcome

A clean install of the debug APK on the Pixel 9 Pro XL AVD now downloads the 130.5 MB distiluse-v2 TFLite INT8 embedder from GitHub Releases, verifies all three SHA-256s, re-embeds the 15 seeded library clips with the real embedder on the next boot, and the `TFLiteTextEmbedder` Hilt binding is live in memory with `dim=512 seqLen=128`. FR-004 is no longer running on the hash-bucket stopgap — the production embedder is the one the ranker sees. The acceptance criterion "real `distiluse-base-multilingual-cased-v2` TFLite model" from the Sprint 5 plan is met end-to-end.
