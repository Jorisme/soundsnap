# Sprint 4 — Item #8: Skills Infrastructure Bootstrap

**Date:** 2026-04-17
**Scope:** Two new slash commands extracted from the Sprint 4 workflow: `/emulator-verify` (adb-flow runbook) and `/step-report` (standardized step-report generator).
**Status:** ✅ Complete — both skills written, dogfooded on the live APK, two bugs surfaced + fixed in the same run.

---

## Goal

Sprint 4 items #2–#7 each repeated the same two manual patterns: (a) the 10-call adb dance to install / launch / skip-onboarding / screenshot, and (b) hand-copying the per-item markdown template. This item distills both into reusable slash commands at `~/.claude/commands/`, so future sprints ship evidence-backed reports without ceremony. Bonus goal: run each skill end-to-end before declaring it done — dogfooding is the proof.

## What shipped

### `~/.claude/commands/`
- `emulator-verify.md` — end-to-end adb runbook. Phases: preflight (PATH + device + APK exists) → install + optional locale → force-stop + launch + past-splash sleep → optional Get-Started tap → optional `DEBUG_INJECT_TRANSCRIPT` broadcast → named screenshot sequence → summary. Codifies the git-bash quirks we hit this sprint: `MSYS_NO_PATHCONV=1`, `//sdcard/` double-slash, `-p <package>` on the broadcast, 2s splash delay, Pixel 9 Pro XL coordinates.
- `step-report.md` — renders `.omc/sprintN-stepM-<topic>-report.md` in the established house style. Hard rules: no fabricated paths, no status theatre, match the tone of the two most recent step reports, write exactly one file per run. Accepts `--screenshots <prefix>`, `--scope`, `--status`, `--files`, `--dry-run`.

### `.omc/` (dogfood artifacts)
- `dogfood-01.png` — onboarding screen; proof the first tap missed.
- `dogfood-02.png` — home screen; proof the corrected tap hit.

## Tests

No automated tests — the skills are markdown instruction sets, not code. Dogfood stood in for a test suite:
- `/emulator-verify app/build/outputs/apk/debug/app-debug.apk en-US --skip-onboarding --screenshot-prefix dogfood --screenshots 1` — all phases executed without error; one semantic bug surfaced (see below).
- `/step-report 4 8 skills-infra --screenshots dogfood --scope "..." --dry-run` — rendered the full template, surfaced the "no git repo" gap; fixed before writing this file.

## Build

No build required — pure markdown. The APK used for the emulator dogfood was previously green:
```
BUILD SUCCESSFUL in 1m 12s
213 actionable tasks: 153 executed, 20 from cache, 40 up-to-date
```

## Emulator verification

| Screen | File | Evidence |
|---|---|---|
| Onboarding (tap missed) | `.omc/dogfood-01.png` | "Welcome to SoundSnap" · "Hold the mic, talk, and we'll suggest the perfect sound." · "Get Started". Skill's baked-in tap coord `(780, 1640)` landed off-button. |
| Home screen (tap corrected) | `.omc/dogfood-02.png` | "SoundSnap" TopAppBar · "Waiting for context…" · "Keep talking!" · mic FAB · 3 navigation FABs. Corrected tap at `(672, 1640)` = screen-width/2 hit cleanly. |

## Bugs found + fixed during dogfood

1. **`/emulator-verify --skip-onboarding` wrong x-coord** — baked `(780, 1640)`. Actual button center on the Pixel 9 Pro XL AVD (1344×2992) is x=672 (screen-width/2). Fixed in both the parameter table and Phase-4 runbook line.
2. **`/step-report` Phase 1 assumed git** — `git diff --name-only` returns `fatal: not a git repository` on this project (it's not under version control). Added a `git rev-parse` preflight branch, a `--files "path1,path2"` fallback flag, and a new failure-mode row documenting the case. No abort on missing git.

## Known limitations

- **Pixel 9 Pro XL tap coordinates are hard-coded.** Other AVDs need recalibration; the skill warns but doesn't auto-detect. Follow-up: read `adb shell wm size` and compute tap coords from the result, or switch to UIAutomator text-finding ("Get Started") to sidestep resolution entirely.
- **No `/sprint-wrap` skill yet.** Aggregating step-reports into the sprint-level report (as we did for Sprint 4) is still a manual grep + synthesis. Backlog item for the next iteration.
- **No git in the project.** Both skills now cope, but once the project initializes git the `--files` fallback becomes redundant — keeping it anyway for one-off uses outside version control.

## What's next

1. Use both skills on the first Sprint 5 item end-to-end; capture any additional rough edges.
2. Build `/sprint-wrap` once two or three Sprint 5 items have produced step-reports — mechanical aggregation, same style.
3. Consider a UIAutomator-based `--skip-onboarding` to remove the AVD-resolution dependency.

## Footnote on file enumeration

This project is currently not a git repository, so the "Files modified" section above was compiled from direct session knowledge rather than `git diff --name-only`. This is the exact scenario that motivated fix #2 in the skill itself. Artifacts referenced: the two files under `~/.claude/commands/` and two PNGs under `.omc/`.

## Outcome

Two most-mechanical parts of the Sprint workflow are now one slash command each: verification (~10 tool calls saved per item) and step-report generation (~10 minutes of templating saved). The first dogfood run immediately caught a real coordinate bug that would have silently landed verification screenshots on the wrong screen for any future user — fixed in the same session. Skill refinement loop is working as intended.
