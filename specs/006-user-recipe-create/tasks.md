# Tasks: User Recipe Create

**Input**: Design documents from `/specs/006-user-recipe-create/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD in spec; primary validation via [quickstart.md](./quickstart.md). Optional seeder/CRUD commonTest only in Polish.

**Organization**: Tasks grouped by user story (all P1). Product seed + schema + repository extensions are Foundational so create/list can work.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1 / US2 / US3 / US4 for story phases only
- Exact file paths included

## Path Conventions

CMP multi-module layout per plan.md (`feature/`, `core/`, `composeApp/`, `scripts/`, `external_resources/`).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Product import script stub + fixture path + editor package placeholders

- [x] T001 [P] Create import script stub `scripts/import_products_xlsx.py` (CLI `--input` / `--output` per contracts/product-catalog-seed.md; body TODO until T012)
- [x] T002 [P] Add fixture authoring file `external_resources/products.xlsx` (or documented generator) with sheet `products` columns `name`, `category` (+ optional `source_key`) per contracts/product-catalog-seed.md — enough rows for picker demos
- [x] T003 [P] Add package placeholders under `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/` for create/edit + picker UI

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Extend recipe schema/domain for personal recipes; add product domain/DB/seed/repository; fix catalog seeder isolation; DI — required before story UI

**⚠️ CRITICAL**: No user story work until this phase completes

- [x] T004 [P] Extend `Recipe` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/Recipe.kt` citing data-model.md `Recipe.description`, `Recipe.isUser` (keep existing `id`, `sourceKey`, `title`, `category`, `nutrition`, `sourcePage`)
- [x] T005 [P] Extend `RecipeIngredient` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeIngredient.kt` citing data-model.md `RecipeIngredient.productId`
- [x] T006 [P] Add `RecipeListFilter` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeListFilter.kt` citing data-model.md `RecipeListFilter` (`All` / `Category` / `Mine`)
- [x] T007 [P] Create `Product` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/product/Product.kt` citing data-model.md `Product.id`, `sourceKey`, `name`, `category`
- [x] T008 Define `ProductRepository` + `ProductSeedFailed` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/product/ProductRepository.kt` per contracts/product-repository.md
- [x] T009 Extend `RecipeRepository` with `PersonalRecipeDraft`, CRUD, and `observeRecipes(RecipeListFilter)` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/recipe/RecipeRepository.kt` per contracts/recipe-repository.md (migrate callers off `String?` category)
- [x] T010 Migrate SQLDelight `recipe` in `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/Recipe.sq` (+ project migration approach) adding `is_user`, `description` per data-model.md; add queries for `is_user = 1` and seeder-safe catalog-only key listing/deletes
- [x] T011 [P] Extend `recipe_ingredient` in `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/RecipeIngredient.sq` with nullable `product_id` FK per data-model.md
- [x] T012 [P] Add SQLDelight `product` table + queries in `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/Product.sq` citing data-model.md `product.source_key`, `name`, `category`
- [x] T013 Implement `scripts/import_products_xlsx.py` transforms per contracts/product-catalog-seed.md (`sourceKey` rules, skip blanks, VERSION)
- [x] T014 Run importer to generate `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt` from `external_resources/products.xlsx`
- [x] T015 [P] Implement product mappers in `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductMappers.kt`
- [x] T016 Implement `ProductCatalogSeeder` (meta `products_catalog_version`, transactional upsert/delete by `source_key`) in `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductCatalogSeeder.kt` per contracts/product-catalog-seed.md
- [x] T017 Implement `ProductRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductRepositoryImpl.kt` per contracts/product-repository.md
- [x] T018 Update `RecipeCatalogSeeder` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipeCatalogSeeder.kt` so upsert/delete touch only `is_user = 0` rows (research.md §1; FR-019)
- [x] T019 Update `RecipeMappers` / `RecipeRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/` for new columns, `RecipeListFilter`, and `createPersonalRecipe` / `updatePersonalRecipe` / `deletePersonalRecipe` validating data-model.md Personal recipe write model (`title`, `description`, `category`, `productIds`, `steps`)
- [x] T020 Bind `ProductRepository` + product seeder; keep `RecipeRepository` binding in `core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt`
- [x] T021 Migrate `HomeStore` in `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeStore.kt` to `RecipeListFilter` API (All / Category) so compile stays green before «Мои» UI

**Checkpoint**: Product + personal recipe persistence ready; stories can start

---

## Phase 3: User Story 1 — Create a personal recipe (Priority: P1) 🎯 MVP

**Goal**: App-bar add → form → save → recipe visible under «Все», culinary category, and «Мои»; detail shows products + numbered steps (no nutrition required)

**Independent Test**: Spec US1 / quickstart §1–2

### Implementation for User Story 1

- [x] T022 [US1] Add «Мои» chip + `RecipeListFilter.Mine` handling in `feature/home/.../HomeStore.kt` and `HomeScreen.kt` citing data-model.md `RecipeListFilter.Mine`
- [x] T023 [US1] Add app-bar add action on recipes list in `feature/home/.../HomeScreen.kt` with `onCreateRecipe` callback
- [x] T024 [US1] Implement `RecipeEditorStore` / `RecipeEditorViewModel` in `feature/recipes/.../presentation/editor/` (create mode) calling `ProductRepository.ensureSeeded` + `RecipeRepository.createPersonalRecipe` with validation surfacing for title / products / steps per FR-003
- [x] T025 [US1] Implement `RecipeEditorScreen` form UI (title, optional description, culinary category from `observeCategories`, product list, steps add/remove/reorder-or-append) in `feature/recipes/.../presentation/editor/RecipeEditorScreen.kt` citing data-model.md write model fields
- [x] T026 [US1] Wire routes `recipeCreate` in `composeApp/.../navigation/AppNavHost.kt` (+ `Routes`) per contracts/navigation.md; Home add → create; save success pops to list
- [x] T027 [US1] Update `RecipeDetailScreen` / `RecipeDetailStore` in `feature/recipes/.../presentation/detail/` to show `description` and hide nutrition block when `Recipe.isUser` per FR-004 / FR-011
- [x] T028 [US1] Register editor DI in `feature/recipes/.../di/RecipesModule.kt` and ensure Koin init includes it

**Checkpoint**: US1 MVP — can create and browse personal recipes offline

---

## Phase 4: User Story 2 — Pick products from the reference catalog (Priority: P1)

**Goal**: Bottom sheet with category filters + search suggestions; products only from catalog; no free-text; no quantities

**Independent Test**: Spec US2 / quickstart §1 product sheet + §6

### Implementation for User Story 2

- [x] T029 [US2] Extend `RecipeEditorStore` with picker intents (open/close, category filter, query, select/deselect) observing `ProductRepository.observeCategories` / `observeProducts` in `feature/recipes/.../presentation/editor/RecipeEditorStore.kt` citing data-model.md `Product` / `ProductListFilter`
- [x] T030 [US2] Implement product picker bottom sheet UI (category chips, search field, suggestion/list results, empty/error for empty seed or no matches) in `feature/recipes/.../presentation/editor/` (e.g. `ProductPickerBottomSheet.kt`)
- [x] T031 [US2] Ensure selected products render on the form without quantity controls and cannot be added as free-text in `RecipeEditorScreen.kt` per FR-007 / FR-008

**Checkpoint**: US1 + US2 — product picking matches spec

---

## Phase 5: User Story 3 — Edit and delete a personal recipe (Priority: P1)

**Goal**: Edit same fields as create; delete with confirm; seeded recipes have no edit/delete

**Independent Test**: Spec US3 / quickstart §3–4

### Implementation for User Story 3

- [x] T032 [US3] Extend editor for edit mode (prefill from `getDetail`, call `updatePersonalRecipe`) in `feature/recipes/.../presentation/editor/` citing data-model.md write model; reject non-user ids
- [x] T033 [US3] Add route `recipeEdit/{recipeId}` in `composeApp/.../navigation/AppNavHost.kt` per contracts/navigation.md; pop on unknown/non-user
- [x] T034 [US3] Add edit + delete actions on `RecipeDetailScreen` only when `isUser` in `feature/recipes/.../presentation/detail/`; delete confirms then `deletePersonalRecipe` and pops to list
- [x] T035 [US3] Ensure seeded (non-user) detail does not expose edit/delete in `RecipeDetailScreen.kt` per FR-014

**Checkpoint**: Full personal CRUD

---

## Phase 6: User Story 4 — Seed product reference catalog (Priority: P1)

**Goal**: Versioned product seed offline; no product dupes; personal recipes survive recipe/product re-seeds

**Independent Test**: Spec US4 / quickstart §7

### Implementation for User Story 4

- [x] T036 [US4] Ensure app startup / editor path calls `ProductRepository.ensureSeeded()` (DI or editor/Home bootstrap) so cold start populates products without network
- [x] T037 [US4] Verify recipe + product seeders leave personal recipes intact after version bump simulation; fix any remaining delete-all paths in `RecipeCatalogSeeder.kt` / `ProductCatalogSeeder.kt`
- [x] T038 [US4] Document replace-xlsx → run importer → bump VERSION workflow in `scripts/import_products_xlsx.py` help text or short comment header matching contracts/product-catalog-seed.md

**Checkpoint**: SoT product pipeline + seeder isolation proven

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Cross-story hardening and quickstart validation

- [x] T039 [P] Optional commonTest for personal create validation + «Мои» filter + catalog seeder skipping user rows under `core/data/src/commonTest/` (only if quick to add)
- [x] T040 Handle orphan product display on detail (snapshot `RecipeIngredient.text` when `productId` null after product re-seed) in detail/editor mappers per spec Edge Cases
- [x] T041 Run [quickstart.md](./quickstart.md) on Android and iOS; fix nav/UI regressions in Home / editor / detail
- [x] T042 Confirm design-system components used where applicable (`:core:ui`) for app-bar actions / chips / sheet without inventing one-off unstyled chrome

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Start immediately
- **Foundational (Phase 2)**: Depends on Setup — **blocks all stories**
- **US1 → US2 → US3**: Sequential recommended (US2 extends editor; US3 extends editor + detail)
- **US4**: Mostly satisfied by Foundational seeders; verify after US1 exists so personal rows can be tested
- **Polish**: After desired stories complete

### User Story Dependencies

- **US1**: After Foundational (needs create + «Мои» + routes)
- **US2**: After US1 editor shell (picker plugs into editor)
- **US3**: After US1 (edit/delete); benefits from US2 if products already pickable
- **US4**: Foundational implements seed; US4 verifies isolation with a real personal recipe from US1

### Parallel Opportunities

- T001–T003 in parallel
- T004–T007 in parallel; T011–T012 / T015 in parallel after schema decisions
- T029 sheet UI vs store intents can split after contracts clear

---

## Parallel Example: Foundational domain types

```bash
Task: "Extend Recipe.kt with description/isUser"
Task: "Create Product.kt"
Task: "Add RecipeListFilter.kt"
Task: "Extend RecipeIngredient.productId"
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Phase 1 Setup  
2. Phase 2 Foundational  
3. Phase 3 US1 (create + «Мои» + detail description)  
4. **STOP and VALIDATE** quickstart §1–2  

### Incremental Delivery

1. US2 product sheet  
2. US3 edit/delete  
3. US4 seeder isolation proof + docs  
4. Polish / dual-platform quickstart  

### Suggested MVP scope

US1 only (with Foundational product seed so save can include ≥1 product — may use a minimal picker list without full sheet polish until US2).

---

## Notes

- [P] = different files, no incomplete deps  
- Cite data-model.md field names in implementing tasks (done above)  
- Do not let `RecipeCatalogSeeder` delete `is_user = 1`  
- Real `products.xlsx` can replace fixture later via importer only  
- Commit after each task or logical group when asked  
