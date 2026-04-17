# SoundSnap — Sprint 6 Plan (Phase 2, Weeks 11–12)

**Drafted:** 2026-04-17
**Sprint theme:** "Make it robust" — harden the infrastructure Sprint 5 stood up (downloads, permissions, build system) and take the deferred platform jumps (AGP 9.0, JDK toolchain review) that were gated on Sprint 5's Kotlin-2.2 cleanup.

## Carry-forward from Sprint 5

| Item | Source | Disposition |
|---|---|---|
| Resumable model download (HTTP Range) | `sprint5-step2p2` limitations | **Sprint 6 item 6.1** (P1) |
| WorkManager-scheduled model download | `sprint5-step2p2` limitations | **Sprint 6 item 6.1** (bundled with resume) |
| HuggingFace mirror live | `sprint5-step2p2` limitations | **Sprint 6 item 6.1** — config-only, piggybacks on 6.1 |
| AGP 9.0 migration + Hilt 2.57 compat | Sprint 4 + Sprint 5 carry-forward | **Sprint 6 item 6.2** (P1) |
| JDK 25 toolchain review | Blocked on Kotlin 2.3.x | **Sprint 6 item 6.3** — research + decision, may re-defer |
| Accompanist permissions → first-party API | `sprint5-step5` limitations | **Sprint 6 item 6.4** (P2) |
| Rationale / permanent / granted connectedAndroidTest | `sprint5-step5` limitations | **Sprint 6 item 6.5** (P2) |
| Mic-sensitivity → STT gain | `sprint5-step4` limitations | **Deferred** — depends on STT backend choice |
| Hosted privacy-policy URL | `sprint5-step6` limitations | **Deferred** — post-Phase-1 polish |
| FTS + ANN index revisit | Sprint 4 carry-forward | **Deferred** — reassess at library >50 clips |

## Phase-2 blueprint items (fresh)

Phase 1 closed with every must-have FR green. Phase 2 expands scope:

| FR | Sprint 6 disposition |
|---|---|
| FR-008 Suggestion Rating | **Item 6.6** — thumbs up/down → feeds ranker weighting |
| FR-012 Manual Search | **Item 6.7** — search box in :feature:search + FTS index if clip count grows |
| FR-015 Multi-Language Support (runtime-switch) | **Deferred** — locale override already works via `adb shell cmd locale`; blueprint is ambiguous on whether this counts as done |
| FR-017 Analytics / Crash reporting | **Deferred to Sprint 7** — requires privacy-policy update + DPIA |

## Sprint 6 items (proposed order)

### 6.1 Resumable model download + WorkManager + HF mirror — **week 11, primary epic**

**Why now:** the 130.5 MB model is the single largest UX risk we shipped in Sprint 5. A flaky first-launch (hotel wifi, carrier captive portal) will leave users in the "Use lite matching" fallback and most won't retry. Resumable + WorkManager + mirror closes all three tails.

- **Resume:** ModelDownloader accepts `Content-Range` / `Range` headers. `.part` file size is the resume offset. Missing-ETag fallback = start over.
- **WorkManager:** wrap `ModelDownloader.ensureModel` in a `CoroutineWorker` (`NetworkType.UNMETERED` preferred, `REQUIRES_CHARGING` optional). Expedited=false. Retries with exponential backoff. Progress posts via `setProgressAsync`.
- **Mirror:** populate `mirrorUrls = listOf("https://huggingface.co/Jorisme/soundsnap-distiluse-tflite-int8/resolve/main/manifest.txt")` in the nav graph. Upload same 4 artifacts + SHA-256 sidecars to HF. Verify mirror manifest matches primary SHA-256 before promoting.
- **New tests:** `ModelDownloaderResumeTest` (MockWebServer with Range-aware handler), `ModelDownloadWorkerTest` (WorkManager test scheduler), `MirrorFailoverTest`.

**Risk:** WorkManager + Compose-state reconciliation is subtle — the worker runs outside the activity scope; the `ModelDownloadScreen` has to observe the worker's progress LiveData + StateFlow bridged. Plan for two sessions.

### 6.2 AGP 9.0 migration + Hilt 2.57+ compat — **week 11, parallel with 6.1 where possible**

**Why now:** the Kotlin-2.2 sweep (item 5.7) is the prerequisite. AGP 9.0 removed `kotlin-android` plugin (built-in Kotlin support), `kotlinOptions` (moved to `compilerOptions`), and tightened KSP2 requirements — all of which we already did.

- Bump `agp = "8.7.3" → "9.0.x-latest-stable"` in libs.versions.toml (check Maven first, as always).
- Bump `hilt = "2.56.2" → "2.57+"` (AGP 9 compat).
- Bump `ksp = "2.2.21-2.0.5"` if a newer KSP2 patch is available.
- Run `./gradlew :app:assembleDebug` — expect deprecation warnings for any `kotlin-android` plugin applications (shouldn't exist post-5.7; if any leak through, swap to `kotlin("android")`).
- Re-run full unit + instrumented suite.
- Verification: a successful `:app:assembleDebug` + `:app:connectedDebugAndroidTest` on the emulator.

**Risk:** Hilt 2.57 sometimes breaks on nested `@Provides` modules or `@Singleton` binding cycles. If that surfaces, roll back to 2.56.2 and pin AGP 9 with an explicit Hilt override.

### 6.3 JDK 25 toolchain review — **week 11, spike**

**Deliverable:** a 200-word decision in `.omc/sprint6-jdk-decision.md` — either "move to JDK 25 in Sprint 6" with the change diff, or "stay on JDK 21 until Kotlin 2.3.x" with the blocking issue cited.

**Context:** JDK 25 was blocked on Kotlin 2.3.x. As of this sprint, check whether Kotlin 2.3.x has shipped (https://kotlinlang.org/docs/releases.html). If yes, spike a toolchain bump on a scratch branch; if no, re-defer.

### 6.4 Accompanist permissions → first-party API — **week 12, P2**

Accompanist's `rememberPermissionState` is on the deprecation path. Swap to `androidx.activity.compose.rememberLauncherForActivityResult` + a thin wrapper that exposes the same `PermissionState` shape we use in HomeScreen + SettingsScreen. Feature flag not needed — pure code swap.

### 6.5 Permission-flow connectedAndroidTest — **week 12, P2**

Three tests covering granted / denied / permanently-denied trees on the rationale dialog. Uses `GrantPermissionRule` where possible; `UiAutomator` to tap system dialogs where the rule doesn't reach.

### 6.6 FR-008 Suggestion rating (P2 blueprint) — **week 12, stretch**

- Thumbs up/down next to each suggestion card.
- `SuggestionRating` Room table keyed by `audio_clip_id + context_hash`.
- Ranker reads the rating table, adds a small positive/negative offset to the cosine-sim score.
- Empty-state behavior: no rating = zero offset (current Sprint 5 behavior).

**Skip if 6.1 overruns.** This is the first P2 item and can slide to Sprint 7 without blocking.

### 6.7 FR-012 Manual search (P2 blueprint) — **week 12, stretch**

- Search box in `:feature:search` (screen already exists, currently inert).
- Queries `audio_clips` via `tags LIKE` + title substring (good enough for 15-clip library).
- Promote to FTS4 when library crosses 50 clips; track the threshold in `AudioClipDao.observeCount`.

**Skip if 6.1 overruns.** Depends on library-growth timeline, which is external to this sprint.

## Sprint 6 non-goals

- **No new first-party ML models.** distiluse-v2 lives for the entirety of Phase 2 unless a production regression forces a swap. Changing models ≈ Sprint-scale work (convert, upload, verify, re-embed).
- **No analytics / crash reporting.** Blocks on privacy-policy + DPIA — Sprint 7 earliest.
- **No new feature modules.** Every item above is a vertical slice through existing modules.
- **No UI redesign.** Material 3 2026.03 is current; the design language stays put.

## Testing contract for Sprint 6

- Unit tests: **+10 minimum**. Downloaded-resume + WorkManager + mirror-failover + permission-wrapper + suggestion-rating = natural new test surface.
- Instrumented tests: **+3 minimum** (the 6.5 permission trees).
- Emulator verification per item: mandatory. Every item report cites ≥1 screenshot from `.omc/sprint6-step*-*.png`.
- Zero deprecation warnings after AGP 9.0 lands.

## Decisions to lock at kickoff

| Decision | Recommendation | Locked? |
|---|---|---|
| WorkManager vs. custom coroutine scope for downloads | **WorkManager** — survives process death, respects user constraints | TBD |
| HF mirror hosted under personal or org account | **`Jorisme/soundsnap-distiluse-tflite-int8`** (matches release-primary org) | TBD |
| AGP 9 on main vs. a feature branch | **Feature branch first** — merge after instrumented suite green | TBD |
| Whether 6.6 + 6.7 are in-scope or stretch | **Stretch, in written order** — ship 6.6 before 6.7 if only one fits | TBD |

## Risks + unknowns

- **Kotlin 2.3.x release date.** Not public as of drafting. If it ships mid-sprint, 6.3 turns from "decision doc" into "real migration" — budget +1 session.
- **AGP 9 + Hilt 2.57 compat.** Not all AGP 9.x patches are Hilt 2.57-tested. Keep the rollback option ready.
- **WorkManager + Compose state.** Non-trivial; the plan above assumes two sessions for 6.1. Slip = drop 6.6 or 6.7.
- **HF upload auth.** The user's GitHub is set up; HF account + token is a first-time setup in this repo.

## Deliverables checklist

At end of Sprint 6 we expect in `.omc/`:

- [ ] `sprint6-step1-resumable-downloads-report.md`
- [ ] `sprint6-step2-agp9-migration-report.md`
- [ ] `sprint6-jdk-decision.md` (decision doc, 200 words)
- [ ] `sprint6-step4-permissions-firstparty-report.md` *(if 6.4 ships)*
- [ ] `sprint6-step5-permission-instrumented-tests-report.md` *(if 6.5 ships)*
- [ ] `sprint6-step6-suggestion-rating-report.md` *(if 6.6 ships)*
- [ ] `sprint6-step7-manual-search-report.md` *(if 6.7 ships)*
- [ ] `sprint6-report.md` (sprint wrap, matches `sprint5-report.md` format)

## Kickoff prerequisites

1. Commit Sprint 5 work to a named commit ("Sprint 5 complete: TFLite embedder + FR-011/013/014 + Kotlin 2.2 sweep") on `main`.
2. Push to GitHub so the Sprint 5 models-v1 release is reachable via public PR history.
3. Confirm the emulator AVD is Pixel 9 Pro XL at API 36 (Sprint 5 baseline).
4. Lock the four §Decisions at the top of the first 6.1 session.
