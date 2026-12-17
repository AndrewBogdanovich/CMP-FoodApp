# Feature Specification: Catalog Chain Availability

**Feature Branch**: `011-catalog-chain-availability`

**Created**: 2026-12-09

**Status**: Draft

**Plane**: FOODA-13

**Input**: User description: "Specify FOODA-13 (catalog-chain-availability) for the Food App. Opening the Catalog tab must land directly on the existing product reference list (search, categories, product detail). Do not show a catalog home of store cards, and do not load a separate product feed per store. For the active delivery address, each product shows availability in Евроопт and Евроопт Супер side by side. The user does not pick a store first. Changing the address refreshes those marks only; the list stays the reference catalog. With no address, the list still opens, availability is not shown as in-stock, and the user can go set an address. If availability cannot be determined, show unknown, never a false in-stock mark. A failed check keeps the products on screen and offers retry. A product in neither chain, or only one chain, still appears. Remove the catalog home and per-store product lists, and do not keep behavior that exists only for that path. Android and iOS. Out of scope: new chains, prices, cart, recipe product picker changes, and redesigning meal-plan ordering or the selected-store check. This screen does not persist a selected store."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Catalog opens on the product list (Priority: P1)

A person opens the Catalog tab and immediately sees the product reference list titled «Продукты». They can search, filter by category, open a product, and go back to the same list. They never pass through a screen of store cards, and they never open a separate product list for one chain.

**Why this priority**: The extra store step is what this feature removes. Without a direct list, chain marks have nowhere useful to live.

**Independent Test**: From any other main tab, open Catalog → the product list is the first screen → search and open a product → back returns to that list. No store-card screen appears.

**Acceptance Scenarios**:

1. **Given** the app is open on any main tab other than Catalog, **When** the person opens Catalog, **Then** the first screen is the product reference list («Продукты»), not a home of store cards.
2. **Given** the product list is open, **When** the person searches or chooses a category, **Then** the list shows the same kind of matching reference products as before this feature (or the existing empty state when nothing matches).
3. **Given** a product row is visible, **When** the person opens that product, **Then** product detail opens, and back returns to the list with the prior search and category still applied.
4. **Given** the person looks through Catalog, **When** they try to find a per-store product list or a screen whose only job is to pick Евроопт or Евроопт Супер, **Then** no such screen can be opened.

---

### User Story 2 - Chain availability for the selected address (Priority: P1)

With an active delivery address, each product on the Catalog list and on its detail shows whether it is available in Евроопт and in Евроопт Супер for that address. Both chains are named. The person does not choose a store first. A product that is in neither chain, or in only one, still stays in the list.

**Why this priority**: Availability by chain is the reason the separate store lists go away.

**Independent Test**: Set an address that the chains can be checked for → open Catalog → on a visible product, read both chain marks → open detail → the same two marks are there.

**Acceptance Scenarios**:

1. **Given** an active delivery address and a product whose chain check has finished, **When** the person looks at that row on the Catalog list, **Then** they see a mark for Евроопт and a mark for Евроопт Супер, each one of: available, unavailable, or unknown.
2. **Given** the same product is opened from Catalog, **When** detail is shown, **Then** the same two chain marks are shown for the active address.
3. **Given** a product is available in only one of the two chains, **When** the list or detail is shown, **Then** that chain is available, the other is unavailable, and the product is still listed.
4. **Given** a product is available in neither chain, **When** the list or detail is shown, **Then** both chains are unavailable and the product is still listed.
5. **Given** the Catalog list is showing a search or category, **When** availability marks appear or change, **Then** the set of products on the list does not change because of those marks.

---

### User Story 3 - Missing address, address change, and failed checks (Priority: P1)

The product list does not wait on a chain check and does not pretend a product is in stock when the app cannot say so. No address, a new address, and a failed check each have a clear outcome.

**Why this priority**: A wrong “available” mark is worse than no mark. The list must stay usable when the address or the check is missing.

**Independent Test**: Open Catalog with no address → products show and none are marked available. Set an address → marks appear. Change the address → marks follow the new address. Force a failed check → products stay and retry is offered, with no false available mark.

**Acceptance Scenarios**:

1. **Given** there is no active delivery address, **When** the person opens Catalog, **Then** the product list is shown, no product is marked available in either chain, and a visible prompt explains that an address is needed and offers the existing address flow.
2. **Given** chain availability is still being determined, **When** the person looks at the list, **Then** product rows stay visible (names remain readable) and no chain is marked available until that chain’s result is known.
3. **Given** an address is active and the person changes it, **When** they return to the Catalog list or to an open product detail, **Then** chain marks match the new address and the reference products in the current search or category stay the same.
4. **Given** the check for one or both chains fails, **When** the failure is shown, **Then** already listed products stay on screen, each failed chain is unknown rather than available, and the person can retry the check.
5. **Given** one chain’s check succeeds and the other’s fails, **When** marks are shown, **Then** the successful chain shows available or unavailable, and the failed chain shows unknown.

---

### User Story 4 - Recipe picking and meal ordering stay as they are (Priority: P2)

Someone adding products to a personal recipe, or using the meal-plan order checks, is not given a new catalog flow. The recipe picker does not gain chain marks on its rows, and this feature does not choose or remember a store for ordering.

**Why this priority**: The catalog entry change must not silently rewrite recipe editing or ordering.

**Independent Test**: Add and remove a product in the recipe picker without opening Catalog. Confirm Catalog never asks the person to pick a store and does not leave a selected store behind for this visit.

**Acceptance Scenarios**:

1. **Given** the recipe product picker is open, **When** the person selects or clears a product, **Then** that action works as it did before this feature and does not require opening Catalog.
2. **Given** a picker row is shown, **When** the person looks at the row, **Then** it does not show Евроопт or Евроопт Супер availability.
3. **Given** the person only browses Catalog, **When** they leave Catalog, **Then** the app has not stored a selected store from that visit.

---

### Edge Cases

- Catalog has no products, or search matches nothing: the existing empty state is shown. Availability is not invented for products that are not listed.
- Product detail is opened for an id that no longer exists: the existing not-found state is shown, with a way back, and no chain is marked available.
- Very long product names still leave both chain marks readable on the row and on detail (wrap or shorten the name, not the chain result).
- The person changes the address while a check is in progress: the marks that remain on screen belong to the latest address, not a mix of the old and new address.
- A chain cannot serve the address at all: that chain is unavailable for the listed products, and the other chain is judged on its own.
- The same flows on Android and iOS.
- Opening product detail from the recipe picker, if that path already exists, may show the same chain marks as Catalog detail. It must not change how a product is added to a recipe.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Opening the Catalog tab MUST show the product reference list («Продукты») as the first screen.
- **FR-002**: The Catalog tab MUST NOT show a home screen of store cards, and MUST NOT offer a separate product list for Евроопт or for Евроопт Супер.
- **FR-003**: Search, category filter, product detail, and back from detail MUST keep the behavior of the existing product reference list, including the prior search and category when returning from detail.
- **FR-004**: Chain availability MUST NOT add, remove, or replace products in the reference list. A product in neither chain, or in only one chain, MUST remain listed when it matches the current search and category.
- **FR-005**: When an active delivery address exists and a chain check has finished, each visible Catalog product row MUST show a separate mark for Евроопт and for Евроопт Супер.
- **FR-006**: Each chain mark MUST be exactly one of: available, unavailable, or unknown. The chain name MUST be visible with the mark so the person can tell the chains apart.
- **FR-007**: Product detail opened from Catalog MUST show the same two chain marks for the same address as the list.
- **FR-008**: The product list MUST be readable before chain availability has finished. A chain MUST NOT be marked available while its result is still pending.
- **FR-009**: When there is no active delivery address, the product list MUST still open, no chain mark MUST be available, and the screen MUST explain that an address is required and offer the existing address flow.
- **FR-010**: When the active delivery address changes, chain marks on the Catalog list and on an open product detail MUST update to that address without changing which reference products match the current search and category.
- **FR-011**: When a chain check fails, listed products MUST stay visible, that chain MUST be unknown rather than available, and the person MUST be able to retry.
- **FR-012**: A successful result for one chain MUST NOT be discarded because the other chain failed.
- **FR-013**: Marks shown together MUST refer to one address. After an address change, stale marks from the previous address MUST NOT remain mixed with marks for the new address.
- **FR-014**: The recipe product picker MUST NOT show chain availability on its rows, and selecting or clearing a product for a recipe MUST stay a separate action from browsing Catalog.
- **FR-015**: Browsing Catalog MUST NOT store a selected store, and this feature MUST NOT change how meal-plan ordering decides whether a store or an address is present.
- **FR-016**: Screens and behavior that exist only to present the removed store-card home or a per-store product list MUST NOT remain reachable or unused in the product.
- **FR-017**: v1 MUST NOT add chains other than Евроопт and Евроопт Супер, and MUST NOT add price, a cart, or checkout on Catalog.
- **FR-018**: People MUST NOT create, edit, or delete reference products from this feature.
- **FR-019**: The same Catalog behavior MUST hold on Android and iOS.

### Key Entities

- **Reference product**: A grocery item in the existing product catalog, with a stable identity, name, and category. This feature does not change what the product is. Chain availability is not part of the stored product the person edits.
- **Delivery address**: The person’s active delivery address. Chain availability is judged for this address. The address is chosen in the existing address flow, not on the product list.
- **Retail chain**: Евроопт or Евроопт Супер. Both are always the pair this screen reports. The person does not pick one before seeing products.
- **Chain availability**: For one reference product, one chain, and one delivery address: available, unavailable, or unknown. Unknown covers “not checked yet”, “check failed”, and “cannot be determined”. Unknown is never displayed as available.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: From any other main tab, a person reaches the product list in one Catalog tab action, with zero store-card or store-list screens in between, in 100% of trials.
- **SC-002**: With an address and a finished check, a reviewer can read both chain names and a mark (available, unavailable, or unknown) on a sampled Catalog row and on that product’s detail, in 100% of the sample.
- **SC-003**: After an address change, every product that matched the current search and category before the change still matches afterward, and every chain mark that is still visible agrees with the new address (no mixed old and new marks) in a before/after check.
- **SC-004**: With no address, or while a check has failed, 0% of sampled products are marked available, the product names stay on screen, and a retry or an address prompt is visible as required by the case.
- **SC-005**: A reviewer finds 0 reachable paths to a per-store product list or a catalog home of store cards.
- **SC-006**: A person can add and remove a reference product in the recipe picker without opening Catalog, and the picker rows show 0 chain availability marks.

## Assumptions

- The product list is the existing reference catalog already used from Catalog → «Продукты» («Справочник для рецептов»): search, categories, rows, and product detail stay, and this feature adds chain marks and removes the store step in front of that list.
- “Available” means the chain offers that reference product for the active delivery address. How the offer is decided is a planning concern. If it cannot be decided, the mark is unknown, never available.
- Availability is informational. v1 does not filter, sort, or search by chain.
- The two chains are Евроопт and Евроопт Супер only, the same pair the store cards name today.
- No address uses the address the app already treats as active. Setting an address stays on the existing address flow. This feature does not add a new address form.
- Product detail opened from the recipe picker may show the same chain marks, because it is the same product screen. Picker rows and the select/clear action do not change.
- Meal-plan ordering and its store and address checks stay as they are. Catalog used to be a place that remembered a chosen store; after this feature it does not. Giving ordering a new way to choose a store is out of scope.
- Spec 007 left store availability out of product detail. This feature adds chain availability there and on the Catalog list. It still does not add price or store web links.
- Empty catalog, empty search, and missing product detail keep their current messages.
- Removing the store-card home and the per-store lists includes not leaving that flow in the product unused. FOODA-12 fixed opening «Продукты» from that home on iOS; this feature replaces that home, so that extra tap is no longer the way in.
