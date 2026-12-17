# Implementation Plan: Catalog Category Browse

**Branch**: `012-catalog-category-browse` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/012-catalog-category-browse/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

The Catalog tab still opens on «Продукты», but the screen is no longer one vertical list with category chips. With an empty search it shows a card for every non-empty category, then the same categories as sections: the name, «Все», and a horizontal row of the first 10 products. A card and «Все» push one category grid. A product opens the existing detail. Search on the root replaces the cards and sections with a grid of name matches from all categories. Search on the grid stays inside that category. Back returns to the screen that opened the next one and keeps its search text.

Chain marks, the address prompt, and the Address tab switch stay as they are in FOODA-13. This feature does not change how a mark is decided.

## Technical Context

**Language/Version**: Kotlin, Compose Multiplatform (commonMain)

**Primary Dependencies**: Existing MVIKotlin stores, Koin, Navigation Compose 2.9.2, `domain.product.ProductRepository`, `DeliveryAddressRepository`, `ChainAvailabilityRepository`. No new library.

**Storage**: SQLDelight product catalog stays as it is. No new table. Search text and the open category live in the back stack’s store, not in DataStore. Chain marks stay in the existing in-memory cache.

**Testing**: No new unit test. The preview cap and the name filter are the repository’s existing order and `name.contains`. Device checks in [quickstart.md](./quickstart.md) on Android and iOS.

**Target Platform**: Android and iOS (shared UI)

**Project Type**: Mobile app (Compose Multiplatform)

**Performance Goals**: The catalog root paints from the local catalog without waiting for chain checks. Marks are requested only for products laid out on screen and for the open detail. A chain is never shown as «есть» while its check is pending or when there is no address.

**Constraints**: Do not register `catalog/{category}` or `catalog/store/{slug}`. Do not add category pictures, prices, a cart, or a selected store. Do not edit the recipe picker. Do not change `ChainAvailabilityRepository`. Category grids use `GridCells.Adaptive`, not `GridCells.Fixed` with two or more columns. Scrollable screens keep the collapsing app bar.

**Scale/Scope**: One replaced catalog root, one new category screen, the existing product detail. About 7.6 thousand reference products stay local. Distinct categories are whatever `selectDistinctCategories` returns. Each preview row is capped at 10.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Spec-driven**: `spec.md` exists and the checklist passed. This plan does not start implementation. PASS
- **Clean Architecture**: `:feature:catalog` calls domain repositories only. Navigation stays in `:composeApp`. No HTTP and no SQL changes. PASS
- **SOLID / KISS / YAGNI**: The root store and a new category-grid store share the existing repositories. No use case that only forwards a call. No new module, no new design-system component, no selected-store type. PASS
- **MVIKotlin**: `ProductCatalogStore` keeps the root. `CategoryGridStore` owns one category. Executors only route to named handlers. Screens send intents. ViewModels expose `stateFlow` and `labels`. PASS
- **Stack**: Navigation Compose and SQLDelight already in the constitution. PASS
- **Design system**: Cards, fields, empty and error states, and the primary button come from `:core:ui`. Grids are adaptive. Collapsing app bars use `rememberFoodAppBarScrollBehavior`. PASS
- **Dead code**: The category chip row on the catalog root is removed with the flat list it filtered. `MetaChip` stays in the design system because other screens use it. PASS

Post-design re-check: the contract is navigation and the two catalog screens. Chain availability is reused, not redesigned. No new module, table, or library. PASS

## Project Structure

### Documentation (this feature)

```text
specs/012-catalog-category-browse/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── catalog-browse.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt
feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/
  di/CatalogModule.kt
  presentation/products/ProductCatalogScreen.kt
  presentation/products/ProductCatalogStore.kt
  presentation/products/ProductCatalogViewModel.kt
  presentation/products/CategoryGridScreen.kt
  presentation/products/CategoryGridStore.kt
  presentation/products/CategoryGridViewModel.kt
  presentation/products/CatalogProductTile.kt
  presentation/products/ChainMarks.kt
  presentation/products/ProductDetailScreen.kt
  presentation/products/ProductDetailStore.kt
```

`ProductDetailStore` and `ChainMarks` stay. The detail screen is opened from the root and from the category grid with the same `onSetAddress` callback. `ProductPickerBottomSheet.kt` is not edited.

**Structure Decision**: Stay in `:feature:catalog` and `:composeApp`. The reference catalog and chain-availability repositories stay. The catalog root store learns categories, previews, and root search. A second store owns one category grid so its search survives a trip to product detail on its own back-stack entry.

## Complexity Tracking

No constitution violations. No extra complexity to justify.
