# Implementation Plan: Restore Scroll Position

**Branch**: `013-restore-scroll-position` | **Date**: 2026-12-17 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/013-restore-scroll-position/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

Going back reopens a scrolling screen at the same place: the same first visible item and shift, each nested horizontal row, and the same collapsed or expanded top bar. The place lives only with that screen’s `NavBackStackEntry`. It is not a preference and not a domain field.

Navigation Compose 2.9.2 already keeps `rememberSaveable` for the life of that entry. `rememberLazyListState`, `rememberLazyGridState`, `rememberScrollState`, and `rememberTopAppBarState` are already saveable. This feature does not add a store, a repository, or a design-system component. It stops the one effect that scrolls the catalog to the top on every entry, and it hoists each scroller’s state to the destination composable so a loading branch cannot clamp a restored index to zero.

## Technical Context

**Language/Version**: Kotlin, Compose Multiplatform (commonMain)

**Primary Dependencies**: Navigation Compose 2.9.2 (`NavBackStackEntry.LocalOwnersProvider` and its `SaveableStateHolder`), Compose Foundation list and scroll state, Material 3 `rememberTopAppBarState` via `rememberFoodAppBarScrollBehavior`. No new library.

**Storage**: None. Scroll index, offset, nested-row state, and top-bar offset stay in the entry’s `SaveableStateHolder`. They are dropped when `BackStackEntryIdViewModel.onCleared` runs, which is when the entry leaves the back stack. Not DataStore. Not SQLDelight. Not a Store field.

**Testing**: No new unit test. The behavior is composition state, not a pure function. Device checks in [quickstart.md](./quickstart.md) on Android and iOS, system Back and the back gesture.

**Target Platform**: Android and iOS (shared UI)

**Project Type**: Mobile app (Compose Multiplatform)

**Performance Goals**: Returning to a screen restores one saved index. No extra repository read and no scroll animation to the saved place.

**Constraints**: Do not change the constitution. Do not add a shared visual component. Do not persist across a new app launch. Do not define tab-switch behavior. The catalog may still jump to the top when `browsing` flips during the current composition. `AddressPickerScreen` stays map-first and does not gain a collapsing top bar. Do not register a new route above Settings.

**Scale/Scope**: The ten screens named in [contracts/scroll-restore.md](./contracts/scroll-restore.md). One catalog effect. One written rule in the three places that already describe the collapsing top bar.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Spec-driven**: `spec.md` exists and the checklist passed 16/16. This plan does not start implementation. PASS
- **Clean Architecture**: Scroll state stays in feature and `:core:ui` composables. No domain type, no repository, no DataStore. Navigation stays in `:composeApp` and is not given a new route. PASS
- **SOLID / KISS / YAGNI**: One mechanism, the entry’s existing `SaveableStateHolder`. No scroll-index field on a Store, no use case, no new module. The catalog reset stays a screen effect, not an intent. PASS
- **MVIKotlin**: Stores keep search text, picker visibility, and list data. They do not gain scroll intents. Executors are unchanged. Screens still only send the intents they already send. PASS
- **Stack**: Compose, Material 3, and Navigation Compose are already in the constitution. PASS
- **Design system**: The collapsing top bar stays `rememberFoodAppBarScrollBehavior`. The new sentence is written beside that rule. No new `Food*` component. PASS
- **Constitution**: Not amended. This is a screen rule. PASS

Post-design re-check: the contract is per-screen scroll state on the existing back stack. No new module, table, route, or library. PASS

## Project Structure

### Documentation (this feature)

```text
specs/013-restore-scroll-position/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── scroll-restore.md
└── tasks.md             # /speckit-tasks — not created here
```

### Source Code (repository root)

```text
core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodTopAppBar.kt
feature/home/.../presentation/HomeScreen.kt
feature/recipes/.../detail/RecipeDetailScreen.kt
feature/recipes/.../editor/RecipeEditorScreen.kt
feature/recipes/.../editor/ProductPickerBottomSheet.kt
feature/catalog/.../products/ProductCatalogScreen.kt
feature/catalog/.../products/CategoryGridScreen.kt
feature/catalog/.../products/ProductDetailScreen.kt
feature/addresses/.../list/AddressListScreen.kt
feature/addresses/.../picker/AddressPickerScreen.kt
feature/settings/.../presentation/SettingsScreen.kt
.cursor/rules/design-system.mdc
.cursor/skills/cmp-clean-architecture/SKILL.md
docs/design-system.md
```

`AppNavHost` is not edited. Each tab already has its own `NavHost`, and `when (selectedTab)` already drops the other hosts. That tab switch stays out of scope. `RecipeEditorStore.pickerVisible` already keeps the picker open across a trip to product detail. It is not moved.

**Structure Decision**: Stay in the screens that already scroll and in the three docs that already state the collapsing-bar rule. `:core:ui` is touched only if a screen must pass an existing state into a row or sheet that today creates that state internally. `rememberFoodAppBarScrollBehavior` already uses a saveable `TopAppBarState` and stays as it is.

## Complexity Tracking

No constitution violations. No extra complexity to justify.
