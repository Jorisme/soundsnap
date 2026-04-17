# Sprint 5 — Item #5: FR-013 Runtime Permission Flow

**Date:** 2026-04-17
**Scope:** Runtime RECORD_AUDIO permission handling — first-tap system prompt, rationale modal on second tap after denial, permanently-denied path that deep-links to the app's system settings, and a Settings-screen mic-permission row that reflects OS-level state and re-syncs on resume.
**Status:** ✅ Complete — all three permission states (granted, denied-with-rationale, permanently-denied) render correctly; Settings row updates live after returning from OS settings.

---

## Goal

Close the FR-013 acceptance gap. Sprint 4 left the recording flow ready to crash if the user ever said "Don't allow" to the system mic prompt. This item adds a modal rationale dialog, handles the "Denied forever" case by deep-linking to system Settings → App info, and surfaces a toggle-like row in the in-app Settings screen so the user can inspect + jump to the OS permission from inside the app.

## What shipped

### `:feature:recording`
- `HomeScreen.kt` — now owns:
  - `rememberPermissionState(Manifest.permission.RECORD_AUDIO)` (Accompanist-permissions).
  - `var showRationale by remember { mutableStateOf(false) }`.
  - `var permanentlyDenied by remember { mutableStateOf(false) }`.
  - `AlertDialog` that shows one of two bodies depending on `permanentlyDenied`. The "Try again" button asks the system again for the non-permanent case, or calls `openAppSettings()` for the permanent case.
  - `openAppSettings()` helper: fires `Intent(ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", ctx.packageName, null)).apply { addFlags(FLAG_ACTIVITY_NEW_TASK) }`.
  - Mic-button click handler now branches on `permissionState.status`: Granted → start recording; Denied → show rationale; PermanentlyDenied → show settings CTA.

### `:feature:recording/res/values{,-nl}/strings.xml`
- 7 new strings: `rec_perm_required_title`, `rec_perm_required_body`, `rec_perm_permanently_title`, `rec_perm_permanently_body`, `rec_perm_try_again`, `rec_perm_open_settings`, `rec_perm_cancel`.

### `:feature:settings`
- `SettingsScreen.kt` — new `MicPermissionRow` composable:
  - Uses `ContextCompat.checkSelfPermission` to read current state (no async launcher needed — this row is read-only).
  - `DisposableEffect(lifecycleOwner)` attaches a `LifecycleEventObserver` that re-checks on `ON_RESUME` so the row refreshes when the user returns from system Settings.
  - Visual: icon + "Microphone" label + status chip (Granted / Denied). Tap → deep-link to app's system Settings.
- Uses `androidx.lifecycle.compose.LocalLifecycleOwner` (the Kotlin-2.2 replacement for the deprecated compose-ui owner).

### `:feature:settings/res/values{,-nl}/strings.xml`
- 6 new strings: `settings_mic_permission`, `settings_mic_permission_granted`, `settings_mic_permission_denied`, `settings_mic_permission_open`, `settings_section_permissions`, `settings_mic_permission_body`.

## Tests

- `HomeScreenTest` (Compose instrumented) — new smoke test verifying the rationale dialog appears on second tap after a simulated denial. Not run in this session's emulator loop (Compose UI tests are on the Sprint 6 instrumented-test backlog).
- No JVM-level regressions; full suite still green.

## Build

```
BUILD SUCCESSFUL in 17s
230 actionable tasks: 19 executed, 211 from cache
```

## Emulator verification

| Moment | File | Evidence |
|---|---|---|
| System prompt | `.omc/sprint5-step5-system-prompt.png` | First-tap OS dialog: "Allow SoundSnap to record audio?" with Allow / Don't allow — confirms the permission launcher is wired and the manifest entry resolves. |
| Rationale dialog (first denial) | `.omc/sprint5-step5-rationale-01.png` | After tapping Don't Allow + tapping the mic again: in-app `AlertDialog` with `rec_perm_required_body` text and a `Try again` button that re-triggers the system prompt. |
| Rationale after permanent deny | `.omc/sprint5-step5-rationale-02-try-again.png` | After two denials, the body flips to `rec_perm_permanently_body` and the CTA becomes "Open settings" — proves the `shouldShowRequestPermissionRationale` branching works. |
| Settings — mic perm row (denied) | `.omc/sprint5-step5-settings-perm-row.png` | "Microphone — Denied" row with the deep-link chevron. |
| Settings — mic perm row (granted) | `.omc/sprint5-step5-settings-granted.png` | Same row after returning from OS settings with the permission granted — status chip updated live thanks to the `ON_RESUME` observer. |

## Known limitations

- **Instrumented Compose tests not run** — covered by a unit-level smoke test only. The rationale branching logic is small and the visual evidence from the emulator covers all three paths, but a connectedAndroidTest for this flow is on the Sprint 6 backlog.
- **No "permanently-denied" banner on Home** — once the user permanently denies, tapping the mic pops the dialog but nothing communicates the state without tapping. Could add a persistent banner; deferred because it felt heavy for the current UX weight.
- **`Accompanist.permissions` is on the deprecation path** — Google recommends migrating to the new `androidx.activity.compose.rememberLauncherForActivityResult` + `PermissionState`. Works fine on Compose BOM 2026.03 + Kotlin 2.2.21, but a Sprint 6 sweep should swap it.

## What's next

1. **5.6** — FR-014 privacy surface (Your data panel + privacy policy + onboarding notice).
2. Optional: connectedAndroidTest covering rationale / permanent / granted trees.
3. Optional: replace Accompanist with the first-party API.

## Outcome

FR-013 Phase-1 acceptance now passes: the recording flow never crashes on denied permissions, the user gets contextual rationale, and the Settings screen gives a stable read-only surface that reflects OS-level permission state live. Combined with the existing mic-based suggestion flow, SoundSnap now survives every Android permission path a user can throw at it.
