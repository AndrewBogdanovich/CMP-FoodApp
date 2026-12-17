---
description: "Tasks for opening the Catalog product list on iOS"
---

# Tasks: Open Catalog Products on iOS

**Input**: Design documents from `/specs/010-ios-catalog-products/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/catalog-navigation.md, quickstart.md

**Tests**: Not requested. No test source set is added to `:composeApp`.

**Organization**: Tasks follow the two user stories. The code change is one route rename in `AppNavHost.kt`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2)
- Include exact file paths in descriptions

## Path Conventions

- Navigation wiring: `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`
- Store slugs: `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/RetailPlaceSlug.kt`
- Feature docs: `specs/010-ios-catalog-products/`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm the route lives in one file before editing it

- [X] T001 Search the repo for `STORE_CATALOG`, `storeCatalog(`, and `catalog/{slug}`. Confirm the only production route strings are in `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Lock the slug values the new store route must keep using

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 Read `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/RetailPlaceSlug.kt` and confirm its values are the data-model.md `Store catalog` slugs `evroopt` and `evroopt_super`. Do not edit the enum. The store route must insert `slug.value` from this type only

**Checkpoint**: Slugs are unchanged. User story implementation can begin

---

## Phase 3: User Story 1 - Open the product list from Catalog on iOS (Priority: P1) 🎯 MVP

**Goal**: Tapping «Продукты» on the Catalog home opens the existing product list and leaves it on screen

**Independent Test**: On iOS, open Каталог, tap Продукты once, and confirm the product list stays visible (quickstart.md steps 1–3)

### Implementation for User Story 1

- [X] T003 [US1] In `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, set `Routes.STORE_CATALOG` and `Routes.storeCatalog` to data-model.md `Store catalog.Route` (`catalog/store/{slug}`, helper returns `catalog/store/` plus `slug.value`). Leave `Routes.PRODUCT_CATALOG` as data-model.md `Product list.Route` and `Routes.CATALOG_PRODUCT_DETAIL` as data-model.md `Product list.Detail route`. Do not register the old `catalog/{slug}` pattern as well. Keep `popBackStack()` when `RetailPlaceSlug.fromValue` returns null. Add a why comment on the store route: on iOS, `catalog/{slug}` outranks a literal sibling such as `catalog/products`, and the unknown slug then pops

**Checkpoint**: User Story 1 is testable. One tap on «Продукты» shows the product list

---

## Phase 4: User Story 2 - Return to Catalog and open the list again (Priority: P2)

**Goal**: Back returns to the Catalog home, a second tap opens the list again, and the same tap works after leaving the Catalog tab

**Independent Test**: On iOS, from the open product list go back, tap «Продукты» again, switch tabs, return to Каталог, and tap «Продукты» once more (quickstart.md steps 4–6). Each open leaves the product list visible

### Implementation for User Story 2

- [X] T004 [US2] In `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, keep `CatalogTabNavHost` `startDestination` as data-model.md `Catalog home.Route` (`catalog`), and keep product-list `onBack` and store `onBack` as `popBackStack()`. Do not add another navigate path. This preserves data-model.md state transitions 1, 3, and 4 so the list can be opened again after back and after leaving the tab

**Checkpoint**: User Stories 1 and 2 both work on the renamed store route

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Contract check and the manual pass from the spec

- [X] T005 In `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`, confirm `catalog/{slug}` and `"catalog/${slug.value}"` are gone and the store route matches `specs/010-ios-catalog-products/contracts/catalog-navigation.md`
- [ ] T006 Run `specs/010-ios-catalog-products/quickstart.md` on iOS (steps 1–8, including one store card) and on Android (both steps)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup. Blocks both stories
- **User Story 1 (Phase 3)**: Depends on Foundational. No dependency on User Story 2
- **User Story 2 (Phase 4)**: Depends on User Story 1, because it checks the same `AppNavHost.kt` after the route rename
- **Polish (Phase 5)**: Depends on User Story 2

### User Story Dependencies

- **User Story 1 (P1)**: Starts after Foundational. Delivers the MVP tap
- **User Story 2 (P2)**: Starts after User Story 1. Same file, so it is not parallel with User Story 1

### Within Each User Story

- No test tasks
- Each story has one task in `AppNavHost.kt`
- Finish User Story 1 before editing the same file for User Story 2

### Parallel Opportunities

- None. T001 and T002 are different files but different phases. T003, T004, and T005 all edit or re-read `AppNavHost.kt` in order

---

## Parallel Example: User Story 1

```text
No parallel work. User Story 1 is a single edit:

Task: "T003 [US1] Rename the store route in composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: iOS tap on «Продукты» leaves the product list on screen
5. Then User Story 2 and the quickstart pass

### Incremental Delivery

1. Setup + Foundational → slug values confirmed, no new module
2. User Story 1 → product list opens on iOS
3. User Story 2 → back, second tap, and tab return open it again
4. Polish → store card still opens, Android still opens both

### Parallel Team Strategy

Not applicable. One file, one sequence: T001 → T002 → T003 → T004 → T005 → T006

---

## Notes

- [P] is unused. Every story task touches `AppNavHost.kt`
- [US1] and [US2] map to spec.md priorities P1 and P2
- Tests were not requested
- Commit only when the person asks
- Stop after T003 to validate the MVP tap before the rest
