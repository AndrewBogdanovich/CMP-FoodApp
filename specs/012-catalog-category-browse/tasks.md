---
description: "Tasks for browsing Catalog by category cards and product grids"
---

# Tasks: Catalog Category Browse

**Input**: Design documents from `/specs/012-catalog-category-browse/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/catalog-browse.md, quickstart.md

**Tests**: Spec and plan do not ask for a new unit test. Do not add one. Quickstart.md is a device pass.

**Organization**: A shared product tile first, then one phase per user story: category browse (US1), category grid and detail (US2), search (US3), chain marks and address (US4).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US4)
- Include exact file paths in descriptions

## Path Conventions

- Navigation: `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`
- Feature: `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/`
- Existing chain marks: `feature/catalog/.../presentation/products/ChainMarks.kt` and `core/domain/.../catalog/ChainAvailabilityRepository.kt` — do not redesign them

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm the feature stays in the existing modules

- [X] T001 Search the repo for `catalog/{slug}` and `catalog/store/`. Confirm neither route is registered in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`. Do not add a Gradle module. New files stay under `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: The product cell both the preview row and the grids use

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 Add `CatalogProductTile` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CatalogProductTile.kt`. Show `Product.name` and, when present, `Product.imageUrl` via the existing product-list image request, on `FoodCard`. Do not show a price or the category name. Accept an optional marks slot that this task leaves empty. Do not add a `:core:ui` component

**Checkpoint**: A tile can render one reference product. Story work can begin

---

## Phase 3: User Story 1 - Catalog opens on categories (Priority: P1) 🎯 MVP

**Goal**: Catalog opens on «Продукты» with one card per category and a preview row of at most 10 products under each

**Independent Test**: From another tab, open Catalog. Category cards are first. Each card has a matching section with «Все» and at most 10 products. There is no category chip row and no back control.

### Implementation for User Story 1

- [X] T003 [US1] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogStore.kt`, replace the chip selection with browse state. `executeIntent` / `executeAction` only route to named handlers. Fill data-model.md `Catalog root.categories` from `observeCategories` and data-model.md `Catalog root.previews` by grouping `observeProducts(null, blank query)` and taking 10. Honor data-model.md `Category.Shown` (at least one product, blank name excluded), data-model.md `Category.Order` (ascending name, same order for cards and sections), data-model.md `Category preview.Category`, data-model.md `Category preview.Products` (first 10, or all when fewer), and data-model.md `Category preview.Order` / data-model.md `Reference product` order (`name ASC, id ASC` from the existing queries). Keep data-model.md `Catalog root.isLoading` and data-model.md `Catalog root.error` as the existing seed states. Remove `CategorySelected`. Publish an `OpenCategory` label with the category name. Do not filter by chain marks
- [X] T004 [US1] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, remove the `MetaChip` category row. Title «Продукты», no back control, search field above the scroller, collapsing app bar via `rememberFoodAppBarScrollBehavior`. Empty query uses one `LazyVerticalGrid` with `GridCells.Adaptive` and a 160dp minimum: category cards first, then a full-span header and a full-span horizontal row per category. A card shows data-model.md `Category.Name` and honors data-model.md `Category.Picture` (no category image). The header shows the name and a Material text button «Все» tinted with `FoodTheme`, including when the row has fewer than 10 products. Rows use `CatalogProductTile`. Card and «Все» send the open-category intent. Do not use `GridCells.Fixed` with two or more columns

**Checkpoint**: Catalog shows cards and preview rows. Opening a category does not navigate yet

---

## Phase 4: User Story 2 - Category grid and product detail (Priority: P1)

**Goal**: A category card and «Все» open the same grid of every product in that category, and a product opens the existing detail

**Independent Test**: Open one category from its card and from «Все». Both grids list the same products, including those past the tenth. Open a product from a preview row and from the grid. Back returns to the screen that opened it.

### Implementation for User Story 2

- [X] T005 [US2] Add `CategoryGridStore` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridStore.kt`. `executeIntent` / `executeAction` only route to named handlers. data-model.md `Category grid.category` is the constructor argument and does not change. With a blank query, data-model.md `Category grid.products` is every product in that category in data-model.md `Reference product` order. Keep data-model.md `Category grid.isLoading` and data-model.md `Category grid.error` as the existing seed states. An empty category shows no fallback products. Publish `OpenProduct`. Factory takes `StoreFactory` and `domain.product.ProductRepository` only in this task
- [X] T006 [P] [US2] Add `CategoryGridViewModel` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridViewModel.kt`. Expose `store.stateFlow` and `store.labels` directly. `onIntent` only forwards. Dispose the store in `onCleared`
- [X] T007 [P] [US2] Add `CategoryGridScreen` in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridScreen.kt`. Title is data-model.md `Category grid.category`. Back calls `onBack`. Collapsing app bar. Adaptive grid, 160dp minimum, of `CatalogProductTile`. Empty products say «Ничего не найдено». Seed failure uses the existing error and retry. Accept `onSetAddress` even though this task does not show the address prompt. Opening a tile sends `OpenProduct`
- [X] T008 [US2] Register `CategoryGridStoreFactory` with `factoryOf` and `CategoryGridViewModel` with the category argument in `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/di/CatalogModule.kt`. Scope the view model to the navigation entry
- [X] T009 [US2] In `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, add `Routes.CATEGORY_GRID` = `catalog/category/{category}` and `Routes.categoryGrid`. Percent-encode the raw name as one UTF-8 path segment before `navigate`, and decode the argument on read, per `specs/012-catalog-category-browse/contracts/catalog-browse.md`. Do not register `catalog/{category}` or `catalog/store/{slug}`. Keep `catalog/products` as the start destination and `catalog/products/{productId}` as detail. Wire browse `OpenCategory` to the category route. Wire `OpenProduct` from browse and from the category grid to the existing detail route. Pass `onSetAddress` into the category grid. The category view model is created from that back-stack entry

**Checkpoint**: Card and «Все» open the same full category. Detail and back work. Search still does not filter

---

## Phase 5: User Story 3 - Search on the catalog and in a category (Priority: P1)

**Goal**: Root search replaces browse with matches from all categories. Category search stays inside that category. Back keeps the query

**Independent Test**: On the root, a name from two categories shows both and clearing restores the cards. On a category grid, a name from another category shows «Ничего не найдено». Back from detail keeps the query.

### Implementation for User Story 3

- [X] T010 [P] [US3] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogStore.kt`, honor data-model.md `Catalog root.query`. A non-blank query fills data-model.md `Catalog root.searchResults` with products whose names contain the query, ignoring case, from every category (the repository already trims). A blank query shows data-model.md `Catalog root.categories` and data-model.md `Catalog root.previews` again. `executeIntent` only routes `QueryChanged` to a named handler. Marks must not change which products match
- [X] T011 [US3] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, keep the search field on screen. A non-blank query replaces cards, headers, and rows with an adaptive grid of `searchResults`. Empty matches say «Ничего не найдено». Clearing the field restores the browse layout. The title stays «Продукты»
- [X] T012 [P] [US3] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridStore.kt`, honor data-model.md `Category grid.query`. data-model.md `Category grid.products` becomes only that category’s name matches. Do not read or write the root query. `executeIntent` only routes `QueryChanged` to a named handler
- [X] T013 [US3] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridScreen.kt`, add a search field above the grid. Empty matches say «Ничего не найдено». Do not hoist the query out of the store, so back from detail keeps data-model.md `Category grid.query`

**Checkpoint**: Root search is cross-category. Category search is not. Queries survive a detail trip

---

## Phase 6: User Story 4 - Chain marks and other flows stay (Priority: P2)

**Goal**: Preview tiles, grid tiles, and detail keep Евроопт and Евроопт Супер marks. No address and a failed check never say «есть». The recipe picker is unchanged

**Independent Test**: With an address, read both marks on a visible preview tile, a visible grid tile, and detail. With no address, browse and search still open and no chain says «есть». The picker rows have no chain marks.

### Implementation for User Story 4

- [X] T014 [P] [US4] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogStore.kt`, observe the active address and request `ChainAvailabilityRepository.marksFor` only for data-model.md `Catalog root.visibleIds`. Store results in data-model.md `Catalog root.marks`. Set data-model.md `Catalog root.addressRequired` when there is no address, and data-model.md `Catalog root.availabilityFailed` when a visible product has an unknown mark. Address replaced drops marks before new results (data-model.md Catalog root transitions). Do not edit `ChainAvailabilityRepository`. Marks stay data-model.md `Chain availability` (available, unavailable, or unknown; unknown is never «есть»; marks do not filter products). Do not persist a selected store. `executeIntent` routes retry and set-address to named handlers
- [X] T015 [P] [US4] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridStore.kt`, apply the same mark rules for data-model.md `Category grid.visibleIds`, data-model.md `Category grid.marks`, data-model.md `Category grid.addressRequired`, and data-model.md `Category grid.availabilityFailed`. Pass `DeliveryAddressRepository` and `ChainAvailabilityRepository` into the factory. One chain’s failure stays unknown and does not drop the other. `executeIntent` routes retry and set-address to named handlers
- [X] T016 [P] [US4] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CatalogProductTile.kt`, show `ChainMarks` when a mark list is passed. An empty list is pending and must show «…», not «есть». A null list means no address: show no chain as «есть»
- [X] T017 [US4] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt` and `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridScreen.kt`, report laid-out product ids, pass marks into `CatalogProductTile`, and show the address prompt plus «Повторить проверку» when data-model.md `Catalog root.addressRequired` / `Catalog root.availabilityFailed` or the matching `Category grid` fields are set. The prompt emits the set-address label. It does not push the address flow. Detail stays `ProductDetailScreen` and still shows the same marks
- [X] T018 [US4] In `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, the set-address label from browse, the category grid, and catalog detail sets `selectedTab` to Address. Do not edit `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/ProductPickerBottomSheet.kt`. Do not add `SelectedStore` or `selected_store`

**Checkpoint**: Marks follow the address on the new surfaces. The picker is unchanged

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Confirm the route and the device pass

- [X] T019 Search the repo outside `specs/` for `catalog/{slug}`, `catalog/store/`, and `GridCells.Fixed`. Remove a leftover catalog route or a fixed multi-column catalog grid. Do not restore the category chip row on `ProductCatalogScreen`
- [X] T020 Compile `:feature:catalog:compileDebugKotlinAndroid` and `:composeApp:compileDebugKotlinAndroid`
- [ ] T021 Run `specs/012-catalog-category-browse/quickstart.md` on Android and iOS. Mark this task done only after both platforms

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup. Blocks all stories
- **User Story 1 (Phase 3)**: Depends on Foundational. No other story
- **User Story 2 (Phase 4)**: Depends on US1, because the card and «Все» live on the browse screen
- **User Story 3 (Phase 5)**: Root search depends on US1. Category search depends on US2
- **User Story 4 (Phase 6)**: Depends on US1 and US2 screens. Root marks do not need the category grid
- **Polish**: Depends on the stories being implemented

### User Story Dependencies

- **User Story 1 (P1)**: After Foundational. MVP
- **User Story 2 (P1)**: After US1. Independently testable once the route exists
- **User Story 3 (P1)**: After the screen it filters. Root and category search do not share a store
- **User Story 4 (P2)**: After the tiles it marks. Does not change US3 results

### Within Each User Story

- Store before the screen that reads it
- US2 view model and screen can run together after the store
- US3 root store and category store can run together
- US4 root store, category store, and tile can run together; the two screens follow

### Parallel Opportunities

- T006 and T007
- T010 and T012
- T014, T015, and T016

---

## Parallel Example: User Story 2

```bash
# After T005 CategoryGridStore:
Task: "T006 CategoryGridViewModel"
Task: "T007 CategoryGridScreen"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 and Phase 2
2. Phase 3
3. Stop and check the browse layout before adding the route

### Incremental Delivery

1. US1: cards and preview rows
2. US2: full category grid and detail
3. US3: both searches
4. US4: marks, address prompt, picker left alone
5. Quickstart on Android and iOS

---

## Notes

- [P] tasks touch different files
- Do not add a unit test
- Do not change `ProductRepository` or `ChainAvailabilityRepository`
- Commit only when asked
