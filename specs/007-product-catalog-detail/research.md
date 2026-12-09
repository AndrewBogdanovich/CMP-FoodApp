# Research: Product Catalog Detail

**Feature**: `007-product-catalog-detail` | **Date**: 2026-12-09

## 1. Where standalone catalog lives in IA

**Decision**: Catalog tab — entry from `CatalogHomeScreen` (alongside existing store cards) → `ProductCatalog` list → `ProductDetail`.

**Rationale**: Tab already named «Каталог»; avoids a fifth root tab and keeps Home focused on recipes. Spec allows “Home or equivalent primary nav”; Catalog tab is the natural fit.

**Alternatives considered**:
- New root tab — rejected (YAGNI, tab bar clutter).
- Only under Recipes/Home — rejected; user asked for catalog outside recipe editor.

## 2. Product detail navigation from recipe picker

**Decision**: Full-screen route on the **Home** nav stack (`product/{id}`). Picker sheet stays open underneath or is dismissed then restored via back stack as Navigation Compose allows; preferred UX: navigate to detail with sheet closed on leave and back returns to editor (sheet can reopen only if still flagged open in editor state — keep `showProductPicker` true so back from detail still shows sheet).

**Rationale**: Spec requires full-screen stack, not sheet-on-sheet. Home stack already hosts editor; composeApp wires `ProductDetailScreen` there without recipes depending on catalog module.

**Alternatives considered**:
- Detail as second bottom sheet — rejected by spec (4A).
- Shared nested nav graph module — overkill for two routes.

## 3. Schema / seed columns for “minimum detail”

**Decision**: Persist and seed only: `brand`, `kcal`, `protein_g`, `fat_g`, `carbs_g`, `net_weight_g`, `pack_text` (all nullable text or numeric-as-text), plus existing `source_key`, `name`, `category`.

**Rationale**: Matches FR-008–011; ignores price, URLs, allergens, etc. Store nutrition/weight as TEXT from xlsx to avoid brittle float parsing in importer; domain may expose `String?` or parsed `Double?` — prefer `String?` for display fidelity (KISS).

**Alternatives considered**:
- Full xlsx column dump into DB — rejected (YAGNI, large seed, unused UI).
- REAL columns with strict parse — rejected; many source cells are messy strings.

## 4. Shipping ~8k products in generated Kotlin seed

**Decision**: Keep current generate-Kotlin-seed pattern; regenerate `ProductsCatalogSeed.kt` from full xlsx. Seeder upserts by `source_key` in a transaction. List UI always filters via SQLDelight queries (`category` + `name LIKE`), never loads all rows into Compose state unless filter is “all” with blank query — for blank “all”, still observe SQL `ORDER BY` but consider limiting UI to search-first empty state **or** observe all if existing 006 picker already does (match existing `observeProducts` behavior for consistency).

**Rationale**: Pipeline and 006 already use embedded seed; user chose full catalog (2A). File size is acceptable for a personal app; SQL indexes via UNIQUE `source_key` and category filters.

**Alternatives considered**:
- Bundle gzip JSON asset — possible later; more moving parts now.
- Truncate catalog — rejected by 2A.

## 5. Module ownership for Product UI

**Decision**: `ProductCatalog*` + `ProductDetail*` live in `:feature:catalog`. Recipe picker stays in `:feature:recipes` and only invokes `onOpenProductDetail(productId)` from screen callbacks. `:composeApp` registers detail on Home and Catalog graphs.

**Rationale**: Clean Architecture — no feature→feature dependency; Catalog owns product browsing UX; Recipes owns editor.

**Alternatives considered**:
- New `:feature:products` — unnecessary module for two screens.
- Detail only in recipes — wrong home for standalone catalog.

## 6. Relation to feature 006

**Decision**: Additive feature 007; do not reopen 006 tasks. Update seed contract/importer/DB in place; personal recipe flows unchanged except picker row gains detail control and richer `Product` fields available if displayed later on chips (v1 chips can stay name-only).

**Rationale**: Locked in brainstorm (6A).
