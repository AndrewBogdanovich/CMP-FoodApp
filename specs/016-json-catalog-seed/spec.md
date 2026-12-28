# Feature Specification: Product Catalog JSON Seed

**Feature Branch**: `016-json-catalog-seed`

**Created**: 2026-12-28

**Status**: Draft

**GitHub**: #16

**Input**: User description: "Remove the hardcoded product-catalog string. The catalog is updated from the spreadsheet, so keep that catalog JSON in a .json file, update that file, and have the seed class read it. Source of truth stays products.xlsx. Catalog version, upsert, removal of missing products, the offline catalog on Android and iOS, and the current catalog screens stay the same. Recipe seed, product schema, network, and catalog UI are out of scope. If the JSON is missing or unreadable, seed failure stays the same as today."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Catalog update writes a JSON file (Priority: P1)

A person who maintains the product catalog updates the spreadsheet and publishes the catalog for the app. The published catalog is a JSON file of products and a catalog version. The update no longer stores the whole product list as text inside application source. If the products did not change, the published file and its version stay as they were.

**Why this priority**: The current catalog is a multi-megabyte string inside source. Updates rewrite that source, and the catalog is hard to inspect. The JSON file is the new published catalog.

**Independent Test**: Publish from the current spreadsheet and confirm a JSON catalog file exists with the version and the product rows. Publish again with the same products and confirm the file and version do not change. Change one product, publish, and confirm the file and version update.

**Acceptance Scenarios**:

1. **Given** the maintained product spreadsheet, **When** the catalog is published for the app, **Then** the app catalog is a JSON file that holds the catalog version and the product list from that spreadsheet.
2. **Given** a published JSON catalog whose products already match the spreadsheet, **When** the catalog is published again, **Then** the file contents and the catalog version stay the same.
3. **Given** a published JSON catalog, **When** the spreadsheet products change and the catalog is published, **Then** the JSON file holds the new products and a new catalog version.
4. **Given** a published catalog, **When** a person opens the published catalog, **Then** they can read it as a JSON file and do not need to edit a source listing of every product.

---

### User Story 2 - The app fills the local catalog from that JSON file (Priority: P1)

After install, or after a newer catalog ships, the person opens the app. The app reads the shipped JSON catalog and fills the local product catalog. Catalog screens, search, product detail, and the recipe product picker then show those products offline, the same way they do today. A later launch with the same catalog version does not duplicate products.

**Why this priority**: The person using the app must still get the same offline catalog. Changing how the catalog is stored must not change what they see.

**Independent Test**: Fresh install, open the product catalog offline, and confirm products from the JSON file appear. Restart with the same version and confirm products are not duplicated. Ship a newer JSON version, launch, and confirm the local catalog matches the new file.

**Acceptance Scenarios**:

1. **Given** a fresh install with a valid JSON catalog, **When** the app finishes catalog setup, **Then** the local product catalog contains the products from that file and works offline afterward.
2. **Given** the local catalog was already filled from a catalog version, **When** the person restarts with the same version, **Then** products are not duplicated and the JSON file is not applied again.
3. **Given** a newer catalog version is shipped, **When** the app starts, **Then** the local catalog matches the new JSON file: existing products update, new products appear, and products missing from the file are removed.
4. **Given** the same JSON catalog, **When** the flows run on Android and on iOS, **Then** the local catalog and the catalog screens match.

---

### User Story 3 - Catalog screens stay the same for the person using the app (Priority: P2)

The person browses categories, searches, opens a product, and picks a product for a recipe exactly as before. This feature changes only how the catalog is published and loaded. It does not add screens, change product fields, or change recipe seed loading.

**Why this priority**: The value of the change is a maintainable catalog file. The person using the app should not have to learn a new catalog.

**Independent Test**: After a successful load from the JSON file, open Catalog, search, open a product, and open the recipe product picker. Confirm the same products and the same screens as before this feature.

**Acceptance Scenarios**:

1. **Given** the local catalog was filled from the JSON file, **When** the person opens Catalog, searches, or opens a product, **Then** the screens and product fields match the catalog behavior already shipped.
2. **Given** the recipe editor product picker, **When** the person browses or searches products, **Then** results still come from the local product catalog.
3. **Given** this feature is shipped, **When** recipes are loaded, **Then** recipe catalog loading is unchanged.

---

### Edge Cases

- The JSON catalog file is missing, empty, or unreadable: catalog setup fails with the same catalog-load failure the app already shows. The person is not left with a silent empty success.
- The spreadsheet has no products to publish: publishing stops and does not replace a good JSON catalog with an empty one.
- A product disappears from the new JSON catalog: it is removed from the local catalog under the same rules as today. Recipe ingredients that pointed at it keep the existing unavailable-product behavior.
- Optional product fields that are blank stay blank. The JSON file does not invent brand, nutrition, pack, price, or image values.
- Publishing does not read the JSON catalog back into the spreadsheet. The spreadsheet remains the source of truth.
- The recipe catalog stays in its current form. This feature does not move recipes to a JSON file.
- The same flows on Android and iOS.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Publishing the app catalog MUST write a JSON file that contains the catalog version and the product list taken from the maintained product spreadsheet.
- **FR-002**: The published catalog MUST NOT store the full product list as text inside application source.
- **FR-003**: The spreadsheet MUST remain the source of truth. Publishing MUST NOT treat the JSON file as the place where products are authored.
- **FR-004**: If the spreadsheet products match the already published JSON catalog, publishing MUST leave the file and the catalog version unchanged.
- **FR-005**: If the spreadsheet products differ, publishing MUST replace the JSON file and MUST assign a new catalog version.
- **FR-006**: The app MUST fill the local product catalog by reading the shipped JSON file.
- **FR-007**: On a fresh install with a valid JSON catalog, the local product catalog MUST contain the products from that file and MUST work offline afterward.
- **FR-008**: A later launch with the same catalog version MUST NOT duplicate products and MUST NOT apply the JSON file again.
- **FR-009**: A newer shipped catalog version MUST refresh the local catalog from the JSON file: update kept products, add new products, and remove products that are no longer in the file, using the same identity rules as today.
- **FR-010**: Catalog screens, search, product detail, and the recipe product picker MUST keep the same product fields and the same behavior after the catalog is loaded.
- **FR-011**: If the JSON file is missing, empty, or unreadable, catalog setup MUST fail with the same catalog-load failure the app already uses.
- **FR-012**: If the spreadsheet yields no products, publishing MUST stop and MUST NOT replace a previously published JSON catalog with an empty catalog.
- **FR-013**: v1 MUST NOT change recipe catalog loading, the product field set, catalog screen layout, search rules, or network catalog lookup.
- **FR-014**: The same publish-and-load behavior MUST hold on Android and on iOS.

### Key Entities

- **Product spreadsheet**: The maintained source of product rows. Publishing reads it. The app does not open it.
- **JSON catalog file**: The published app catalog. It holds the catalog version and the product list the app loads.
- **Catalog version**: The marker that tells the app whether the local catalog already matches the shipped JSON file.
- **Local product catalog**: The on-device product list the screens already read after catalog setup.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After publishing the current spreadsheet, 1 JSON catalog file holds the catalog version and every published product, and 0 copies of that full product list remain inside application source.
- **SC-002**: Publishing the same products a second time leaves the JSON file and the catalog version unchanged in 10 of 10 trials. Publishing after a product change updates both in 10 of 10 trials.
- **SC-003**: On a fresh install, the offline product catalog shows products from the JSON file in 10 of 10 trials on Android and 10 of 10 trials on iOS.
- **SC-004**: Restarting with the same catalog version leaves the product count unchanged in 10 of 10 trials. Shipping a newer version makes the local catalog match the new JSON file in 10 of 10 trials, including removal of products that left the file.
- **SC-005**: With a missing or unreadable JSON catalog, catalog setup fails in 10 of 10 trials and the person sees the existing catalog-load failure.
- **SC-006**: A reviewer finds 0 catalog-screen, search, product-detail, recipe-picker, or recipe-seed changes introduced by this feature.

## Assumptions

- The product spreadsheet, the current product fields, and the current local-catalog refresh rules already exist. This feature changes how the catalog is published and read, not which products belong in it.
- The person who publishes the catalog already has the spreadsheet and the existing publish command. This feature does not add an in-app spreadsheet importer.
- “Same catalog-load failure” means the failure the app already shows when product catalog setup cannot finish.
- Recipe catalog loading stays as it is, even though it currently uses a similar published-source pattern.
- Catalog screens already work offline after a successful load. This feature keeps that.
