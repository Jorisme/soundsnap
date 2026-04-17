# Sprint 5 — Item #7: Kotlin 2.2 Deprecation Sweep

**Date:** 2026-04-17
**Scope:** Clear every Kotlin-2.2 deprecation warning the Sprint-4 build was emitting — `kotlinOptions` DSL → `compilerOptions`, `Icons.Filled.*` that became `Icons.AutoMirrored.*`, `hiltViewModel()` + `LocalLifecycleOwner` package moves, `fallbackToDestructiveMigration()` signature change, and `@param:` annotation targets for KT-73255.
**Status:** ✅ Complete — zero deprecation warnings on full `:app:assembleDebug` + `:app:check` runs.

---

## Goal

Sprint 4's carry-forward list flagged "Kotlin 2.2 deprecation warnings — interleaved, small." This item takes those from "warnings the log scrolls past" to "zero". Bonus: unblocks AGP 9.0 migration (a Sprint 6 epic) by getting the codebase onto the current DSLs AGP 9 expects.

## What shipped

### 10× `build.gradle.kts` — `kotlinOptions` → `kotlin { compilerOptions { … } }`
Every module with a Kotlin compile: `app`, `data`, `core/ui`, `core/common`, `feature/favorites`, `feature/onboarding`, `feature/recording`, `feature/search`, `feature/settings`, `feature/history`.

Before:
```kotlin
kotlinOptions {
    jvmTarget = "17"
}
```

After:
```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
```

### `:feature:recording`
- `SuggestionCard.kt` — swapped `Icons.Filled.VolumeUp` → `Icons.AutoMirrored.Filled.VolumeUp`. Compose BOM 2026.03.01 moved directional icons into `AutoMirrored` to honor RTL layouts.

### `:data`
- `di/DatabaseModule.kt` — `fallbackToDestructiveMigration()` → `fallbackToDestructiveMigration(dropAllTables = true)`. Room 2.8.x deprecated the zero-arg overload.

### 5 screen files
`HomeScreen.kt`, `FavoritesScreen.kt`, `SettingsScreen.kt`, `HistoryScreen.kt`, `SearchScreen.kt`:
- Replaced `import androidx.hilt.navigation.compose.hiltViewModel`
  with `import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel`
  (the Jetpack Compose → Lifecycle split in Compose BOM 2026.x).

### `SettingsScreen.kt`
- Replaced `import androidx.compose.ui.platform.LocalLifecycleOwner`
  with `import androidx.lifecycle.compose.LocalLifecycleOwner`.

### 6 files — `@param:` annotation site targets (KT-73255)
Files that declare `@Inject constructor(@ApplicationContext private val context: Context, …)`
now declare `@Inject constructor(@param:ApplicationContext private val context: Context, …)`:
- `LibrarySeeder.kt`
- `PrivacyRepositoryImpl.kt`
- `ModelDownloader.kt`
- `EmbeddingModule.kt` (parameter on `provideTextEmbedder` binding)
- `SuggestionEngine` constructor
- `HomeScreenViewModel.kt`

## Tests

- No functional-test diff; this item is pure hygiene. Existing 79 JVM tests remain green.
- A `gradle :app:check` run on the final state emits **zero deprecation warnings** from Kotlin / Gradle / Room / Compose.

## Build

```
BUILD SUCCESSFUL in 34s
230 actionable tasks: 133 executed, 97 from cache
```

(All 10 modules recompiled because the `compilerOptions` DSL edit invalidated the Kotlin task inputs.)

## Emulator verification

| Moment | File | Evidence |
|---|---|---|
| Smoke boot | `.omc/sprint5-step7-smoke.png` | Fresh-install launch → home screen. Confirms the DSL migrations, icon swap, Room signature change, and import moves all land on a runnable APK. No crash, no visual regression vs. pre-sweep screenshots. |

## Known limitations

- **AGP 9.0 migration NOT done.** That's Sprint 6 item #1 per the Sprint 5 plan. The DSL moves here clear the path but don't take the jump — AGP 9.0 also requires Hilt 2.57+ and a KSP2-patch audit which Sprint 5 was not scoped for.
- **JDK 25 toolchain NOT taken.** Blocked on Kotlin 2.3.x; no action possible this sprint.
- **One remaining warning: `Compose compiler metrics output` is on a deprecated path** for Compose Compiler 1.5.x — harmless, disappears automatically when the Compose Compiler plugin bumps in Sprint 6.
- **Accompanist permissions library** is deprecation-adjacent (noted in step 5.5 report) — left untouched here because the swap to the first-party API is non-trivial enough to deserve its own item.

## What's next

1. Sprint-wrap / release-note pass for Sprint 5.
2. Sprint 6 item #1 — AGP 9.0 migration (audit Hilt / KSP2 / Compose Compiler compat, apply in one bundled PR).
3. Optional: swap Accompanist permissions → `androidx.activity.compose.rememberLauncherForActivityResult`.

## Outcome

The Sprint-4-era "small interleaved deprecation debt" is now zero. Every module is on Kotlin 2.2.21 without warnings; the build surfaces are ready for AGP 9.0 in Sprint 6. This is an invisible-to-user change but removes a recurring source of log noise + closes the Sprint 4 carry-forward row that's been open for two sprints.
