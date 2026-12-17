---
description: "Tasks for restoring scroll position when navigating back"
---

# Tasks: Restore Scroll Position

**Input**: Design documents from `/specs/013-restore-scroll-position/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/scroll-restore.md, quickstart.md

**Tests**: Spec and plan do not ask for a new unit test. Do not add one. quickstart.md is a device pass.

**Organization**: One phase per user story. US1 hoists each screen’s vertical state and gates the catalog reset. US2 adds nested rows and the picker list. US3 checks that a loading frame cannot clamp a restored index.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US3)
- Include exact file paths in descriptions

## Path Conventions

- Screens stay in their current feature modules. No new Gradle module.
- Navigation: `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` — do not edit
- Bar helper: `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodTopAppBar.kt` — do not change the behavior function
- Contract: `specs/013-restore-scroll-position/contracts/scroll-restore.md`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Keep the change inside the screens that already scroll

- [X] T001 Confirm `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` is not modified: no new route, no change to `when (selectedTab)`, no `saveState` / `restoreState` flags. Do not edit `.specify/memory/constitution.md`. Do not add a Gradle module, a DataStore key, a domain type, or a scroll field on any Store

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: The top bar already remembers its offset. Leave that helper alone

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 In `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodTopAppBar.kt`, confirm `rememberFoodAppBarScrollBehavior` still calls `TopAppBarDefaults.enterAlwaysScrollBehavior` with no custom `TopAppBarState`. That default is data-model.md `Scroll place.Top bar`. Do not edit the function and do not add a `Food*` component

**Checkpoint**: The bar helper is unchanged. Story work can begin

---

## Phase 3: User Story 1 - Back opens the screen where you left it (Priority: P1) 🎯 MVP

**Goal**: Back shows the same first visible item and the same shift on every scrolling screen

**Independent Test**: On Android and iOS, system Back and the back gesture: recipes → recipe → Back; recipe → product → Back → Back; catalog → category → Back; category → product → Back → Back; catalog search → product → Back (text and place remain); address list → picker → Back. A newly opened screen still starts at the top.

### Implementation for User Story 1

- [X] T003 [P] [US1] In `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`, create the recipe list state with `rememberLazyListState` on `HomeScreen`, above the loading / error / content branch, and pass it into the `LazyColumn`. Compose that column only in the branch that shows rows. Do not call `scrollToItem` or `scrollTo` on entry. This is data-model.md `Scroll place.First visible item`, data-model.md `Scroll place.Shift`, and data-model.md `Scroll place.Fits the content`. Leave the chips row for US2. Do not add a scroll intent
- [X] T004 [P] [US1] In `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/detail/RecipeDetailScreen.kt`, create `rememberLazyListState` on the screen, above the loading / error / content branch, and pass it into the `LazyColumn`. Compose that column only when the recipe rows are shown. Do not scroll to the start on entry. Same fields as T003. Do not add a scroll intent
- [X] T005 [P] [US1] In `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/RecipeEditorScreen.kt`, create `rememberLazyListState` on the screen and pass it into the editor `LazyColumn`. Compose that column only when the editor content is shown. Do not scroll to the start on entry. Leave the editor chips row and the picker for US2. Do not move `pickerVisible` off `RecipeEditorStore`. Same fields as T003
- [X] T006 [P] [US1] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridScreen.kt`, create `rememberLazyGridState` on the screen, above the loading / empty / content branch, and pass it into the `LazyVerticalGrid`. Compose the grid only in the branch that shows products. Keep `GridCells.Adaptive`. Do not scroll to the start on entry. Same fields as T003
- [X] T007 [P] [US1] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailScreen.kt`, create `rememberLazyListState` on `ProductDetailScreen` and pass it into `ProductDetailContent`’s `LazyColumn`. Do not create that state inside `ProductDetailContent`, which is absent while loading. Compose the column only when the product is shown. Same screen from the catalog and from a recipe. Same fields as T003
- [X] T008 [P] [US1] In `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/list/AddressListScreen.kt`, create `rememberLazyListState` on the screen, above the loading / empty / content branch, and pass it into the `LazyColumn`. Compose the column only when address rows are shown. Do not scroll to the start on entry. Same fields as T003
- [X] T009 [P] [US1] In `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/picker/AddressPickerScreen.kt`, create `rememberLazyListState` on the screen and pass it into the suggestions `LazyColumn`. Compose that column only when `suggestions` is not empty. Do not remember the map camera. Do not add `rememberFoodAppBarScrollBehavior`; the picker stays map-first. Same fields as T003
- [X] T010 [P] [US1] In `feature/settings/src/commonMain/kotlin/com/pp/food/app/feature/settings/presentation/SettingsScreen.kt`, keep the existing screen-level `rememberScrollState` on the vertical scroller. Do not add a `LaunchedEffect` that scrolls to the start. Do not add a child route. Same fields as T003
- [X] T011 [P] [US1] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, keep `rememberLazyGridState` on the screen and compose `LazyVerticalGrid` only in the branch that shows cards or results. Replace `LaunchedEffect(browsing) { gridState.scrollToItem(0) }` with a non-saveable `remember` of the previous `browsing` value (`query.isBlank()`). Scroll to item 0 only when that value changes inside the current composition. Re-entering the destination must not scroll. Do not add a refresh control and do not scroll on `Retry`. Honor data-model.md `Allowed reset.Catalog browsing flips during this composition`, data-model.md `Allowed reset.Same browsing value when the catalog destination re-enters`, data-model.md `Allowed reset.Explicit refresh a screen already has`, and data-model.md `Allowed reset.Back`. Leave `CategoryPreviewRow` for US2

**Checkpoint**: Vertical Back restores every screen in the independent test. Nested rows are not restored yet

---

## Phase 4: User Story 2 - Horizontal rows and the top bar match that place (Priority: P1)

**Goal**: A nested horizontal row returns to its own place, and a top bar that already hides with scroll returns collapsed or expanded with that place

**Independent Test**: Scroll the recipe chips row, open a recipe, go back. Scroll one catalog preview row, open the category, go back. Open the editor, scroll its chips, open the picker, scroll the picker list and its chips, open a product, go back: editor place, open picker, picker list, and picker chips are restored. The top bar matches the place on a screen that already collapses it. A screen that does not collapse the bar still does not.

### Implementation for User Story 2

- [X] T012 [P] [US2] In `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`, create one `rememberScrollState` for the chips row on the screen and pass it into `CategoryChipsRow`. Remove the `rememberScrollState()` call inside that row. This is data-model.md `Scroll place.Nested row`. Do not change `rememberFoodAppBarScrollBehavior` (data-model.md `Scroll place.Top bar` stays T002)
- [X] T013 [P] [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, give `CategoryPreviewRow` a `LazyListState` from `rememberSaveable(category, saver = LazyListState.Saver)`. Pass it to `LazyRow`. Do not recreate it when the product count changes. data-model.md `Scroll place.Nested row`. Do not change the gated `browsing` effect from T011
- [X] T014 [P] [US2] In `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/RecipeEditorScreen.kt`, hoist the editor chips `rememberScrollState` to the screen. Also create the picker’s `rememberLazyListState` and chips `rememberScrollState` here, and pass all three into the sheet call. data-model.md `Scroll place.Nested row`. Keep `pickerVisible` on the store
- [X] T015 [US2] In `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/ProductPickerBottomSheet.kt`, take the list `LazyListState` and the chips `ScrollState` as parameters from T014. Use them on the `LazyColumn` and the chips `Row`. Do not call `rememberLazyListState` or `rememberScrollState` inside the sheet. Compose the column only in the branch that shows products

**Checkpoint**: The US1 chains still hold, and the rows and the open picker from the independent test hold too

---

## Phase 5: User Story 3 - Only the person’s own change jumps to the top (Priority: P1)

**Goal**: Back never jumps to the top. A loading frame that appears before rows must not clamp a restored index. A catalog browse/search switch during the current composition may still jump

**Independent Test**: Change catalog search so browse and results switch. The grid may start at the top. Scroll, open a product, go back: no jump, search text unchanged. On a list that shows loading before rows, scroll, open a screen, go back: once rows appear, the saved place is visible.

### Implementation for User Story 3

- [X] T016 [US3] Check the loading and empty branches in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`, `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/detail/RecipeDetailScreen.kt`, `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/RecipeEditorScreen.kt`, `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/ProductPickerBottomSheet.kt`, `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridScreen.kt`, `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailScreen.kt`, and `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/picker/AddressPickerScreen.kt`. The scroller must not be in the tree while it has no items. The state stays the one hoisted in US1/US2. data-model.md `Scroll place.Fits the content`: do not add blank rows to hold an old index. Do not change the T011 effect

**Checkpoint**: Search-mode change may jump to the top. Back and a late row list do not

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Write the rule where a new screen is specified, then run the device pass

- [X] T017 [P] Add the scroll-restore sentence beside the collapsing-bar rule in `.cursor/rules/design-system.mdc`, using the wording in `specs/013-restore-scroll-position/contracts/scroll-restore.md` (Written rule). Do not edit the constitution
- [X] T018 [P] Add the same sentence to the new-screen checklist and the screen-chrome section of `.cursor/skills/cmp-clean-architecture/SKILL.md`. Do not edit the `.agents` copy
- [X] T019 [P] Add the same sentence beside “Collapsing AppBar on scroll” in `docs/design-system.md`
- [X] T020 Run `specs/013-restore-scroll-position/quickstart.md` on Android and iOS, system Back and the back gesture. Do not mark this task done without running it

---

## Dependencies & Execution Order

### Phase Dependencies

- Setup (T001) → Foundational (T002) → US1 → US2 → US3 → Polish
- US2 edits files US1 already changed. Do not start US2 before US1
- T015 after T014. T016 after US1 and US2. T020 after T017–T019

### User Story Dependencies

- **US1**: no story before it. Catalog Back depends on T011, not on US2
- **US2**: depends on US1. T012, T013, and T014 are parallel. T015 needs the states from T014
- **US3**: depends on US1 and US2. No new reset behavior beyond T011

### Parallel Opportunities

- T003–T011 together
- After US1: T012, T013, T014 together, then T015
- T017, T018, T019 together, then T020

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. T001 and T002
2. T003–T011
3. Stop and run the US1 chains in quickstart.md (vertical only)
4. Then US2, US3, and the written rule

### Incremental Delivery

1. US1: Back restores the vertical place, and the catalog jumps to the top only when `browsing` flips on the open screen
2. US2: chips, preview rows, and the open picker
3. US3: loading cannot clamp the index
4. Polish: the rule is written, then the full quickstart

---

## Notes

- [P] tasks touch different files
- Do not add a unit test
- Do not put the index in a Store, DataStore, or domain type
- Do not mark T020 done without the device pass
- Commit only when asked
