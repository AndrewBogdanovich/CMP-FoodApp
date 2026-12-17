# Implementation Plan: Catalog Chain Availability

**Branch**: `011-catalog-chain-availability` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/011-catalog-chain-availability/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

The Catalog tab opens the existing reference product list («Продукты») directly. Each visible product, and product detail, shows Евроопт and Евроопт Супер as available, unavailable, or unknown for the active delivery address. The catalog home of store cards and the per-store product lists are removed, including the code that only paged those lists.

Availability is not a stored field and does not filter the list. For the active coordinates, one place lookup per chain decides whether that chain delivers. Only then does a name search run against the place that serves the address. A hit counts only when the normalized name matches the reference product. Checks run for the open detail and for rows on screen, not for the whole seeded catalog.

## Technical Context

**Language/Version**: Kotlin, Compose Multiplatform (commonMain)

**Primary Dependencies**: Existing MVIKotlin stores, Koin, Ktor `HttpClient`, Navigation Compose, `DeliveryAddressRepository`, reference `domain.product.ProductRepository`. No new library.

**Storage**: SQLDelight reference catalog stays as it is. Chain marks are not written to SQLDelight or DataStore. The data layer may keep an in-memory cache keyed by coordinates, chain, and product name.

**Testing**: Pure name-match rules in `core/data` commonTest (`./gradlew :core:data:testDebugUnitTest`). Device checks in [quickstart.md](./quickstart.md) on Android and iOS.

**Target Platform**: Android and iOS (shared UI)

**Project Type**: Mobile app (Compose Multiplatform)

**Performance Goals**: The reference list is on screen without waiting for chain checks. A chain is never shown as available while its check is pending. Off-screen rows are not searched.

**Constraints**: Do not page store menus. Do not add a chain other than the two brands. Do not show price or a cart. Do not change recipe picker rows or meal-plan ordering. Do not persist a selected store. Delete screens and types that exist only for the store-card home and the per-store lists.

**Scale/Scope**: One tab root change, marks on the existing list and detail, one new domain repository, replacement of the paging catalog client. About eight thousand reference products stay local; network work is per visible row and the open detail.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Spec-driven**: `spec.md` exists and the checklist passed. This plan does not start implementation. PASS
- **Clean Architecture**: `:feature:catalog` calls domain repositories only. HTTP and caching stay in `:core:data`. Tab switching stays in `:composeApp`. PASS
- **SOLID / KISS / YAGNI**: A new repository for chain marks, not a second product list and not a use case that only forwards a call. Two stores share that repository the same way they already share the reference product repository. No new module, no new design-system component, no selected-store store. PASS
- **MVIKotlin**: Extend `ProductCatalogStore` and `ProductDetailStore`. Executors only route to named handlers. Screens send intents. PASS
- **Stack**: Ktor client, Navigation Compose, and SQLDelight already in the constitution. PASS
- **Design system**: Chain marks use `FoodTheme` typography and colors on the existing cards. PASS
- **Dead code**: The store-card home, store product screens, and the menu-paging client are removed rather than left unused. PASS

Post-design re-check: contracts are navigation, chain marks, and the two HTTP reads. No new module, persisted table, or library. PASS

## Project Structure

### Documentation (this feature)

```text
specs/011-catalog-chain-availability/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── catalog-navigation.md
│   └── chain-availability.md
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
  presentation/products/ProductDetailScreen.kt
  presentation/products/ProductDetailStore.kt
  presentation/products/ProductDetailViewModel.kt
core/domain/src/commonMain/kotlin/com/pp/food/app/domain/catalog/
  RetailPlaceSlug.kt
  ChainMark.kt
  ChainAvailabilityRepository.kt
core/data/src/commonMain/kotlin/com/pp/food/app/data/catalog/
  ChainAvailabilityRepositoryImpl.kt
  YandexEdaChainDtos.kt
core/data/src/commonMain/kotlin/com/pp/food/app/data/di/DataModule.kt
core/data/src/commonTest/kotlin/com/pp/food/app/data/catalog/ChainOfferMatchTest.kt
```

Remove, because nothing else references them once the store lists are gone:

```text
feature/catalog/.../presentation/home/
feature/catalog/.../presentation/store/
core/domain/.../catalog/CatalogProduct.kt
core/domain/.../catalog/CatalogStoreCard.kt
core/domain/.../catalog/ProductListPage.kt
core/domain/.../catalog/ProductRepository.kt
core/data/.../catalog/ProductRepositoryImpl.kt
core/data/.../catalog/YandexEdaRetailMapper.kt
core/data/.../catalog/YandexEdaRetailDtos.kt
core/data/src/commonTest/.../catalog/ProductListCursorTest.kt
```

**Structure Decision**: Stay in `:feature:catalog`, `:core:domain`, `:core:data`, and `:composeApp`. The reference product list and detail screens stay. The live paging repository is replaced by chain availability. `RetailPlaceSlug` stays. Recipe picker files are not edited except that the shared product detail they already open will show the same marks.

## Complexity Tracking

No constitution violations. No extra complexity to justify.
