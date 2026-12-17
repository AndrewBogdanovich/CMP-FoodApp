# Implementation Plan: Active Delivery Address Check

**Branch**: `issue/3-universal-store-address-checks` | **Date**: 2026-12-17 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/015-store-address-checks/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

Any feature Store can ask which delivery address is active and receive that address, or nothing. The answer is the existing `DeliveryAddress`, including `displayLine()`. Empty means no address is active. The check does not save, re-validate, or call the network.

One domain use case returns `DeliveryAddressRepository.observeActive()` unchanged. Koin exposes it as a `factory` from `dataModule`. `:core:domain` stays free of Koin. The recipe home Store is the screen that already asks this question: it switches from the repository to the use case. Address editing and catalog chain marks keep the repository. Selected store is issue #13 and is not added here.

Git branch: `issue/3-universal-store-address-checks`. Do not rename it. Spec directory: `specs/015-store-address-checks`.

## Technical Context

**Language/Version**: Kotlin, Compose Multiplatform (commonMain)

**Primary Dependencies**: Existing `DeliveryAddressRepository`, `UseCase` marker, Koin, MVIKotlin. No new library.

**Storage**: Existing SQLDelight `delivery_address` table, read through `observeActive()`. No new table, column, or DataStore key.

**Testing**: One `:core:domain` commonTest with `kotlin("test")` and a fake repository. `./gradlew :core:domain:testDebugUnitTest`. Device checks in [quickstart.md](./quickstart.md) on Android and iOS.

**Target Platform**: Android and iOS (shared code)

**Project Type**: Mobile app (Compose Multiplatform)

**Performance Goals**: A collector receives the current address with no network wait. A later emission is the new active address, or empty. No second lookup to format the line.

**Constraints**: Do not add `ObserveSelectedStore`, `SelectedStoreRepository`, or a store picker. Do not change address save rules, `displayLine()`, or city/street/house checks. Do not add a suspend twin. One-shot reads are `invoke().first()` at the call site. Composables do not call the use case or the repository. Do not edit `ProductDetailStore`, `AddressListStore`, `AddressPickerStore`, or `AppNavHost`.

**Scale/Scope**: One use case, one Koin line, one Store constructor swap, one unit test. No new screen or module.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Spec-driven**: `spec.md` exists and the checklist passed 16/16. This plan does not start implementation. PASS
- **Clean Architecture**: The use case and the `DeliveryAddress` type stay in `:core:domain`. The Koin binding stays in `:core:data`. `:feature:home` depends on the use case, not on `:core:data`. PASS
- **SOLID / KISS / YAGNI**: One class, one method, the existing flow. No combined store-and-address type. No new repository. Address editors and chain marks are not rewritten. PASS
- **MVIKotlin**: `HomeStore` still owns the address line in its state. The executor routes `Action.Init` to `onInit`, which calls `observeActiveAddress`. The screen does not collect the use case. PASS
- **Stack**: Koin and SQLDelight are already the constitution choices. No new library. PASS
- **Design system**: No new `Food*` component and no visual change. The home line stays `displayLine()`. PASS
- **Constitution**: Not amended. PASS

Post-design re-check: the contract is one flow of the existing address. No new module, table, route, or screen. PASS

## Project Structure

### Documentation (this feature)

```text
specs/015-store-address-checks/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── active-delivery-address.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
core/domain/build.gradle.kts
core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/ObserveActiveDeliveryAddress.kt
core/domain/src/commonTest/kotlin/com/pp/food/app/domain/address/ObserveActiveDeliveryAddressTest.kt
core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt
feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeStore.kt
```

`HomeModule` stays as `factoryOf(::HomeStoreFactory)`. Koin resolves the use case from `dataModule`. `HomeScreen` is not edited.

**Structure Decision**: The use case lives beside `DeliveryAddressRepository` in `domain.address`. Data only binds it. Home is the one Store whose address use is this question, so its constructor takes the use case instead of the repository. Stores that save addresses or that need coordinates for chain marks keep `DeliveryAddressRepository`.

## Complexity Tracking

No constitution violations. No extra complexity to justify.
