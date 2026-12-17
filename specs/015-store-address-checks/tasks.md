---
description: "Tasks for the active delivery address check"
---

# Tasks: Active Delivery Address Check

**Input**: Design documents from `/specs/015-store-address-checks/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/active-delivery-address.md, quickstart.md

**Tests**: Plan and quickstart require one `:core:domain` test. No other tests. The class is shared foundation, so the test is not a red-green gate before that class.

**Organization**: Setup keeps this feature off the store issue and off address editing. Foundation is the use case and its Koin factory. US1 shows the answer on «Рецепты». US2 proves a live collector sees the next address and then empty.

**GitHub**: #3

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2)
- Include exact file paths in descriptions

## Path Conventions

- Use case: `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/ObserveActiveDeliveryAddress.kt`
- Test: `core/domain/src/commonTest/kotlin/com/pp/food/app/domain/address/ObserveActiveDeliveryAddressTest.kt`
- Binding: `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`
- Screen Store: `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeStore.kt`
- Contract: `specs/015-store-address-checks/contracts/active-delivery-address.md`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Keep the change inside the address check

- [X] T001 Confirm these files are not modified: `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/DeliveryAddress.kt`, `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/DeliveryAddressRepository.kt`, `core/data/src/commonMain/kotlin/com/pp/food/app/data/address/DeliveryAddressRepositoryImpl.kt`, `.specify/memory/constitution.md`. Do not add a Gradle module, `ObserveSelectedStore`, `SelectedStoreRepository`, or a `selected_store_slug` key

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: One use case any Store can inject. No screen yet

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 [P] In `core/domain/build.gradle.kts`, add `commonTest.dependencies { implementation(kotlin("test")) }`. Do not add a `kotlinx-coroutines-test` catalog alias
- [X] T003 [P] Add `ObserveActiveDeliveryAddress` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/address/ObserveActiveDeliveryAddress.kt`. It implements `UseCase`. `invoke()` returns `DeliveryAddressRepository.observeActive()` with no mapping. Do not add a suspend `invoke`. Do not call `observeAll`, `count`, `saveAsActive`, `setActive`, or `delete`. Do not read or rewrite data-model.md `DeliveryAddress.id`, data-model.md `DeliveryAddress.city`, data-model.md `DeliveryAddress.street`, data-model.md `DeliveryAddress.house`, data-model.md `DeliveryAddress.building`, data-model.md `DeliveryAddress.latitude`, data-model.md `DeliveryAddress.longitude`, data-model.md `DeliveryAddress.isActive`, or data-model.md `DeliveryAddress.createdAtEpochMs`. Do not geocode and do not add a Ktor client. No Koin in this file
- [X] T004 In `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`, register `factory { ObserveActiveDeliveryAddress(get()) }` next to the `DeliveryAddressRepository` binding. Depends on T003

**Checkpoint**: A feature can inject the use case. Home still uses the repository

---

## Phase 3: User Story 1 - The app knows the active delivery address (Priority: P1) 🎯 MVP

**Goal**: «Рецепты» asks the use case and shows the active address line, or nothing

**Independent Test**: Fresh install: «Рецепты» has no address line. Save an address, return to «Рецепты» without killing the app, and the line matches the address list, including «корпус» when the address has one. quickstart.md steps 1–2.

### Implementation for User Story 1

- [X] T005 [P] [US1] In `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeStore.kt`, replace `HomeStoreFactory`'s `DeliveryAddressRepository` parameter with `ObserveActiveDeliveryAddress`. `observeActiveAddress()` collects `invoke()` and, on every emission, sets `currentAddressLine` from `displayLine()` and `hasActiveAddress` from non-null. Null stays data-model.md Absence: no line and `hasActiveAddress == false`. Do not format data-model.md `DeliveryAddress.building` in the Store; `displayLine()` already includes it. Do not edit `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt` or `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/di/HomeModule.kt`. Leave `executeAction` / `executeIntent` as routing only

**Checkpoint**: US1 is testable on device. Later emissions are not asserted yet

---

## Phase 4: User Story 2 - The answer follows the address the person already chose (Priority: P1)

**Goal**: A collector that stays subscribed sees the next address and then empty. City, street, and house are not checked again

**Independent Test**: `./gradlew :core:domain:testDebugUnitTest --tests com.pp.food.app.domain.address.ObserveActiveDeliveryAddressTest` passes. On device, quickstart.md steps 3–6: change the address, clear it, restart, and ask again with the network off. Returning to «Рецепты» is a new visit; the in-place emission is the unit test.

### Tests for User Story 2

- [X] T006 [P] [US2] Add `core/domain/src/commonTest/kotlin/com/pp/food/app/domain/address/ObserveActiveDeliveryAddressTest.kt`. One collector receives null, then an address, then null, from a single `invoke()` flow. The address keeps the fake's data-model.md `DeliveryAddress.city`, data-model.md `DeliveryAddress.street`, and data-model.md `DeliveryAddress.house` with no re-check. `observeAll`, `count`, `saveAsActive`, `setActive`, and `delete` on the fake fail the test if called. Use `runBlocking` and a `MutableStateFlow`. Depends on T002 and T003

**Checkpoint**: US1 and US2 are both covered. No store-selection code exists

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Leave the neighboring Stores alone and run the quickstart

- [X] T007 [P] Confirm these files have no diff from this feature: `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailStore.kt`, `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/list/AddressListStore.kt`, `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/picker/AddressPickerStore.kt`, `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`, `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/di/HomeModule.kt`
- [ ] T008 Run `specs/015-store-address-checks/quickstart.md`: the domain test command, then the Android and iOS device steps. Do not mark this done without running it

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: After setup. Blocks both stories
- **User Story 1 (Phase 3)**: After foundational. No dependency on US2
- **User Story 2 (Phase 4)**: After foundational. The test does not need the Home Store
- **Polish (Phase 5)**: After the stories that will ship

### User Story Dependencies

- **User Story 1 (P1)**: Home wiring only. MVP
- **User Story 2 (P1)**: Same use case, plus the live-collector test. Does not change Home if T005 already collects every emission

### Parallel Opportunities

- T002 and T003 are different files
- After T004, T005 and T006 are different files

---

## Parallel Example: After foundation

```bash
# Home wiring and the domain test, different files:
Task: "T005 HomeStore collects ObserveActiveDeliveryAddress"
Task: "T006 ObserveActiveDeliveryAddressTest live emissions"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Finish Phase 1 and Phase 2
2. Finish T005
3. Stop and run quickstart.md steps 1–2 on one platform

### Incremental Delivery

1. Foundation: the use case is injectable and does not write
2. US1: «Рецепты» shows the line
3. US2: the unit test locks later emissions, then the rest of quickstart.md

### Parallel Team Strategy

One person is enough. After T004, Home and the test can proceed together.

---

## Notes

- Issue #13 owns the selected store. Do not start it from this list
- Tab switch disposes «Рецепты». Do not add a screen that stays mounted across tabs
- Commit on `issue/3-universal-store-address-checks` only. Do not rename that branch
