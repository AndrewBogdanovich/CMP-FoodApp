# Feature Specification: Product Catalog Detail

**Feature Branch**: `007-product-catalog-detail`

**Created**: 2026-12-09

**Status**: Draft

**Input**: User description: "Extend the product catalog beyond 006’s name/category/source_key: import the full external_resources/products.xlsx (~8k rows) into the offline seed + local product store. Wire the recipe editor product picker to this real catalog. Add a full-screen Product Detail screen (name, category, brand, KBJU when present, weight/pack when present). From every product list row (picker and standalone catalog), add a control that opens Product Detail via a full-screen route. Also add a standalone Product Catalog screen outside the recipe editor. Non-goals: price, availability, store URLs, offline image cache, ingredients/allergens/description/storage on detail, in-app xlsx parsing, user-editable products, recipe nutrition aggregation, place-specific assortment."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Full product catalog available offline (Priority: P1)

A user opens the app after install (or after a catalog update ships). The local product store is filled from the project’s maintained full product spreadsheet source (~thousands of grocery items). The recipe editor’s product picker shows this full catalog with category filters and search—not a tiny demo/mock set. Re-opening the app with the same source version does not create duplicates.

**Why this priority**: Without the real catalog in the local store, picker and catalog screens have nothing useful to show.

**Independent Test**: Fresh install with the full product source → picker and/or catalog list show a large set of real product names/categories offline → restart same version → count of logical products unchanged (no duplicates).

**Acceptance Scenarios**:

1. **Given** a fresh install with a valid full product source, **When** the app finishes catalog setup, **Then** the local product store contains the products from that source and works offline afterward.
2. **Given** the catalog was already seeded, **When** the user restarts with the same source version, **Then** products are not duplicated.
3. **Given** a newer product source version is shipped, **When** the app starts, **Then** the local store updates without duplicate logical products.
4. **Given** the recipe editor product picker is open, **When** the user browses or searches, **Then** results come from the full seeded catalog (not a hardcoded mock list).

---

### User Story 2 - Standalone product catalog (Priority: P1)

From the main app (outside recipe create/edit), the user opens a Product Catalog screen. They can browse products with category filters and search, see list rows for matching products, and open a product’s detail. They can return to the catalog list without creating a recipe.

**Why this priority**: Explicitly required entry point for browsing products without the recipe editor.

**Independent Test**: Open catalog from the main app → filter/search → see rows → open detail → back to list; never required to open the recipe editor.

**Acceptance Scenarios**:

1. **Given** the user is on the main app shell, **When** they open Product Catalog, **Then** a full-screen catalog list appears with products from the local store.
2. **Given** the catalog list is open, **When** they select a category filter and/or type a search query, **Then** the list shows matching products (or an empty state if none).
3. **Given** the catalog list shows a product row, **When** they use the row’s detail control, **Then** the Product Detail screen opens for that product.
4. **Given** Product Detail is open from the catalog, **When** they go back, **Then** they return to the catalog list with prior filter/search context preserved when practical.

---

### User Story 3 - Product detail from picker and lists (Priority: P1)

While picking products for a personal recipe (or browsing the standalone catalog), the user taps a dedicated control on a product row (not the select/toggle action itself) and lands on a full-screen Product Detail. Detail shows at least: name, category, brand when known, nutrition (kcal / protein / fat / carbs) when known, and weight or pack text when known. Missing optional fields do not break the screen. Back returns to the previous list (picker sheet still usable after return from detail when opened from the editor).

**Why this priority**: Detail + list affordance is the core new UX of this feature.

**Independent Test**: From picker list and from catalog list, use the detail control → see minimum fields → back → list still usable; selecting a product for a recipe remains a separate action from opening detail.

**Acceptance Scenarios**:

1. **Given** the recipe product picker list is visible, **When** the user activates the detail control on a row, **Then** a full-screen Product Detail opens for that product (not a sheet stacked as the primary pattern).
2. **Given** Product Detail is open, **When** brand, nutrition, or pack/weight are present in the catalog, **Then** those values are shown; **When** any are absent, **Then** the screen still loads and omits or clearly marks those fields without error.
3. **Given** Product Detail was opened from the picker, **When** the user goes back, **Then** they return to the picker flow and can still select/deselect products for the recipe.
4. **Given** a product row, **When** the user uses the primary select/toggle action, **Then** that does not by itself navigate to detail (detail requires the dedicated control).
5. **Given** a product id that no longer exists, **When** detail is opened, **Then** the user sees a clear not-found/empty state and can go back safely.

---

### Edge Cases

- Catalog seed empty or failed: catalog screen and picker show recoverable empty/error; detail is not reachable without a valid id.
- Search with no matches: empty state; no crash.
- Very large catalog (~8k): list remains usable via search and category filters; user can find a known product without scrolling the entire catalog.
- Partial nutrition (e.g. only kcal): show available values; do not invent missing macros.
- Extremely long product names: list and detail remain readable (wrap/ellipsis as appropriate).
- Personal recipes that reference products remain usable after catalog re-seed (consistent with 006 orphan handling); this feature does not change recipe save rules.
- Same flows on Android and iOS.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST seed the local product store from the project’s full maintained spreadsheet product source so that roughly the full grocery catalog (on the order of thousands of items) is available offline after seed.
- **FR-002**: Re-launch with the same product source version MUST NOT create duplicate logical products; a newer shipped source version MUST refresh the store without duplicates.
- **FR-003**: The recipe editor product picker MUST use the seeded full catalog (category filter + search) and MUST NOT rely on a hardcoded mock product list.
- **FR-004**: The app MUST provide a standalone Product Catalog screen reachable without opening recipe create/edit.
- **FR-005**: The Product Catalog screen MUST support category filtering and search over the local product store.
- **FR-006**: Each product row in the standalone catalog list and in the recipe product picker list MUST expose a dedicated control that opens Product Detail.
- **FR-007**: Product Detail MUST open as a full-screen destination (navigation stack), not as the primary presentation pattern for detail.
- **FR-008**: Product Detail MUST display product name and category.
- **FR-009**: Product Detail MUST display brand when available in the catalog record.
- **FR-010**: Product Detail MUST display nutrition kcal, protein, fat, and carbs when available; absent values MUST be omitted or shown as unavailable without failing the screen.
- **FR-011**: Product Detail MUST display net weight and/or pack text when available.
- **FR-012**: Opening Product Detail MUST NOT by itself add the product to a recipe; recipe selection remains a separate picker action.
- **FR-013**: Returning from Product Detail MUST restore the previous catalog or picker context so the user can continue browsing or selecting.
- **FR-014**: Product Detail for a missing/unknown product MUST show a safe not-found state with a way back.
- **FR-015**: v1 MUST NOT require showing price, store availability, store/product web links, ingredients text, allergens, long description, or storage conditions on Product Detail.
- **FR-016**: v1 MUST NOT require offline image caching or a mandatory product photo on detail.
- **FR-017**: Users MUST NOT create, edit, or delete catalog products in v1.
- **FR-018**: This feature MUST NOT compute or display aggregated recipe nutrition from selected products.

### Key Entities

- **Product (extended)**: A grocery reference item with stable identity, display name, category, optional brand, optional nutrition (kcal, protein, fat, carbs), and optional pack/weight information used in lists and detail.
- **Product catalog source version**: Identifier for the shipped spreadsheet-derived catalog content; drives idempotent local refresh.
- **Product list / picker context**: Filter and search state for browsing products in the standalone catalog or recipe picker.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After first successful setup, a user can browse or search the product catalog offline and see on the order of the full spreadsheet catalog size (thousands of items), not a handful of mock entries.
- **SC-002**: From either the standalone catalog or the recipe picker, a user can open Product Detail for a listed product in under 2 taps from a visible row and return in one back action.
- **SC-003**: For a product that has brand, nutrition, and pack/weight in the source, a reviewer can verify all of those appear on detail; for a product missing some of those, detail still opens successfully 100% of sampled cases.
- **SC-004**: Restarting the app with the same catalog version does not increase the count of distinct catalog products (no duplication) in a before/after check.
- **SC-005**: A user can complete “find a known product via search → open detail → back” without opening recipe create/edit.

## Assumptions

- Builds on `006-user-recipe-create` product picker, repository, and seed pipeline; this feature extends product data and adds catalog/detail UX rather than replacing personal-recipe flows.
- Source of truth remains the project spreadsheet under `external_resources/`; the app does not download or parse the spreadsheet at runtime.
- “Full catalog” means the current maintained grocery export used for authoring (approximately eight thousand rows), food-oriented as already prepared for the app.
- Standalone catalog entry point lives in the main app shell (e.g. Home or an equivalent primary navigation entry) so it is reachable without the recipe editor; exact chrome label can follow existing IA patterns.
- Primary select/toggle on a picker row remains for adding/removing a product from the recipe; the detail control is separate (icon/chevron/button).
- Optional image URLs in the source may be ignored in v1 UI to keep detail minimal.
- Price, availability, and external store URLs remain out of scope even if present in the spreadsheet.
- Platforms: Android and iOS shared UI/behavior.
