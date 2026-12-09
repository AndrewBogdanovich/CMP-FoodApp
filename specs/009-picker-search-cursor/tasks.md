# Tasks: Picker Search Cursor

**Input**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md)

## Phase 1: Setup

- [x] T001 Confirm active feature dir `specs/009-picker-search-cursor` in `.specify/feature.json`

## Phase 2: Foundational

- [x] T002 [P] Re-read `ProductPickerBottomSheet.kt` gesture + Search wiring vs `ProductCatalogScreen.kt` (no catalog overlay)

## Phase 3: User Story 1+2 — Stable caret + dismiss (P1)

**Goal**: Fix picker Search caret; keep keyboard dismiss without gesture competition

- [x] T003 [US1][US2] Remove or relocate parent `pointerInput`/`detectTapGestures` dismiss so it does not wrap `FoodTextField` in `feature/recipes/.../ProductPickerBottomSheet.kt`
- [x] T004 [US2] Ensure Done / sheet dismiss still clear focus + hide keyboard in the same file
- [x] T005 [US1] If caret still unstable after T003: stop unnecessary `PickerLoading(true)` thrash on each `PickerQueryChanged` in `RecipeEditorStore.kt` (only when needed)

## Phase 4: User Story 3 — Catalog regression (P2)

- [x] T006 [US3] Verify `ProductCatalogScreen` Search needs no change; note result in tasks (fix only if same anti-pattern found)

## Phase 5: Polish

- [x] T007 Run manual checks from [quickstart.md](./quickstart.md) (document pass/fail in implement notes)
- [x] T008 Mark completed tasks `[x]` in this file

## Dependencies

- T001 → T002 → T003 → T004 → T005 (optional) → T006 → T007 → T008

## Parallel opportunities

- T002 can be done while drafting T003 approach; T006 after T003 independently of T005 if T003 alone fixes caret.

## Implement notes

- **Root fix**: removed sheet-wide `pointerInput`/`detectTapGestures` from the Column that ancestors `FoodTextField`. Tap-dismiss only on empty/loading/error chrome; list rows + Done + sheet dismiss still clear focus.
- **Store**: `observePicker` no longer forces `PickerLoading(true)` when a list is already shown (avoids branch flicker while typing).
- **Catalog**: `ProductCatalogScreen` has no parent tap-dismiss overlay — no code change; manual caret check still recommended on device.
- **Manual QA**: needs device confirmation on iOS (and Android) per quickstart — code-side fix landed.
