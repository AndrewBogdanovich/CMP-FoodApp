# Implementation Plan: Picker Search Cursor

**Branch**: `009-picker-search-cursor` | **Date**: 2026-03-09 | **Spec**: [spec.md](./spec.md)

## Summary

Stabilize the product picker bottom-sheet Search caret by removing parent-level pointer gesture competition with `FoodTextField`, keeping keyboard dismiss on non-field chrome / Done, and verifying catalog Search for regression. No filter/query semantics changes.

## Technical Context

| Area | Choice |
|---|---|
| Language | Kotlin (CMP commonMain) |
| UI | Compose Multiplatform + Material 3 `ModalBottomSheet` |
| State | Existing `RecipeEditorStore.pickerQuery` + intents |
| Platforms | Android + iOS |
| Primary files | `ProductPickerBottomSheet.kt`; optional store tweak if loading thrash remains; regression glance at `ProductCatalogScreen.kt` |

## Constitution Check

- Clean Architecture: presentation-only UI fix in `:feature:recipes` — PASS
- SOLID / KISS / YAGNI: smallest gesture/focus fix, no new modules — PASS
- MVIKotlin: Store query path unchanged unless a loading flag causes unnecessary UI swaps — PASS
- Design system: keep `FoodTextField`; do not fork a one-off field — PASS

## Project Structure (touched)

```text
feature/recipes/.../editor/ProductPickerBottomSheet.kt   # fix gesture/focus
feature/recipes/.../editor/RecipeEditorStore.kt            # only if needed
feature/catalog/.../products/ProductCatalogScreen.kt       # verify / no-op if OK
specs/009-picker-search-cursor/                            # this feature
```

## Phase 0: Research

See [research.md](./research.md).

## Phase 1: Design

No new data model or repository contracts. Manual verification steps in [quickstart.md](./quickstart.md).

## Complexity Tracking

None — justified as a focused UX bugfix within existing picker UI.
