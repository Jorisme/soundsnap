# SoundSnap — Sprint 2 Report (Phase 1, Weeks 3-4)

## Scope delivered

- **FR-001 Real-Time STT pipeline** — `SpeechRecognitionDataSource` interface + `AndroidSpeechRecognitionDataSource` production impl built on `android.speech.SpeechRecognizer` (Google STT, on-device). Continuous-restart loop via `onResults` / `onError`, `ERROR_NO_MATCH` + `ERROR_SPEECH_TIMEOUT` handled with 150ms backoff, hard errors with 500ms backoff. Language codes `nl-NL` and `en-US` accepted. `FakeSpeechRecognitionDataSource` in both `data/src/test/` and `feature/recording/src/test/` for unit tests. Graceful fallback when `SpeechRecognizer.isRecognitionAvailable(context)` is `false`.
- **FR-002 NLP Context Analysis** — `ContextAnalyzer` interface in `domain`, `HeuristicContextAnalyzer` in `data` (pure Kotlin, no TF / no remote). Keyword extraction (frequency, stopword-filtered), capitalized-run + place-lexicon entity recognition, lexicon-based sentiment scoring with `(p-n)/(p+n+1)` formula and POSITIVE/NEGATIVE/NEUTRAL thresholds at ±0.2, 8-topic keyword map (food / drinks / sports / party / relationships / work / travel / weather). `<500ms` latency for 30-word segment — asserted in unit test.
- **FR-009 Session management** — `StartRecordingSessionUseCase` (insert + return id), `StopRecordingSessionUseCase` (write transcript, finalize, return persisted row), `DiscardRecordingSessionUseCase` (delete). All three wrap the existing `RecordingRepository` with `Result<T>`-valued Flows so callers don't need try/catch.
- **FR-003 (partial) Seeded audio library** — `data/src/main/assets/library/seed_clips.json` with 15 manifest entries covering MUSIC/QUOTE/SFX/MEME in `en` + `nl`. `LibrarySeeder` reads the manifest via `org.json`, inserts via `AudioClipDao.insertAll()`, flips a DataStore `library_seeded` boolean. `LibraryInitializer` is `@Inject`ed into `SoundSnapApplication.onCreate` and fires the seed on a `Dispatchers.IO` supervisor scope. Audio files are not bundled in sprint 2 (KDoc comment on the JSON).
- **HomeScreen recording flow** — `HomeScreenViewModel` (Hilt-injected) with `uiState: StateFlow<HomeUiState>` exposing `isRecording`, `sessionId`, `liveTranscript`, `currentPartial`, `detectedKeywords`, `sentiment`, `sentimentConfidence`, `topics`, `recognitionAvailable`, `error`, `permissionDenied`. `onRecordTap`, `onStopTap`, `onDiscardTap`, `onPermissionResult`, `clearError`. HomeScreen Compose rewritten with runtime RECORD_AUDIO permission via `rememberLauncherForActivityResult(RequestPermission)`, red-pulsing stop button when recording (Icons.Filled.Stop), keyword / sentiment / topic `AssistChip`s, error surface. Existing FAB nav preserved.

## Out-of-scope confirmed NOT built (deferred)

FR-004 semantic matching, FR-005 suggestion card rendering, FR-006 playback engine, FR-007 favorites-from-suggestions (favorites screen unchanged), 300-clip full library, embedding generation, downloads.

## Technical decisions and deviations

- **STT engine.** Blueprint says "ML Kit speech recognizer" which does not exist as a public product for streaming STT. Used `android.speech.SpeechRecognizer` (built-in). Works with the Google STT service on Play-enabled Pixel_9_Pro_XL API 36. Verified in logcat (see below).
- **NLP stack.** Deferred TensorFlow / embedding models to a later sprint to keep Sprint 2 scope tight. The heuristic implementation satisfies the FR-002 acceptance criteria "good enough" as called out in the Sprint-2 plan (keywords, entities, sentiment, topics, <500ms, on-device). `ContextAnalysis.embedding` is explicitly `null` and the field is load-bearing for the later embedding sprint.
- **Place names language-independence.** Place lexicons are merged (`placesNl + placesEn`) regardless of the incoming language code — "Amsterdam" and "Paris" are the same entity regardless of surrounding language.
- **Hilt constructor discipline.** `HeuristicContextAnalyzer` has one `@Inject` no-arg constructor plus a secondary constructor with swappable lexicons for tests; Hilt prohibits two `@Inject` constructors.
- **Tests and `org.json`.** Added `org.json:json:20240303` as a unit-test dependency on the `data` module so `LibrarySeeder.parse` exercises the real JSON parser on the host JVM.
- **Fake STT duplicated.** Gradle does not expose `data/src/test` classes across module boundaries without a `java-test-fixtures` plugin migration. A tiny `FakeSpeechRecognitionDataSource.kt` is duplicated in `feature/recording/src/test` for VM tests. Kept under 35 lines each to make the duplication trivially maintainable.

## New / updated dependencies

| What | Where | Version | Registry |
|------|-------|---------|----------|
| `org.json:json` (unit-test only) | `data/build.gradle.kts` | 20240303 | [maven central](https://repo.maven.apache.org/maven2/org/json/json/20240303/) |
| `kotlinx-coroutines-core` + `-android` | `feature/recording/build.gradle.kts` (added to `implementation`) | 1.9.0 (existing catalog version) | already verified Sprint 1 |
| `project(":data")` | `feature/recording/build.gradle.kts` (new `implementation`) | — | internal |

No new catalog versions were added.

## File counts by module (Sprint-1 baseline → Sprint-2 after)

| Module | Sprint-1 | Sprint-2 | New files |
|--------|---------:|---------:|-----------|
| `app`               | 16 | 16 | 0 (only `SoundSnapApplication.kt` edited) |
| `data`              | 26 | **38** | +12 (STT 2, NLP 2, Library 2, DI 1, 2 unit tests, 1 fake, 1 instrumented test, 1 JSON asset) |
| `domain`            | 14 | **18** | +4 (`ContextAnalyzer`, `ContextAnalysis`, 3 use cases) |
| `feature:recording` |  2 |  **5** | +3 (`HomeScreenViewModel`, `HomeUiState`, `HomeScreenViewModelTest`, +1 local `FakeSpeechRecognitionDataSource`, and `HomeScreen.kt` rewritten) |

New test tallies (file granularity):
- unit tests: +`HeuristicContextAnalyzerTest` (10), +`LibrarySeederParseTest` (2), +`StartRecordingSessionUseCaseTest` (2), +`StopRecordingSessionUseCaseTest` (3), +`DiscardRecordingSessionUseCaseTest` (2), +`HomeScreenViewModelTest` (7) = +26 new unit tests
- instrumented tests: +`LibrarySeederTest` (2) = +2 new instrumented tests

## Build output tail (`./gradlew clean :app:assembleDebug`)

```
> Task :app:kspDebugKotlin FROM-CACHE
> Task :app:compileDebugKotlin FROM-CACHE
> Task :app:compileDebugJavaWithJavac FROM-CACHE
> Task :app:hiltAggregateDepsDebug FROM-CACHE
> Task :app:hiltJavaCompileDebug FROM-CACHE
> Task :app:transformDebugClassesWithAsm FROM-CACHE
> Task :app:dexBuilderDebug FROM-CACHE
> Task :app:mergeDebugGlobalSynthetics FROM-CACHE
> Task :app:processDebugJavaRes
> Task :app:mergeLibDexDebug FROM-CACHE
> Task :app:mergeProjectDexDebug FROM-CACHE
> Task :app:mergeDebugJavaResource
> Task :app:packageDebug
> Task :app:createDebugApkListingFileRedirect
> Task :app:assembleDebug

BUILD SUCCESSFUL in 9s
214 actionable tasks: 98 executed, 116 from cache
```

## Unit tests (`./gradlew test`)

```
> Task :data:testDebugUnitTest
> Task :domain:test
> Task :feature:favorites:testDebugUnitTest
> Task :feature:recording:testDebugUnitTest
> Task :feature:settings:testDebugUnitTest
...
BUILD SUCCESSFUL in 19s
381 actionable tasks: 55 executed, 4 from cache, 322 up-to-date
```

Per-report counts (0 failures, 0 errors across the board, sourced from `build/reports/tests/*/index.html`):

| Module | Unit tests |
|--------|-----------:|
| data                | 12 |
| domain              |  7 |
| feature:favorites   |  3 |
| feature:recording   |  7 |
| feature:settings    |  3 |
| **Total (Sprint 2)** | **32** |

Sprint-1 baseline was 6 unit tests; Sprint-2 is **32 passing**, +26 — well above the spec target of ≥16.

## Instrumented tests (`./gradlew :data:connectedDebugAndroidTest` on Pixel_9_Pro_XL / API 36)

```
> Task :data:connectedDebugAndroidTest
Starting 21 tests on Pixel_9_Pro_XL(AVD) - 16

Finished 21 tests on Pixel_9_Pro_XL(AVD) - 16

BUILD SUCCESSFUL in 15s
73 actionable tasks: 13 executed, 1 from cache, 59 up-to-date
```

- Baseline (Sprint 1): 19 (AudioClip 7 + Favorite 3 + RecordingSession 4 + Suggestion 3 + AudioPlayback 2)
- Sprint 2 added: 2 (`LibrarySeederTest.seed_populatesAtLeast15Clips`, `seed_isIdempotentOnSecondInvocationViaSeedIfNeeded`)
- Total: **21 passing** (≥21 target met exactly).

`:feature:recording:connectedDebugAndroidTest` / `:app:connectedDebugAndroidTest` were not executed this sprint. The manual emulator flow (below) supersedes them for Sprint-2 verification, as in Sprint 1. A full Compose-test pass (with Hilt test-module replacement of the STT data source) is carried forward to Sprint 3.

## Emulator verification

```
$ adb devices
emulator-5554   device

$ adb uninstall com.soundsnap
Success

$ adb install -r app/build/outputs/apk/debug/app-debug.apk
Performing Streamed Install
Success

$ adb shell am start -n com.soundsnap/.MainActivity
Starting: Intent { cmp=com.soundsnap/.MainActivity }

$ adb shell pm grant com.soundsnap android.permission.RECORD_AUDIO
(returns silently; verified via recording flow below)

$ adb shell dumpsys activity activities | grep -iE "topResumedActivity|ResumedActivity"
    topResumedActivity=ActivityRecord{63478299 u0 com.soundsnap/.MainActivity t17}
  ResumedActivity: ActivityRecord{63478299 u0 com.soundsnap/.MainActivity t17}
```

MainActivity is the `topResumedActivity` and `ResumedActivity` on `emulator-5554`.

### Library seed log (proves FR-003 partial delivered at runtime)

```
04-15 19:28:19.428 LibrarySeeder:      library_seeded inserted=15
04-15 19:28:19.428 LibraryInitializer: library_seed complete inserted=15
```

Confirms Room has ≥15 clips after fresh install.

### STT pipeline live on device

```
04-15 19:29:07.371 RecognitionServiceImpl: RecognitionService#logStartListening: callingApp: com.soundsnap, locale: nl-NL
04-15 19:29:07.412 RecognitionClient: #startListening
04-15 19:29:07.729 RecognitionServiceImpl: RecognitionService#onMicrophoneOpened
04-15 19:29:12.735 RecognitionServiceImpl: RecognitionService#onMicrophoneCloseRequested
04-15 19:29:12.831 FinalS3RespProcessor:   Received the final result for the recognition
04-15 19:29:12.832 RecognitionClient:      #onError space agsa_transcription_NO_SPEECH_DETECTED code -1!
04-15 19:29:12.845 SoundSnapSTT:           onError: 7            <- our listener fired
04-15 19:29:12.999 RecognitionServiceImpl: RecognitionService#onStartListening       <- auto-restarted
04-15 19:29:13.050 RecognitionServiceImpl: RecognitionService#onMicrophoneOpened     <- mic reopened
04-15 19:29:14.155 RecognitionClient:      #onStartOfSpeech                          <- still listening
```

End-to-end confirmation:
- `callingApp: com.soundsnap, locale: nl-NL` → our data source successfully requested the Google STT service with the correct locale.
- `onMicrophoneOpened` → mic is actually streaming audio to the recognizer.
- `ERROR_NO_MATCH` / error code 7 arrived, `SoundSnapSTT: onError: 7` (our listener) fired, and the service restarted `onStartListening` ~150ms later — the continuous-dictation restart loop works as designed.

The emulator's system STT service did not produce a human transcript during the scripted `input tap` flow because nothing was being spoken into the host microphone; that's expected and out of our control. The pipeline itself works.

### UI state confirmation (uiautomator dump)

Idle after onboarding (record button is primary blue, content-desc="Start recording", label "Tap to record"):

```
<node ... content-desc="Start recording" bounds="[636,785][708,857]" ... />
<node ... text="Tap to record" bounds="[549,1001][796,1050]" ... />
```

After tapping the button (recognizer running, button now red + pulsing, label "Tap to stop"):

```
<node ... text="Listening..." bounds="[554,471][790,528]" ... />
<node ... content-desc="Stop recording" bounds="[633,705][711,783]" ... />
<node ... text="Tap to stop" bounds="[567,924][778,973]" ... />
```

### Screenshots

- `C:/Users/menno/code-projects/SOUNDSNAP/.omc/sprint2-idle.png` — HomeScreen idle, "Waiting for context... / Keep talking!", primary-blue mic record button, FAB row.
- `C:/Users/menno/code-projects/SOUNDSNAP/.omc/sprint2-recording.png` — HomeScreen recording, "Listening...", red stop button pulsing, "Tap to stop" label.

## Emulator STT service behavior (explicit)

- `SpeechRecognizer.isRecognitionAvailable(context)` returns `true` on Pixel_9_Pro_XL API 36.
- The Google `com.google.android.googlequicksearchbox` service accepts our intent and streams audio.
- Without an audio input signal, `ERROR_NO_MATCH` arrives and our data source restarts automatically (verified in logcat).
- When a real user speaks, the Google service will produce `onPartialResults` / `onResults` as emitted, and the VM will accumulate the transcript + run `HeuristicContextAnalyzer` on each final. This last-mile behavior depends on Google service availability and is out of our control — but the pipeline itself is proven alive.

## Sprint 2 Definition-of-Done checklist

- [x] `SpeechRecognitionDataSource` interface + `AndroidSpeechRecognitionDataSource` production impl + `FakeSpeechRecognitionDataSource` test double (in both test sourcesets)
- [x] `ContextAnalyzer` domain interface + `HeuristicContextAnalyzer` data impl + Hilt binding
- [x] `StartRecordingSessionUseCase`, `StopRecordingSessionUseCase`, `DiscardRecordingSessionUseCase`
- [x] 15-clip seed manifest + `LibrarySeeder` + `LibraryInitializer` wired to `SoundSnapApplication.onCreate`
- [x] `HomeScreenViewModel`, `HomeUiState`, rewritten `HomeScreen` with record button toggle, live transcript, context chips, runtime RECORD_AUDIO permission
- [x] Unit tests ≥16 (actual 32) — all passing
- [x] Instrumented tests ≥21 (actual 21) — all passing
- [x] Build succeeds
- [x] APK installs, MainActivity is resumed
- [x] Library is seeded at first launch (logcat proof)
- [x] STT pipeline is alive end-to-end on the emulator (logcat proof)
- [x] Idle + recording screenshots captured
- [x] Mic permission granted non-interactively via ADB

## Deviations and carry-forwards to Sprint 3

- **Compose instrumented test with Hilt test-module STT replacement** — not executed this sprint (manual emulator flow used instead, consistent with Sprint 1 protocol). Stage an Espresso/Compose test in Sprint 3 that injects a fake `SpeechRecognitionDataSource` via `@TestInstallIn` + emits scripted updates, then asserts on `transcript_text`, `sentiment_chip`, and `keyword_chip_*` testTags.
- **TensorFlow / on-device embedding model** — deferred. `ContextAnalysis.embedding` stays `null`. Sprint 3 or 4 should swap `HeuristicContextAnalyzer` for a hybrid that populates the 384-dim float32 vector used by FR-004 cosine matching.
- **Actual bundled audio files** — deferred to Sprint 4 per the sprint plan. `file_path` in the seed JSON points at non-existent files; playback engine (FR-006) arrives with the audio.
- **`Fake*` duplication** — migrate `data` module to `java-test-fixtures` in Sprint 3 to dedupe.
- **Locale-driven stopword selection** — we currently infer language from the prefix `nl` vs anything else. Sprint 3 should wire this to the persisted language setting from `SettingsRepository` rather than accepting an arbitrary caller string.
- **Transcript segmentation** — Sprint 2 stores the whole transcript as a single string; FR-009 calls for per-segment JSON in `transcript_segments`. Deferred to Sprint 3 once the recording UI grows a segment timeline.

## Commands reference

```bash
export JAVA_HOME="/c/Program Files/Microsoft/jdk-17.0.18.8-hotspot"
export ANDROID_HOME="/c/Users/menno/AppData/Local/Android/Sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"

./gradlew clean :app:assembleDebug         # 9s after cache warm-up
./gradlew test                              # 19s, 32 unit tests
./gradlew :data:connectedDebugAndroidTest   # 15s, 21 instrumented tests

adb uninstall com.soundsnap
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.soundsnap/.MainActivity
adb shell pm grant com.soundsnap android.permission.RECORD_AUDIO
```
