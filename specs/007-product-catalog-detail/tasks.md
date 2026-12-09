# Tasks: Product Catalog Detail

**Input**: Design documents from `/specs/007-product-catalog-detail/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested as TDD in spec; primary validation via [quickstart.md](./quickstart.md).

**Organization**: Tasks grouped by user story (all P1). Schema + importer + domain/data extensions are Foundational so catalog UI and picker can use extended `Product`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete work)
- **[Story]**: US1 / US2 / US3 for story phases only
- Exact file paths included

## Path Conventions

CMP multi-module layout per plan.md (`feature/`, `core/`, `composeApp/`, `scripts/`, `external_resources/`).

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Package placeholders for product catalog/detail UI under Catalog feature

- [x] T001 [P] Add package placeholders under `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/` for list + detail screens/stores
- [x] T002 [P] Confirm full SoT workbook exists at `external_resources/products.xlsx` (sheet with columns required by contracts/product-catalog-seed.md)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Extend Product domain/DB/seed/importer so all stories read rich catalog data offline

**⚠️ CRITICAL**: No user story UI work until this phase completes

- [x] T003 [P] Extend `Product` in `core/domain/src/commonMain/kotlin/com/pp/food/app/domain/product/Product.kt` citing data-model.md `Product.brand`, `Product.kcal`, `Product.proteinG`, `Product.fatG`, `Product.carbsG`, `Product.netWeightG`, `Product.packText` (keep `id`, `sourceKey`, `name`, `category`)
- [x] T004 Add SQLDelight migration `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/migrations/3.sqm` ALTER TABLE product ADD columns per data-model.md (`brand`, `kcal`, `protein_g`, `fat_g`, `carbs_g`, `net_weight_g`, `pack_text`)
- [x] T005 Update `core/data/src/commonMain/sqldelight/com/pp/food/app/data/db/Product.sq` CREATE/insert/update/select to include the new columns citing data-model.md product fields
- [x] T006 Extend `scripts/import_products_xlsx.py` to map optional xlsx columns per contracts/product-catalog-seed.md (`brand`, `kcal`, `protein_g`, `fat_g`, `carbs_g`, `net_weight_g`, `pack_text`) into generated `SeedProduct`
- [x] T007 Run importer to regenerate `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt` from `external_resources/products.xlsx` with bumped `VERSION`
- [x] T008 Update `SeedProduct` / seed payload types and `ProductCatalogSeeder` upsert in `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/` to persist extended fields per contracts/product-catalog-seed.md
- [x] T009 Update product mappers + `ProductRepositoryImpl` in `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/` so `observeProducts` / `getById` return extended `Product` per contracts/product-repository.md
- [x] T010 Fix any compile breakages in `feature/recipes/.../presentation/editor/` (and other `Product(` call sites) for new constructor fields

**Checkpoint**: Full catalog seed + extended Product available offline via repository

---

## Phase 3: User Story 1 — Full product catalog available offline (Priority: P1) 🎯 MVP

**Goal**: App seeds ~full xlsx catalog; recipe picker browses real data (no mock); same version does not duplicate

**Independent Test**: Spec US1 / quickstart §1 — fresh install shows large catalog; relaunch no dupes; picker search finds known product names

### Implementation for User Story 1

- [x] T011 [US1] Verify `ProductCatalogSeeder` + `ProductRepository.ensureSeeded` path used by editor still runs on open picker / app start via `feature/recipes/.../presentation/editor/RecipeEditorStore.kt` (and DI in `core/data/.../di/DataModule.kt` if needed)
- [x] T012 [US1] Confirm picker list/search/categories in `feature/recipes/.../presentation/editor/ProductPickerBottomSheet.kt` + `RecipeEditorStore.kt` consume repository products only (remove any remaining hardcoded mock product lists)
- [x] T013 [US1] Smoke-check seed version bump: after T007 install, meta `products_catalog_version` matches generated `ProductsCatalogSeed.VERSION` (document check in implement notes or quickstart run)

**Checkpoint**: US1 — full offline catalog drives the picker

---

## Phase 4: User Story 2 — Standalone product catalog (Priority: P1)

**Goal**: Catalog tab entry → product list with category filter + search → navigate to detail route (detail UI can be stub until US3 if needed, but prefer wiring real detail after T018+)

**Independent Test**: Spec US2 / quickstart §2 — open catalog without recipe editor; filter/search; open detail control

### Implementation for User Story 2

- [x] T014 [P] [US2] Implement `ProductCatalogStore` + thin `ProductCatalogViewModel` in `feature/catalog/.../presentation/products/` observing `ProductRepository.ensureSeeded` / `observeCategories` / `observeProducts` citing data-model.md `ProductListFilter`
- [x] T015 [US2] Implement `ProductCatalogScreen` list UI (category chips, search, rows, empty/error) in `feature/catalog/.../presentation/products/ProductCatalogScreen.kt`
- [x] T016 [US2] Add Catalog home entry to open product catalog in `feature/catalog/.../presentation/home/CatalogHomeScreen.kt` (+ store label/intent if needed) per contracts/navigation.md and research.md §1
- [x] T017 [US2] Register `catalog/products` route + DI in `composeApp/.../navigation/AppNavHost.kt` and `feature/catalog/.../di/CatalogModule.kt` per contracts/navigation.md
- [x] T018 [US2] Wire row detail control callback `onOpenProduct: (Long) -> Unit` from `ProductCatalogScreen` to navigate `catalog/products/{productId}` (detail screen may land in US3)

**Checkpoint**: US2 — standalone catalog list reachable from Catalog tab

---

## Phase 5: User Story 3 — Product detail from picker and lists (Priority: P1)

**Goal**: Full-screen Product Detail with minimum fields; dedicated row control from catalog + picker; back restores context; select ≠ open detail

**Independent Test**: Spec US3 / quickstart §3–5

### Implementation for User Story 3

- [x] T019 [P] [US3] Implement `ProductDetailStore` + thin `ProductDetailViewModel` in `feature/catalog/.../presentation/products/` loading `ProductRepository.getById` with not-found state
- [x] T020 [US3] Implement `ProductDetailScreen` showing data-model.md `Product.name`, `Product.category`, and when present `Product.brand`, `Product.kcal`, `Product.proteinG`, `Product.fatG`, `Product.carbsG`, `Product.netWeightG`, `Product.packText` in `feature/catalog/.../presentation/products/ProductDetailScreen.kt` per FR-008–011
- [x] T021 [US3] Register detail routes on Catalog stack (`catalog/products/{productId}`) and Home stack (`product/{productId}`) in `composeApp/.../navigation/AppNavHost.kt` per contracts/navigation.md; bind DI in `CatalogModule.kt`
- [x] T022 [US3] Add dedicated detail control on picker rows in `feature/recipes/.../presentation/editor/ProductPickerBottomSheet.kt` (separate from select/toggle) + `onOpenProductDetail` through `RecipeEditorScreen.kt`
- [x] T023 [US3] Keep `RecipeEditorStore` picker-visible flag true across detail navigation so back returns to editor with picker usable per contracts/navigation.md / research.md §2
- [x] T024 [US3] Ensure catalog list detail control navigates to Catalog-stack detail (complete T018 wiring) without adding product to a recipe

**Checkpoint**: US3 — detail from catalog and picker; minimum fields; safe not-found

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Consistency, validation, docs

- [x] T025 [P] Align empty/error copy for seed failure across picker and catalog list UIs
- [x] T026 Run [quickstart.md](./quickstart.md) scenarios §1–5 on Android and/or iOS; fix blockers
- [x] T027 [P] Update importer help/header comment in `scripts/import_products_xlsx.py` if column docs drifted from contracts/product-catalog-seed.md

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Start immediately
- **Foundational (Phase 2)**: Depends on Setup — **BLOCKS** all user stories
- **US1 → US2 → US3**: Sequential recommended (US1 validates seed; US2 list; US3 detail). US2 list can start after Foundational; detail screens (US3) should complete before claiming US2 “open detail” fully done
- **Polish**: After desired stories complete

### User Story Dependencies

- **US1**: After Foundational — seed + picker on full catalog
- **US2**: After Foundational (ideally after US1 seed verified) — Catalog tab list
- **US3**: After Foundational; integrates with US2 list + US1 picker

### Parallel Opportunities

- T001–T002 in parallel
- T003 parallel with early migration drafting; T004→T005 sequential on SQLDelight
- T014 + T019 stores/VMs in parallel once Foundational done
- T025 / T027 parallel in Polish

---

## Parallel Example: After Foundational

```bash
# Catalog list + detail stores in parallel:
Task: "T014 ProductCatalogStore/ViewModel in feature/catalog/.../presentation/products/"
Task: "T019 ProductDetailStore/ViewModel in feature/catalog/.../presentation/products/"
```

---

## Implementation Strategy

### MVP First (US1)

1. Phase 1 Setup  
2. Phase 2 Foundational (schema + full seed)  
3. Phase 3 US1 — picker on real catalog  
4. **STOP and VALIDATE** quickstart §1  

### Incremental Delivery

1. US1 → full offline catalog in picker  
2. US2 → standalone catalog list  
3. US3 → detail from list + picker  
4. Polish / quickstart §2–5  

### Suggested MVP scope

**US1 only** (extended seed + picker without mock) proves the data pipeline; ship US2+US3 next for browse/detail UX.

---

## Notes

- Cite data-model.md fields in implementing tasks rather than restating nullability rules
- Do not import `:core:data` from features; do not make `:feature:recipes` depend on `:feature:catalog`
- Ignore xlsx columns outside contracts/product-catalog-seed.md
- No TDD tasks unless later requested
