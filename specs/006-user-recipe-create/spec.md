# Feature Specification: User Recipe Create

**Feature Branch**: `006-user-recipe-create`

**Created**: 2026-12-05

**Status**: Draft

**Input**: User description: "From the recipes list app bar, open create/edit for the user’s own recipe. Fields: required title; optional description; culinary category chosen from existing catalog categories; ordered cooking steps; products selected only from a local product reference catalog (no free-text ingredients, no quantities in v1). Product picker is a bottom sheet with category filters and search with suggestions. Product catalog is seeded from a project-maintained .xlsx (SoT; file arrives later) into local DB without duplicates on re-seed. Saved user recipes persist offline, are distinct from seeded catalog recipes (re-seed must not wipe them), appear under chip «Мои», under «Все категории», and under the selected culinary category. User can edit and delete their recipes (delete with confirm). Save requires title + ≥1 product + ≥1 step. No photos, nutrition entry/calc, store-product linking, or cloud sync in v1."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Create a personal recipe (Priority: P1)

A user on the recipes list taps an add control in the app bar, opens a create form, enters a title, optionally a description, picks a culinary category from the categories already used by the seeded catalog, adds at least one product from the local product reference catalog via a bottom sheet, adds at least one cooking step, and saves. The new recipe appears in the recipes list under «Все категории», under the chosen culinary category, and under «Мои». Opening it shows title, description (if any), category, products, and numbered steps. Nutrition is not shown for personal recipes in this version.

**Why this priority**: Without create + persist + list visibility, the feature has no core value.

**Independent Test**: With a seeded product catalog and existing culinary categories available, create a recipe meeting save rules → it appears in «Мои» and in its culinary category → detail shows products and numbered steps.

**Acceptance Scenarios**:

1. **Given** the recipes list is shown, **When** the user taps the app-bar add control, **Then** the create-recipe screen opens.
2. **Given** the create form has title, a culinary category, ≥1 product, and ≥1 non-blank step, **When** the user saves, **Then** they return to the recipes list and the new recipe is visible under «Все категории».
3. **Given** a personal recipe was just saved with category «салаты», **When** the user selects the «салаты» chip, **Then** that recipe appears in the filtered list.
4. **Given** a personal recipe exists, **When** the user selects the «Мои» chip, **Then** that recipe appears (seeded catalog-only recipes do not).
5. **Given** a personal recipe exists, **When** the user opens its detail, **Then** they see title, optional description, culinary category, product list, and numbered cooking steps, without nutrition fields required for this feature.
6. **Given** the create form is missing title, products, or steps, **When** the user tries to save, **Then** save is blocked and the missing required parts are indicated.

---

### User Story 2 - Pick products from the reference catalog (Priority: P1)

While creating or editing a personal recipe, the user opens a product-picker bottom sheet. They can filter products by category, type in a search field that shows matching suggestions, and select products. Selected products appear on the recipe form without quantities. Products cannot be entered as free text outside the catalog.

**Why this priority**: Product selection is the prescribed way to build the recipe’s ingredient list.

**Independent Test**: Open the sheet → filter by a category → search with suggestions → select a product → it appears on the form; typing a custom ingredient name that is not in the catalog does not add an ingredient.

**Acceptance Scenarios**:

1. **Given** the create/edit form is open, **When** the user opens the product picker, **Then** a bottom sheet shows products from the local reference catalog.
2. **Given** the sheet is open, **When** the user selects a product category filter, **Then** only products in that category are listed (or an empty state if none).
3. **Given** the sheet is open, **When** the user types in search, **Then** they see suggestion matches from the catalog and can select one.
4. **Given** a product is selected, **When** the sheet closes or the selection is confirmed, **Then** that product appears on the recipe’s product list without a quantity field.
5. **Given** the product catalog seed failed or is empty, **When** the user opens the picker, **Then** they see a clear empty/error state and cannot invent free-text products.

---

### User Story 3 - Edit and delete a personal recipe (Priority: P1)

From a personal recipe’s detail (or equivalent entry point), the user can edit the same fields as on create and save changes, or delete the recipe after confirming. Seeded catalog recipes remain non-editable/non-deletable by this feature. After delete, the recipe no longer appears in any list filter.

**Why this priority**: Users explicitly need to correct and remove their recipes in v1.

**Independent Test**: Create a personal recipe → edit title/products/steps → changes show on detail → delete with confirm → recipe gone from «Мои» and other chips.

**Acceptance Scenarios**:

1. **Given** a personal recipe detail is open, **When** the user chooses edit, **Then** the form opens prefilled with current title, description, category, products, and steps.
2. **Given** the edit form is valid, **When** the user saves, **Then** detail and list reflect the updates.
3. **Given** a personal recipe detail is open, **When** the user chooses delete and confirms, **Then** the recipe is removed and no longer appears under «Мои», «Все категории», or its culinary category.
4. **Given** delete was offered, **When** the user cancels the confirmation, **Then** the recipe remains unchanged.
5. **Given** a seeded (non-personal) recipe, **When** the user views it, **Then** this feature does not offer edit/delete for that recipe.

---

### User Story 4 - Seed the product reference catalog from spreadsheet (Priority: P1)

On first launch (or when a newer product-catalog source version is installed), the app loads products from the maintained spreadsheet-based product source into the local product store so the picker works offline. Re-import must not leave duplicate products for the same logical items. Updating the spreadsheet outside the app and shipping a new source version refreshes the local store. Personal recipes and their product links must survive recipe-catalog and product-catalog re-seeds without being wiped; if a linked product disappears from a newer product source, the app still presents the personal recipe in a usable way (see Edge Cases).

**Why this priority**: Without a local product catalog, product picking cannot work as specified.

**Independent Test**: Fresh install with a valid product source → picker shows products and categories offline → re-launch same version does not duplicate products → personal recipes remain after re-seed of recipe and product sources.

**Acceptance Scenarios**:

1. **Given** a fresh install with a valid product source, **When** the app starts, **Then** the local product store is populated without requiring network for later picking.
2. **Given** products were already seeded, **When** the user restarts with the same source version, **Then** products are not duplicated.
3. **Given** a newer product source version is shipped, **When** the app starts, **Then** the local product store updates without duplicate logical products.
4. **Given** personal recipes exist, **When** seeded recipe catalog and/or product catalog re-seed runs, **Then** personal recipes are not deleted by that re-seed.

---

### Edge Cases

- Save attempted with blank title, zero products, or zero non-blank steps: blocked with clear indication of what is missing.
- Description omitted: allowed; detail simply has no description section (or an empty optional area).
- Product search with no matches: empty state in the sheet; form unchanged.
- Product catalog empty or seed failed: picker shows recoverable empty/error; create can still be opened but cannot satisfy product requirement until products exist.
- Removing the last product or last step on the form: save remains blocked until requirements are met again.
- Very long title, description, many products or steps: screens scroll; content remains reachable.
- «Мои» selected with no personal recipes: empty state for the list, not a hard error.
- Culinary category list empty because seeded recipe catalog has no categories yet: user cannot complete category selection until categories exist; show a clear message (personal create depends on existing catalog categories).
- Delete confirmation dismissed: no deletion.
- After product-catalog update removes a product that a personal recipe still references: recipe remains listed; detail shows the remaining known products and a clear indication for any unavailable linked product rather than crashing or deleting the recipe.
- Platforms: same flows on Android and iOS.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The recipes list MUST provide an app-bar control that opens personal recipe creation.
- **FR-002**: The create/edit form MUST capture title (required), description (optional), culinary category (required, chosen from categories present in the seeded recipe catalog), an ordered list of cooking steps, and a list of products from the product reference catalog.
- **FR-003**: Save MUST be allowed only when title is non-blank, at least one product is selected, and at least one cooking step has non-blank text.
- **FR-004**: Personal recipes MUST NOT require or display nutrition (kcal/protein/fat/carbs) in this version.
- **FR-005**: Personal recipes MUST NOT support photos/media in this version.
- **FR-006**: Product selection MUST occur via a bottom sheet that supports category filtering and search with suggestions from the local product reference catalog.
- **FR-007**: Users MUST NOT be able to add free-text ingredients that are not products in the reference catalog.
- **FR-008**: Selected products on a personal recipe MUST NOT include quantity or unit fields in this version.
- **FR-009**: After save, a personal recipe MUST appear under «Все категории», under its chosen culinary category chip, and under a «Мои» chip.
- **FR-010**: The «Мои» chip MUST list only personal (user-created) recipes.
- **FR-011**: Opening a personal recipe MUST show title, description when present, culinary category, products, and numbered cooking steps.
- **FR-012**: Users MUST be able to edit personal recipes using the same field set as create, with changes persisted.
- **FR-013**: Users MUST be able to delete personal recipes after an explicit confirmation step.
- **FR-014**: Seeded catalog recipes MUST remain non-editable and non-deletable through this feature’s edit/delete affordances.
- **FR-015**: The system MUST seed the local product reference store from the project’s maintained spreadsheet product source (to be supplied as `.xlsx` and kept as the source of truth in the project).
- **FR-016**: Product seeding MUST work without network access for picking after seed completes.
- **FR-017**: Re-launch with the same product source version MUST NOT create duplicate products.
- **FR-018**: When a newer product source version is provided in the app, the local product store MUST update without duplicate logical products.
- **FR-019**: Re-seeding the seeded recipe catalog or the product reference catalog MUST NOT delete personal recipes.
- **FR-020**: Personal recipes MUST remain available offline after save.
- **FR-021**: The create, pick, edit, delete, and list/filter experiences for personal recipes MUST be available on both Android and iOS.
- **FR-022**: The feature MUST NOT include cloud sync, accounts, sharing, favorites, ratings, store/delivery product linking, or automatic nutrition calculation in this version.
- **FR-023**: Cooking steps on personal recipe detail MUST be presented as an ordered numbered sequence.
- **FR-024**: Canceling create/edit without saving MUST NOT persist a new or updated personal recipe.

### Key Entities

- **PersonalRecipe**: A user-created cookable dish (title, optional description, culinary category, ownership as personal, ordered steps, linked products); distinct from seeded catalog recipes.
- **RecipeCulinaryCategory**: A category name drawn from those already present in the seeded recipe catalog; used on the form and as a list filter chip alongside «Все категории» and «Мои».
- **МоиFilter**: List filter that shows only personal recipes.
- **Product**: An item in the local product reference catalog (stable identity, display name, product category, and other attributes supplied by the spreadsheet source).
- **ProductCategory**: Grouping used to filter products in the picker sheet.
- **PersonalRecipeProductLink**: Association between a personal recipe and a selected product (no quantity in v1).
- **PersonalRecipeStep**: One ordered cooking instruction belonging to a personal recipe.
- **ProductCatalogSourceVersion**: Identifier for the spreadsheet-derived product payload used to decide whether re-seed/update is needed.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can create a valid personal recipe (title, category, ≥1 product, ≥1 step) and see it under «Мои» within one uninterrupted create session without network.
- **SC-002**: In test runs, 100% of personal recipes that appear under a culinary category chip also appear under «Все категории» and «Мои».
- **SC-003**: Save attempts that omit title, products, or steps are blocked in 100% of test cases, with the missing requirement identifiable to the user.
- **SC-004**: With a seeded product catalog, category filter and search in the product sheet update visible matches quickly enough that the user can select a product without leaving the sheet (target: perceptible update under 1 second for typical catalog sizes).
- **SC-005**: After edit and save, detail reflects the new title/products/steps in 100% of test runs.
- **SC-006**: After confirmed delete, the recipe is absent from «Мои», «Все категории», and its culinary category in 100% of test runs; canceling delete leaves it present.
- **SC-007**: Re-launch with the same product source version does not increase product count (no duplicates); personal recipe count is unchanged by product or seeded-recipe re-seed.
- **SC-008**: The create → list («Мои») → detail → edit → delete flow is demonstrable on both Android and iOS.
- **SC-009**: Users never need nutrition values or photos to complete personal recipe create/view in v1.

## Assumptions

- The product spreadsheet will be provided later; until then, planning may define an import contract and use a small fixture source for development, but the project `.xlsx` remains the authoritative source of truth once supplied.
- At minimum the product source provides a stable identity (or enough fields to derive one), a display name, and a product category suitable for picker filters and search.
- Culinary categories for the create form are the distinct categories already available from the seeded recipe catalog (feature 004); «Мои» is an additional filter for personal recipes, not a culinary category the user types freely.
- Personal recipes appear in the same recipes list experience as the seeded catalog, distinguished by ownership for «Мои» and by edit/delete affordances.
- Delete confirmation is a simple confirm/cancel step before irreversible removal.
- Edit uses the same form capabilities as create (no separate reduced editor).
- Unsaved drafts are not retained across process death in v1 (cancel or back without save discards in-progress input).
- Guest/local-only usage; no user accounts.
- Store/delivery catalog products (e.g. shop listings) are a different dataset from this product reference catalog.
- Platforms: Android and iOS.
- Offline use after seeds/saves is in scope; live remote updates of products or personal recipes are out of scope.
