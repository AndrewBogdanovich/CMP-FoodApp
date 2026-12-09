# Quickstart: Faster Local Builds

Validation guide for the time bar and the launch checks. Details of each command are in [build-scenarios.md](./contracts/build-scenarios.md). Measurement fields are in [data-model.md](./data-model.md).

## Prerequisites

- Same Mac for the before and after numbers
- JDK that `./gradlew` already uses
- Android SDK for `assembleDebug` and one emulator or device for the launch check
- Xcode for the simulator launch check
- Do this before editing `gradle.properties`

## 1. Baseline (current settings)

From the repository root, for `android-debug` and then for `ios-simulator-debug`:

1. Run the scenario command once and do not time it.
2. Three times: toggle a single comment line in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`, then time the scenario command.
3. Write each wall time, in seconds, and the median into `specs/008-faster-kmp-builds/measurements.md`.
4. Restore `HomeScreen.kt` so the comment does not remain.

Time with `/usr/bin/time -p` and read `real`. Example shape:

```bash
/usr/bin/time -p ./gradlew :composeApp:assembleDebug
```

## 2. Apply the settings

In `gradle.properties`:

```properties
org.gradle.configuration-cache=true
org.gradle.configuration-cache.parallel=true
kotlin.incremental.native=true
```

Leave the existing parallel, build-cache, and heap lines as they are. Do not set `kotlin.native.cacheKind`.

Dry-run the simulator task and confirm `compileKotlinIosArm64` and `linkDebugFrameworkIosArm64` are absent:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64 --dry-run
```

If either device task appears, remove that dependency. Do not drop the `iosArm64` target unless that is the only way to keep it out of the simulator task.

## 3. After

Repeat section 1 with the new flags. Record the three samples and the median next to the baseline.

The second execution of each daily command must report that the configuration cache was reused. If configuration fails or the app binary is wrong, turn the offending flag off, note the reason in `measurements.md`, and time again with whatever flags are still on.

Pass rule for each daily scenario: after median ≤ 70% of the baseline median.

## 4. Launch and device checks

- Install and open the Android debug app. The existing main screens open.
- Open the iOS simulator app (Xcode or the IDE run). The existing main screens open.
- Run `./gradlew :composeApp:linkDebugFrameworkIosArm64` once. The task succeeds. This is not part of the 70% comparison.
- Restore `HomeScreen.kt` if a comment is still there.

## 5. Fresh-checkout check

Confirm the three flags above are in the committed `gradle.properties` and that no extra `~/.gradle/gradle.properties` entry is required for them to apply.
