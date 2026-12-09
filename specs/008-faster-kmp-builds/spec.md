# Feature Specification: Faster Local Builds

**Feature Branch**: `008-faster-kmp-builds`

**Created**: 2026-12-09

**Status**: Draft

**Input**: User description: "Ускорить локальные инкрементальные сборки KMP-приложения Food App на Android и iOS без смены поведения, модулей и версий зависимостей. Сейчас включены parallel, build cache и parallel sync; configuration cache выключен; каждый модуль собирает и iosArm64, и iosSimulatorArm64. Нужны измеримые цели для повторной сборки после небольшой правки (Android assembleDebug и iOS-framework), безопасное включение configuration cache и кэшей Kotlin/Native, и способ не компилировать неиспользуемую iOS-цель в обычном цикле, не ломая сборку устройства. Чистая сборка, CI-кэш, обновление стека и рефакторинг модулей вне скоупа. Успех — меньшее время тех же задач и успешный запуск на Android и iOS Simulator."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Faster repeat Android build (Priority: P1)

A developer changes a small part of one screen and builds the Android app again on the same machine. The repeat build finishes sooner than the same kind of repeat build did before this work. The app still installs and opens on the same main screens.

**Why this priority**: Android is a daily run target, and waiting on a small edit is the pain this feature exists to remove.

**Independent Test**: Record three repeat Android builds after a one-file screen edit on the current project. Apply the build-speed work. Repeat the same edit-and-build sequence three times. Compare the medians and launch the app.

**Acceptance Scenarios**:

1. **Given** a recorded baseline of three repeat Android builds after a one-file screen edit, **When** the same sequence is run after this work on the same machine, **Then** the median time is at most 70% of the baseline median.
2. **Given** the faster Android build finished, **When** the developer installs and opens the app, **Then** it reaches the existing main screens with the same behavior as before this work.
3. **Given** a setting tried for speed makes the Android app fail to build, **When** the work is considered done, **Then** that setting is narrowed or removed and the Android app builds again.

---

### User Story 2 - Faster repeat iOS simulator build (Priority: P1)

A developer changes a small part of one screen and builds the app for the iOS simulator again. The repeat build finishes sooner than the same kind of repeat build did before this work. The simulator app still opens on the same main screens. The ordinary daily build does not also have to produce a physical-phone package.

**Why this priority**: Simulator runs are the other daily path, and producing an unused phone package on every edit is wasted wait time.

**Independent Test**: Record three repeat simulator builds after a one-file screen edit. Apply the work. Repeat the sequence three times. Compare the medians, launch the simulator app, and confirm a daily simulator build was not required to also produce a phone package.

**Acceptance Scenarios**:

1. **Given** a recorded baseline of three repeat simulator builds after a one-file screen edit, **When** the same sequence is run after this work on the same machine, **Then** the median time is at most 70% of the baseline median.
2. **Given** the faster simulator build finished, **When** the developer opens the app in the simulator, **Then** it reaches the existing main screens with the same behavior as before this work.
3. **Given** the developer is doing an ordinary simulator run, **When** the build runs, **Then** it is not required to also produce an installable physical-phone package.
4. **Given** a setting tried for speed makes the simulator app fail to build, **When** the work is considered done, **Then** that setting is narrowed or removed and the simulator app builds again.

---

### User Story 3 - Physical phone build still available (Priority: P2)

A developer who needs a real iPhone can explicitly ask for a phone build and get a package that installs on the phone. That request is separate from the ordinary simulator run.

**Why this priority**: Speed for the daily simulator path must not remove the ability to ship a build to a device.

**Independent Test**: From a clean choice of "phone build", produce a package and confirm it is the phone variant, without having used that path for the simulator timing runs.

**Acceptance Scenarios**:

1. **Given** the developer explicitly requests a physical-phone build, **When** the build finishes, **Then** the result is a phone package that can be installed on a device.
2. **Given** the developer only runs the ordinary simulator build, **When** that build finishes, **Then** the phone package is not required for success of that run.

---

### User Story 4 - Shared project settings (Priority: P2)

Another checkout of the same project uses the same build-speed behavior without hand-edited settings that exist only on one machine. Caches may still warm up locally; the choices that make builds faster travel with the project.

**Why this priority**: A speedup that lives only in one developer's home directory does not help the team.

**Independent Test**: Clone or use a second checkout that has no personal build-speed edits, run the ordinary Android and simulator builds, and confirm they follow the project settings from this work.

**Acceptance Scenarios**:

1. **Given** a fresh checkout with no machine-only speed tweaks, **When** the developer runs the ordinary Android and simulator builds, **Then** those runs use the speed behavior stored in the project.
2. **Given** only local caches differ between two machines, **When** both use the same project revision, **Then** the checked-in build behavior is the same.

---

### Edge Cases

- The first build after the change, or a from-scratch build with empty caches, is not the success measure and may stay slow.
- A speed setting that breaks either platform is narrowed or removed until both the Android app and the simulator app build. A smaller speedup is acceptable; a broken build is not.
- If one platform cannot be made both faster and stable, the other platform's speedup still ships, and the unstable attempt is not left enabled.
- Editing shared code still produces a correct Android app and a correct simulator app, with no stale or half-updated result presented as success.
- An explicit phone build still succeeds after the daily path stops producing a phone package automatically.
- Timing is compared on the same machine, the same small edit, and the same repeat-build sequence. A difference caused only by a cold cache or a different machine does not count.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The project MUST record a baseline of repeat-build time for the Android app and for the iOS simulator app, each as the median of three runs after a one-file screen edit on one machine, before speed changes are judged.
- **FR-002**: After this work, the median of three repeat Android builds for that same scenario MUST be at most 70% of the recorded Android baseline.
- **FR-003**: After this work, the median of three repeat iOS simulator builds for that same scenario MUST be at most 70% of the recorded simulator baseline.
- **FR-004**: An ordinary simulator build MUST be able to finish without also producing a physical-phone package.
- **FR-005**: An explicit physical-phone build MUST still produce a package that can be installed on a phone.
- **FR-006**: The Android app and the iOS simulator app MUST launch and reach the existing main screens after the build changes, with no intended change to product behavior or saved user data.
- **FR-007**: Build choices that provide the speedup MUST be stored in the project so a fresh checkout uses them without hand-edited machine-only settings.
- **FR-008**: Any speed choice that makes the Android app or the simulator app fail to build MUST be narrowed or removed before the work is done, so both still build.
- **FR-009**: The work MUST NOT require a from-scratch build to be faster, a remote shared cache, a restructuring of the app into more parts, or a change of dependency versions, unless a version change is the only way to keep a build correct. Product screens and features stay as they are.
- **FR-010**: Measured before-and-after times for the Android scenario and the simulator scenario MUST be kept with the feature record so the result can be checked.

### Key Entities *(include if feature involves data)*

- **Build baseline**: The recorded median repeat-build time for one scenario (Android or iOS simulator) on one machine, taken before the speed work and used as the comparison point.
- **Build scenario**: A defined repeat build after a one-file screen edit: three timed runs, same machine, caches already warm from the same kind of build. Not a from-scratch build.
- **Phone build request**: An explicit developer choice to produce a physical-phone package, separate from the ordinary simulator run.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On the same machine, the median of three repeat Android builds after a one-file screen edit is at most 70% of the baseline median recorded before this work.
- **SC-002**: On the same machine, the median of three repeat iOS simulator builds after a one-file screen edit is at most 70% of the baseline median recorded before this work.
- **SC-003**: After the work, a developer can open the built Android app and the built simulator app and reach the existing main screens with unchanged product behavior.
- **SC-004**: A developer can request a physical-phone build and receive an installable phone package without using that request for ordinary simulator runs.
- **SC-005**: A fresh project checkout applies the same speed behavior with no machine-only hand edits. Local caches may still differ.
- **SC-006**: Both platforms still build. Any speed attempt that breaks a platform is not left active.

## Assumptions

- The person affected is a developer building this app locally on a Mac for Android and for the iOS simulator. A physical iPhone is occasional, not the default every edit.
- "Repeat build" means the second and later builds of the same small change once caches from that kind of build already exist. The first cold build is out of the success measure.
- A 30% reduction (median at most 70% of baseline) is the acceptance bar for each daily platform. The bar is per platform, judged on one developer machine and the same edit scenario. Missing the bar on either platform means the feature is not done.
- If a candidate speedup cannot be made stable, it is dropped. A broken Android or simulator build is never left in place, even if that attempt was faster.
- Dependency versions, app features, module boundaries, from-scratch build time, and remote or CI caches are unchanged unless a version bump is required to keep the build correct.
- Timing noise is handled by the median of three runs, not by a single sample.
