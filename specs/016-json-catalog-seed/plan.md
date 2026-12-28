# Implementation Plan: Product Catalog JSON Seed

**Branch**: `issue/16-json-catalog-seed` | **Date**: 2026-12-28 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/016-json-catalog-seed/spec.md`

## Summary

Publishing the product catalog writes a JSON file. `ProductsCatalogSeed` reads that file and no longer holds the product list as a Kotlin string. The spreadsheet stays the source of truth. Version bump, local upsert/delete, catalog screens, and recipe seed loading stay the same.

## Technical Context

**Language/Version**: Kotlin 2.4.x, Python 3 for publishing, existing Swift iOS host

**Primary Dependencies**: Existing SQLDelight, kotlinx.serialization, Koin. Add Compose Multiplatform `components-resources` to `:core:data` only to read the packaged JSON file. No new third-party library.

**Storage**: SQLDelight `product` + meta `products_catalog_version` unchanged. New published file `core/data/src/commonMain/composeResources/files/products_catalog_seed.json`.

**Testing**: Python `test_import_seed`; a small `:core:data` parse test for the JSON shape; Android and iOS launch checks in [quickstart.md](./quickstart.md)

**Target Platform**: Android minSdk 24 + iOS, shared `:core:data`

**Project Type**: Compose Multiplatform mobile app

**Performance Goals**: Unchanged catalog version still skips the JSON read. A version change may read and decode the full catalog once, as today.

**Constraints**: Offline after seed. No runtime spreadsheet parse. No catalog UI change. `:feature:*` still must not depend on `:core:data`. Recipe seed stays a Kotlin payload. `:core:data` gains resource reading, not Compose UI.

**Scale/Scope**: Current catalog is about 7k products and a ~3 MB JSON payload. Touches publisher scripts, `:core:data` seed reader, and packaging. No feature screens.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | Spec checklist 16/16. This plan plus research, data model, contracts, quickstart. |
| Clean Architecture boundaries | PASS | Seed file and reader stay in `:core:data`. Features keep calling `ProductRepository`. Domain API unchanged. |
| Stack constraints | PASS | SQLDelight, Koin, kotlinx.serialization stay. `components-resources` is the existing Compose Multiplatform resource API, used here as packaging, not UI. |
| SOLID / KISS / YAGNI | PASS | One JSON file, one reader, same seeder. Recipe seed is not generalized. |
| Human-readable | PASS | Catalog becomes an inspectable JSON file. `ProductsCatalogSeed.kt` stays a short reader. |
| Constitution | PASS | No amendment. |

**Post-design re-check**: PASS — no new module, table, route, or feature dependency. Resource loading stays inside `:core:data`.

## Project Structure

### Documentation (this feature)

```text
specs/016-json-catalog-seed/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── product-catalog-seed.md
│   └── product-catalog-publish.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
scripts/
├── import_products_xlsx.py                 # WRITE JSON + VERSION, stop emitting product list
└── product_pipeline/
    ├── pipeline/import_seed.py             # READ/WRITE JSON catalog
    ├── pipeline/cli.py                     # help text
    ├── tests/test_import_seed.py
    ├── ALGORITHM.md
    └── README.md

core/data/
├── build.gradle.kts                        # Compose resources plugin + components-resources
└── src/
    ├── commonMain/
    │   ├── composeResources/files/
    │   │   └── products_catalog_seed.json  # NEW published catalog
    │   └── kotlin/.../data/product/
    │       ├── ProductsCatalogSeed.kt      # small reader, no PAYLOAD
    │       └── ProductCatalogSeeder.kt     # call suspending catalog()
    └── commonTest/.../product/             # JSON shape parse test

feature/*                                   # unchanged
composeApp                                  # unchanged except rebuild picks up resources
```

**Structure Decision**: Keep catalog ownership in `:core:data`. Publish JSON into that module’s Compose resources so Android and the iOS `ComposeApp` framework both ship the same file. Do not move seeding into `:composeApp` or feature modules.

## Complexity Tracking

No constitution violations.
