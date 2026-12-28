---
description: "Tasks for shipping the product catalog seed as a JSON file"
---

# Tasks: Product Catalog JSON Seed

**Input**: Design documents from `/specs/016-json-catalog-seed/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: plan.md and quickstart.md ask for Python import-seed tests and a small `:core:data` JSON parse test. Include those. Do not add UI tests.

**Organization**: One phase per user story. US1 publishes the JSON file. US2 makes the app read it. US3 confirms catalog screens and recipe seed stay unchanged.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US3)
- Include exact file paths in descriptions

## Path Conventions

- Publisher: `scripts/import_products_xlsx.py`, `scripts/product_pipeline/pipeline/import_seed.py`
- JSON catalog: `core/data/src/commonMain/composeResources/files/products_catalog_seed.json`
- Reader: `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt`
- Seeder: `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductCatalogSeeder.kt`
- Do not edit feature screens, `RecipesCatalogSeed.kt`, SQLDelight schema, or `.specify/memory/constitution.md`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Keep the change inside publishing and `:core:data`

- [X] T001 Confirm the work stays on branch `issue/16-json-catalog-seed`. Do not add a Gradle module, a SQLDelight migration, a domain type, a Koin binding, or a feature-screen edit. Do not edit `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipesCatalogSeed.kt` or any `feature/` catalog/recipe screen

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: `:core:data` can package and read a Compose resource file

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 Enable Compose Multiplatform resources on `core/data/build.gradle.kts`: apply `libs.plugins.composeMultiplatform` and `libs.plugins.composeCompiler`, and add `implementation(libs.compose.components.resources)` to `commonMain`. Do not add Compose UI, Material 3, or `:core:ui`. Create the directory `core/data/src/commonMain/composeResources/files/`

**Checkpoint**: `:core:data` can own `composeResources/files`. Story work can begin

---

## Phase 3: User Story 1 - Catalog update writes a JSON file (Priority: P1) 🎯 MVP

**Goal**: Publishing writes `products_catalog_seed.json` from the spreadsheet and no longer stores the product list in Kotlin source

**Independent Test**: Publish from the current spreadsheet and confirm the JSON file holds the version and products. Publish again with the same products and confirm the file and version stay the same. After a product-row change, both update. `ProductsCatalogSeed.kt` has no product-list string.

### Tests for User Story 1

- [X] T003 [P] [US1] Extend `scripts/product_pipeline/tests/test_import_seed.py` so `read_seed` / `publish_seed` use a JSON catalog fixture: unchanged products keep data-model.md `JSON catalog file.version` and data-model.md `Catalog version`; changed products bump the version and rewrite data-model.md `JSON catalog file.products`; an empty spreadsheet does not replace a good JSON file. Keep the existing `next_version` and `_canonical` tests

### Implementation for User Story 1

- [X] T004 [US1] Update `scripts/import_products_xlsx.py` to write `core/data/src/commonMain/composeResources/files/products_catalog_seed.json` with data-model.md `JSON catalog file.version` and data-model.md `JSON catalog file.products`, using the current spreadsheet mapping for data-model.md `Seed product.sourceKey`, data-model.md `Seed product.name`, data-model.md `Seed product.category`, data-model.md `Seed product.brand`, data-model.md `Seed product.kcal`, data-model.md `Seed product.proteinG`, data-model.md `Seed product.fatG`, data-model.md `Seed product.carbsG`, data-model.md `Seed product.netWeightG`, data-model.md `Seed product.volumeMl`, data-model.md `Seed product.priceByn`, data-model.md `Seed product.packText`, and data-model.md `Seed product.imageUrl`. Write UTF-8 JSON with `indent=2`. Update `ProductsCatalogSeed.VERSION` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt` and stop emitting the product list into that Kotlin file. Spreadsheet remains data-model.md `Product spreadsheet`. Depends on T003
- [X] T005 [US1] Update `scripts/product_pipeline/pipeline/import_seed.py` so `SEED_RELATIVE` / `read_seed` / `publish_seed` read and write the JSON catalog file, keep the unchanged-row short circuit for data-model.md `Catalog version`, and still update `ProductsCatalogSeed.VERSION`. A `--seed` override must not write the product list back into Kotlin. Depends on T004
- [X] T006 [P] [US1] Update help text in `scripts/product_pipeline/pipeline/cli.py`, `scripts/product_pipeline/ALGORITHM.md`, and `scripts/product_pipeline/README.md` so APP DATABASE / `import-seed` describe the JSON file, not a generated Kotlin payload
- [X] T007 [US1] Run `python3 scripts/import_products_xlsx.py` from the repository root and confirm `core/data/src/commonMain/composeResources/files/products_catalog_seed.json` exists, its `version` matches `ProductsCatalogSeed.VERSION`, and `ProductsCatalogSeed.kt` contains no `PAYLOAD` product string. Depends on T004, T005

**Checkpoint**: Publishing produces a JSON catalog. The app does not yet read that file

---

## Phase 4: User Story 2 - The app fills the local catalog from that JSON file (Priority: P1)

**Goal**: On version change, the seeder reads the shipped JSON file and refreshes the local product catalog. Same version skips the file read

**Independent Test**: Fresh install shows products from the JSON file offline. Restart with the same version does not duplicate products. A newer JSON version refreshes the local catalog. Missing or unreadable JSON shows the existing catalog-load failure.

### Tests for User Story 2

- [X] T008 [P] [US2] Add `core/data/src/commonTest/kotlin/com/pp/food/app/data/product/ProductsCatalogSeedTest.kt` that decodes a small JSON fixture with the same `SeedProductCatalog` / `SeedProduct` shape: required data-model.md `Seed product.sourceKey`, data-model.md `Seed product.name`, data-model.md `Seed product.category`; optional fields may be null; data-model.md `JSON catalog file.version` is present. Do not load the full 7k catalog in this unit test

### Implementation for User Story 2

- [X] T009 [US2] Rewrite `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt` as a small reader: keep `VERSION`, keep `SeedProductCatalog` and `SeedProduct`, make `catalog()` suspending, read `files/products_catalog_seed.json` with Compose `Res.readBytes`, decode with the existing `Json { ignoreUnknownKeys = true }`, and fail if data-model.md `JSON catalog file.version` does not equal data-model.md `Catalog version` in `VERSION`. Remove `PAYLOAD`. Depends on T002, T007, T008
- [X] T010 [US2] Update `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductCatalogSeeder.kt` to call the suspending `catalog()`. Keep the current meta check against `ProductsCatalogSeed.VERSION` so an unchanged data-model.md `Catalog version` does not read the JSON file. Keep upsert/delete by `sourceKey` and the existing `SeedFailed` message for read, parse, empty, or version-mismatch errors. Local refresh stays data-model.md `Local product catalog`. Depends on T009
- [X] T011 [US2] Run `./gradlew :core:data:compileDebugKotlinAndroid :core:data:testDebugUnitTest` and fix compile or test failures in the files from T009–T010. Depends on T010

**Checkpoint**: Android unit/compile path reads the JSON catalog. Device launch is still in Polish

---

## Phase 5: User Story 3 - Catalog screens stay the same (Priority: P2)

**Goal**: After the JSON load, Catalog, search, product detail, the recipe picker, and recipe seed loading behave as before

**Independent Test**: After a successful load, open Catalog, search, open a product, and open the recipe product picker. Recipe catalog loading is unchanged.

### Implementation for User Story 3

- [X] T012 [P] [US3] Confirm `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridScreen.kt`, `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailScreen.kt`, `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/ProductPickerBottomSheet.kt`, and `core/data/src/commonMain/kotlin/com/pp/food/app/data/recipe/RecipesCatalogSeed.kt` are unmodified. Screens still read data-model.md `Local product catalog` through the existing repository
- [X] T013 [US3] Confirm `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/product/ProductRepository.kt` and `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductRepositoryImpl.kt` keep `ensureSeeded()` and the current observe/get APIs. No feature module gains a `:core:data` dependency

**Checkpoint**: No catalog UI or recipe-seed change. Device confirmation is in Polish

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Docs and the quickstart checks that cover publishing plus Android/iOS load

- [X] T014 [P] Update `scripts/import_products_xlsx.py` module docstring and CLI help so the default output is the JSON catalog file
- [X] T015 Run `python3 -m unittest scripts.product_pipeline.tests.test_import_seed` and `./gradlew :core:data:testDebugUnitTest` from the paths in `specs/016-json-catalog-seed/quickstart.md`
- [ ] T016 Run the publish and automated sections of `specs/016-json-catalog-seed/quickstart.md`. Leave the Android/iOS device sections for a manual pass; do not mark them done without running them

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup — BLOCKS resource reading in US2
- **US1 (Phase 3)**: Depends on Setup. Can start after T001; T007 needs the files directory from T002
- **US2 (Phase 4)**: Depends on T002 and T007
- **US3 (Phase 5)**: Depends on US2 for a loaded catalog; the “do not edit screens” checks can start after T001
- **Polish (Phase 6)**: Depends on US1–US3

### User Story Dependencies

- **User Story 1 (P1)**: After T001. T007 also needs T002
- **User Story 2 (P1)**: After US1 publish and T002
- **User Story 3 (P2)**: After US2 for runtime confirmation; source confirmation is independent

### Within Each User Story

- Tests before implementation where listed
- Publisher before generating the JSON file
- Reader before seeder call-site change
- Compile/test before polish

### Parallel Opportunities

- T003 can be written while T002 is in progress
- T006 can run in parallel with T004/T005 after the new paths are known
- T008 can be written in parallel with T004–T007
- T012 can run in parallel with US1/US2 implementation

---

## Parallel Example: User Story 1

```bash
# After T001:
Task: "Extend scripts/product_pipeline/tests/test_import_seed.py"
# After T004/T005 land:
Task: "Update help text in cli.py, ALGORITHM.md, and README.md"
```

---

## Parallel Example: User Story 2

```bash
# While US1 publishing is in progress:
Task: "Add ProductsCatalogSeedTest.kt fixture parse test"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 and Phase 2
2. Complete Phase 3: publishing writes JSON
3. **STOP and VALIDATE**: JSON file exists, second publish is unchanged, Kotlin source has no product list
4. The app still needs US2 before a device can load that file

### Incremental Delivery

1. Setup + Foundational → `:core:data` can package resources
2. US1 → JSON publish works
3. US2 → app reads JSON and seeds SQLDelight
4. US3 → screens and recipe seed confirmed unchanged
5. Polish → automated checks; device quickstart stays manual

### Parallel Team Strategy

1. One person completes T001–T002
2. Then:
   - Publisher/tests: US1
   - Parse test fixture: T008
3. US2 reader/seeder after the JSON file exists

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to US1–US3
- Constrained fields are cited as `data-model.md Entity.field`
- Do not commit unless asked
- Device quickstart sections stay unchecked until run
