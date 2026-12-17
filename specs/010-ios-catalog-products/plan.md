# Implementation Plan: Open Catalog Products on iOS

**Branch**: `010-ios-catalog-products` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/010-ios-catalog-products/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

On iOS, Catalog → «Продукты» navigates to `catalog/products`, and the store route `catalog/{slug}` wins that match. `products` is not a store slug, so the catalog tab pops straight back to the Catalog home. Move the store route to `catalog/store/{slug}` in `AppNavHost` so the existing product list stays on screen. No new screens, data, or modules.

## Technical Context

**Language/Version**: Kotlin, Compose Multiplatform (commonMain)

**Primary Dependencies**: `org.jetbrains.androidx.navigation:navigation-compose` 2.9.2, existing Catalog and product screens

**Storage**: N/A — no new persistence

**Testing**: Manual iOS Simulator run of `iosApp/iosApp.xcodeproj` (scheme `iosApp`) plus the same path on Android. `:composeApp` has no test source set; this fix does not add one.

**Target Platform**: iOS (the defect) and Android (non-regression)

**Project Type**: Mobile app (Compose Multiplatform)

**Performance Goals**: The product list is visible after one tap and stays visible. No new work on the list itself.

**Constraints**: Keep the existing product list, store cards, product detail, and the recipe product picker. Do not add a library or a new module. One route rename in the app NavHost.

**Scale/Scope**: Two route strings in `composeApp/.../navigation/AppNavHost.kt` (`STORE_CATALOG` and `storeCatalog()`).

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Spec-driven**: `spec.md` exists. This plan does not start implementation. PASS
- **Clean Architecture**: The change is navigation wiring in `:composeApp`. Feature screens, domain, and data stay as they are. PASS
- **SOLID / KISS / YAGNI**: Rename the colliding store route. Do not add a custom navigator, a slug denylist, or a second product screen. PASS
- **MVIKotlin**: `CatalogHomeStore` already publishes `OpenProductCatalog`. The screen and store stay untouched. PASS
- **Stack**: Stay on Navigation Compose 2.9.2. Do not fork the library to fix `isExactDeepLink`. PASS
- **Design system**: No visual change. The existing «Продукты» screen is the destination. PASS

Post-design re-check: the contract is a route table plus the existing screens. No new layer, entity, or dependency. PASS

## Project Structure

### Documentation (this feature)

```text
specs/010-ios-catalog-products/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── catalog-navigation.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt
```

**Structure Decision**: Catalog tab routes already live in `AppNavHost.Routes`. The product list screen (`ProductCatalogScreen`) and the store screen (`StoreCatalogScreen`) stay in `:feature:catalog`. Only the store route string changes.

## Complexity Tracking

No constitution violations. No extra complexity to justify.
