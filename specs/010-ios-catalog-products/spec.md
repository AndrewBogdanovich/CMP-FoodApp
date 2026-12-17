# Feature Specification: Open Catalog Products on iOS

**Feature Branch**: `010-ios-catalog-products`

**Created**: 2026-12-09

**Status**: Draft

**Plane**: FOODA-12

**Input**: User description: "Specify FOODA-12 (ios-catalog-products) for the Food App. On iOS, opening the product catalog from Catalog → «Продукты» («Справочник для рецептов») must show the existing product list and leave it on screen. Back returns to the Catalog home. An empty list still opens the screen and shows the empty state. v1 does not change store cards, store catalogs, product detail, the recipe product picker, product data, or Android unless that same entry fails there. No new persistence. Success is: on iOS, the products screen is visible after the tap and can be opened again after leaving and returning to Catalog."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Open the product list from Catalog on iOS (Priority: P1)

A person using the iOS app opens the Catalog tab and taps the «Продукты» card («Справочник для рецептов»). The existing product list opens and stays on screen, with the title «Продукты» and a way back. The app does not stay on the Catalog home, and it does not crash.

**Why this priority**: This is the reported break. Without it, the recipe product catalog cannot be opened from Catalog on iOS.

**Independent Test**: On iOS, open Catalog, tap «Продукты» once, and confirm the product list is visible and remains visible.

**Acceptance Scenarios**:

1. **Given** the person is on the Catalog home on iOS, **When** they tap the «Продукты» card, **Then** the product list screen is shown and stays visible.
2. **Given** the product list has opened from that card, **When** the person looks at the screen, **Then** they see the existing recipe product catalog (title «Продукты»), not a store catalog and not a new kind of list.
3. **Given** the person taps «Продукты» on iOS, **When** the list cannot be shown for any reason, **Then** the app does not crash; a successful outcome is the list itself staying on screen.

---

### User Story 2 - Return to Catalog and open the list again (Priority: P2)

After the product list is open, the person goes back to the Catalog home. They can open «Продукты» again. They can also leave the Catalog tab, come back to Catalog, and open «Продукты» again.

**Why this priority**: A one-time open that cannot be repeated, or a back action that traps the person, does not restore the catalog entry.

**Independent Test**: On iOS, open «Продукты», go back, open it again, switch away from Catalog, return, and open it once more. Each open shows the product list.

**Acceptance Scenarios**:

1. **Given** the product list is open from Catalog on iOS, **When** the person goes back, **Then** they return to the Catalog home.
2. **Given** they have returned to the Catalog home, **When** they tap «Продукты» again, **Then** the product list opens and stays visible.
3. **Given** they leave the Catalog tab and later return to Catalog, **When** they tap «Продукты», **Then** the product list opens and stays visible.

---

### Edge Cases

- The product list body is empty, still loading, or shows «Ничего не найдено»: the products screen itself still opens and stays visible, including its title and a way back. The tap does not leave the person on the Catalog home.
- The person taps a store card on the same Catalog home: that store still opens as it does today. This feature does not change store cards or store catalogs.
- The person opens a product from a recipe, or uses the recipe product picker: those paths stay as they are today.
- Android: Catalog → «Продукты» continues to open the same product list. This feature does not require a separate Android-only change unless that same entry fails there too.
- Repeating the tap after a successful open, including after leaving and returning to Catalog, still opens the list. The entry does not work only the first time.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: On iOS, tapping «Продукты» («Справочник для рецептов») on the Catalog home MUST open the product list and leave that screen visible.
- **FR-002**: The opened screen MUST be the existing recipe product catalog already titled «Продукты», not a store catalog and not a newly designed list.
- **FR-003**: The opened screen MUST offer a way back to the Catalog home, and that back action MUST return the person to the Catalog home.
- **FR-004**: After returning to the Catalog home, tapping «Продукты» again MUST open the product list and leave it visible.
- **FR-005**: After the person leaves the Catalog tab and comes back, tapping «Продукты» MUST open the product list and leave it visible.
- **FR-006**: When the list body is empty, still loading, or shows no matches, the products screen MUST still open and stay visible, including the title «Продукты» and a way back.
- **FR-007**: Tapping «Продукты» on iOS MUST NOT crash the app and MUST NOT leave the person on the Catalog home without the product list appearing.
- **FR-008**: Store cards on the Catalog home MUST keep their current behavior. This feature MUST NOT change store catalogs, product detail, the recipe product picker, or the product data those screens already show.
- **FR-009**: On Android, tapping «Продукты» on the Catalog home MUST continue to open the same product list.
- **FR-010**: This feature MUST NOT add new information that has to survive an app restart.

### Key Entities

- **Catalog home**: The Catalog tab landing screen. It shows the «Продукты» card («Справочник для рецептов») and the store cards.
- **Product list**: The existing offline recipe product catalog, titled «Продукты», reached from that card. It is not a retail store catalog.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On iOS, 3 out of 3 taps on «Продукты» from the Catalog home show the product list and leave it visible. The sample includes one tap after going back, and one tap after leaving the Catalog tab and returning.
- **SC-002**: From the opened product list, one back action returns to the Catalog home in each of those 3 cases.
- **SC-003**: When the list body is empty or shows «Ничего не найдено», the products screen (title «Продукты» and a way back) is still visible after the tap, rather than the Catalog home remaining on screen.
- **SC-004**: On iOS, tapping one store card on the Catalog home still opens that store, and on Android, tapping «Продукты» still opens the product list.

## Assumptions

- The defect is reported on iOS only. Android already opens this list from the same card. If a check shows Android fails the same way, the same outcome applies there too; otherwise Android is a non-regression check only.
- The report says the screen does not open. It does not say whether the tap is ignored, the list appears and immediately closes, or the app crashes. The required outcome is the same in every case: the product list is visible and stays visible, and the app does not crash.
- The destination is the product catalog the app already has for this card. This feature does not add search, filters, fields, or a new empty-state design.
- Visible labels stay «Каталог», «Продукты», and «Справочник для рецептов».
- Store cards, store catalogs, product detail, and the recipe product picker are out of scope except as non-regression checks.
- No new data is stored. Verification is on a current iOS build of the Food App (simulator or device).
