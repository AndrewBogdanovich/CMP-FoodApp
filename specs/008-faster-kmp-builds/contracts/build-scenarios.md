# Contract: Build scenarios

These are the only build entry points this feature times or checks. Paths are from the repository root.

## android-debug

```bash
./gradlew :composeApp:assembleDebug
```

- **Passes the time bar** when the median wall time of three warm runs, each after a one-line edit in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`, is at most 70% of the baseline median.
- **Passes the launch check** when the resulting debug app installs and opens on the existing main screens.
- Does not build an iOS binary.

## ios-simulator-debug

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

- **Passes the time bar** on the same 70% rule as `android-debug`.
- **Passes the launch check** when the app opens in the iOS simulator on the existing main screens. The Xcode run script may call `:composeApp:embedAndSignAppleFrameworkForXcode` for that launch; that call is not the timed command.
- **Must not** run `compileKotlinIosArm64` or `linkDebugFrameworkIosArm64`. Confirm with:

```bash
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64 --dry-run
```

The dry-run output must not list those two device tasks.

## ios-device-debug

```bash
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

- **Passes** when the task succeeds and the `iosArm64` debug framework artifact is produced.
- Not timed. Not required for `ios-simulator-debug` to pass.
- Installing on a physical iPhone remains an Xcode destination run. That run keeps using `embedAndSignAppleFrameworkForXcode` with the phone SDK.

## Shared rules

- Before and after use the same commands, the same machine, and the same edit file.
- Do not time `./gradlew build`, `./gradlew assemble`, or a clean build.
- A fresh checkout must see the speed flags in `gradle.properties` with no machine-only edit.
- The second run of each daily command after the flags are on must reuse the configuration cache (Gradle reports that it reused it). If Gradle cannot store the cache, the configuration-cache flags go back to off and the failure is recorded.
