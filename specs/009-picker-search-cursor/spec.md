# Feature Specification: Picker Search Cursor

**Feature Branch**: `009-picker-search-cursor`

**Created**: 2026-03-09

**Status**: Implemented

**Input**: User description: "строка поиска на бш с продуктами ведет себя странно, поинтер перескакивает рандомно, исправь" — iOS confirmed; expect Android; check catalog search for same issue

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Stable search caret in product picker (Priority: P1)

A cook opens the recipe editor’s product picker bottom sheet and types in Search. The caret stays where they put it while the product list filters.

**Why this priority**: Broken caret makes product search unusable; this is the reported bug.

**Independent Test**: Open picker → type, mid-string edit, backspace → caret never jumps unexpectedly; list still filters.

**Acceptance Scenarios**:

1. **Given** the product picker sheet is open with focus in Search, **When** the user types several characters, **Then** the caret remains at the end of the typed text after each character.
2. **Given** Search contains text and the caret is placed in the middle, **When** the user inserts or deletes characters, **Then** the caret stays adjacent to the edit site (no jump to start/end).
3. **Given** Search is focused, **When** filtered results update (including empty ↔ non-empty), **Then** focus and caret stay in Search.

---

### User Story 2 - Dismiss keyboard without breaking search (Priority: P1)

The user can still hide the keyboard by tapping outside the field or finishing with Done, without those gestures stealing caret control while typing.

**Why this priority**: Keyboard dismiss remains useful; must not regress the caret fix.

**Independent Test**: Type in Search → tap empty chrome / Done → keyboard hides; typing itself never clears focus.

**Acceptance Scenarios**:

1. **Given** Search is focused and the keyboard is visible, **When** the user taps a non-field area intended for dismiss (or Done), **Then** the keyboard hides and Search loses focus.
2. **Given** Search is focused, **When** the user only types or moves the caret inside the field, **Then** focus is not cleared.

---

### User Story 3 - Catalog search regression check (Priority: P2)

The full-screen product catalog search remains usable with a stable caret (same shared search field pattern).

**Why this priority**: User asked to verify everywhere; catalog was not reported broken but shares the search control.

**Independent Test**: Open product catalog → same typing/mid-edit checks as US1.

**Acceptance Scenarios**:

1. **Given** the product catalog screen Search is focused, **When** the user types and edits mid-string, **Then** the caret behaves stably as in the picker.

---

### Edge Cases

- Rapid typing and backspace
- Changing category chips while Search is focused
- IME show/hide while the sheet applies bottom inset for the keyboard
- Switching between empty results and a non-empty list during one query session

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Product picker Search MUST keep caret position stable during typing and mid-string edits on iOS and Android.
- **FR-002**: Product picker Search MUST keep focus while the filtered product list updates from the current query.
- **FR-003**: Users MUST still be able to dismiss the keyboard from the picker without interacting with Search itself (tap-outside and/or Done).
- **FR-004**: Keyboard-dismiss behavior MUST NOT compete with caret placement or text selection inside Search.
- **FR-005**: Product catalog Search MUST retain the same stable caret behavior after the picker fix (no regression).
- **FR-006**: Filtering semantics (query + category) MUST remain unchanged.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: In a manual pass of 20 consecutive keystrokes in picker Search (including at least 3 mid-string edits), caret jumps are 0.
- **SC-002**: After 5 filter updates that change result emptiness, Search remains focused if the user did not dismiss the keyboard.
- **SC-003**: Tap-outside / Done still hides the keyboard in one intentional action.
- **SC-004**: Catalog Search passes the same 20-keystroke caret check with 0 jumps.

## Assumptions

- Bug is primarily interaction/focus related in the picker sheet chrome, not corrupted query text in storage.
- Platforms in scope: iOS (confirmed) and Android (expected).
- No new product data or persistence fields are required.
- Address picker and other non-product search fields are out of scope unless the same gesture pattern is clearly broken the same way during implementation.
