# Feature Specification: Active Delivery Address Check

**Feature Branch**: `015-store-address-checks`

**Created**: 2026-12-17

**Status**: Draft

**GitHub**: #3

**Input**: User description: "Specify GitHub issue #3. Any screen on Android and iOS must be able to ask whether a delivery address is filled. An empty answer means it is not. A present answer is the active delivery address, shown with the same one-line address the address screens already show, so the screen does not look it up again. A fresh install answers empty. Changing or clearing the active address is visible without restarting the app, and the answer survives a restart. The check does not re-validate city, street, or house, does not change how addresses are saved, and does not use the network. Store selection does not exist in the app yet. Remembering a selected store and the way a person chooses Евроопт or Евроопт Супер are a separate backlog issue, not this feature. Out of scope: that store issue, the «Заказать продукты» button, the dish product list, empty-state copy, tab switches, assortment search, cart, checkout, and any change to the address list or address save rules."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - The app knows the active delivery address (Priority: P1)

A person who has chosen a delivery address can have any screen learn that address. A person who has not chosen one gets an empty answer. The words are the same one-line address the address screens already show.

**Why this priority**: Later screens need to know whether delivery details are ready. The address itself already exists. This feature only makes that fact available as its own question.

**Independent Test**: On a fresh install, ask the question and get an empty answer. Save an address in the existing address flow, ask again, and get that address line.

**Acceptance Scenarios**:

1. **Given** a fresh install with no delivery address, **When** a screen asks whether an address is filled, **Then** the answer is empty.
2. **Given** the person has an active delivery address, **When** a screen asks the question, **Then** the answer is that address, and the line shown is the same line the address list already shows for it.
3. **Given** the same address, **When** the person asks from another screen, **Then** that screen receives the same address and does not need a second lookup to show the line.

---

### User Story 2 - The answer follows the address the person already chose (Priority: P1)

Changing the active address, or clearing it, updates a screen that is already asking, without closing the app. After a restart the answer is still the active address. The check does not wait on a network connection, and it does not inspect city, street, or house again.

**Why this priority**: A stale address on a screen that stayed open is the same failure as having no answer at all.

**Independent Test**: With a screen showing the current answer, make a different address active, then clear it. Confirm the screen updates both times without a restart. Close the app after setting an address and confirm the answer is still that address. Repeat one ask with the network off.

**Acceptance Scenarios**:

1. **Given** a screen is showing the current address answer, **When** the person makes a different address active, **Then** that screen shows the new address without restarting the app.
2. **Given** a screen is showing an address, **When** the person clears the active address through the existing address flow, **Then** the answer becomes empty without restarting the app.
3. **Given** an address is active, **When** the person closes the app and opens it again, **Then** the answer is still that address.
4. **Given** the device has no network connection, **When** a screen asks the question, **Then** it still receives the current answer and does not wait on the network.
5. **Given** the same flows, **When** they run on Android and on iOS, **Then** the answers match.

---

### Edge Cases

- Saving or editing an address does not create a selected store. This feature does not remember Евроопт or Евроопт Супер and does not add a way to choose one.
- Opening the Catalog product list, searching it, or reading chain availability does not change the address answer.
- Switching the bottom tabs «Рецепты», «Каталог», «Адрес», and «Настройки» does not clear the active address.
- Leaving a screen and opening it again asks again and gets the current answer. The screen does not keep a private copy that can disagree.
- The question does not inspect city, street, or house again. If the app already treats an address as active, the answer is that address.
- Looking at a screen does not change the active address. Only the existing address flow does.
- The «Заказать продукты» button, the dish product list, empty-state copy, and tab switching stay in issue #2.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: A screen MUST be able to ask which delivery address is active.
- **FR-002**: An empty answer MUST mean no address is active. A present answer MUST be the active delivery address, so the screen does not need a second lookup to show it.
- **FR-003**: On a fresh install, the answer MUST be empty.
- **FR-004**: The line a screen shows MUST be the same one-line address the address screens already show.
- **FR-005**: The question MUST NOT re-check city, street, or house, and MUST NOT change how an address is saved, edited, listed, or made active.
- **FR-006**: After the active address changes or is cleared, a screen that is already asking MUST show the new address, or empty if none remains, without an app restart.
- **FR-007**: The answer MUST still match the active address after the app is closed and opened again.
- **FR-008**: Every screen that needs the answer MUST be able to ask. The on-screen layout MUST NOT ask. Asking once MUST return the current answer.
- **FR-009**: A screen MUST NOT keep its own copy of the address that can disagree with the current answer after a change or after opening the screen again.
- **FR-010**: Asking MUST NOT contact the network and MUST NOT wait on a connection.
- **FR-011**: v1 MUST NOT remember a selected store, MUST NOT add a way to choose Евроопт or Евроопт Супер, and MUST NOT treat browsing Catalog as choosing a store. That work is the separate backlog issue.
- **FR-012**: v1 MUST NOT add the «Заказать продукты» button, the dish product list, the empty-state copy for a missing address, tab switching, assortment search, a cart, or checkout.
- **FR-013**: The same answer MUST hold on Android and on iOS.

### Key Entities

- **Active delivery address**: The delivery address the app already treats as the current one, including the one-line form the address screens show. This feature does not define a new address. There is no selected-store entity in this feature.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On a fresh install, the answer is empty in 10 of 10 trials on Android and 10 of 10 trials on iOS.
- **SC-002**: The answer matches the active address, including empty, in 10 of 10 trials. The line matches the address list’s line for that address in each of those trials.
- **SC-003**: A screen that is already asking shows the new address, or empty, without an app restart, in 10 of 10 change-or-clear trials. After a full restart the answer still matches, in 10 of 10 trials.
- **SC-004**: In 10 of 10 trials with the network unavailable, the question still returns the current answer and the person is not left waiting on a connection.
- **SC-005**: A reviewer finds 0 new ways to choose a store, 0 remembered selected stores, and 0 changes to address save rules introduced by this feature.

## Assumptions

- The active address and its one-line form already exist. This feature observes them. It does not add an address form.
- Remembering a selected store, and deciding how a person chooses Евроопт or Евроопт Супер, are a separate backlog issue. This spec does not answer that question.
- Issue #2 consumes the address answer and is not built here. Its button, list, empty-state copy, and tab changes stay out of this spec. It also needs the store issue, which is not part of this feature.
- Shipped catalog behavior stays in force: the Catalog tab opens on the product list, and browsing that list does not remember a store.
- “The same session” means the person does not fully close and reopen the app. Restart means they do.
