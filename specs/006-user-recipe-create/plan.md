# Implementation Plan: User Recipe Create

**Branch**: `006-user-recipe-create` | **Date**: 2026-12-05 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/006-user-recipe-create/spec.md`

## Summary

Add personal recipe create/edit/delete on top of the existing local recipe list. App-bar add on the recipes list opens a form (title, optional description, culinary category from seeded categories, products from a new local product reference catalog, ordered steps). Product picking uses a bottom sheet with category filters and search suggestions. Products are seeded from `external_resources/products.xlsx` (source of truth; fixture until the real file arrives) via the same generate-seed pattern as recipes. Personal recipes share the recipe list UI, appear under «Мои» / culinary chips / «Все», and survive catalog re-seeds. No quantities, free-text ingredients, nutrition, or photos in v1.

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP), existing Swift iOS host  

**Primary Dependencies**: Compose Multiplatform, Material 3, MVIKotlin, Koin, SQLDelight, Navigation Compose; **no** runtime Excel library; product import script mirrors recipes importer  

**Storage**: SQLDelight — extend `recipe` (+ user fields); `recipe_ingredient` gains optional `product_id`; new `product` table; meta keys for product catalog version; personal recipes marked `is_user` so recipe seeder never deletes them  

**Testing**: commonTest for product seed dedupe, personal CRUD, «Мои» filter, seeder isolation; manual Android + iOS per [quickstart.md](./quickstart.md)  

**Target Platform**: Android (minSdk 24) + iOS 17+  

**Project Type**: Compose Multiplatform mobile app  

**Performance Goals**: Product sheet filter/search updates &lt; 1s for typical catalog sizes (SC-004); create→«Мои» in one offline session (SC-001)  

**Constraints**: Products only from reference catalog; no qty; no nutrition UI for personal recipes; no store-catalog linking; xlsx authoring only; Android + iOS  

**Scale/Scope**: 1 create/edit screen + product bottom sheet; Home list chips + app bar; detail edit/delete; product domain/data + import script; extend existing recipe repository  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan + research/data-model/contracts/quickstart |
| Clean Architecture boundaries | PASS | Features → domain/ui; SQLDelight + seeders in `:core:data` |
| Stack constraints | PASS | SQLDelight / Koin / MVIKotlin / Navigation; no alternate DB |
| SOLID / one Store per screen | PASS | HomeStore (list), RecipeEditorStore (create/edit), ProductPickerStore or editor-owned picker state, RecipeDetailStore (detail+delete) |
| YAGNI / KISS | PASS | No quantity columns; no free-text ingredient path; product schema minimal until xlsx arrives |
| Human-readable / package | PASS | `com.pp.food.app` |

**Post-design re-check**: PASS — UI→Domain←Data preserved; product seed generated in data; Home does not import `:core:data`; editor lives in `:feature:recipes`; recipe catalog seeder scoped to non-user rows only.

## Project Structure

### Documentation (this feature)

```text
specs/006-user-recipe-create/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── navigation.md
│   ├── recipe-repository.md
│   ├── product-repository.md
│   └── product-catalog-seed.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
scripts/
└── import_products_xlsx.py         # NEW — xlsx → generated seed (fixture OK until real file)

external_resources/
└── products.xlsx                   # SoT (placeholder/fixture until user supplies real file)

core/domain/.../domain/
├── recipe/                         # EXTEND — isUser, description; CRUD; list filter Mine
│   ├── Recipe.kt
│   ├── RecipeDetail.kt
│   ├── RecipeRepository.kt
│   └── RecipeListFilter.kt         # All | Category | Mine
└── product/                        # NEW
    ├── Product.kt
    ├── ProductRepository.kt
    └── …

core/data/
├── sqldelight/.../db/
│   ├── Recipe.sq                   # ALTER — is_user, description; seeder-safe queries
│   ├── RecipeIngredient.sq         # ALTER — nullable product_id
│   ├── Product.sq                  # NEW
│   └── Meta.sq                     # product catalog version key
└── kotlin/.../data/
    ├── recipe/                     # EXTEND seeder (skip is_user), repository CRUD
    └── product/                    # NEW seed + ProductRepositoryImpl

feature/home/                       # UPDATE — app bar add; «Мои» chip; filter wiring
feature/recipes/                    # UPDATE — editor screen + picker sheet; detail edit/delete
composeApp/.../navigation/          # routes recipeCreate, recipeEdit/{id}
```

**Structure Decision**: Keep list on Home; put create/edit + product sheet in `:feature:recipes` (same feature as detail). Extend shared `Recipe` persistence with `is_user` rather than a parallel user-recipe table so one list/query model serves chips. New `Product` bounded context in domain/data, independent of store/delivery catalog.

## Complexity Tracking

> No constitution violations requiring justification.
