# Tasks: Faster Local Builds

**Input**: Design documents from `/specs/008-faster-kmp-builds/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD. Validation is the timed runs and launch checks in [quickstart.md](./quickstart.md).

**Organization**: Tasks are grouped by user story. Baselines are foundational and must be recorded before `gradle.properties` changes.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1 / US2 / US3 / US4 for story phases only
- Exact file paths included

## Path Conventions

Build settings live in `gradle.properties`. Timing log lives in `specs/008-faster-kmp-builds/measurements.md`. The one-line edit file is `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`. Commands are in [contracts/build-scenarios.md](./contracts/build-scenarios.md).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Create the measurement log before any build setting changes

- [x] T001 Create `specs/008-faster-kmp-builds/measurements.md` with an empty before/after block for each `Build scenario.id` in data-model.md (`android-debug`, `ios-simulator-debug`, `ios-device-debug`), columns for `Build baseline.scenario id`, `Build baseline.samples (seconds)`, `Build baseline.median (seconds)`, `Build baseline.git revision`, and `Build baseline.date`, plus a note of `Build scenario.command`, `Build scenario.samples`, `Build scenario.edit`, `Build scenario.warmup`, and `Build scenario.counts toward the 30% bar`. Do not invent times.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Record warm baselines on the current settings

**⚠️ CRITICAL**: No speed flag changes until this phase is complete

- [x] T002 Record the `android-debug` baseline in `specs/008-faster-kmp-builds/measurements.md` per `specs/008-faster-kmp-builds/quickstart.md` section 1, before editing `gradle.properties`. Use `Build scenario.command` from `specs/008-faster-kmp-builds/contracts/build-scenarios.md`, `Build scenario.warmup` (one untimed run), `Build scenario.edit` and `Build scenario.samples` (toggle one comment in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt` before each of 3 timed runs). Fill `Build baseline.samples (seconds)`, `Build baseline.median (seconds)`, `Build baseline.git revision`, and `Build baseline.date`. Restore `HomeScreen.kt`.
- [x] T003 Record the `ios-simulator-debug` baseline in `specs/008-faster-kmp-builds/measurements.md` the same way, using that scenario's `Build scenario.command` (`./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`). Same citations: `Build scenario.warmup`, `Build scenario.edit`, `Build scenario.samples`, `Build baseline.samples (seconds)`, `Build baseline.median (seconds)`, `Build baseline.git revision`, `Build baseline.date`. Restore `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`.

**Checkpoint**: Both daily baselines are written. `gradle.properties` is still unchanged.

---

## Phase 3: User Story 1 - Faster repeat Android build (Priority: P1) 🎯 MVP

**Goal**: Configuration cache is on, and the warm Android repeat build is at most 70% of its baseline. The debug app still opens.

**Independent Test**: Median of three warm `:composeApp:assembleDebug` runs after a one-line edit ≤ 70% of the T002 median, and the Android app opens on the existing main screens.

### Implementation for User Story 1

- [x] T004 [US1] In `gradle.properties`, set `org.gradle.configuration-cache=true` and `org.gradle.configuration-cache.parallel=true` per `specs/008-faster-kmp-builds/research.md`. Do not change the heap, `kotlin.native.cacheKind`, or dependency versions. Record configuration-cache `State of a speed setting` as on in `specs/008-faster-kmp-builds/measurements.md`.
- [x] T005 [US1] Re-time `android-debug` per `specs/008-faster-kmp-builds/quickstart.md` section 3 into the after columns of `specs/008-faster-kmp-builds/measurements.md`. Pass when the after median is ≤ 70% of `Build baseline.median (seconds)`. If configuration fails, set the configuration-cache lines in `gradle.properties` back to off, record the Gradle error, and set `State of a speed setting` to off. Restore `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`.
- [x] T006 [US1] Install and open the Android debug app built by `:composeApp:assembleDebug` and confirm the existing main screens. Write the result in `specs/008-faster-kmp-builds/measurements.md`.

**Checkpoint**: US1 is done when the Android time bar passes (or the failing flag is off and the miss is recorded) and the app launches.

---

## Phase 4: User Story 2 - Faster repeat iOS simulator build (Priority: P1)

**Goal**: Native incremental compilation is on, the simulator link does not build the device binary, and the warm simulator repeat build is at most 70% of its baseline. The simulator app still opens.

**Independent Test**: Dry-run of the simulator link omits device tasks; median of three warm simulator link runs ≤ 70% of the T003 median; the simulator app opens.

### Implementation for User Story 2

- [x] T007 [US2] In `gradle.properties`, set `kotlin.incremental.native=true` per `specs/008-faster-kmp-builds/research.md`. Do not set `kotlin.native.cacheKind`. Record native-incremental `State of a speed setting` as on in `specs/008-faster-kmp-builds/measurements.md`.
- [x] T008 [US2] Dry-run `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` per `specs/008-faster-kmp-builds/contracts/build-scenarios.md`. Confirm `compileKotlinIosArm64` and `linkDebugFrameworkIosArm64` are absent. If either is present, remove that dependency from the module `build.gradle.kts` that adds it (`composeApp/build.gradle.kts` and, only if required, `core/domain/build.gradle.kts`, `core/data/build.gradle.kts`, `core/ui/build.gradle.kts`, `feature/home/build.gradle.kts`, `feature/addresses/build.gradle.kts`, `feature/catalog/build.gradle.kts`, `feature/recipes/build.gradle.kts`, `feature/settings/build.gradle.kts`). Do not unregister `iosArm64()` unless that is the only way to keep it out of the simulator task (research.md fallback). Note the dry-run result in `specs/008-faster-kmp-builds/measurements.md`.
- [x] T009 [US2] Re-time `ios-simulator-debug` per `specs/008-faster-kmp-builds/quickstart.md` section 3 into `specs/008-faster-kmp-builds/measurements.md`. Pass when the after median is ≤ 70% of `Build baseline.median (seconds)`. If the link fails or the binary is wrong, set `kotlin.incremental.native=false` in `gradle.properties` and set `State of a speed setting` to off with the reason. Restore `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`.
- [x] T010 [US2] Launch the iOS simulator app. Keep the Xcode run script in `iosApp/iosApp.xcodeproj/project.pbxproj` calling `:composeApp:embedAndSignAppleFrameworkForXcode`. Confirm the existing main screens and write the result in `specs/008-faster-kmp-builds/measurements.md`.

**Checkpoint**: US2 is done when the simulator time bar passes (or the failing flag is off and the miss is recorded), the dry-run excludes device tasks, and the simulator app launches.

---

## Phase 5: User Story 3 - Physical phone build still available (Priority: P2)

**Goal**: An explicit device build still produces the phone framework. It is not part of the simulator timing.

**Independent Test**: `./gradlew :composeApp:linkDebugFrameworkIosArm64` succeeds and the `iosArm64` debug framework artifact exists.

### Implementation for User Story 3

- [x] T011 [US3] Run the `ios-device-debug` command from `specs/008-faster-kmp-builds/contracts/build-scenarios.md` once (`Build scenario.samples` is 1). This is the data-model.md `Phone build request` and does not satisfy `ios-simulator-debug`. Confirm the `iosArm64` debug framework artifact exists and record pass/fail in `specs/008-faster-kmp-builds/measurements.md`. Do not time it.

**Checkpoint**: Device framework link succeeds without being required by the simulator scenario.

---

## Phase 6: User Story 4 - Shared project settings (Priority: P2)

**Goal**: Surviving speed flags live in the project file. A second daily run reuses the configuration cache. The edit file is clean.

**Independent Test**: `gradle.properties` contains only the flags still marked on, no home-directory Gradle file is required, and `HomeScreen.kt` has no leftover measurement comment.

### Implementation for User Story 4

- [x] T012 [US4] Confirm the surviving flags are in `gradle.properties` and that `~/.gradle/gradle.properties` is not required for them. Run each daily command from `specs/008-faster-kmp-builds/contracts/build-scenarios.md` once more and confirm Gradle reports the configuration cache was reused. Record that in `specs/008-faster-kmp-builds/measurements.md`. If reuse is impossible, set configuration-cache `State of a speed setting` to off in `gradle.properties` and record why.
- [x] T013 [US4] Restore `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt` if a measurement comment from `Build scenario.edit` is still present.

**Checkpoint**: A fresh checkout sees the same flags, and the source edit did not stick.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: One pass over the whole quickstart

- [x] T014 Check `specs/008-faster-kmp-builds/measurements.md` against `specs/008-faster-kmp-builds/quickstart.md` section 4 and section 5: both daily after medians ≤ 70% of `Build baseline.median (seconds)`, Android and simulator launches noted, device link noted, `HomeScreen.kt` clean, flags only in `gradle.properties`.
- [x] T015 If T005, T009, or T012 turned a flag off, make `gradle.properties` match the `State of a speed setting` values in `specs/008-faster-kmp-builds/measurements.md` and leave the failure reason in that file.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on T001. Blocks every user story. T003 depends on T002 because both edit `HomeScreen.kt` and both use the Gradle daemon
- **User Story 1 (Phase 3)**: Depends on Phase 2
- **User Story 2 (Phase 4)**: Depends on Phase 2. Start T007 after T004 so both edits to `gradle.properties` stay sequential
- **User Story 3 (Phase 5)**: Depends on Phase 2. Run it when no timed Gradle command is in progress
- **User Story 4 (Phase 6)**: Depends on US1 and US2, so the flags are in their final on/off state
- **Polish (Phase 7)**: Depends on US1–US4

### User Story Dependencies

- **User Story 1 (P1)**: After baselines. No dependency on US2–US4
- **User Story 2 (P1)**: After baselines. Independently testable. Shares `gradle.properties` with US1, so do not edit that file at the same time
- **User Story 3 (P2)**: After baselines. Does not need the time bars
- **User Story 4 (P2)**: After US1 and US2, because it checks the flags that remain

### Parallel Opportunities

- No two Gradle timings run together
- T006 (Android launch) can run while T008 (simulator dry-run) is only a task-list check, after T004 and T007 have both finished writing `gradle.properties`
- US3 can run after the foundational baselines and apart from a timed build

---

## Parallel Example: User Story 1 and User Story 2

```bash
# After T004 and T007 have finished (gradle.properties is stable):
# Terminal A — Android launch check
Task: "T006 Install and open the Android debug app"

# Terminal B — simulator task-graph check (does not link)
Task: "T008 Dry-run linkDebugFrameworkIosSimulatorArm64"
```

Do not overlap T002, T003, T005, T009, T011, or T012. They all invoke Gradle.

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 and Phase 2 (both baselines; iOS baseline is cheap to keep even for an Android-only stop)
2. Complete Phase 3 (configuration cache, Android retime, Android launch)
3. **STOP and VALIDATE**: Android median ≤ 70% of baseline and the app opens

### Incremental Delivery

1. Setup + baselines
2. US1 Android speed and launch
3. US2 Simulator speed, dry-run, and launch
4. US3 Device framework still links
5. US4 Flags live in the repo and the edit file is clean
6. Polish pass over `quickstart.md`

### Parallel Team Strategy

One person should own `gradle.properties` and the Gradle timings. A second person can do the Android launch (T006) only after the flags have stopped changing.

---

## Notes

- [P] is unused on purpose: the timed tasks share the Gradle daemon and `HomeScreen.kt`
- Story labels map to spec.md user stories
- Restore `HomeScreen.kt` after every timed set
- Do not time `./gradlew build`, `assemble`, or a clean build
- Commit `gradle.properties` and `measurements.md` together when the numbers are real; do not commit a leftover comment in `HomeScreen.kt`
