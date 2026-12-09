# Research: Faster Local Builds

## Current build setup

- Gradle 9.5.1, Kotlin 2.4.20, AGP 8.13.2, Compose Multiplatform 1.11.1, SQLDelight 2.4.1.
- `gradle.properties` already sets `org.gradle.parallel=true`, `org.gradle.caching=true`, `org.gradle.tooling.parallel=true`, `android.nonTransitiveRClass=true`, `kotlin.native.ignoreDisabledTargets=true`, and a 4 GB heap for the Gradle and Kotlin daemons.
- `org.gradle.configuration-cache=false`.
- `kotlin.incremental.native` is unset (off).
- Nine modules declare both `iosArm64` and `iosSimulatorArm64`: `:composeApp`, `:core:domain`, `:core:data`, `:core:ui`, `:feature:home`, `:feature:addresses`, `:feature:catalog`, `:feature:recipes`, `:feature:settings`.
- Xcode's run script calls `:composeApp:embedAndSignAppleFrameworkForXcode`. There are no custom `tasks.register`, `doLast`, or `afterEvaluate` hooks in the repo.
- Kotlin 2.4.20 is inside the published compatibility window for Gradle 9.5.1 and AGP 8.13.2 (Gradle up to 9.7.0, AGP up to 9.3.1). No version bump is required.

## Decision: Enable the Gradle configuration cache

**Decision**: Set `org.gradle.configuration-cache=true` and `org.gradle.configuration-cache.parallel=true`.

**Rationale**: Configuration is repeated on every developer build and is pure overhead on a small code base. The Kotlin Multiplatform plugin has supported the configuration cache, including `embedAndSignAppleFrameworkForXcode`, since Kotlin 1.9.20. This repo has no custom tasks that capture a `Project` at execution time. Parallel cache loading is the matching switch on Gradle 9.

**Alternatives considered**:

- Leave the cache off. Rejected: it is the main fix for repeated configuration of nine modules.
- `org.gradle.configureondemand=true`. Rejected: it skips project configuration and fights the configuration cache.
- Problem mode `warn`. Rejected: a stored-but-wrong cache is worse than a failed build. Gradle 9 should fail on a cache problem; if a plugin cannot store its state, drop `org.gradle.configuration-cache` back to `false` and record why in `measurements.md` (spec FR-008). Do not upgrade the plugin to chase a fix.

## Decision: Enable Kotlin/Native incremental klib compilation

**Decision**: Set `kotlin.incremental.native=true`.

**Rationale**: On Kotlin 2.4.20 this flag is Beta and is the documented switch for warm debug rebuilds. It recompiles only the changed part of a klib into the binary, which is the cost that dominates a one-file iOS rebuild. The project already uses debug binaries for daily work. Kotlin's own guidance is that this cache is local to the build and is not for clean CI runs; clean builds are out of scope here.

**Alternatives considered**:

- Leave it off. Rejected: configuration cache alone does not shorten the native compile of a changed file enough to trust a 30% iOS cut.
- `kotlin.native.binary.batchedCacheBuild` (Kotlin 2.5 experimental). Rejected: requires a version bump and targets clean builds.
- `kotlin.native.binary.enableReleaseBinaryCache`. Rejected: the measured tasks are debug, and release caching trades runtime optimization for link time.

## Decision: Do not touch the native compiler cache switch

**Decision**: Do not set `kotlin.native.cacheKind` and do not call `disableNativeCache`.

**Rationale**: Since Kotlin 1.9.20 the compiler cache is on by default for debug binaries, and Compose Multiplatform no longer needs `cacheKind=none`. Kotlin 2.3.20 deprecated `kotlin.native.cacheKind`; disabling the cache is now an explicit, slower opt-out. The project does not disable it today.

**Alternatives considered**:

- Set `kotlin.native.cacheKind=static`. Rejected: deprecated and already the default behavior.

## Decision: Keep both Apple targets registered

**Decision**: Leave `iosArm64()` and `iosSimulatorArm64()` in every KMP module. Daily timing uses `:composeApp:linkDebugFrameworkIosSimulatorArm64`. The phone check uses `:composeApp:linkDebugFrameworkIosArm64`. Xcode keeps calling `embedAndSignAppleFrameworkForXcode`, which follows the active SDK.

**Rationale**: Kotlin's guidance is to run the single `linkDebug*` task you need, not `build` or `assemble`. Those two link tasks are already per-architecture, and the Xcode embed task builds only the SDK Xcode is compiling. Removing `iosArm64` unless a property is set would break a device run from Xcode or Android Studio unless every entry point passed that property, and it would split the configuration cache into two graphs. Spec FR-004 (a simulator build must not also be required to produce a phone package) is satisfied by which task is invoked.

**Implementation check**: Dry-run `:composeApp:linkDebugFrameworkIosSimulatorArm64` and confirm the task list does not include `compileKotlinIosArm64` or `linkDebugFrameworkIosArm64`. If it does, cut that dependency. Do not unregister `iosArm64` as the first move.

**Alternatives considered**:

- Register `iosArm64` only when `-Pfood.ios.device=true`, and teach the Xcode script to pass it for `iphoneos`. Rejected as the default. Use it only if the dry-run shows the simulator task actually builds the device binary and the dependency cannot be removed any other way.

## Decision: Do not retune the heap or the GC

**Decision**: Keep `-Xmx4096m` for the Gradle JVM and the Kotlin daemon. Do not add a GC flag.

**Rationale**: 4 GB is already set. A larger heap or a different collector is a guess without a GC log, and a larger heap can push a laptop into swap.

**Alternatives considered**:

- `-XX:+UseParallelGC` and an 8 GB heap. Rejected: no evidence the current builds are GC-bound.

## Decision: How to time a "one-file edit"

**Decision**: The edited file is `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`. Each timed sample toggles one comment line so Kotlin must recompile. Three samples, then the median. One untimed warmup run of the same task happens before the three samples. The file is restored afterward so the measurement does not stay in the tree.

**Rationale**: `commonMain` feeds both Android and iOS, so the same edit matches both scenarios. Three up-to-date reruns with no edit would time configuration only and would overstate the win.

**Alternatives considered**:

- Time `:composeApp:build` or a full `assemble`. Rejected: those tasks build extra binaries, including the device framework, and are not the daily path.
- Time `embedAndSignAppleFrameworkForXcode` for the median. Rejected: it needs Xcode's environment (`SDK_NAME`, configuration). The link task is the repeatable compile. One manual simulator launch still proves the app opens.

## Decision: What is already on and stays

**Decision**: Leave `org.gradle.parallel`, `org.gradle.caching`, `org.gradle.tooling.parallel`, `android.nonTransitiveRClass`, and `kotlin.native.ignoreDisabledTargets` as they are. Do not add a remote build cache.

**Rationale**: They already match the Kotlin and Gradle recommendations for local builds. A remote cache is out of scope.
