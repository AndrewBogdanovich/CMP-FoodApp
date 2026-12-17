---
description: "Tasks for opening Catalog on the product list with chain availability"
---

# Tasks: Catalog Chain Availability

**Input**: Design documents from `/specs/011-catalog-chain-availability/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: Spec did not ask for TDD. The plan’s name-match rules have one commonTest, `ChainOfferMatchTest`, because quickstart.md gates on it. No other new test source set.

**Organization**: Setup and the chain-mark engine come first. Then one phase per user story: list as the Catalog root (US1), marks when an address is set (US2), missing address / address change / retry (US3), picker and selected-store stay untouched (US4).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US4)
- Include exact file paths in descriptions

## Path Conventions

- Navigation: `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`
- Feature: `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/`
- Domain: `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/`
- Data: `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/` and `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`
- Matcher test: `core/data/src/commonTest/kotlin/com/pp/food/app/data/catalog/ChainOfferMatchTest.kt`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm this feature stays in the existing modules and that the store-list code is only in the files the plan removes

- [X] T001 Search the repo for `CatalogHome`, `StoreCatalog`, `loadFirstPage`, `CatalogProduct`, `ProductListCursor`, and `CatalogStoreCard`. Confirm production Kotlin references are only the files listed under “Remove” in `specs/011-catalog-chain-availability/plan.md`. Do not add a Gradle module

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Chain mark types and the repository that resolves them. User stories call this; they do not invent a second client

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 [P] Add `ChainMark`, `ChainOfferHit`, `normalizeProductName`, and `matchChainOffer` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/ChainMark.kt`. `ChainMark` is data-model.md `ChainMark` (`Available`, `Unavailable`, `Unknown`). Normalization is data-model.md `Chain mark` (trim, collapse whitespace, lowercase). `matchChainOffer` follows `specs/011-catalog-chain-availability/contracts/chain-availability.md` (failed request → `Unknown`; no hits → `Unavailable`; equal name and `available != false` → `Available`; equal name and not available → `Unavailable`; hits with no equal name → `Unknown`)
- [X] T003 [P] Add the search and catalog-place DTOs in `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/YandexEdaChainDtos.kt` for `GET /api/v2/catalog/{slug}` `locationParams.availableByLocation` / `availableSlug` and `POST /api/v1/menu/search` `blocks[].payload.products[]` `name` and `available`, per `specs/011-catalog-chain-availability/contracts/chain-availability.md`. Ignore unknown JSON fields. Do not add price fields to domain types
- [X] T004 Add `ChainAvailability` and `ChainAvailabilityRepository.marksFor` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/ChainAvailabilityRepository.kt`. Cite data-model.md `ChainAvailability.chain` (`RetailPlaceSlug`) and data-model.md `ChainAvailability.mark` (`ChainMark`). `marksFor` returns both data-model.md `Retail chain` values (`evroopt`, `evroopt_super`). Do not edit `RetailPlaceSlug.kt`
- [X] T005 [P] Add `ChainOfferMatchTest` in `core/data/src/commonTest/kotlin/com/pp/food/app/data/catalog/ChainOfferMatchTest.kt` for the quickstart.md automated cases: equal available name → available; equal unavailable name → unavailable; no hits → unavailable; failed request → unknown; other names only → unknown; whitespace and case still match
- [X] T006 Implement `ChainAvailabilityRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/ChainAvailabilityRepositoryImpl.kt` using the shared Ktor client. Apply the contract’s coverage table, then search the serving slug with the full reference name, then `matchChainOffer`. One chain’s failure is `Unknown` and does not drop the other chain. Cache coverage and marks in memory by latitude, longitude, brand, and normalized name. Do not call `menu/goods` or `get-categories`. Do not persist a selected store
- [X] T007 Register `ChainAvailabilityRepository` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`. Leave the existing catalog `ProductRepository` binding in place until Phase 3 deletes its callers

**Checkpoint**: Matcher test can run. Both chains can be resolved for one name and one `GeoPoint`. Story work can begin

---

## Phase 3: User Story 1 - Catalog opens on the product list (Priority: P1) 🎯 MVP

**Goal**: The Catalog tab’s first screen is «Продукты». Store cards and per-store product lists are gone

**Independent Test**: From another tab, open Каталог once. The product list is showing, with search and categories, and no store card (quickstart.md “List is the Catalog tab”)

### Implementation for User Story 1

- [X] T008 [P] [US1] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, remove the back icon and the `onBack` parameter per `specs/011-catalog-chain-availability/contracts/catalog-navigation.md`. Keep the title «Продукты», search, category chips, and the existing empty state. Do not add chain marks in this task
- [X] T009 [P] [US1] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/di/CatalogModule.kt`, remove `CatalogHomeStoreFactory`, `CatalogHomeViewModel`, `StoreCatalogStoreFactory`, and `StoreCatalogViewModel` registrations
- [X] T010 [US1] In `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, set the catalog `startDestination` to `Routes.PRODUCT_CATALOG` (`catalog/products`). Remove the `catalog` home destination, `Routes.STORE_CATALOG`, `Routes.storeCatalog`, and the store composable. Call `ProductCatalogScreen` without `onBack`. Keep `Routes.CATALOG_PRODUCT_DETAIL`. Do not register `catalog/{slug}` or `catalog/store/{slug}`
- [X] T011 [US1] Delete the store-list code listed in `specs/011-catalog-chain-availability/plan.md`: `feature/catalog/.../presentation/home/`, `feature/catalog/.../presentation/store/`, `core/domain/.../catalog/CatalogProduct.kt`, `CatalogStoreCard.kt`, `ProductListPage.kt`, `ProductRepository.kt`, `core/data/.../catalog/ProductRepositoryImpl.kt`, `YandexEdaRetailMapper.kt`, `YandexEdaRetailDtos.kt`, and `core/data/src/commonTest/.../catalog/ProductListCursorTest.kt`. Remove the catalog `ProductRepository` binding from `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`. Keep `RetailPlaceSlug.kt` and the new chain-availability files

**Checkpoint**: User Story 1 is testable. Catalog opens on the reference list, and no store screen remains

---

## Phase 4: User Story 2 - Chain availability for the selected address (Priority: P1)

**Goal**: With an active address, a visible row and its detail show Евроопт and Евроопт Супер as есть / нет / неизвестно. Marks do not change which products are listed

**Independent Test**: Activate an address, open Каталог, read both chain marks on a visible row, open detail, and see the same two marks (quickstart.md “Marks follow the address”, steps 2–3)

### Implementation for User Story 2

- [X] T012 [P] [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogStore.kt`, observe `DeliveryAddressRepository.observeActive()` and request `ChainAvailabilityRepository.marksFor` only for product ids the screen reports as laid out. Store results in data-model.md `ProductCatalogStore.marks` for the current coordinates. `executeIntent` / `executeAction` only route to named handlers. Do not add, remove, or replace reference products because of marks. While a mark is absent, do not treat it as `Available`. Pass the new repositories into `ProductCatalogStoreFactory`; `factoryOf` in `CatalogModule.kt` can stay
- [X] T013 [P] [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailStore.kt`, when an active address exists, load both chain marks for that product’s name into the detail state (data-model.md `Product detail` marks). `executeIntent` / `executeAction` only route to named handlers. Pass `ChainAvailabilityRepository` and `DeliveryAddressRepository` into `ProductDetailStoreFactory`
- [X] T014 [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, report laid-out product ids to the store and show Евроопт and Евроопт Супер on each visible row with the words in `specs/011-catalog-chain-availability/contracts/chain-availability.md` (`есть`, `нет`, `неизвестно`). Use `FoodTheme` text. No price. A pending row must not say «есть»
- [X] T015 [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailScreen.kt`, show the same two chain marks under the existing product fields. No price. Not-found stays «Продукт не найден» with no available chain

**Checkpoint**: With an address, list and detail show both chains. The reference list is unchanged by the marks

---

## Phase 5: User Story 3 - Missing address, address change, and failed checks (Priority: P1)

**Goal**: No address, a new address, and a failed check never show a false «есть». Retry keeps the products on screen

**Independent Test**: Open Catalog with no address (prompt, zero «есть»). Set an address, then change it, and confirm marks follow the new address. A failed chain says «неизвестно» and can be retried (quickstart.md steps 1, 4, and 5)

### Implementation for User Story 3

- [X] T016 [US3] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogStore.kt`, add data-model.md `ProductCatalogStore.addressRequired` and data-model.md `ProductCatalogStore.availabilityFailed`. When the active address is null, do not call the network and do not mark a chain `Available`. When coordinates change, drop data-model.md `ProductCatalogStore.marks` before applying new results (data-model.md `Transitions`, “address replaced”). Add a retry intent that repeats `Unknown` checks and leaves the reference products in place. Route it from `executeIntent` to a named handler
- [X] T017 [US3] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, show the address prompt and a control that emits the set-address label when `addressRequired` is true. Show retry when `availabilityFailed` is true. Do not push the address flow inside the catalog navigator
- [X] T018 [US3] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailStore.kt`, `ProductDetailScreen.kt`, and `ProductDetailViewModel.kt`, add data-model.md `Product detail` `addressRequired` and drop the detail marks when the address changes (data-model.md `Transitions`, “address replaced”). Retry repeats the product load and the chain check. Expose the set-address label on the view model. Not-found still has no available chain
- [X] T019 [US3] In `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, handle the set-address label from the catalog list and from catalog detail by setting `selectedTab` to Address, per `specs/011-catalog-chain-availability/contracts/catalog-navigation.md` Shell

**Checkpoint**: Address missing, address change, and retry match the spec without hiding products

---

## Phase 6: User Story 4 - Recipe picking and meal ordering stay as they are (Priority: P2)

**Goal**: Picker rows gain no chain marks, and Catalog does not store a selected store

**Independent Test**: In the recipe picker, select and clear a product without opening Catalog. Rows do not show Евроопт or Евроопт Супер (quickstart.md “Neighbors stay put”)

### Implementation for User Story 4

- [X] T020 [US4] Do not add chain marks to `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/ProductPickerBottomSheet.kt`. Search the repo for `SelectedStore` and `selected_store`. This feature must not add either. If a chain mark was rendered on a picker row, remove it from that file only

**Checkpoint**: Picker behavior is unchanged. Catalog does not remember a store

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Prove the dead path is gone and run the quickstart

- [X] T021 Search the repo for `CatalogHome`, `StoreCatalog`, `loadFirstPage`, `catalog/store/`, and `menu/goods`. Remove any leftover reference outside `specs/`. Do not restore the store list
- [X] T022 Run `./gradlew :core:data:testDebugUnitTest` and confirm `ChainOfferMatchTest` passes
- [ ] T023 Run `specs/011-catalog-chain-availability/quickstart.md` on Android and iOS

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup. Blocks every user story
- **User Story 1 (Phase 3)**: Depends on Foundational. No dependency on US2–US4
- **User Story 2 (Phase 4)**: Depends on Foundational and on the product list still existing after US1
- **User Story 3 (Phase 5)**: Depends on US2, because it extends the same list and detail stores
- **User Story 4 (Phase 6)**: Depends on US1 so the store screens are already gone. Does not depend on US2
- **Polish (Phase 7)**: Depends on the stories being implemented

### User Story Dependencies

- **User Story 1 (P1)**: After Foundational. MVP on its own
- **User Story 2 (P1)**: After US1. Does not include the address prompt
- **User Story 3 (P1)**: After US2
- **User Story 4 (P2)**: After US1. A guard that the recipe picker was not pulled into this feature

### Within Each User Story

- US1: screen signature (T008) and Koin cleanup (T009) before the nav host (T010) and file deletion (T011)
- US2: stores (T012, T013) before the screens that render their state (T014, T015)
- US3: store state (T016) before the list UI (T017). Detail (T018) and the shell tab switch (T019) follow the labels those stores publish

### Parallel Opportunities

- T002 and T003 can run together after T001
- T005 can run with T004 once T002 exists
- T008 and T009 can run together
- T012 and T013 can run together

---

## Parallel Example: User Story 2

```bash
# Different stores, after the repository exists:
Task: "ProductCatalogStore marks in feature/catalog/.../ProductCatalogStore.kt"
Task: "ProductDetailStore marks in feature/catalog/.../ProductDetailStore.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 and Phase 2
2. Complete Phase 3
3. Stop and check that Catalog opens on «Продукты» and no store list remains

### Incremental Delivery

1. Setup + foundational engine
2. US1: direct product list, store screens deleted
3. US2: marks for an active address
4. US3: no address, address change, retry
5. US4: picker and selected-store guard
6. Polish: leftover search, unit test, quickstart on both platforms

### Parallel Team Strategy

After Phase 2, one person can take US1 while another starts the US2 stores only if they do not delete the list screen out from under that work. Prefer US1, then US2 and US3 in order, with US4 any time after US1.

---

## Notes

- [P] tasks touch different files and do not wait on each other
- Story labels map to spec.md user stories
- `executeIntent` and `executeAction` only route to named handlers
- Commit after each phase
- Stop at a checkpoint to test that story alone
