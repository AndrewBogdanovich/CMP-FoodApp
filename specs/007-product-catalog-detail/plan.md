# Implementation Plan: Product Catalog Detail

**Branch**: `007-product-catalog-detail` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/007-product-catalog-detail/spec.md`

## Summary

Extend the local product reference model beyond name/category/source_key: import the full `external_resources/products.xlsx` (~8k rows) into the generated seed and SQLDelight `product` table (brand, KBJU, pack/weight). Keep the recipe editor picker on the real catalog (no mock). Add a standalone Product Catalog under the existing Catalog tab, and a full-screen Product Detail reachable from catalog rows and from a dedicated control on picker rows. Out of scope: price, availability, store URLs, offline images, rich description fields, user-editable products, recipe nutrition aggregation.

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP), existing Swift iOS host  

**Primary Dependencies**: Compose Multiplatform, Material 3, MVIKotlin, Koin, SQLDelight, Navigation Compose; Python `openpyxl` for offline seed generation only  

**Storage**: SQLDelight — migrate `product` with nullable brand / nutrition / pack fields; meta `products_catalog_version`; regenerate `ProductsCatalogSeed` from full xlsx  

**Testing**: Manual Android + iOS per [quickstart.md](./quickstart.md); optional commonTest for mapper/seed field mapping if cheap  

**Target Platform**: Android (minSdk 24) + iOS 17+  

**Project Type**: Compose Multiplatform mobile app  

**Performance Goals**: Catalog/picker search+filter usable with ~8k rows (query in SQLDelight, not full Compose list of 8k unfiltered forever); detail open &lt; 2 taps from a row (SC-002)  

**Constraints**: Offline after seed; no runtime xlsx; no price/availability/links/photos required; Android + iOS; features must not depend on `:core:data` or each other  

**Scale/Scope**: Extended product domain/data + importer; Catalog tab list+detail; Home-stack detail route for picker; picker row affordance  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan + research/data-model/contracts/quickstart |
| Clean Architecture boundaries | PASS | UI in `:feature:catalog` / `:feature:recipes`; repos in domain; SQLDelight/seed in `:core:data`; nav wiring in `:composeApp` |
| Stack constraints | PASS | SQLDelight / Koin / MVIKotlin / Navigation / Coil only if we later show URLs (not required v1) |
| SOLID / one Store per screen | PASS | `ProductCatalogStore`, `ProductDetailStore`; picker remains inside `RecipeEditorStore` |
| YAGNI / KISS | PASS | Only columns needed for FR-008–011; ignore extra xlsx columns |
| Human-readable / package | PASS | `com.pp.food.app` |

**Post-design re-check**: PASS — shared Product in domain; catalog UI in `:feature:catalog`; recipes only adds nav callback + picker control; no feature→feature dependency; seed still generated artifact in data.

## Project Structure

### Documentation (this feature)

```text
specs/007-product-catalog-detail/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── navigation.md
│   ├── product-repository.md
│   └── product-catalog-seed.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
scripts/
└── import_products_xlsx.py              # EXTEND — map brand, kcal, protein_g, fat_g, carbs_g, net_weight_g, pack_text

external_resources/
└── products.xlsx                        # SoT — full catalog (~8k)

core/domain/.../domain/product/
├── Product.kt                           # EXTEND fields
└── ProductRepository.kt                 # unchanged API surface (getById / observe*)

core/data/
├── sqldelight/.../db/
│   ├── Product.sq                       # EXTEND columns + insert/update
│   └── migrations/3.sqm                 # ALTER product ADD columns
└── kotlin/.../data/product/
    ├── ProductsCatalogSeed.kt           # REGENERATE
    ├── ProductCatalogSeeder.kt          # EXTEND upsert
    ├── ProductRepositoryImpl.kt         # EXTEND mappers
    └── ProductMappers.kt                # EXTEND if present

feature/catalog/.../presentation/
├── products/
│   ├── ProductCatalogScreen.kt          # NEW — list/search/categories
│   ├── ProductCatalogStore.kt
│   ├── ProductCatalogViewModel.kt
│   ├── ProductDetailScreen.kt           # NEW — full-screen detail
│   ├── ProductDetailStore.kt
│   └── ProductDetailViewModel.kt
└── home/CatalogHomeScreen.kt            # UPDATE — entry to product catalog

feature/recipes/.../presentation/editor/
├── ProductPickerBottomSheet.kt          # UPDATE — detail control per row
└── RecipeEditorScreen.kt                # UPDATE — onOpenProductDetail callback

composeApp/.../navigation/AppNavHost.kt  # UPDATE — routes on Catalog + Home stacks
```

**Structure Decision**: Reuse Catalog tab for standalone product browsing (existing store cards remain; add entry to product catalog). Host `ProductDetail` on both Catalog and Home nav graphs so picker (Home stack) and catalog list share the same screen type from `:feature:catalog` without cross-feature imports from `:feature:recipes` (composeApp depends on both).

## Complexity Tracking

> No constitution violations requiring justification.
