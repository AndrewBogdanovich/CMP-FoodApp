# Feature Specification: Catalog Category Browse

**Feature Branch**: `012-catalog-category-browse`

**Created**: 2026-12-09

**Status**: Draft

**Plane**: FOODA-14

**Input**: User description: "Specify catalog-category-browse for Food App, Plane FOODA-14, directory specs/012-catalog-category-browse. The Catalog tab opens on a card for every existing product category, showing the category name and no new artwork. Below the cards, each category is a section: the name, an action «Все», and one horizontal row of the first 10 products in the current category order. A card and «Все» open the same grid of every product in that category. A product in the row or the grid opens the existing product detail, and back returns to the opener. The catalog root and the category grid both have search. A non-empty root query replaces the browse layout with a grid of matches from all categories; clearing it restores the cards and rows. Grid search filters only that category. Empty results say «Ничего не найдено». Keep chain marks, the address prompt, and the Address-tab switch on preview rows, grid items, and detail. No address still allows browse and search and never shows a chain as available. Android and iOS. Do not add categories, category photos, prices, a cart, a store feed, a selected store, or marks on the recipe picker."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Catalog opens on categories (Priority: P1)

A person opens the Catalog tab and sees the product catalog by category, titled «Продукты». Every category that contains products is a card with that category’s name. Below the cards, the same categories appear again as sections. Each section shows the category name, an action «Все», and one horizontal row of up to the first 10 products in that category. The person does not start from one long list of every product, and does not pick a category from a row of chips.

**Why this priority**: This is the new front door of Catalog. Without it, the grid and search have no place to start.

**Independent Test**: From any other main tab, open Catalog → category cards are the first content → each card has a matching section below with «Все» and at most 10 products. No chip row is the way in.

**Acceptance Scenarios**:

1. **Given** the catalog has products in more than one category, **When** the person opens Catalog, **Then** the first screen is «Продукты» and shows one card per category that contains products, using the category name and no new category picture.
2. **Given** the category cards are visible, **When** the person looks below them, **Then** each of those categories appears once more as a section, in the same category order, with the name, «Все», and one horizontal row.
3. **Given** a category contains more than 10 products, **When** its preview row is shown, **Then** the row contains 10 products, in the catalog’s existing order for that category, and further products in that category are not on the row.
4. **Given** a category contains 10 or fewer products, **When** its section is shown, **Then** the row contains all of those products and «Все» is still shown.
5. **Given** a category contains no products, **When** Catalog is shown, **Then** that category has no card and no section.
6. **Given** the person looks at the catalog root, **When** they try to browse every product as one vertical list filtered by category chips, **Then** that layout is not the Catalog entry.

---

### User Story 2 - Category grid and product detail (Priority: P1)

From a category card or from «Все», the person opens one grid of every product in that category. Opening a product from the preview row or from the grid shows the existing product detail. Back returns to the screen that opened it.

**Why this priority**: Cards and «Все» are only useful if they reach the whole category and then the product.

**Independent Test**: Open a category from its card and from «Все» → both grids list the same products → open a product from the row and from the grid → back lands on the screen that opened the detail.

**Acceptance Scenarios**:

1. **Given** a category card is visible, **When** the person opens it, **Then** a grid shows every product in that category, in the same order as the preview, and the screen is titled with the category name.
2. **Given** the same category’s «Все» action, **When** the person uses it, **Then** the grid is the same set of products as opening the card.
3. **Given** a product is on a preview row, **When** the person opens it, **Then** the existing product detail opens, and back returns to the catalog root.
4. **Given** a product is on the category grid, **When** the person opens it, **Then** the existing product detail opens, and back returns to that grid.
5. **Given** the person is on a category grid, **When** they go back, **Then** they return to the catalog root.
6. **Given** product detail is opened for a product that no longer exists, **When** the screen is shown, **Then** the existing not-found state is shown, no chain is marked available, and the person can go back.

---

### User Story 3 - Search on the catalog and in a category (Priority: P1)

The catalog root and the category grid both have search. Search matches the product name, ignoring letter case. On the root, a non-empty query replaces the cards and sections with a grid of matches from all categories. Clearing it brings the cards and sections back. On a category grid, search narrows that category only.

**Why this priority**: Category browse is the default, and search is how the person jumps to a product without opening every card.

**Independent Test**: On the root, type a name that exists in two categories → only matching products appear, from both categories → clear the query → cards and sections return. On a category grid, type a name from another category → it does not appear.

**Acceptance Scenarios**:

1. **Given** the catalog root has an empty search, **When** the person looks at the screen, **Then** the search field is visible together with the category cards and sections.
2. **Given** the person types a query that matches product names in more than one category, **When** the root search is applied, **Then** the cards and sections are replaced by a grid of those products only, and products from every matching category can appear.
3. **Given** a root search is showing results, **When** the person clears the query, **Then** the category cards and preview sections return.
4. **Given** a root search result is open, **When** the person opens a product and goes back, **Then** the same query and its result grid are still there.
5. **Given** a category grid is open, **When** the person searches, **Then** only products in that category whose names match are shown, and a match that exists only in another category is absent.
6. **Given** a category search is showing results, **When** the person opens a product and goes back, **Then** the same category query and its results are still there.
7. **Given** a query matches nothing, **When** either search is shown, **Then** the screen says «Ничего не найдено».
8. **Given** chain marks appear or change during a search, **When** the person looks at the results, **Then** the set of matching products does not change because of those marks.

---

### User Story 4 - Chain marks and other flows stay (Priority: P2)

Preview products, grid products, and product detail still show Евроопт and Евроопт Супер for the active delivery address. No address, a pending check, and a failed check never look like “available”. The recipe picker does not gain chain marks, and browsing Catalog does not remember a store.

**Why this priority**: The new layout must not drop the availability the catalog just gained, and must not spill into recipes or ordering.

**Independent Test**: With an address, read both chain marks on a preview product, on its grid cell, and on its detail. With no address, browse and search still work and no chain says available. Open the recipe picker and confirm its rows have no chain marks.

**Acceptance Scenarios**:

1. **Given** an active delivery address and a finished check, **When** the person looks at a visible preview product, a visible grid product, or that product’s detail, **Then** Евроопт and Евроопт Супер each show one mark: available, unavailable, or unknown.
2. **Given** there is no active delivery address, **When** the person browses categories, searches, or opens detail, **Then** those screens still open, no chain is marked available, and a visible prompt explains that an address is needed and offers the existing address flow.
3. **Given** a chain check has not finished, **When** the person looks at a visible product, **Then** the product stays recognizable and that chain is not marked available.
4. **Given** a chain check fails, **When** the failure is shown, **Then** the products stay, the failed chain is unknown rather than available, the other chain keeps its own result, and the person can retry.
5. **Given** the person changes the active address, **When** they return to a preview, a grid, or an open detail, **Then** marks follow the new address and the categories and products on screen stay the same.
6. **Given** the recipe product picker is open, **When** the person looks at a row or selects a product, **Then** the row shows no chain mark and the picker does not require Catalog.
7. **Given** the person only browses Catalog, **When** they leave it, **Then** the app has not stored a selected store from that visit.

---

### Edge Cases

- The catalog fails to load: the existing error and retry are shown. Categories are not invented.
- A category name is very long: the name stays readable on the card and on the section, and «Все» stays usable.
- The catalog has many categories: every category that contains products can be reached by scrolling. The feature does not drop categories to fit the screen. The cap of 10 applies only to each preview row.
- A preview row has fewer than 10 products: the row shows those products and does not invent extra ones.
- The person changes the address while a check is in progress: marks that remain on screen belong to the latest address, not a mix of the old and new address.
- A chain cannot serve the address: that chain is unavailable, and the other chain is judged on its own.
- The same flows on Android and iOS, including opening a category grid and returning to the catalog root and to product detail.
- Opening product detail from the recipe picker, if that path already exists, may show the same chain marks as Catalog detail. It must not change how a product is added to a recipe.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Opening the Catalog tab MUST show «Продукты» as the first screen, with one card for every category that contains at least one reference product.
- **FR-002**: A category card MUST show the category name and MUST NOT require a new category picture.
- **FR-003**: Below the cards, the catalog root MUST show the same categories again, in the same order, each as a section with the category name, an action labeled «Все», and one horizontal row.
- **FR-004**: A preview row MUST contain at most the first 10 products of that category in the catalog’s existing order. When the category has fewer than 10, the row MUST contain all of them. «Все» MUST be shown in either case.
- **FR-005**: A category with no products MUST NOT appear as a card or as a section.
- **FR-006**: The catalog root MUST NOT be a single vertical list of every product, and MUST NOT use a chip row as the way to choose a category.
- **FR-007**: Opening a category card and using that category’s «Все» MUST open the same grid of every product in that category, in the same order as the preview, titled with the category name.
- **FR-008**: Opening a product from a preview row, from a category grid, or from root search results MUST open the existing product detail. Back from detail MUST return to the screen that opened it, including that screen’s search text.
- **FR-009**: Back from a category grid MUST return to the catalog root. The catalog root MUST have no back control of its own.
- **FR-010**: The catalog root and the category grid MUST each have search. Search MUST match the product name, ignoring letter case.
- **FR-011**: A non-empty search on the catalog root MUST replace the cards and sections with a grid of matching products from all categories. Clearing that search MUST restore the cards and sections.
- **FR-012**: Search on a category grid MUST show only matching products from that category.
- **FR-013**: When a search matches nothing, the screen MUST say «Ничего не найдено».
- **FR-014**: Chain availability MUST NOT add, remove, or replace products in a preview, a grid, or a search result.
- **FR-015**: When an active delivery address exists and a chain check has finished, each visible preview product, grid product, and the open product detail MUST show a separate mark for Евроопт and for Евроопт Супер. Each mark MUST be exactly one of: available, unavailable, or unknown.
- **FR-016**: With no active delivery address, category browse, category grids, search, and product detail MUST still open, no chain MUST be marked available, and the screen MUST explain that an address is required and offer the existing address flow.
- **FR-017**: A chain MUST NOT be marked available while its result is pending. A failed chain MUST be unknown rather than available, the person MUST be able to retry, and the other chain’s result MUST remain.
- **FR-018**: When the active delivery address changes, marks MUST follow the new address without changing which categories or products are shown, and marks from the previous address MUST NOT remain mixed with the new ones.
- **FR-019**: The recipe product picker MUST NOT show chain availability on its rows. Browsing Catalog MUST NOT store a selected store, and this feature MUST NOT change how meal-plan ordering decides whether a store or an address is present.
- **FR-020**: v1 MUST NOT add categories, category pictures, chains other than Евроопт and Евроопт Супер, price, a cart, or a separate per-store product list.
- **FR-021**: People MUST NOT create, edit, or delete reference products or categories from this feature.
- **FR-022**: The same Catalog behavior MUST hold on Android and iOS.

### Key Entities

- **Category**: A name already used by one or more reference products. This feature does not create categories. A category with no products is not shown. The card, the section, and the grid are three views of the same category.
- **Reference product**: A grocery item in the existing catalog, with a stable identity, a name, a category, and a picture when the catalog already has one. Preview, grid, and search show that product. They do not change what the product is.
- **Category preview**: The first 10 reference products of one category, in the catalog’s existing order, or all of them when there are fewer than 10.
- **Delivery address**: The person’s active delivery address. Chain availability is judged for this address. The address is chosen in the existing address flow.
- **Retail chain**: Евроопт or Евроопт Супер. Both are reported together. The person does not pick one before seeing products.
- **Chain availability**: For one reference product, one chain, and one delivery address: available, unavailable, or unknown. Unknown covers “not checked yet”, “check failed”, and “cannot be determined”. Unknown is never displayed as available.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: From any other main tab, a person sees category cards on the first Catalog screen in one tab action, in 100% of trials, with no chip-filtered list of every product in between.
- **SC-002**: For every category that contains products, a reviewer finds exactly one card and exactly one section, the section’s row has at most 10 products, and «Все» opens a grid whose products are exactly that category’s products.
- **SC-003**: Opening a product from a preview row, a category grid, or root search results, then going back, returns to that same screen with the same search text in 100% of trials.
- **SC-004**: A root query shows only products whose names contain that query, from any category. The same query on a category grid shows only matches inside that category. An empty root query restores the cards and sections.
- **SC-005**: With no address, or while a check is pending or failed, 0% of sampled products are marked available, and an address prompt or a retry is visible as required by the case.
- **SC-006**: A person can add and remove a reference product in the recipe picker without opening Catalog, the picker rows show 0 chain availability marks, and a Catalog visit leaves 0 stored selected stores.

## Assumptions

- The shopper is the same person who already uses Catalog to look up reference products for cooking. No new account or role is introduced.
- Category names, product names, product order inside a category, and category order are the ones the catalog already has. This feature does not sort categories or products in a new way.
- “First 10” means the first 10 in that existing category order, not the 10 most popular or the 10 newest.
- Search matches the product name only, ignoring letter case, which is how catalog search already matches. It does not match the category name alone, and it does not filter by chain.
- A category card is identified by its name. v1 does not add category artwork.
- The catalog root keeps the title «Продукты». A category grid is titled with the category name. Root search keeps the root title and keeps the search field on screen while results replace the cards and sections.
- A product the person can see is recognizable by its name and, when the catalog already has a picture, by that picture. The category name does not need to be repeated on every product in a section that is already labeled.
- Chain availability stays informational. It uses the same available / unavailable / unknown outcomes, the same two chains, and the same address prompt as the current catalog. How an offer is decided is unchanged and is not redesigned here.
- No address uses the address the app already treats as active. Setting an address stays on the existing address flow. Choosing that flow leaves Catalog for the existing address area.
- Empty search, a missing product, and a catalog load failure keep their current messages: «Ничего не найдено», the existing not-found detail, and the existing load error with retry.
- Product detail opened from the recipe picker may keep the chain marks it already shows. Picker rows and the select or clear action do not change.
- Meal-plan ordering and its store and address checks stay as they are.
- The flat product list with category chips is replaced by this browse layout. Behavior that exists only to present that flat list as the Catalog entry does not remain the way in.
