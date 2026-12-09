# Research: Picker Search Cursor

## Decision 1: Root cause

**Decision**: Treat parent `Modifier.pointerInput { detectTapGestures { clearFocus/hideKeyboard } }` on the sheet `Column` that also hosts `FoodTextField` as the primary cause of caret/focus instability (especially iOS CMP).

**Rationale**: Catalog Search uses the same `FoodTextField` + store-backed `String` without that overlay and was not reported broken. Parent tap detectors commonly compete with text-field pointer handling on Compose Multiplatform.

**Alternatives considered**:
- Switch to `TextFieldValue` selection sync in Store — heavier; unnecessary if gesture is the culprit
- Debounce query — does not explain mid-string caret jumps

## Decision 2: Keyboard dismiss UX

**Decision**: Keep dismiss on Done / sheet dismiss; move tap-to-dismiss off the TextField’s ancestor so it only applies to list/empty chrome (or remove sheet-wide tap dismiss if redundant).

**Rationale**: FR-003/FR-004 — dismiss must remain, without competing with caret.

## Decision 3: Store loading on each query keystroke

**Decision**: Avoid flipping picker UI into a loading-only branch while the user is typing if products are already shown; only change Store if UI still remounts after gesture fix.

**Rationale**: `observePicker` dispatches `PickerLoading(true)` every query change. Current UI shows loading only when `pickerLoading && pickerProducts.isEmpty()`, so list usually stays — likely secondary.

## Decision 4: Catalog scope

**Decision**: Manual regression only unless the same gesture pattern appears; no speculative catalog rewrite.

**Rationale**: Spec US3 / intake — user saw bug only in BS; code review shows catalog lacks the overlay.
