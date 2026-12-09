# Implementation Plan: Faster Local Builds

**Branch**: `008-faster-kmp-builds` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/008-faster-kmp-builds/spec.md`

## Summary

Cut warm repeat-build time for the Android app and the iOS simulator app by at least 30% (median of three timed runs after a one-line edit in shared UI code) without changing product behavior, module boundaries, or dependency versions. Turn on Gradle configuration cache and Kotlin/Native klib incremental compilation. Keep both Apple targets registered: the daily simulator task and the Xcode embed task already build one architecture. Record before/after times in this feature folder, then launch both apps and produce the device framework once.

## Technical Context

**Language/Version**: Kotlin 2.4.20, Gradle 9.5.1, AGP 8.13.2, Compose Multiplatform 1.11.1

**Primary Dependencies**: Kotlin Multiplatform plugin, Android Gradle Plugin, Compose Multiplatform, SQLDelight 2.4.1. No new libraries.

**Storage**: N/A for product data. Timing record lives in `specs/008-faster-kmp-builds/measurements.md` (written during implementation). Build caches stay in the local Gradle and `~/.konan` directories and are not committed.

**Testing**: Timed Gradle runs in [quickstart.md](./quickstart.md), plus one Android launch, one iOS simulator launch, and one device-framework link. No new unit tests.

**Target Platform**: Developer Mac, Android app (minSdk 24) and iOS simulator. Physical iPhone build stays available as its own task.

**Project Type**: Compose Multiplatform mobile app (build configuration only)

**Performance Goals**: Median warm repeat time ≤ 70% of the pre-change median for `:composeApp:assembleDebug` and for `:composeApp:linkDebugFrameworkIosSimulatorArm64` (SC-001, SC-002)

**Constraints**: No dependency or toolchain upgrades. No remote/CI cache. No module split. Cold and from-scratch builds are not the success measure. A setting that breaks either daily build is removed (FR-008).

**Scale/Scope**: `gradle.properties` plus a dry-run check of the simulator task graph. Nine KMP modules already declare `iosArm64` and `iosSimulatorArm64`; they stay that way unless the dry-run shows the simulator task also builds the device binary.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan plus research, data-model, contracts, quickstart |
| Clean Architecture boundaries | PASS | No domain, data, or UI changes. Settings stay in Gradle |
| Stack constraints | PASS | No new library and no version bump. Kotlin 2.4.20 already supports these flags |
| SOLID / Stores | PASS | No new types |
| YAGNI / KISS | PASS | Two properties plus a task-graph check. No `buildSrc`, no target-removal flag, no remote cache |
| Human-readable / package | PASS | Property names are the documented Gradle and Kotlin keys |

**Post-design re-check**: PASS. The developer-facing contract is three existing Gradle tasks. Device and simulator stay separate tasks. Product code is untouched.

## Project Structure

### Documentation (this feature)

```text
specs/008-faster-kmp-builds/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── build-scenarios.md
├── measurements.md      # implementation writes the before/after numbers
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
gradle.properties                         # UPDATE — configuration cache, native incremental compilation
iosApp/iosApp.xcodeproj/project.pbxproj   # UNCHANGED — still calls embedAndSignAppleFrameworkForXcode
composeApp/build.gradle.kts               # UNCHANGED unless the simulator dry-run also builds iosArm64
core/*/build.gradle.kts                   # UNCHANGED under the same condition
feature/*/build.gradle.kts                # UNCHANGED under the same condition
```

**Structure Decision**: Speed settings belong in the shared `gradle.properties` so a fresh checkout picks them up. Apple targets stay declared in every KMP module. The Xcode run script already delegates to `embedAndSignAppleFrameworkForXcode`, which selects the architecture from the active SDK.

## Complexity Tracking

> No constitution violations requiring justification.
