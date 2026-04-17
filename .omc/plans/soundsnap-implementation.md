# SoundSnap v1.0 — Implementation Plan

**Source blueprint:** `C:/Users/menno/code-projects/SOUNDSNAP/SOUNDSNAP.md` (4958 lines)
**Plan version:** 1.0 (ralplan direct)
**Target:** Android (minSdk 26, targetSdk 36), Kotlin + Jetpack Compose, Clean Architecture + feature modules
**Canonical build command:** `./gradlew :app:assembleFullDebug` (flavor-aware; bare `assembleDebug` fails on flavored projects per ~/.claude/CLAUDE.md)

---

## 1. Executive Summary

SoundSnap is a greenfield Android app: a real-time, on-device AI soundboard that listens to conversations via ML Kit STT, runs NLP context extraction, performs hybrid tag+semantic matching against a 300–500 clip library, and surfaces one-tap-playable suggestion cards. Delivery is four phases, **22 calendar weeks** total:

| Phase | Duration | Focus | Exit Gate |
|-------|----------|-------|-----------|
| Phase 0 (Scaffolding) | 1 week | Module graph, toolchain, CI skeleton | `./gradlew :app:assembleFullDebug` succeeds on empty shell |
| Phase 1 (Foundation & Core Loop) | 8 weeks | STT, NLP, Room+300 clips, semantic matching, Home/Favorites/Settings/Onboarding | Full core loop verified on Pixel 6a emulator; coverage ≥70% |
| Phase 2 (Intelligence & Polish) | 6 weeks | Multi-turn context, SearchScreen, WCAG 2.2 AA, crash recovery, perf tuning | p90 latencies met; memory <200 MB; WCAG ready-for-audit |
| Phase 3 (Dutch Market & Compliance) | 4 weeks | Professional NL translation, 100+ Dutch clips, GDPR/AVG, WCAG audit, Dutch Play Store listing | Auditor sign-off + legal DPIA completion |
| Phase 4 (Launch Readiness) | 4 weeks | CI/CD, perf profiling, 8-hr battery, feature flags, phased rollout, monitoring | Production AAB on 5→25→100% Play Console track |

**Team assumptions:** 1 Android Lead (FT), 1 ML Engineer (FT in P1+P2, half P3+P4), 1 UX/Designer (FT P1+P2, consult P3+P4), 1 QA (FT P2+), 1 Product (FT), 1 Localization + legal procurement (consult P3). No iOS, no backend team in scope.

**Top 5 risks (from §22 + toolchain review):**
1. **Blueprint pins fictional/unstable versions** (AGP 9.1.0, Kotlin 2.3.20, KSP 2.3.6-1.0.20, Compose BOM 2026.03.00, Room 2.8.4, Hilt 2.56, ML Kit speech-recognition 16.6.0). These MUST be verified on Google Maven / Maven Central before Phase 0 commits. See §2.3 Version Risk Register.
2. **ML Kit on-device speech-recognition Dutch support** — confirm Dutch model pack availability and on-device inference feasibility on API 26 baseline (R-001, R-011).
3. **Battery drain >15 %/hr** under 8-hr recording on mid-tier device (R-003, R-013).
4. **Suggestion quality / adoption <50 %** killing product-market fit (R-002, R-008).
5. **GDPR/AVG + Cookiewet compliance** failing pre-launch review (R-012) — legal track must run parallel to engineering in P3.

---

## 2. Prerequisites & Environment Setup

### 2.1 Machine toolchain (per developer + CI)

| Tool | Target version (blueprint) | Verification required |
|------|----------------------------|-----------------------|
| JDK | 21 (LTS) — Temurin or Amazon Corretto | Verify `java -version` ≥ 21; CI sets `actions/setup-java@v4` with `java-version: 21`, `distribution: temurin` |
| Android Studio | Narwhal (2025.3) or newer with AGP 9 compatibility | Verify `File > Project Structure > Project SDK` ≥ Android 15 (API 36) |
| Android SDK Platform | 36 (compileSdk), 26 (minSdk), 34/35/36 emulator images | `sdkmanager --list_installed` |
| Gradle | 9.3.1 (wrapper) | `./gradlew --version` exact match |
| AGP | **9.1.0 (blueprint — VERIFY)** | `curl -s https://dl.google.com/android/maven2/com/android/tools/build/gradle/maven-metadata.xml` — if 9.1.0 absent, fall back to latest published 9.x; document in commit. Per ~/.claude/CLAUDE.md: "AGP 9.0+ introduced built-in Kotlin support — `kotlin-android` plugin is gone, `kotlinOptions` moved to `compilerOptions`." Blueprint §12.2 still uses `kotlinOptions`; this **WILL break** on AGP 9 and must be rewritten to `compilerOptions` |
| Kotlin | **2.3.20 (blueprint — VERIFY)** | `curl -s https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-gradle-plugin/maven-metadata.xml`. At time of blueprint writing (2026-Q1), Kotlin 2.3.x may not yet be published. Fallback: latest stable 2.2.x. Record resolved version in `gradle/libs.versions.toml` commit message |
| KSP | **2.3.6-1.0.20 (blueprint — VERIFY)** | KSP version must align with Kotlin version (per ~/.claude/CLAUDE.md). Use KSP2 (mandatory for Kotlin 2.2+). If Kotlin is downgraded, downgrade KSP in lockstep |
| Hilt | 2.56 | Published on Maven Central; verify via `https://repo.maven.apache.org/maven2/com/google/dagger/hilt-android/`. Note: blueprint uses plugin id `com.google.hilt.android` which is not canonical — the correct id is `com.google.dagger.hilt.android`. Fix in Phase 0 |
| Room | 2.8.4 (VERIFY on Google Maven) | Required for KSP2 support; if 2.8.4 absent use latest 2.7.x and pin |
| Compose BOM | 2026.03.00 (VERIFY) | Future-dated; fall back to latest published BOM and document |
| Firebase BOM | 34.12.0 (VERIFY) | Register on Firebase Console: two projects (soundsnap-dev, soundsnap-prod) with Crashlytics, Analytics, Remote Config enabled |
| ML Kit speech-recognition | 16.6.0 (VERIFY on Google Maven) | Critical: confirm artifact exists AND that Dutch (nl-NL) model packs are downloadable on-device. If not available, prototype an `android.speech.SpeechRecognizer` (system STT) fallback in Phase 1 week 1 before committing the design |
| ktlint | 12.1.2 (Spotless plugin) | Pinned |
| Detekt | 1.23.8 | Pinned |

### 2.2 One-time project setup (pre-Phase 0)

| Task | Owner | Deliverable |
|------|-------|-------------|
| Register `com.soundsnap.app` application ID with Play Console (closed testing slot) | Product | App record + internal track reservation |
| Create Firebase projects `soundsnap-dev`, `soundsnap-prod` | Android Lead | `google-services-dev.json`, `google-services-prod.json` stored in GitHub Secrets; matching debug SHA-1 registered |
| Generate release keystore (2048-bit RSA, validity 25 yrs) | Android Lead | `keystore.jks` stored in 1Password; GitHub Actions reads from `KEYSTORE_FILE` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD` env secrets (matches §12.2) |
| Create GitHub repo `soundsnap/android`, enable branch protection on `main` | Android Lead | `main` requires 1 approval + passing CI |
| Provision translation vendor (nl-NL certified native speaker) | Product + Localization | Contract signed, NDA in place. Budget €3k (§1 risk mitigation 5) |
| Procure Dutch cultural advisor for clip curation sign-off | Content Lead | Statement-of-work with 100+ clip review target |
| Retain Dutch data-protection counsel for DPIA (pre-Phase 3) | Legal | DPA template, privacy-policy drafting SoW |

### 2.3 Version Risk Register (MUST verify before Phase 0 pin)

Per ~/.claude/CLAUDE.md: "NEVER use fictional or future library versions … Always verify dependency versions exist on Maven Central / Google Maven … before adding them."

| Dependency | Blueprint version | Registry URL to check | Fallback if fictional |
|------------|-------------------|-----------------------|----------------------|
| AGP | 9.1.0 | https://maven.google.com/web/index.html?q=gradle | Latest published 9.x or 8.9.x |
| Kotlin | 2.3.20 | https://central.sonatype.com/artifact/org.jetbrains.kotlin/kotlin-stdlib | Latest stable 2.2.x |
| KSP | 2.3.6-1.0.20 | https://github.com/google/ksp/releases | Kotlin-aligned 2.2.x-KSP2 |
| Compose BOM | 2026.03.00 | https://developer.android.com/jetpack/compose/bom/bom-mapping | Latest published BOM (2025.xx.xx) |
| Material3 | 1.4.0 | Google Maven | 1.3.x fallback |
| Room | 2.8.4 | Google Maven | 2.7.x fallback |
| Hilt | 2.56 | Maven Central | 2.52 fallback |
| navigation-compose | 2.9.7 | Google Maven | 2.8.x fallback |
| DataStore | 1.2.1 | Google Maven | 1.1.x fallback |
| ML Kit speech-recognition | 16.6.0 | Google Maven | `com.google.mlkit:speech-recognition:latest` OR system `android.speech.SpeechRecognizer` |
| Firebase BOM | 34.12.0 | Firebase release notes | Latest published |
| WorkManager | 2.11.2 | Google Maven | 2.10.x |
| Retrofit | 3.0.0 | Maven Central | 2.11.x (note API differences) |
| OkHttp | 5.3.0 | Maven Central | 4.12.x |
| Coil3 | 3.4.0 | Maven Central | 3.x latest |
| Robolectric | 4.16.1 | Maven Central | **DO NOT USE for DAO / Android-framework tests on JDK 25** — put those tests in `androidTest/` (per ~/.claude/CLAUDE.md). Use Robolectric only for pure-JVM tests with JDK 21 runner pinned |
| axe-android (accessibility scanner per blueprint §3106) | **UNPINNED in blueprint — verify latest GitHub release in P0** | https://github.com/dequelabs/axe-android/releases | If no maintained release, fall back to Espresso `AccessibilityChecks` + Google accessibility-test-framework. Record resolved version in `docs/dependency-verification.md`. Phase 0 verification item; owner: Android Lead. Decision must be made before P2-04 starts |

**Output of this step:** `docs/dependency-verification.md` recording each resolved version + registry URL + date-of-check. This file is committed in Phase 0 and consumed by Critic review.

---

## 3. Phase 0: Project Scaffolding (Week 0 — 3–5 days)

**Goal:** produce an empty-shell multi-module Android project that builds, passes lint, and boots a `Hello SoundSnap` Composable on an emulator. No features yet.

### 3.1 Task P0-01 — Initialize Gradle project (1 day)

- **Deliverables:**
  - `settings.gradle.kts` with `rootProject.name = "SoundSnap"` and included modules (see 3.3).
  - `gradle/libs.versions.toml` generated from §2.3 resolved versions (not blueprint §12.3 verbatim).
  - `gradle/wrapper/gradle-wrapper.properties` pointing to Gradle 9.3.1 distribution. **Wrapper jar regenerated via `gradle wrapper --gradle-version 9.3.1`** (never write placeholder per ~/.claude/CLAUDE.md).
  - `build.gradle.kts` (root) with plugin management + `allprojects{}` repos.
  - `.gitignore` (JetBrains template + `local.properties`, `*.jks`, `google-services*.json`).
- **Acceptance:** `./gradlew help` succeeds; `./gradlew projects` lists every module in 3.3.
- **Verification:** CI job `build-empty` runs `./gradlew help --no-daemon` green.
- **Effort:** 0.5 person-day.

### 3.2 Task P0-02 — Define convention plugin `buildSrc` (0.5 day)

- **Deliverables:**
  - `buildSrc/build.gradle.kts` publishes Kotlin convention plugin.
  - `buildSrc/src/main/kotlin/soundsnap.android.library.gradle.kts` enforcing:
    - `compileSdk = 36`, `minSdk = 26`, JVM target 21.
    - **Uses `compilerOptions { jvmTarget = JvmTarget.JVM_21 }`**, NOT `kotlinOptions` (AGP 9 compatibility per ~/.claude/CLAUDE.md).
    - No `kotlin-android` plugin; AGP 9 provides Kotlin via `alias(libs.plugins.android.application)` + `alias(libs.plugins.kotlin.android)`.
  - `buildSrc/src/main/kotlin/soundsnap.android.compose.gradle.kts` toggling `buildFeatures.compose = true` + `compilerOptions.freeCompilerArgs += "-Xjvm-default=all"`.
- **Acceptance:** Applying convention plugin to a stub library module and running `./gradlew :core:common:assembleDebug` produces a valid AAR.
- **Effort:** 1 person-day.

### 3.3 Task P0-03 — Scaffold module graph (1 day)

Module structure (exactly per blueprint §6.2):

```
:app
:core:common               (pure-JVM utilities; no Android deps)
:core:ui                   (Compose theme, design tokens, reusable widgets)
:core:network              (Retrofit/OkHttp; only consumed by :data)
:core:observability        (Timber + Crashlytics wrapper)
:domain                    (entities, use cases, repository interfaces; no Android deps)
:data                      (repository impls, Room, ML Kit wrappers, mappers)
:feature:recording
:feature:search
:feature:favorites
:feature:settings
:feature:onboarding
:feature:audio-detail        (per blueprint §3239–3246; Phase 1 deliverable — see P1-11b)
```

Each feature module depends on `:domain`, `:data`, `:core:ui`, `:core:common` — never on another feature (per §6.2 "NO circular dependencies allowed").

- **Deliverables:** empty `build.gradle.kts` per module applying the appropriate convention plugin + `src/main/AndroidManifest.xml` with only `<manifest package="…"/>`.
- **Acceptance:** `./gradlew assembleDebug` from project root completes without compilation errors.
- **Verification:** `./gradlew :app:dependencies` shows no cycles; module graph matches blueprint §6.2.
- **Effort:** 1 person-day.

### 3.4 Task P0-04 — Hilt application + MainActivity shell (0.5 day)

- **Deliverables:**
  - `app/src/main/kotlin/com/soundsnap/app/SoundSnapApplication.kt` annotated `@HiltAndroidApp`.
  - `app/src/main/kotlin/com/soundsnap/app/MainActivity.kt` annotated `@AndroidEntryPoint`, renders `SoundSnapTheme { Text("SoundSnap") }`.
  - `app/src/main/AndroidManifest.xml` registering the Application class and LAUNCHER activity per blueprint §12.4 (no `android:name="com.soundsnap.MainActivity"` typo — use fully qualified `com.soundsnap.app.MainActivity`; blueprint line 2124 has the typo).
  - Hilt plugin applied through exactly **one** module-owner to avoid "Hilt duplicate bindings" error (~/.claude/CLAUDE.md). All `@InstallIn(SingletonComponent::class)` modules live in `:data` or `:app`; feature modules NEVER declare `@Binds` for cross-module interfaces.
- **Acceptance:** App installs and launches on emulator (Pixel 6a API 34). Manual verification: `./gradlew :app:installDebug && adb shell am start -n com.soundsnap.app.debug/com.soundsnap.app.MainActivity` opens app showing "SoundSnap".
- **Effort:** 0.5 person-day.

### 3.5 Task P0-05 — Detekt + Spotless + ktlint (0.5 day)

- **Deliverables:**
  - `detekt.yml` at repo root (blueprint §12.1 default-with-overrides).
  - Spotless config in root `build.gradle.kts` applying ktlint 12.1.2 to `**/*.kt` and `**/*.kts`.
  - Git pre-push hook script `scripts/pre-push.sh` invoking `./gradlew spotlessCheck detekt` (optional, opt-in).
- **Acceptance:** `./gradlew spotlessCheck detekt` green on scaffold; introducing a lint violation fails the check.
- **Effort:** 0.5 person-day.

### 3.6 Task P0-06 — GitHub Actions PR workflow stub (0.5 day)

- **Deliverables:** `.github/workflows/pr.yml` running on `pull_request`:
  1. Checkout + `actions/setup-java@v4` (JDK 21 Temurin).
  2. `./gradlew spotlessCheck detekt`.
  3. `./gradlew :app:assembleFullDebug` (canonical build per CLAUDE.md).
  4. `./gradlew testDebugUnitTest`.
  5. Upload `build/reports` as artifact on failure.
- **Acceptance:** PR pushing a broken Kotlin file fails the workflow; PR pushing a scaffold passes.
- **Effort:** 0.5 person-day.

### 3.7 Task P0-07 — Navigation skeleton & route contracts (1 day)

- **Owner:** Android Lead (placeholder)
- **Blueprint anchor:** §10.1 navigation graph; Appendix A `SoundSnapNavHost.kt` file-path reference.
- **Deliverables:**
  - `app/src/main/kotlin/com/soundsnap/navigation/SoundSnapNavHost.kt` hosting `NavHost(navController, startDestination = Route.Splash)`.
  - Sealed `Route` class covering every blueprint §10.1 destination: `Splash`, `Onboarding(step: OnboardingStep)`, `Home`, `Search`, `Favorites`, `Settings`, `AudioDetail(audioId: String)`. Each route exposes a typed `build()` / `parse()` helper so feature modules never hand-build path strings.
  - `app/src/main/kotlin/com/soundsnap/navigation/NavContract.kt` — interface injected into every feature ViewModel so navigation requests stay typed (no raw `NavController.navigate("home")` calls in features).
  - Unit test `app/src/test/kotlin/com/soundsnap/navigation/NavRouteContractTest.kt` asserting every `Route` round-trips its arguments (`Route.AudioDetail("abc").path()` → parse → equals original); uses JVM-only `NavController` stub or parameterised round-trip helper (no Android framework needed, keeps test in `test/` not `androidTest/` per CLAUDE.md Robolectric rule).
- **Acceptance criteria (measurable):**
  - `./gradlew :app:testDebugUnitTest --tests "*NavRouteContractTest"` passes.
  - Every feature-module ViewModel can request navigation only via the typed `NavContract` (Detekt rule `com.soundsnap.navigation.NoRawNavigateCalls` flags raw strings; rule added in same task).
  - Zero raw string routes in `:feature:*` sources (Detekt report = 0).
  - `./gradlew :app:assembleFullDebug` still green after skeleton addition.
- **Verification command:** `./gradlew :app:testDebugUnitTest :app:detekt :app:assembleFullDebug`.
- **Dependencies:** P0-03 (module graph) + P0-04 (Application/MainActivity shell).
- **Effort:** 1 person-day.

### 3.8 Phase 0 Exit Criteria

- [ ] `./gradlew :app:assembleFullDebug` succeeds on Windows + Linux (CI matrix).
- [ ] App installs + launches on Pixel 6a API 34 emulator showing "SoundSnap" text.
- [ ] All modules from 3.3 are present and buildable.
- [ ] `docs/dependency-verification.md` committed with all resolved versions.
- [ ] Version Risk Register (§2.3) verified AND axe-android GitHub release pinned (see §2.3).
- [ ] `spotlessCheck detekt` green.
- [ ] PR workflow green on a no-op PR.
- [ ] P0-07 navigation skeleton green: `NavRouteContractTest` passes; Detekt `NoRawNavigateCalls` rule live.

**Parallelism:** P0-01 → P0-02 → P0-03 must be sequential. P0-04, P0-05, P0-06, P0-07 parallelizable after P0-03 (P0-07 additionally needs P0-04).

---

## 4. Phase 1 — Foundation & Core Loop (8 weeks)

**Entry:** Phase 0 exit criteria met.
**Phase goal (§17 P1):** full end-to-end core loop — listen → transcribe → analyse → match → render → play → save — with 300 clips, Dutch + English, offline after first run.

### 4.1 Week-by-week work breakdown

#### Week 1 — Room schema + data layer bootstrap (parallel A: DB, B: Onboarding design)

**Task P1-01 (Data layer):** Room entities + DAOs + Database (§7.1, §7.2).

- Files to create:
  - `data/src/main/kotlin/com/soundsnap/data/room/entity/AudioClipEntity.kt` — all columns per §7.1 AudioClip, including `embedding_vector: ByteArray` (little-endian float32, ~1.5 KB) per §7.1 line 1160.
  - `…/entity/RecordingSessionEntity.kt` (§7.1).
  - `…/entity/AudioPlaybackEntity.kt`.
  - `…/entity/FavoriteEntity.kt`.
  - `…/entity/SuggestionEntity.kt`.
  - `…/entity/ConsentAuditLogEntity.kt` (§15.3).
  - `…/dao/AudioClipDao.kt`, `RecordingSessionDao.kt`, `FavoriteDao.kt`, `SuggestionDao.kt`, `AudioPlaybackDao.kt`, `ConsentAuditLogDao.kt`.
  - `…/SoundSnapDatabase.kt` (`@Database(version = 1, entities = [...])`, `@TypeConverters(FloatArrayConverter)`).
  - `…/typeconverter/FloatArrayConverter.kt` converting `FloatArray` ↔ `ByteArray` via `ByteBuffer.order(LITTLE_ENDIAN)`.
  - `…/di/DatabaseModule.kt` provides `SoundSnapDatabase` as `@Singleton` (§9.1 AppModule + DAOModule). Owner: `:data`. No other module provides it (~/.claude/CLAUDE.md Hilt-duplicate rule).
- **Acceptance criteria (measurable):**
  - `./gradlew :data:assembleDebug` green.
  - Instrumented test `data/src/androidTest/…/SoundSnapDatabaseMigrationTest.kt` verifies v1 schema creates all 6 tables with exactly the columns from §7.1 using `MigrationTestHelper`.
  - **Per CLAUDE.md rule** (Robolectric broken on JDK 25): DAO tests live in `androidTest/`, NOT `test/`. CI command: `./gradlew :data:connectedFullDebugAndroidTest`.
- **Dependencies:** Phase 0 complete.
- **Effort:** 3 person-days.

**Task P1-02 (Onboarding design, parallel):** UX mocks finalised for Splash, Permission, Library Download, Tutorial (§3.5). Deliverable: Figma frames linked from `docs/design/onboarding.md`. Effort: 2 person-days (UX).

#### Week 2 — Repositories + domain interfaces + use cases (skeleton)

**Task P1-03:** Domain interfaces + entities (§7.3, §8).

- `domain/src/main/kotlin/com/soundsnap/domain/entity/AudioClip.kt`, `RecordingSession.kt`, `Suggestion.kt`, `ContextAnalysis.kt`, `Sentiment.kt` (enum), `AudioCategory.kt` (enum `MUSIC`, `QUOTE`, `SFX`, `MEME`).
- `domain/src/main/kotlin/com/soundsnap/domain/repository/AudioRepository.kt` with all 8 methods from §7.3.
- `…/repository/RecordingRepository.kt`, `ContextAnalysisRepository.kt`, `SuggestionRepository.kt`, `SettingsRepository.kt`.
- **Acceptance:** `:domain` has zero Android dependencies (verify with `./gradlew :domain:dependencies | grep androidx` returning empty).
- **Effort:** 1.5 person-days.

**Task P1-04:** Repository implementations skeleton.

- `data/src/main/kotlin/com/soundsnap/data/repository/AudioRepositoryImpl.kt` implementing `domain.repository.AudioRepository`; injected `AudioClipDao`.
- `…/repository/RecordingRepositoryImpl.kt`, `SettingsRepositoryImpl.kt` (DataStore-backed).
- `data/src/main/kotlin/com/soundsnap/data/di/RepositoryModule.kt` (`@Module @InstallIn(SingletonComponent)` with `@Binds` for each interface) — sole owner to avoid Hilt duplicate-binding errors.
- **Acceptance:** Mocked unit tests in `data/src/test/kotlin/…/AudioRepositoryImplTest.kt` (MockK + Turbine) verify pass-through of DAO flows.
- **Effort:** 2 person-days.

**Task P1-05:** Use-case catalog skeleton (§8) — P1 use cases only (UC-001, UC-002, UC-004, UC-005, UC-006, UC-007, UC-008, UC-009, UC-010, UC-011, UC-012, UC-014, UC-015, UC-016, UC-017, UC-018, UC-019, UC-020, UC-021, UC-023, UC-025, UC-026, UC-027, UC-028, UC-029, UC-030, UC-031, UC-032, UC-033, UC-034, UC-035, UC-037, UC-040 = 32 P1 use cases).

- One file per use case, e.g. `domain/src/main/kotlin/com/soundsnap/domain/usecase/recording/StartRecordingUseCase.kt` — `operator fun invoke(): Flow<Result<RecordingSession>>`.
- Each has a matching unit test in `domain/src/test/…` using Turbine.
- **Acceptance:** every P1 UC file exists + has at least one passing test asserting happy-path emission.
- **Effort:** 3 person-days.

#### Week 3 — ML Kit STT integration (FR-001) + spike for model feasibility

**Task P1-06:** ML Kit STT spike (blocking).

- `data/src/main/kotlin/com/soundsnap/data/ml/MLKitSTTDataSource.kt` wrapping `com.google.mlkit.speech-recognition:16.6.0` (or verified fallback). Returns `Flow<TranscriptSegment>` with `{text, startTimeMs, endTimeMs, confidence}`.
- Switchable language nl-NL / en-US via `SpeechRecognizerOptions`.
- Audio capture: `AudioRecord` 16 kHz PCM_16BIT mono (battery-optimised per §1 Challenge 3).
- Batch window: 2 sec accumulated in a `CircularBuffer` before feeding recogniser (avoid streaming wakeups).
- **Acceptance (measurable):**
  - Instrumented latency test `data/src/androidTest/…/STTLatencyTest.kt`: feed 10 pre-recorded 5-sec WAV samples (Dutch + English mix) and assert p90 transcript latency ≤2.0 sec warm, ≤2.5 sec cold (per NFR-001).
  - FR-001 criterion: "Transcripts appear within 2 seconds of speech".
- **If ML Kit unavailable:** fall back to `android.speech.SpeechRecognizer` (system STT) with same wrapper interface — documented in `docs/stt-fallback.md`.
- **Verification:** Build + install debug APK on Pixel 6a API 34 emulator, manually speak "hello world" for 3 seconds, observe logcat `Timber` tag `STT` printing transcript. Per CLAUDE.md: "build + feature verified on emulator = DONE".
- **Effort:** 4 person-days (1 for spike, 3 for production wrapper + tests).

#### Week 4 — NLP context engine (FR-002) + tag-based matching

**Task P1-07:** Context analysis data source + use case.

- `data/src/main/kotlin/com/soundsnap/data/ml/NLPContextAnalysisDataSource.kt`:
  - Keyword extraction: TF-IDF on the 30-word sliding window (no heavyweight model needed; pure-Kotlin `TfIdfExtractor` in `:data`).
  - NER: ML Kit Entity Extraction (`com.google.mlkit:entity-extraction`) for Dutch + English.
  - Sentiment: bundled TFLite DistilBERT sentiment model (~15 MB) OR lightweight VADER-port for v1.0 if TFLite too heavy (document trade-off).
  - Topic tags: rules-based mapping of keyword clusters → topic labels ("sports", "food", "relationships").
- `ContextAnalysisRepositoryImpl` wraps the data source and emits `ContextAnalysis(keywords, entities, sentiment, topics, embedding)`.
- **Acceptance:**
  - FR-002: yields 3–8 keywords per 30-word segment, sentiment confidence >0.6, latency <500 ms.
  - Unit test `ContextAnalysisRepositoryImplTest.kt` with Turbine on 20 hardcoded transcripts asserts keyword count + sentiment bucket correctness.
  - Latency test asserts p90 <500 ms over 50 samples.
- **Effort:** 4 person-days.

**Task P1-08:** Tag-based search in `AudioClipDao`.

- `@Query("SELECT * FROM audio_clips WHERE tags LIKE '%' || :keyword || '%' ORDER BY popularity_score DESC LIMIT :limit")` per-keyword fan-out in repository.
- Instrumented test in `androidTest/` (JDK 25 + Robolectric rule per CLAUDE.md).
- **Effort:** 1 person-day.

#### Week 5 — Semantic matching (FR-004) + suggestion engine

**Task P1-09:** Embedding pipeline.

- Model: distiluse-base-multilingual-cased-v2 384-dim (§4.1) OR a quantised MiniLM-L6-v2 alternative if blueprint model too heavy. ML spike in week 5 day 1.
- Offline pre-computation script `tools/embed_clips.py` (Python, run once): reads `audio-library/clips.csv`, generates `embeddings.bin` file bundled in app assets.
- Runtime query embedding: TFLite-converted sentence-transformer embedded in APK (`app/src/main/assets/models/embed.tflite`).
- `AudioEmbeddingSearchDataSource.kt` computes cosine similarity on JVM `FloatArray`s via Dispatchers.Default (§7.2). For 500 clips × 384 dims this is ~0.2 ms/clip ≈ 100 ms full library → well under §NFR-001 <1 sec target.
- **Acceptance:**
  - `AudioEmbeddingSearchDataSourceTest.kt` (JVM unit test): feed 10 query vectors + 500 fixture clips; assert top-5 ordering matches hand-computed expectation; p90 wall-clock <200 ms.
  - Repository exposes `searchSemanticallySimilar(embedding, limit)` per §7.3.
- **Effort:** 5 person-days (including model selection + quantisation).

**Task P1-10:** Suggestion ranking use case (UC-015 GetSuggestionsUseCase).

- `domain/src/main/kotlin/com/soundsnap/domain/usecase/audio/GetSuggestionsUseCase.kt` implementing `final_score = 0.4 * tag_match + 0.6 * semantic_similarity` (§4.1).
- Threshold 0.7 with fallback per §FR-004 revised criterion: "If no semantic matches found >threshold, return closest 1-3 by relevance regardless of threshold".
- De-duplication: exclude any `audioClipId` already in `session_suggestions` for this `sessionId`.
- **Acceptance:**
  - Unit test `GetSuggestionsUseCaseTest.kt` covers: (a) both keyword+semantic above threshold → weighted score, (b) zero semantic matches → fallback top-3 by relevance, (c) de-duplication prevents showing same clip twice in session.
  - p90 latency <1 sec on in-memory Room with 500 clips (integration test `SuggestionLatencyIntegrationTest.kt` in `androidTest/`).
- **Effort:** 3 person-days.

#### Week 6 — Home UI (FR-005) + playback (FR-006) + favorites (FR-007)

**Task P1-11:** HomeScreen + HomeScreenViewModel.

- `feature/recording/src/main/kotlin/com/soundsnap/feature/recording/ui/HomeScreen.kt`:
  - Composable with three states per §3.4: Idle, Recording, Paused.
  - Pulsing mic icon + timer using `rememberInfiniteTransition`.
  - Suggestion cards in `LazyColumn` with 200 dp height cap (§FR-005 revised: "Cards scroll vertically within 200dp container").
- `…/HomeScreenViewModel.kt` (`@HiltViewModel`) exposing `StateFlow<HomeUiState>`:
  - Uses `AtomicReference<Job?>` for recording job + explicit `cancel()` in `stopRecording()` (§6.5 concurrency safeguards).
  - `SuggestionRepository.recordSuggestions()` wraps DB inserts in `database.withTransaction {}` (§6.5).
  - `SavedStateHandle` persists `currentSessionId`, `lastTranscript` for crash recovery (Phase 2 will expand; stub now).
- **Acceptance:**
  - Compose UI test `HomeScreenTest.kt` in `feature/recording/src/androidTest/…`: asserts FAB tap transitions Idle → Recording, suggestion cards render after fake transcript emission, tap on card emits play event.
  - State machine transitions validated: Idle → Recording → AnalyzingContext → Suggestions → Paused with transition guards (§6.5 line 1120). Unit test `HomeStateMachineTest.kt`.
- **Effort:** 5 person-days.

**Task P1-11b:** AudioDetailScreen `/audio/{id}` (blueprint §3239–3246).

- **Owner:** Android Lead + UX (placeholder)
- **Files to create:**
  - `feature/audio-detail/src/main/kotlin/com/soundsnap/feature/audiodetail/ui/AudioDetailScreen.kt` — route `Route.AudioDetail(audioId)`. Renders title, description, category badge, language chip, duration, full waveform (via `WaveformVisualizer` from `:core:ui`), large Play/Pause FAB, Favorite heart toggle, "Share clip" overflow action (share stub in P1; full share in P2).
  - `feature/audio-detail/src/main/kotlin/com/soundsnap/feature/audiodetail/ui/AudioDetailViewModel.kt` (`@HiltViewModel`) exposing `StateFlow<AudioDetailUiState>`; loads clip via `GetAudioClipByIdUseCase`, plays via `PlayAudioClipUseCase`, toggles favorite via `AddFavoriteUseCase` / `RemoveFavoriteUseCase`.
  - `domain/src/main/kotlin/com/soundsnap/domain/usecase/audio/GetAudioClipByIdUseCase.kt` wrapping `AudioRepository.getById(id)`.
  - Route wired in `SoundSnapNavHost.kt` (P0-07) — `composable(Route.AudioDetail.pattern) { AudioDetailScreen(...) }`. `SuggestionCard` tap on `HomeScreen` navigates via `NavContract.openAudioDetail(audioId)`.
  - UI test `feature/audio-detail/src/androidTest/kotlin/com/soundsnap/feature/audiodetail/AudioDetailScreenTest.kt`.
- **Acceptance criteria (measurable):**
  - Tapping a `SuggestionCard` on Home navigates to AudioDetail in <300 ms (instrumented test `NavigationLatencyTest.kt` asserts median <300 ms over 20 runs).
  - Screen renders: title, description, waveform, Play FAB, Favorite heart in all 3 states (idle / playing / favorited).
  - Play FAB tap starts playback within 500 ms (same NFR-001 target as Home).
  - Favorite toggle persists across process death (verified by killing process + re-opening same audio id).
  - UI test `AudioDetailScreenTest.kt` passes on Pixel 6a API 34 emulator; per CLAUDE.md emulator rule, manual verify: navigate from Home card → detail opens → play → heart toggles → back → Home state preserved.
- **Verification command:** `./gradlew :feature:audio-detail:connectedFullDebugAndroidTest :feature:audio-detail:testDebugUnitTest`.
- **Dependencies:** P0-07 (nav skeleton), P1-11 (HomeScreen + SuggestionCard), P1-12 (AudioPlayer — parallel OK since stub playback works).
- **Effort:** 3 person-days (UI 2 + ViewModel/tests 1).

**Task P1-12:** Playback (UC-017, FR-006).

- `data/src/main/kotlin/com/soundsnap/data/audio/AudioPlayer.kt` wrapping `MediaPlayer` (preferred for ≤30 sec clips; ExoPlayer overkill for v1).
- Enforces: 500 ms p90 start latency (NFR-001 warm), respects system volume + DND, single-instance (new play replaces current).
- `SuggestionCard.kt` composable in `:core:ui` with tap → `PlayAudioClipUseCase`.
- `WaveformVisualizer.kt` composable: animated bars driven by amplitude sampling via `MediaPlayer` `setOnBufferingUpdateListener` + `Canvas` drawing.
- **Acceptance:**
  - Instrumented test `PlaybackLatencyTest.kt` in `feature/recording/src/androidTest/…`: 20 runs, p90 tap-to-audio-output ≤500 ms.
  - Manual: on emulator, tap a seeded suggestion card → audio plays within 500 ms with waveform animation. Per CLAUDE.md: no claim of done without this emulator check.
- **Effort:** 3 person-days.

**Task P1-13:** FavoritesScreen + repository wiring.

- `feature/favorites/src/main/kotlin/com/soundsnap/feature/favorites/ui/FavoritesScreen.kt` — LazyColumn of `FavoriteListItem`, empty state "No saved sounds yet. Tap ♡ on any suggestion to add." per §3.4.
- `HomeScreen` heart icon toggles via `AddFavoriteUseCase` / `RemoveFavoriteUseCase`.
- **Acceptance:**
  - UI test `FavoritesScreenTest.kt`: add favorite on Home, navigate to Favorites tab, verify item present; remove → empty state shown.
  - FR-007 criterion: "Favorite state persists across app restarts" — verified by integration test that kills ViewModel and re-instantiates via new `SavedStateHandle`.
- **Effort:** 2 person-days.

#### Week 7 — Settings (FR-011), Onboarding (FR-013, §3.5), Analytics stub

**Task P1-14:** SettingsScreen + DataStore.

- `feature/settings/src/main/kotlin/com/soundsnap/feature/settings/ui/SettingsScreen.kt` with:
  - Language dropdown (nl-NL / en-US) — applies on next recording (§3.7 line 649).
  - Mic sensitivity radio (Low/Medium/High) → adjusts `AudioRecord` gain.
  - Playback volume slider 0–100 %.
  - Category filter switches (Music, Quote, SFX, Meme).
  - Auto-stop dropdown (5/10/30 min, default 30) — implements §FR-009 revised: toast at 27-min, prompt at 30-min.
  - Privacy section: view data, clear cache, reset app (P1 scope only; full GDPR in P3).
- `data/src/main/kotlin/com/soundsnap/data/preferences/DataStoreSettingsRepositoryImpl.kt` using `androidx.datastore.preferences`. **Encryption at rest** (§14.1 line 2356) via `EncryptedSharedPreferences` wrapper OR `EncryptedFile` on the DataStore file (verify feasibility in week 7 day 1 — if not straightforward in DataStore v1.2.1 fall back to plain DataStore + document in P2 backlog).
- **Acceptance:**
  - FR-011 all criteria.
  - Unit test `DataStoreSettingsRepositoryImplTest.kt` verifies each setter emits a new Flow value.
- **Effort:** 3 person-days.

**Task P1-15:** Onboarding flow (FR-013, §3.5, blueprint §2994).

- **Exact step order** (per blueprint §2994 requirement that language-selection is Step 2, BEFORE library download):
  1. **Step 1 — Splash** (`SplashScreen.kt`)
  2. **Step 2 — Language picker** (`LanguagePickerStep.kt`) — nl-NL / en-US radio buttons, persisted to DataStore `user.language` **before** any locale-dependent work starts. Default = device locale; fallback en-US.
  3. **Step 3 — Permissions** (`PermissionStep.kt`) — RECORD_AUDIO rationale + custom denial fallback.
  4. **Step 4 — Library Download** (`LibraryDownloadStep.kt`) — starts AFTER language is chosen so the correct clip subset (EN-only in P1, EN+NL in P3) can be fetched.
  5. **Step 5 — Tutorial** (`TutorialCarousel.kt`).
  6. **Step 6 — First-recording hint toast** (`FirstRecordingHintToast.kt`).
- `feature/onboarding/src/main/kotlin/com/soundsnap/feature/onboarding/ui/`:
  - `SplashScreen.kt` — 2 sec auto-advance OR tap to skip, uses `androidx.core:core-splashscreen`.
  - `LanguagePickerStep.kt` — Step 2. Persists selection, then triggers immediate STT locale reload (`SpeechRecognizerOptions.setLanguage(locale)`).
  - `PermissionStep.kt` — RECORD_AUDIO rationale dialog + custom fallback on denial (§3.5, §14.2).
  - `LibraryDownloadStep.kt` — progress bar, "Continue with cached subset (50 clips)" button after 10 s elapsed (§3.5).
  - `TutorialCarousel.kt` — 5 slides, 300 ms transitions, auto-advance 5 s.
  - `FirstRecordingHintToast.kt`.
- Navigation from `/onboarding/{step}` → `/home` gated by `first_launch_completed` DataStore flag.
- **Acceptance:**
  - FR-013 all criteria PLUS: changing language on Step 2 re-loads STT locale immediately (instrumented test `LanguagePickerStepTest.kt` asserts that `MLKitSTTDataSource.currentLocale` emits the new locale within 200 ms of selection, without process restart).
  - Step ordering test `OnboardingStepOrderingTest.kt` asserts `Splash → LanguagePicker → Permission → LibraryDownload → Tutorial → Hint` exactly — fails if any step is skipped or re-ordered.
  - Emulator manual flow: fresh install → splash → language → permission → library → tutorial → home with toast. Verified per CLAUDE.md emulator rule.
  - UI test `OnboardingFlowTest.kt` in `app/src/androidTest/…` runs the full 6-step flow.
- **Effort:** 5 person-days (was 4; +1 for language picker + STT locale reload wiring).

**Task P1-16:** Analytics foundation.

- `core/observability/src/main/kotlin/com/soundsnap/core/observability/AnalyticsTracker.kt` wrapping Firebase Analytics per §15.3 event catalog. Gated on user consent (defaults OFF until Phase 3 Cookiewet UI ships; in P1 we just wire the plumbing).
- Events emitted in P1: `session_start`, `recording_started`, `suggestion_displayed`, `suggestion_played`, `favorite_added`, `app_crash` (Crashlytics auto), `onboarding_step_completed`.
- Session ID: `UUID.randomUUID()` per §15.3 anti-tracking rules.
- **Acceptance:** Firebase Console Dev project shows events after a manual emulator session.
- **Effort:** 2 person-days.

#### Week 8 — Library curation (FR-003), integration, test hardening, Phase 1 exit

**Task P1-17:** 300-clip library ingestion.

- Content team delivers `audio-library/` with 300 OGG Vorbis 128 kbps mono clips + `clips.csv` (id, title, description, category, tags, duration_ms, language, license). Parallel content-track runs from Week 4 onward.
- `tools/embed_clips.py` generates `embeddings.bin`.
- `data/src/main/kotlin/com/soundsnap/data/library/LibraryInitializer.kt` copies assets to `context.filesDir/library/` on first launch and runs `AudioClipDao.insertAll(100 per batch)` (§7.2 transaction sizing).
- Verify scoped-storage compliance (§20.2b): clips land ONLY in `context.filesDir` or `context.cacheDir` — NEVER `/sdcard` or MediaStore.
- Licensing audit: legal reviews every clip's license (R-004). Deliverable: `docs/audio-licenses.md` with one row per clip.
- **Acceptance:**
  - `LibraryInitializerTest.kt` (androidTest) imports 300 clips and asserts `AudioClipDao.count() == 300` and `getById(42).embeddingVector.size == 384 * 4`.
  - FR-003: total library <100 MB on disk; log `du -sh filesDir/library` post-import.
- **Effort:** 5 person-days (parallel content track 10 person-days across content + legal).

**Task P1-18:** End-to-end integration test.

- `app/src/androidTest/…/CoreLoopIntegrationTest.kt`:
  1. Fresh install fixture.
  2. Seed library with 50 clips.
  3. Start recording.
  4. Inject fake audio via `FakeMLKitSTTDataSource` emitting "heartbroken song".
  5. Assert 3–5 suggestion cards rendered within 2 sec.
  6. Tap first card → audio playback starts within 500 ms.
  7. Tap heart → `favorites` table has 1 row.
  8. Stop recording → `recording_sessions` table has 1 row with end_time.
- **Acceptance:** test passes on Pixel 6a API 34 emulator. Output captured in CI artifacts for Critic review.
- **Effort:** 3 person-days.

**Task P1-19:** Coverage harvest.

- Apply Kover plugin to all modules.
- CI `pr.yml` fails if coverage <70 % on `:domain` + `:data` combined.
- **Effort:** 1 person-day.

### 4.2 Phase 1 Quality Gate (exit criteria)

- [ ] All 32 P1 use cases implemented with at least one unit test each.
- [ ] FR-001 through FR-007, FR-009, FR-011, FR-013, FR-014 (partial), FR-015, FR-016 acceptance criteria verified.
- [ ] p90 suggestion latency ≤2.0 sec warm / ≤2.5 sec cold (instrumented test evidence).
- [ ] p90 playback start ≤500 ms (instrumented test evidence).
- [ ] Coverage ≥70 % on domain+data combined (Kover report committed).
- [ ] `./gradlew :app:assembleFullDebug` green on CI matrix (Win+Linux).
- [ ] Core-loop integration test green on Pixel 6a API 34 emulator (manual sign-off per CLAUDE.md).
- [ ] 300-clip library ingested; FR-003 size + offline criteria met.
- [ ] `docs/content-licenses/INDEX.md` shows 300 rows with per-clip license artifacts (Content Track §8.5 gate).
- [ ] AudioDetailScreen (P1-11b) green: `AudioDetailScreenTest` + `NavigationLatencyTest` <300 ms median; emulator sign-off per CLAUDE.md.
- [ ] Onboarding step order verified: `OnboardingStepOrderingTest` + `LanguagePickerStepTest` (STT locale reload <200 ms) green.
- [ ] Zero P0 bugs in Jira.
- [ ] Phase 1 validation checklist from §17 (15+ items) signed off by Product Lead.

**Parallelism map for Phase 1:**
- Weeks 1–2 data-layer track runs parallel to UX design track (P1-02).
- Weeks 3–5 ML track (P1-06, P1-07, P1-09) runs parallel to UI skeleton (P1-11 stub).
- Weeks 6–7 UI tracks (Home/Favorites/Settings/Onboarding) parallel across 2 devs.
- Week 8 content ingestion + integration testing converge serially.

---

## 5. Phase 2 — Intelligence & Polish (6 weeks)

**Entry:** Phase 1 Quality Gate signed off.

### 5.1 Week-by-week breakdown

#### Week 9 — Multi-turn context + sentiment trajectory (§17 P2 Semantic Matching)

**Task P2-01:** Sliding-window context tracking.

- Extend `ContextAnalysis` with `recentKeywords: Deque<String>` (max 50), `recentTopics: List<Topic>`, `sentimentTrajectory: List<Float>` (last 5 windows).
- `domain/src/main/kotlin/com/soundsnap/domain/usecase/context/TrackContextWindowUseCase.kt` maintains 3–5 minute sliding window; de-prioritises clips with `audioClipId` in the last 30-min played set.
- **Acceptance:** Unit test fixture: 10 successive transcripts over 5 min → assert keywords 31–40 weighted 0.5×, keywords 41+ weighted 0×.
- **Effort:** 2 person-days.

**Task P2-02:** Mood trajectory boosting (§23 Killer Feature 2).

- `MoodTrajectoryCalculator` computes trend (up/down/stable) across last 5 sentiment scores.
- Category boost table (§23 line 4154) applied in `GetSuggestionsUseCase`.
- **Acceptance:** 20-transcript fixture with emotional arc (happy → sad → recovery) → assert suggestion category distribution matches expected boost table ±10 %.
- **Effort:** 3 person-days.

#### Week 10 — SearchScreen (FR-012, UC-013, UC-022)

**Task P2-03:** SearchScreen composable + ViewModel.

- `feature/search/src/main/kotlin/com/soundsnap/feature/search/ui/SearchScreen.kt`:
  - `OutlinedTextField` with 300 ms debounce (per §FR-012 revised: "Minimum 2 characters to trigger search").
  - Filter chips (Music, Quote, SFX, Meme) multi-select.
  - Sort dropdown (relevance / duration / popularity).
  - Result `LazyColumn` with row action `play` + `favorite`.
- Integration: search-only mode works even without RECORD_AUDIO permission (§S2-005).
- **Acceptance:**
  - FR-012 acceptance all verified.
  - UI test `SearchScreenTest.kt`: type "sad", select Quote chip, assert only QUOTE-category results.
- **Effort:** 4 person-days.

#### Week 11 — Accessibility WCAG 2.2 AA (§3.6)

**Task P2-04:** Accessibility hardening.

- Every composable audited for `contentDescription` in both en and nl.
- Minimum touch target 48 dp enforced via `Modifier.minimumInteractiveComponentSize()`.
- Colour contrast verified in `docs/design/contrast-audit.md` (≥4.5:1 normal, ≥3:1 large).
- `Modifier.clearAndSetSemantics` focus-order on HomeScreen: Recording button → Suggestion cards → Settings FAB.
- Text scaling 200 %: SuggestionCards reflow 4→2→1 per row (§3.6 line 604).
- High-contrast theme variant via `LocalHighContrast` CompositionLocal.
- Keyboard (Tab) navigation verified via Compose testing harness.
- **Acceptance:**
  - Automated scan: **`axe-android`** (per blueprint §3106; version pinned in Phase 0 Version Risk Register §2.3 — blueprint does not pin, so resolved release URL recorded in `docs/dependency-verification.md`) reports 0 violations on all screens.
  - Manual TalkBack walk-through documented in `docs/accessibility/talkback-script.md`.
  - CI job `accessibility.yml` runs `axe-android` scans on **every PR** touching `:core:ui`, `:feature:*`, or `:app` (gate: fail build on any High/Medium axe-android violation). This satisfies the §22.4 per-PR accessibility requirement.
- **Effort:** 5 person-days.

#### Week 12 — Error state coverage + crash recovery

**Task P2-05:** Error state UI states per §3.4.

- 9 error states: mic denied, mic unavailable, mic not responding, library download failed, playback failed, playback interrupted, network timeout, no suggestions after 5+ s, permission denied fallback.
- Each has a dedicated composable in `core/ui` + retry/settings-deep-link where applicable.
- **Acceptance:** UI test matrix covers each state transition.
- **Effort:** 3 person-days.

**Task P2-06:** Crash recovery (§17 P2, §S2-010).

- `HomeScreenViewModel` persists to `SavedStateHandle`: `currentSessionId`, `lastTranscript`, `activeContextId`.
- On process death + restart, check `RecordingSessionDao.getOpenSession()` (end_time IS NULL) → show "Resume last session?" dialog.
- Crash-loop breaker: `SharedPreferences` counter `recovery_attempts`; reset on clean-exit. If >2 attempts within 1 min, fall back to fresh session.
- **Acceptance:**
  - `CrashRecoveryTest.kt` (androidTest): start recording, kill app via `Process.killProcess`, restart, assert dialog appears.
  - Crash-loop test: force 3 crashes, assert fallback new session on third.
- **Effort:** 3 person-days.

#### Week 13 — Performance optimisation

**Task P2-07:** Battery + memory profiling + tuning.

- BatteryHistorian 2-hour recording session on Pixel 6a → measure <15 %/hr baseline.
- Android Studio Memory Profiler 30-min session → peak heap <200 MB.
- Wakelock audit: ensure mic streaming uses partial wakelock only during active recording.
- LeakCanary integration (debug only).
- **Deliverables:**
  - `docs/perf/battery-report-p2.md` with BatteryHistorian output + verdict.
  - `docs/perf/memory-report-p2.md` with profiler snapshot + leak analysis.
- **Acceptance:**
  - NFR-001 + NFR-002 all targets met.
  - Cold start <3 sec on Pixel 6a (measured via `adb shell am start-activity -W`).
- **Effort:** 4 person-days.

#### Week 14 — Polish + Phase 2 exit

**Task P2-08:** Suggestion-rating UI (FR-008).

- Thumbs up / down on `SuggestionCard` long-press.
- Persisted to `audio_playbacks.user_rating`.
- **Acceptance:** FR-008 criteria.
- **Effort:** 1.5 person-days.

**Task P2-09:** Favorites enhancements (§17 P2).

- Search within favorites + bulk-delete placeholder + JSON export scaffold.
- **Effort:** 2 person-days.

**Task P2-09b:** Playback History (FR-010).

- **Owner:** Android Lead (placeholder)
- **Blueprint anchor:** FR-010; §7.1 `AudioPlayback` Room entity already exists from P1-01 (fields: `id`, `audio_clip_id`, `session_id`, `played_at`, `user_rating`, `playback_duration_ms`). This task adds the query surface + use case + UI (screen itself is a minimal list; lives inside Favorites tab as a segmented header until dedicated History tab ships in v1.1).
- **Files to create:**
  - `domain/src/main/kotlin/com/soundsnap/domain/usecase/history/GetPlaybackHistoryUseCase.kt` — `operator fun invoke(limit: Int = 50): Flow<List<PlaybackHistoryItem>>` where `PlaybackHistoryItem` is a small domain record (audioClipId, title, category, playedAt, rating).
  - `domain/src/main/kotlin/com/soundsnap/domain/entity/PlaybackHistoryItem.kt`.
  - `data/src/main/kotlin/com/soundsnap/data/repository/PlaybackHistoryRepositoryImpl.kt` implementing `domain.repository.PlaybackHistoryRepository` (new interface added to `:domain` in this task).
  - `data/src/main/kotlin/com/soundsnap/data/room/dao/AudioPlaybackDao.kt` — extended with `@Query("SELECT p.*, c.title, c.category FROM audio_playbacks p INNER JOIN audio_clips c ON p.audio_clip_id = c.id ORDER BY p.played_at DESC LIMIT :limit") fun observeHistory(limit: Int): Flow<List<PlaybackHistoryRow>>` (joined projection).
  - `feature/favorites/src/main/kotlin/com/soundsnap/feature/favorites/ui/HistoryTab.kt` — reuses `FavoritesScreen` scaffold; list item shows title + category chip + relative time ("2 min geleden" / "2 min ago").
- **Unit test:** `domain/src/test/kotlin/com/soundsnap/domain/usecase/history/GetPlaybackHistoryUseCaseTest.kt` (Turbine + MockK).
- **Acceptance criteria (measurable):**
  - Seed 10 `AudioPlayback` rows across 3 sessions; `GetPlaybackHistoryUseCase()` emits exactly those 10 items in **reverse chronological order** (newest `played_at` first). Unit test asserts order is descending.
  - **History latency <50 ms for 1000 rows**: integration test `PlaybackHistoryLatencyTest.kt` (androidTest, per CLAUDE.md Robolectric rule) seeds 1000 `AudioPlayback` rows, calls `observeHistory(50).first()`, asserts wall-clock <50 ms p90 over 20 runs.
  - UI: History tab shows ≥3 items when at least 3 plays happened in the session (FR-010 acceptance "recent plays visible").
  - All rows hide audio-clip metadata that has since been removed from library (JOIN returns 0 rows for dangling `audio_clip_id`; test asserts).
- **Verification command:** `./gradlew :domain:testDebugUnitTest --tests "*GetPlaybackHistoryUseCaseTest" :data:connectedFullDebugAndroidTest --tests "*PlaybackHistoryLatencyTest"`.
- **Dependencies:** P1-01 (Room + `AudioPlaybackEntity`), P1-12 (playback writes `AudioPlayback` rows), P2-09 (Favorites shell for History tab).
- **Effort:** 2 person-days.

**Task P2-10:** Phase 2 regression + quality gate.

### 5.2 Phase 2 Quality Gate

- [ ] p90 suggestion latency ≤2.0 sec (re-verified).
- [ ] Peak memory <200 MB under 30-min continuous session.
- [ ] Battery drain <15 %/hr on Pixel 6a 2-hour test.
- [ ] Cold start <3 sec.
- [ ] All 9 error states covered in UI tests.
- [ ] Crash recovery dialog tested + crash-loop breaker proven.
- [ ] Accessibility: 0 automated violations; manual TalkBack walkthrough signed off by UX.
- [ ] SearchScreen: FR-012 criteria met.
- [ ] FR-010 Playback History: `GetPlaybackHistoryUseCaseTest` green + `PlaybackHistoryLatencyTest` <50 ms p90 over 1000 rows.
- [ ] Suggestion adoption telemetry plumbing live (for Phase 4 measurement).
- [ ] Coverage still ≥70 %.
- [ ] Zero P0 bugs.

---

## 6. Phase 3 — Dutch Market & Compliance (4 weeks)

**Entry:** Phase 2 Quality Gate signed off. Translation contract already active from §2.2.

### 6.1 Engineering track

#### Week 15 — String extraction + Dutch integration (§17 P3, §3.7)

**Task P3-01:** String extraction audit.

- Sweep all `:feature:*` and `:core:ui` Kotlin files: every hardcoded user-facing String moved to `res/values/strings.xml` with `@StringRes`.
- Marked translatable=true explicitly; translatable=false for IDs, URLs, BuildConfig strings.
- Export to XLIFF via `./gradlew extractResStrings` (Spotless/Gradle plugin).
- **Acceptance:** Detekt rule `HardcodedStringRule` reports 0 violations across `:feature:*` and `:core:ui`.
- **Effort:** 3 person-days.

**Task P3-02:** Dutch translation integration.

- Translator delivers `values-nl/strings.xml` (~300+ strings).
- QA in-app: every screen + error state in nl-NL locale.
- Date/time/currency formatting verified via `DateFormatter` in `:core:common` using `Locale("nl", "NL")` — dd-MM-yyyy, 24-hr, comma decimal (§3.7 line 625).
- **Acceptance:**
  - Unit tests: `DateFormatterTest.kt` asserts `LocalDate.of(2026, 3, 12).format(dutchFormatter) == "12-03-2026"`.
  - Manual emulator run in nl-NL locale shows all screens localised. CLAUDE.md emulator rule.
- **Effort:** 5 person-days (QA-heavy).

#### Week 16 — Dutch audio content (§7.1.1, §17 P3)

**Task P3-03:** Content ingestion 100+ Dutch clips.

- Content team sources 100+ clips (Dutch comedy, borrel memes, catchphrases) via Freesound CC + commissioned creator work.
- Each clip reviewed by Dutch cultural advisor.
- Embeddings regenerated via `tools/embed_clips.py` (same model version).
- Bundled clip count: 300 EN + 100 NL = 400 total for v1.0.
- **Acceptance:**
  - AudioClipDao count = 400.
  - Search with Dutch keyword "feestje" returns ≥5 relevant clips.
- **Effort:** 6 person-days (content + engineering).

#### Week 17 — GDPR/AVG + Cookiewet implementation

**Task P3-04:** Data deletion + export (UC-038, UC-040, FR-014).

- Settings → Privacy → "Mijn data verwijderen" (Delete My Data) + "Mijn data exporteren" (Export My Data).
- Delete: hard-delete cascade across `recording_sessions`, `audio_playbacks`, `suggestions`, `favorites`, `consent_audit_log`; 10-min undo window via WorkManager enqueued job.
- Export: JSON file written to `context.cacheDir/export/soundsnap_export_<ts>.json`, shared via `FileProvider` intent.
- Audit log: every deletion/export logged to `ConsentAuditLog` with timestamp + policy version.
- **Acceptance:**
  - Integration test `DataDeletionTest.kt` (androidTest): seed fixtures → tap delete → assert all tables empty within 10 min.
  - Export file schema validated against `docs/compliance/export-schema.json`.
- **Effort:** 4 person-days.

**Task P3-05:** Consent UI + Cookiewet analytics gate (§15.3).

- Onboarding Step 2 (after Permissions): "Enable analytics to help improve SoundSnap" checkbox, unchecked by default.
- Settings toggle "Analytics opt-in" (persisted in DataStore + `ConsentAuditLog`).
- `FirebaseAnalytics.setAnalyticsCollectionEnabled(userConsent)` applied on boot + on toggle change.
- Consent history viewable in Settings → Privacy → Consent Log (export as PDF is P4 nice-to-have; text listing in P3).
- **Acceptance:** Audit-trail unit test asserts every toggle creates a row; Firebase Console verifies events stop on opt-out.
- **Effort:** 2 person-days.

**Task P3-06:** Auto-deletion WorkManager jobs (§14.6).

- `PeriodicWorkRequest` every 24 hr running `CleanupOldSessionsUseCase` (UC-037): deletes sessions older than 90 days, playbacks older than 365 days.
- Add Room migration v2: `deletion_scheduled_at` column on `recording_sessions`.
- **Acceptance:**
  - Test case from §14.6: insert session with start_time=91 days ago, trigger Worker, assert deletion + audit log.
- **Effort:** 2 person-days.

**Task P3-07:** TLS 1.2+ hardening (§14.3).

- `NetworkModule` provides `OkHttpClient.Builder().minTlsVersion(TlsVersion.TLS_1_2).connectionSpecs(listOf(MODERN_TLS))`.
- `android:usesCleartextTraffic="false"` already in manifest.
- **Effort:** 0.5 person-day.

### 6.2 Legal / Localization track (parallel to engineering)

#### Week 15–18 Legal track

| Task | Owner | Deliverable |
|------|-------|-------------|
| P3-L01 Dutch Privacy Statement (verklaring gegevensbescherming) | Legal counsel | Published in-app WebView + `res/raw/privacy_nl.html` |
| P3-L02 English Privacy Policy | Legal counsel | Equivalent EN version |
| P3-L03 DPA signed with Google (Firebase processor) | Legal | PDF on file |
| P3-L04 DPIA (Data Protection Impact Assessment) | Privacy Lead + Legal | `docs/compliance/dpia-2026.pdf` |
| P3-L05 Play Store Data Safety form draft | Product + Legal | Mapped per §20.2b; reviewed by counsel |
| P3-L06 Dutch Play Store listing copy | Marketing + translator | Title/short/full description/keywords per §20.2a |
| P3-L07 Cultural advisor sign-off on screenshots | Content Lead | 5–8 device-frame screenshots in Dutch UI |
| P3-L08 WCAG 2.2 AA audit engagement (IAAP-certified) | Product | SoW signed; audit window booked for Week 17 |

### 6.3 Week 18 — WCAG 2.2 AA audit + remediation

**Task P3-08:** External auditor on-site (remote) audit.

- Auditor tests every screen with TalkBack (Dutch + English), keyboard nav, contrast, 200 % scaling.
- Remediation sprint for any High/Medium findings — target: all cleared before Phase 3 exit.
- **Deliverables:**
  - Signed-off WCAG 2.2 AA report in `docs/compliance/wcag-audit-2026-<auditor>.pdf`.
  - Accessibility statement HTML shipped in-app Help + Play Store.
- **Acceptance:** No unresolved High or Medium findings.
- **Effort:** 3 person-days engineering remediation capacity reserved.

### 6.4 Phase 3 Quality Gate

- [ ] 100 % string coverage in nl-NL (no fallback to en-US for user-facing UI).
- [ ] 400-clip library integrated (300 EN + 100 NL), Dutch search validated.
- [ ] GDPR Article 17 deletion + Article 20 export functional + audited.
- [ ] Cookiewet analytics consent gate live + auditable.
- [ ] WCAG 2.2 AA audit signed off.
- [ ] Dutch privacy statement + EN privacy policy reviewed by counsel.
- [ ] DPA with Google executed.
- [ ] DPIA complete.
- [ ] Dutch Play Store listing draft ready for submission.
- [ ] All engineering work lands behind `./gradlew :app:assembleFullDebug` green + emulator verification.

---

## 7. Phase 4 — Launch Readiness (4 weeks)

**Entry:** Phase 3 Quality Gate signed off.

### 7.1 Week-by-week

#### Week 19 — CI/CD hardening

**Task P4-01:** GitHub Actions production workflows.

- `.github/workflows/pr.yml` (already exists from P0) extended with:
  - Kover coverage report uploaded to Codecov.
  - Snyk/OWASP dependency scan.
  - `./gradlew :app:bundleFullRelease` built (signed via `KEYSTORE_*` secrets) and uploaded as artifact.
- `.github/workflows/nightly.yml`:
  - Runs full instrumented test suite on `reactivecircus/android-emulator-runner@v2` (API 34).
  - Generates release AAB + ProGuard mapping.
  - Posts Slack summary.
- `.github/workflows/release.yml`:
  - Manual dispatch, bumps `versionCode`, creates git tag, publishes AAB to Play Console Internal track via `r0adkll/upload-google-play@v1`.
- **Acceptance:** nightly green 5 days in a row; release workflow dry-run succeeds on Internal track.
- **Effort:** 4 person-days.

**Task P4-02:** Kover coverage gate.

- CI fails PR if domain+data line coverage <70 %.
- **Effort:** 0.5 person-day.

#### Week 20 — Performance profiling + battery stress

**Task P4-03:** 8-hour battery stress test.

- Real Pixel 4a device, freshly charged, recording continuously 8 hr with speaker-simulated Dutch audio loop.
- Measure: battery %, thermal temp, wakelocks, CPU avg, memory peak.
- Pass criteria per §17 P4 + §22.3: drain linear around 12 %/hr (target <15), device <45 °C, no ANR.
- **Deliverables:** `docs/perf/battery-stress-p4.md` with BatteryHistorian output + raw CSV.
- **Effort:** 2 person-days (plus 8 hr device-time).

**Task P4-04:** Memory + latency final profiling.

- Peak heap <200 MB confirmed.
- Suggestion p90 <2 sec and playback p90 <500 ms confirmed with Firebase Performance Monitoring traces.
- Cold start <3 sec; warm start <1.5 sec.
- APK/AAB breakdown documented: code, Compose, ML Kit, audio assets, libs (§17 P4 validation).
- **Acceptance:** `./gradlew :app:bundleFullRelease` → AAB <85 MB, installed size <120 MB.
- **Effort:** 3 person-days.

**Task P4-05:** Crash recovery + thermal testing.

- Crash-injection suite in `androidTest/` covering 5 scenarios from §17 P4.
- Thermal stress: run 8-hour test above; assert no thermal throttling events.
- **Effort:** 2 person-days.

#### Week 21 — Feature flags + staged rollout infrastructure

**Task P4-06:** Firebase Remote Config integration (§15.0, §20.2c).

- `/config` endpoint replaced by Firebase Remote Config for v1.0 (simpler than blueprint's custom `/config` service; same contract).
- Flags: `enable_suggestion_engine`, `enable_analytics`, `enable_notifications`, `crash_threshold_percent`.
- Cache TTL 24 hr; fallback defaults hardcoded in `RemoteConfigDefaults.kt`.
- Kill-switch drill: manually flip `enable_suggestion_engine=false` in Remote Config → verify app disables suggestions within 15 min on next fetch → re-enable → verify recovery.
- **Acceptance:**
  - `RemoteConfigTest.kt` asserts fallback defaults apply when fetch fails.
  - Staging kill-switch drill documented in `docs/runbook/killswitch-drill-2026.md`.
- **Effort:** 3 person-days.

**Task P4-07:** Monitoring dashboard (§17 P4).

- Firebase Console: crash rate, suggestion latency p50/p90/p99, DAU, adoption %.
- Custom BigQuery export for cohort analysis (canary vs beta vs prod).
- Alerting: PagerDuty on crash rate >1 %.
- **Deliverables:** `docs/monitoring/dashboard-screenshots.md`.
- **Effort:** 2 person-days.

#### Week 22 — Play Store submission + phased rollout

**Task P4-08:** Play Store submission.

- Upload signed AAB to Internal track via `release.yml`.
- Data Safety form final submission per §20.2b.
- Content rating questionnaire complete.
- Dutch + English store listings published.
- Phased rollout: Internal (3 testers, 1 week) → Beta 25 % → Production 5 % → 25 % → 100 % per §17 P4 + §20.3.
- **Acceptance:**
  - Internal track installed by 3 users + no P0 bug in 7 days.
  - Beta 25 %: crash rate <0.5 %, suggestion adoption >50 %, NPS ≥7.
  - Production ramp: 5 % → 25 % → 100 % over 2 weeks.
- **Effort:** 3 person-days + 2 weeks rollout window.

**Task P4-09:** Support docs + runbooks.

- `docs/support/faq.md` (10 common Qs).
- `docs/support/troubleshooting.md`.
- `docs/runbook/incident-response.md` per §20.3 (crash-rate surge 8-step runbook).
- `docs/runbook/killswitch.md` per §20.2c.
- On-call rotation signed off; Slack `/on-call` bot configured.
- **Effort:** 2 person-days.

**Task P4-10:** Release notes + launch comms.

- `CHANGELOG.md` v1.0 entry.
- In-app "What's new" dialog (P1 nice-to-have; keep minimal).
- Launch blog post + Play Store description update.
- **Effort:** 1 person-day.

### 7.2 Phase 4 Quality Gate

- [ ] CI/CD pipelines operational: PR, nightly, release.
- [ ] Coverage ≥70 % enforced in CI.
- [ ] 8-hour battery stress test: <15 %/hr, <45 °C.
- [ ] Peak memory <200 MB.
- [ ] p90 suggestion <2 sec, p90 playback <500 ms verified in prod Firebase traces.
- [ ] Cold start <3 sec, warm start <1.5 sec.
- [ ] AAB <85 MB, installed <120 MB.
- [ ] Crash rate in Internal+Beta <0.1 %.
- [ ] Remote Config kill-switch drill successful.
- [ ] Monitoring dashboard live with alerts.
- [ ] Phased rollout executed 5→25→100 %.
- [ ] Support + incident runbooks published + team trained.
- [ ] Play Store reviews open, support inbox monitored.

---

## 8. Cross-Cutting Tracks

### 8.1 Documentation

| Doc | Owner | Phase |
|-----|-------|-------|
| `docs/dependency-verification.md` | Android Lead | P0 |
| `docs/stt-fallback.md` | ML Engineer | P1 |
| `docs/audio-licenses.md` | Legal + Content | P1 |
| `docs/content-licenses/INDEX.md` + per-clip license files | Content Lead + Legal | P1 (EN) + P3 (NL) |
| `docs/content-licenses/cultural-advisor-signoff-2026.pdf` | Dutch Cultural Advisor | P3 |
| `docs/content-licenses/metadata-qa-2026-p3w17.md` | Localization + Content | P3 |
| `docs/design/onboarding.md`, `contrast-audit.md` | UX | P1–P2 |
| `docs/perf/battery-report-p2.md`, `memory-report-p2.md` | QA | P2 |
| `docs/accessibility/talkback-script.md` | UX | P2 |
| `docs/compliance/dpia-2026.pdf`, `wcag-audit-2026.pdf`, `export-schema.json` | Legal + QA | P3 |
| `docs/perf/battery-stress-p4.md` | QA | P4 |
| `docs/runbook/incident-response.md`, `killswitch.md`, `killswitch-drill-2026.md` | SRE/Android Lead | P4 |
| `docs/support/faq.md`, `troubleshooting.md` | Support + Product | P4 |
| KDoc on every public API | all | continuous |

### 8.2 Testing pyramid targets (per §16 coverage goals)

| Phase | Unit | Integration | UI | Overall |
|-------|------|-------------|----|---------|
| P1 exit | 70 % | 15 % | 10 % | ≥70 % |
| P2 exit | 72 % | 18 % | 12 % | ≥72 % |
| P3 exit | 72 % | 20 % | 15 % | ≥72 % |
| P4 exit | 72 % | 20 % | 18 % | ≥72 % |

Enforced via Kover + CI gate.

### 8.3 Observability rollout

- P1: Crashlytics + basic Analytics events (consent-gated later).
- P2: Firebase Performance Monitoring custom traces (`suggestion_latency`, `playback_start`, `cold_start`).
- P3: Analytics consent gate live; previous events now compliant.
- P4: Remote Config + alerting + dashboard.

### 8.4 Dependency upgrade cadence

- Renovate/Dependabot PRs batched weekly for patch, monthly for minor, reviewed individually for major.
- Every upgrade re-verifies via `docs/dependency-verification.md` snapshot diff.

### 8.5 Content Track

Content curation runs parallel to engineering; deliverables and owners below (mirrors §8.3 Observability format). This track is referenced by §4.2 Phase 1 exit gate (300 EN clips) and §6.1 Phase 3 exit gate (100 NL clips + cultural sign-off).

| Week | Deliverable | Owner | Evidence artifact |
|------|-------------|-------|-------------------|
| P1 w1–3 | Legal-vetted royalty-free clip sourcing (target: 300 EN clips, Freesound CC + commissioned + public-domain) | Content Lead + Legal | `docs/content-licenses/` folder containing one license file per clip (`<clipId>.license.txt` or signed creator release PDF) + summary `docs/content-licenses/INDEX.md` listing all 300 rows |
| P1 w4 | 300-clip ingest + embedding precompute | ML Engineer + Content Lead | `tools/embed_clips.py` run log committed to `docs/content-licenses/ingest-2026-p1w4.log`; `audio-library/embeddings.bin` diff in commit |
| P3 w15–16 | Dutch clip sourcing (100+ borrel memes, catchphrases, comedy clips) | Content Lead + Dutch Cultural Advisor | `docs/content-licenses/nl/` + creator-release PDFs; weekly sourcing log |
| P3 w16 | Cultural appropriateness review (Dutch clips) | Dutch Cultural Advisor | Sign-off memo `docs/content-licenses/cultural-advisor-signoff-2026.pdf` listing every clip reviewed with verdict (approved / rejected / requires-re-record) |
| P3 w17 | Clip metadata QA for Dutch + English (titles, descriptions, tags translated where appropriate) | Localization + Content Lead | `docs/content-licenses/metadata-qa-2026-p3w17.md` with row-level diffs |

**Acceptance gate (rolls into §4.2 + §6.4):**
- Phase 1 cannot exit until `docs/content-licenses/INDEX.md` shows 300 rows AND every row has a verified license file.
- Phase 3 cannot exit until cultural-advisor sign-off memo is archived AND metadata QA report shows 0 open issues on Dutch clips.

---

## 9. Risk Register (phase-specific, mirrors §22)

| # | Risk | Phase-gate | Owner | Mitigation anchor |
|---|------|------------|-------|-------------------|
| R-001 STT latency | P1 week 3 spike | ML Lead | Task P1-06 latency gate |
| R-002 Suggestion quality | P1 week 5 + P2 week 9 | Product + ML | P1-10 + P2-02 fixtures |
| R-003 Battery drain | P2 week 13 + P4 week 20 | Android Lead | P2-07 + P4-03 |
| R-004 Copyright | P1 week 8 + P3 week 16 | Legal | `docs/audio-licenses.md` |
| R-005 Privacy backlash | P3 week 17 | Product | §14.5 + in-app privacy statement |
| R-006 Play Store rejection | P4 week 22 | Product + Legal | §20.2b data-safety mapping reviewed P3-L05 |
| R-007 Embedding drift | post-P4 | ML | Version in AudioClipEntity, refresh v1.1 |
| R-008 Engagement | P4+ | Product | Weekly Firebase retention review |
| R-009 Competitor | ongoing | Product | Monthly release cadence v1.1+ |
| R-010 Library quality | P1 + P3 | Content | Cultural advisor sign-off |
| R-011 Dutch localization | P3 week 15 | Localization | Certified translator contract |
| R-012 GDPR/AVG | P3 | Privacy Lead | DPIA + external legal review |
| R-013 Thermal | P4 week 20 | Android Lead | 8-hr stress test |
| R-014 App-size bloat | P4 week 20 | Android Lead | `bundleFullRelease` size gate <85 MB fails build |
| R-015 Network dependency | P1 week 7 | Android Lead | "Continue with cached subset" button |
| R-016 Onboarding drop-off | P4 week 22 | Product | Telemetry: step-completion Analytics |
| **R-V01 (new)** Blueprint-pinned fictional versions | P0 | Android Lead | `docs/dependency-verification.md` MUST be committed before any pin |
| **R-V02 (new)** Blueprint uses `kotlinOptions` but AGP 9 requires `compilerOptions` | P0 | Android Lead | Convention plugin in P0-02 fixes this |
| **R-V03 (new)** Blueprint Hilt plugin id `com.google.hilt.android` is wrong (should be `com.google.dagger.hilt.android`) | P0 | Android Lead | Fix in libs.versions.toml |
| **R-V04 (new)** Robolectric on JDK 25 is broken | P1 | QA | DAO tests in `androidTest/` per CLAUDE.md |

---

## 10. Quality Gates per Phase (summary)

| Phase | Build | Tests | Perf | Coverage | Sign-off |
|-------|-------|-------|------|----------|----------|
| P0 | `:app:assembleFullDebug` green | Empty shell | — | — | Android Lead |
| P1 | `:app:assembleFullDebug` green on CI matrix | Unit+Integration+UI all green; core-loop emulator verified | p90 suggestion ≤2 s; playback ≤500 ms | ≥70 % | Product Lead |
| P2 | Same | Error states + crash recovery + a11y all green | Battery <15 %/hr; memory <200 MB; cold start <3 s | ≥72 % | Product Lead + UX |
| P3 | Same + nl-NL locale build | Data deletion/export tests green; WCAG audit signed | no regression | ≥72 % | Legal + UX + Product |
| P4 | Signed AAB <85 MB | 8-hr battery stress; kill-switch drill; crash-inject | All §21 technical metrics | ≥72 % | All + SRE |

---

## 11. Verification Matrix

| Req | Phase | Test type | Evidence artifact |
|-----|-------|-----------|-------------------|
| FR-001 Real-time STT | P1 w3 | androidTest STTLatencyTest | CI artifact + `docs/stt-fallback.md` |
| FR-002 NLP context | P1 w4 | unit+integration | ContextAnalysisRepositoryImplTest report |
| FR-003 Library 300 clips | P1 w8 | androidTest LibraryInitializerTest | CI artifact + `docs/audio-licenses.md` |
| FR-004 Semantic match | P1 w5 + P2 w9 | unit + integration | GetSuggestionsUseCaseTest + SuggestionLatencyIntegrationTest |
| FR-005 Suggestion cards | P1 w6 | UI test HomeScreenTest | Compose test report + emulator screen recording |
| FR-006 Playback | P1 w6 | androidTest PlaybackLatencyTest | CI artifact + manual emulator log |
| FR-007 Favorites | P1 w6 | UI+integration | FavoritesScreenTest + restart persistence test |
| FR-008 Rating | P2 w14 | UI+unit | SuggestionRatingTest |
| FR-009 Session mgmt | P1 w6 + P2 w12 | unit+integration | RecordingSessionDaoTest + CrashRecoveryTest |
| FR-010 Playback history | P2 w14 (task P2-09b) | unit + androidTest | `GetPlaybackHistoryUseCaseTest` (reverse-chrono, 3+ items) + `PlaybackHistoryLatencyTest` (<50 ms for 1000 rows, p90 over 20 runs) |
| AudioDetail `/audio/{id}` | P1 w6 (task P1-11b) | UI + androidTest | `AudioDetailScreenTest` + `NavigationLatencyTest` (<300 ms median) + emulator sign-off |
| Navigation contract | P0 w0 (task P0-07) | unit + detekt | `NavRouteContractTest` (round-trip for every `Route`) + Detekt `NoRawNavigateCalls` = 0 |
| Onboarding language-first (§2994) | P1 w7 (task P1-15) | UI + androidTest | `OnboardingStepOrderingTest` (exact 6-step order) + `LanguagePickerStepTest` (STT locale reload <200 ms) |
| Content Track licensing | P1 w8 + P3 w16–17 | audit + sign-off | `docs/content-licenses/INDEX.md` + `cultural-advisor-signoff-2026.pdf` + `metadata-qa-2026-p3w17.md` |
| Accessibility scanner | P2 w11 (task P2-04) | automated + CI | `axe-android` scan 0 violations + `accessibility.yml` per-PR gate |
| FR-011 Settings | P1 w7 | UI | SettingsScreenTest |
| FR-012 Manual search | P2 w10 | UI | SearchScreenTest |
| FR-013 Permissions | P1 w7 | manual + androidTest | OnboardingFlowTest + adb permission-deny test |
| FR-014 Privacy | P1 w7 + P3 w17 | code review + DPIA | §14 audit in `docs/compliance/dpia-2026.pdf` |
| FR-015 Language | P1 w7 + P3 w15 | UI | Locale-switch UI test |
| FR-016 Offline | P1 w8 | manual emulator | Airplane-mode flow per CLAUDE.md emulator rule |
| NFR-001 Perf | P2 w13 + P4 w20 | androidTest latency + Firebase Perf | `docs/perf/*` reports |
| NFR-002 Battery | P2 w13 + P4 w20 | BatteryHistorian | `docs/perf/battery-*.md` |
| NFR-003 Storage | P1 w8 + P4 w20 | bundle size check | CI size gate |
| NFR-004 Network | P1 w8 | integration | OfflineModeTest |
| NFR-005 Reliability | P4 w20 | crash-injection | CrashRecoveryTest + §22.3 scenarios |
| NFR-006 Security | P3 w17 | review + TLS test | §14 review doc + TLSHardeningTest |
| NFR-007 Compatibility | P0 | toolchain pin | libs.versions.toml + `dependency-verification.md` |
| NFR-008 Maintainability | continuous | Kover + Detekt | CI reports |
| NFR-009 Observability | P1 w7 + P4 w21 | Firebase Console verify | Dashboard screenshots |

---

## 12. Open Questions (from §2 blueprint + toolchain review)

| # | Question | Blueprint ref | Recommended resolution |
|---|----------|---------------|------------------------|
| Q1 | Bundle full library or download on first run? | §2 line 343 | **Hybrid**: bundle 50-clip cache in APK + download remaining 350 on first run (per §1 Challenge 4 + §3.5 Step 3). Keeps APK <85 MB. |
| Q2 | Batch processing 2 s vs streaming transcript? | §2 line 346 | **2-sec batching** for battery (§1 Challenge 3). A/B test in v1.1 if adoption lags. |
| Q3 | "Smart pause" silence detection? | §2 line 347 | Deferred to v1.1. v1.0 uses explicit Start/Stop + 30-min auto-stop (FR-009). |
| Q4 | Offensive suggestion handling? | §2 line 348 | **Human-reviewed library** (300 clips P1, 400 total P3). Settings toggle "Filter explicit content" default ON for new users (§1 Ethical). Report-clip button deferred to v1.1. |
| Q5 | Explicit filtering toggle? | §2 line 349 | Ship in P1 (P1-14 task). |
| Q6 | Room encryption in v1.0? | §14.1 line 2361 | **DataStore encryption** in P1 (EncryptedSharedPreferences wrapper). Full Room SQLCipher deferred to v1.1 (low risk for v1 since no PII in Room). |
| Q7 | ML Kit speech-recognition Dutch on API 26 | §FR-001 | **Spike in P1 w3 (P1-06)**. If Dutch unavailable, fall back to system `android.speech.SpeechRecognizer`. Decision documented in `docs/stt-fallback.md`. |
| Q8 | Blueprint version pinning — do they exist? | §12, §2.3 | **Pre-Phase 0 verification** — `docs/dependency-verification.md` locks resolved versions before any commits. |
| Q9 | Blueprint line 2124 MainActivity path `com.soundsnap.MainActivity` vs app id `com.soundsnap.app` | §12.4 | Fix to `com.soundsnap.app.MainActivity` in P0-04. |
| Q10 | Hilt plugin id `com.google.hilt.android` in §12 | §12.1 | Wrong. Use `com.google.dagger.hilt.android` in libs.versions.toml P0. |
| Q11 | §12.2 uses `kotlinOptions { jvmTarget = "21" }` which is deprecated/removed on AGP 9 | §12.2 | Replace with `compilerOptions { jvmTarget = JvmTarget.JVM_21 }` in P0-02 convention plugin. |
| Q12 | Robolectric 4.16.1 broken on JDK 25 per CLAUDE.md | §12.3 | DAO/migration tests in `androidTest/`. Pure-JVM tests only on Robolectric with JDK 21 runner pinned. |
| Q13 | Compose BOM 2026.03.00 is future-dated | §12.3 | Fall back to latest published BOM; track in dependency verification. |
| Q14 | Dutch translation budget | §1 Challenge 5 | €3k reserved (§2.2). |
| Q15 | WCAG auditor selection | §3.6 + §17 P3 | IAAP-certified Dutch firm; SoW in P3-L08 week 15. |

### Q16 — Feature flag backend: Firebase Remote Config vs custom /config endpoint

- **Blueprint anchor:** §20.2c (kill-switch procedure) + §15.5 (custom `/config` endpoint).
- **Deviation from blueprint:** Plan task P4-06 substitutes **Firebase Remote Config** for the blueprint's custom `/config` REST endpoint.
- **Status: Recommended decision — Firebase Remote Config for v1.0.**
- **Rationale:**
  - Lower ops burden for v1 (no backend service to build/host/monitor).
  - Kill-switch drill (§20.2c) fully achievable via Remote Config "conditions" (per-country / per-version overrides) + 15-min client cache TTL.
  - Native SDK already bundled via Firebase BOM (no new dependency).
  - Analytics + Crashlytics integration out-of-the-box for flag-targeted experiments in v1.1+.
- **Trade-offs:**
  - Vendor lock-in on Firebase (aligns with existing Analytics+Crashlytics+Perf choices, so marginal additional lock-in).
  - Cold-start cache latency: first Remote Config fetch on fresh install blocks for ~2 s network time — mitigated by `RemoteConfigDefaults.kt` hardcoded fallbacks applied synchronously at boot.
  - Blueprint §20.2c kill-switch rollback procedures must be **re-mapped** to Remote Config console operations: "flip flag in console → `fetchAndActivate()` on next foreground → 15-min worst-case propagation". This re-mapping must be documented in the §20.2c implementation artifact (`docs/runbook/killswitch.md`) so on-call procedures match the actual tool in use.
  - Upgrade path: if v1.1+ needs server-driven logic beyond boolean flags, a custom `/config` service may still be added — Remote Config defaults can remain as the fallback tier.
- **Decision owner:** Android Lead (technical) + Product Lead (ops-burden trade-off).
- **Review date:** Phase 3 week 17 (when privacy/compliance review locks third-party processor list) — confirm Google DPA (P3-L03) covers Remote Config data flow; if not, re-open this decision.

---

## Appendix A — File Path Index (selected)

```
C:/Users/menno/code-projects/SOUNDSNAP/
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml
  gradle/wrapper/gradle-wrapper.properties
  buildSrc/build.gradle.kts
  buildSrc/src/main/kotlin/soundsnap.android.library.gradle.kts
  buildSrc/src/main/kotlin/soundsnap.android.compose.gradle.kts
  app/build.gradle.kts
  app/src/main/AndroidManifest.xml
  app/src/main/kotlin/com/soundsnap/app/SoundSnapApplication.kt
  app/src/main/kotlin/com/soundsnap/app/MainActivity.kt
  app/src/main/kotlin/com/soundsnap/navigation/SoundSnapNavHost.kt
  app/src/main/kotlin/com/soundsnap/navigation/NavContract.kt
  app/src/test/kotlin/com/soundsnap/navigation/NavRouteContractTest.kt
  app/src/androidTest/kotlin/com/soundsnap/app/CoreLoopIntegrationTest.kt
  core/common/src/main/kotlin/com/soundsnap/core/common/DateFormatter.kt
  core/ui/src/main/kotlin/com/soundsnap/core/ui/theme/SoundSnapTheme.kt
  core/ui/src/main/kotlin/com/soundsnap/core/ui/components/SuggestionCard.kt
  core/ui/src/main/kotlin/com/soundsnap/core/ui/components/WaveformVisualizer.kt
  core/network/src/main/kotlin/com/soundsnap/core/network/di/NetworkModule.kt
  core/observability/src/main/kotlin/com/soundsnap/core/observability/AnalyticsTracker.kt
  domain/src/main/kotlin/com/soundsnap/domain/entity/AudioClip.kt
  domain/src/main/kotlin/com/soundsnap/domain/entity/RecordingSession.kt
  domain/src/main/kotlin/com/soundsnap/domain/entity/Suggestion.kt
  domain/src/main/kotlin/com/soundsnap/domain/entity/ContextAnalysis.kt
  domain/src/main/kotlin/com/soundsnap/domain/repository/AudioRepository.kt
  domain/src/main/kotlin/com/soundsnap/domain/repository/RecordingRepository.kt
  domain/src/main/kotlin/com/soundsnap/domain/repository/ContextAnalysisRepository.kt
  domain/src/main/kotlin/com/soundsnap/domain/repository/SuggestionRepository.kt
  domain/src/main/kotlin/com/soundsnap/domain/repository/SettingsRepository.kt
  domain/src/main/kotlin/com/soundsnap/domain/usecase/recording/StartRecordingUseCase.kt
  domain/src/main/kotlin/com/soundsnap/domain/usecase/audio/GetSuggestionsUseCase.kt
  …(see §8 Use Case Catalog for full list; 32 P1 files + 8 P2 files)
  data/src/main/kotlin/com/soundsnap/data/room/entity/AudioClipEntity.kt
  data/src/main/kotlin/com/soundsnap/data/room/entity/RecordingSessionEntity.kt
  data/src/main/kotlin/com/soundsnap/data/room/entity/AudioPlaybackEntity.kt
  data/src/main/kotlin/com/soundsnap/data/room/entity/FavoriteEntity.kt
  data/src/main/kotlin/com/soundsnap/data/room/entity/SuggestionEntity.kt
  data/src/main/kotlin/com/soundsnap/data/room/entity/ConsentAuditLogEntity.kt
  data/src/main/kotlin/com/soundsnap/data/room/dao/AudioClipDao.kt
  data/src/main/kotlin/com/soundsnap/data/room/SoundSnapDatabase.kt
  data/src/main/kotlin/com/soundsnap/data/room/typeconverter/FloatArrayConverter.kt
  data/src/main/kotlin/com/soundsnap/data/repository/AudioRepositoryImpl.kt
  data/src/main/kotlin/com/soundsnap/data/ml/MLKitSTTDataSource.kt
  data/src/main/kotlin/com/soundsnap/data/ml/NLPContextAnalysisDataSource.kt
  data/src/main/kotlin/com/soundsnap/data/ml/AudioEmbeddingSearchDataSource.kt
  data/src/main/kotlin/com/soundsnap/data/audio/AudioPlayer.kt
  data/src/main/kotlin/com/soundsnap/data/library/LibraryInitializer.kt
  data/src/main/kotlin/com/soundsnap/data/preferences/DataStoreSettingsRepositoryImpl.kt
  data/src/main/kotlin/com/soundsnap/data/di/DatabaseModule.kt
  data/src/main/kotlin/com/soundsnap/data/di/RepositoryModule.kt
  data/src/main/kotlin/com/soundsnap/data/di/MLKitModule.kt
  data/src/androidTest/kotlin/com/soundsnap/data/room/SoundSnapDatabaseMigrationTest.kt
  data/src/androidTest/kotlin/com/soundsnap/data/ml/STTLatencyTest.kt
  feature/recording/src/main/kotlin/com/soundsnap/feature/recording/ui/HomeScreen.kt
  feature/recording/src/main/kotlin/com/soundsnap/feature/recording/ui/HomeScreenViewModel.kt
  feature/recording/src/androidTest/kotlin/com/soundsnap/feature/recording/HomeScreenTest.kt
  feature/recording/src/androidTest/kotlin/com/soundsnap/feature/recording/PlaybackLatencyTest.kt
  feature/search/src/main/kotlin/com/soundsnap/feature/search/ui/SearchScreen.kt
  feature/favorites/src/main/kotlin/com/soundsnap/feature/favorites/ui/FavoritesScreen.kt
  feature/settings/src/main/kotlin/com/soundsnap/feature/settings/ui/SettingsScreen.kt
  feature/onboarding/src/main/kotlin/com/soundsnap/feature/onboarding/ui/SplashScreen.kt
  feature/onboarding/src/main/kotlin/com/soundsnap/feature/onboarding/ui/PermissionStep.kt
  feature/onboarding/src/main/kotlin/com/soundsnap/feature/onboarding/ui/LibraryDownloadStep.kt
  feature/onboarding/src/main/kotlin/com/soundsnap/feature/onboarding/ui/TutorialCarousel.kt
  feature/onboarding/src/main/kotlin/com/soundsnap/feature/onboarding/ui/LanguagePickerStep.kt
  feature/onboarding/src/androidTest/kotlin/com/soundsnap/feature/onboarding/OnboardingStepOrderingTest.kt
  feature/onboarding/src/androidTest/kotlin/com/soundsnap/feature/onboarding/LanguagePickerStepTest.kt
  feature/audio-detail/src/main/kotlin/com/soundsnap/feature/audiodetail/ui/AudioDetailScreen.kt
  feature/audio-detail/src/main/kotlin/com/soundsnap/feature/audiodetail/ui/AudioDetailViewModel.kt
  feature/audio-detail/src/androidTest/kotlin/com/soundsnap/feature/audiodetail/AudioDetailScreenTest.kt
  feature/audio-detail/src/androidTest/kotlin/com/soundsnap/feature/audiodetail/NavigationLatencyTest.kt
  feature/favorites/src/main/kotlin/com/soundsnap/feature/favorites/ui/HistoryTab.kt
  domain/src/main/kotlin/com/soundsnap/domain/usecase/history/GetPlaybackHistoryUseCase.kt
  domain/src/main/kotlin/com/soundsnap/domain/entity/PlaybackHistoryItem.kt
  domain/src/main/kotlin/com/soundsnap/domain/usecase/audio/GetAudioClipByIdUseCase.kt
  domain/src/test/kotlin/com/soundsnap/domain/usecase/history/GetPlaybackHistoryUseCaseTest.kt
  data/src/main/kotlin/com/soundsnap/data/repository/PlaybackHistoryRepositoryImpl.kt
  data/src/androidTest/kotlin/com/soundsnap/data/ml/PlaybackHistoryLatencyTest.kt
  docs/content-licenses/INDEX.md
  docs/content-licenses/cultural-advisor-signoff-2026.pdf
  docs/content-licenses/metadata-qa-2026-p3w17.md
  tools/embed_clips.py
  audio-library/clips.csv
  audio-library/embeddings.bin
  docs/dependency-verification.md
  docs/stt-fallback.md
  docs/audio-licenses.md
  docs/compliance/dpia-2026.pdf
  docs/compliance/wcag-audit-2026.pdf
  docs/compliance/export-schema.json
  docs/perf/battery-report-p2.md
  docs/perf/memory-report-p2.md
  docs/perf/battery-stress-p4.md
  docs/runbook/incident-response.md
  docs/runbook/killswitch.md
  docs/support/faq.md
  .github/workflows/pr.yml
  .github/workflows/nightly.yml
  .github/workflows/release.yml
```

---

**End of plan.**
