# Build measurements

Recorded on a dirty working tree at `3d75a62` (2026-12-09). Times are wall-clock seconds (`real` from `/usr/bin/time -p`).

The first series toggled one comment and was discarded: samples 2 and 3 were `FROM-CACHE` because the two comment states had already been compiled. The numbers below use a new comment on every sample (`// build-speed-sample <phase>-<n>` in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`), so `:feature:home` Kotlin compile actually ran. One untimed warmup ran before each set of three. The comment was removed afterward.

`android-debug` and `ios-simulator-debug` count toward the 30% bar. `ios-device-debug` does not.

| Scenario id | Command | Samples | Counts toward 30% bar |
|-------------|---------|---------|------------------------|
| android-debug | `./gradlew :composeApp:assembleDebug` | 3 timed after warmup | yes |
| ios-simulator-debug | `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` | 3 timed after warmup | yes |
| ios-device-debug | `./gradlew :composeApp:linkDebugFrameworkIosArm64` | 1, not timed | no |

Pass rule: after median ≤ 70% of before median.

## android-debug

| | samples (seconds) | median (seconds) | git revision | date |
|--|-------------------|------------------|--------------|------|
| before | 3.40, 2.04, 1.94 | 2.04 | 3d75a62 | 2026-12-09 |
| after | 2.14, 1.18, 1.15 | 1.18 | 3d75a62 | 2026-12-09 |

After is 58% of before. Pass.

Launch: installed `composeApp/build/outputs/apk/debug/composeApp-debug.apk` on emulator-5554 (Pixel 10). `MainActivity` resumed on the recipes screen (Рецепты, catalog tabs visible).

## ios-simulator-debug

| | samples (seconds) | median (seconds) | git revision | date |
|--|-------------------|------------------|--------------|------|
| before | 7.83, 1.21, 1.21 | 1.21 | 3d75a62 | 2026-12-09 |
| after | 6.21, 0.89, 0.88 | 0.89 | 3d75a62 | 2026-12-09 |

After is 74% of before. The 30% bar (≤ 0.85 s) is missed. Each sample still compiled `:feature:home` for `iosSimulatorArm64` and linked the framework. Sample 3 reported `Configuration cache entry reused` and `BUILD SUCCESSFUL in 803ms`.

Dry-run: `linkDebugFrameworkIosSimulatorArm64 --dry-run` lists no `compileKotlinIosArm64` or `linkDebugFrameworkIosArm64`.

Launch: Xcode Debug build for iPhone 17 Pro simulator succeeded. Installed and launched `com.pp.food.app`. The recipes screen opened (Рецепты, same catalog tabs as Android).

## ios-device-debug

| | result | git revision | date |
|--|--------|--------------|------|
| phone build request | pass — `linkDebugFrameworkIosArm64` BUILD SUCCESSFUL in 30s. Artifact: `composeApp/build/bin/iosArm64/debugFramework/ComposeApp.framework` | 3d75a62 | 2026-12-09 |

## Speed settings

| Flag | State |
|------|-------|
| configuration cache | on (`org.gradle.configuration-cache=true`, `org.gradle.configuration-cache.parallel=true`) |
| kotlin.incremental.native | on |

Configuration-cache reuse: yes, on the Android after samples and on `ios-unique-after` sample 3. No `~/.gradle/gradle.properties` override is required; both flags are in the project `gradle.properties`.
