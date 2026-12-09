# Data Model: Faster Local Builds

No product entities change. The records below are the measurement log written to `specs/008-faster-kmp-builds/measurements.md` during implementation.

## Build scenario

A repeatable local build used for timing or for the device check.

| Field | Required | Rule |
|-------|----------|------|
| id | yes | `android-debug`, `ios-simulator-debug`, or `ios-device-debug` |
| command | yes | See [build-scenarios.md](./contracts/build-scenarios.md). Same command before and after |
| samples | yes | 3 for the two daily scenarios, 1 for the device check |
| edit | yes for timed scenarios | Toggle one comment in `HomeScreen.kt` before each timed sample. Restore the file when the set is done |
| warmup | yes for timed scenarios | One untimed run of `command` before the three samples |
| counts toward the 30% bar | yes | `android-debug` and `ios-simulator-debug` only |

The device scenario is a success/fail check, not a timed bar.

## Build baseline

Times taken before `gradle.properties` changes.

| Field | Required | Rule |
|-------|----------|------|
| scenario id | yes | Matches a build scenario |
| samples (seconds) | yes | Wall time of each timed run, in order |
| median (seconds) | yes | Middle of the three samples. This is the comparison point |
| git revision | yes | `git rev-parse --short HEAD` at measurement time. Dirty tree is allowed; note that the tree was dirty |
| date | yes | Local date of the run |

A later run is the "after" record with the same fields. It passes when `after.median <= baseline.median * 0.70` for each daily scenario.

## Phone build request

Not a stored setting. It is the act of running `ios-device-debug` (or an Xcode destination that is a physical iPhone). A simulator scenario must not be treated as this request, and this request is not required for the simulator scenario to pass.

## State of a speed setting

Each new `gradle.properties` flag ends in one of:

- **on** — the daily tasks configure, build, and the apps launch
- **off** — the flag broke a daily build or produced a wrong binary, so it was reverted and the reason is in `measurements.md`

The feature is not done while a flag is on and a daily task fails.
