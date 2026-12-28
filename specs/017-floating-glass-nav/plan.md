# Implementation Plan: Floating Glass Bottom Navigation

**Branch**: `issue/18-floating-glass-nav` | **Date**: 2026-12-28 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/017-floating-glass-nav/spec.md`

## Summary

The four existing tabs stay. The bottom bar floats over full-bleed content on Android and iOS, with a tighter inset than the first floating bar. The bar itself is shorter than the tall 80.dp bar already shown in this feature: both the Compose bar and the iOS 26 native bar use a shared 56.dp content height, closer to a typical phone tab bar. Tab content draws under the bar. Each screen adds the measured bar inset so the last item stays tappable. Android and iOS before 26 keep the Haze glass look. iOS 26 and later use the system Liquid Glass material, unless Reduce Transparency is on. When blur cannot run, or the device reduces transparency, the bar uses a denser fill. No new route, Store, or saved preference. The shared tab shell stays in Compose.

## Technical Context

**Language/Version**: Kotlin 2.4.x, Compose Multiplatform 1.11.1, existing Swift iOS host

**Primary Dependencies**: Existing Compose, Material 3, Navigation Compose. Haze 1.7.2 (`haze` + `haze-materials`) in `:core:ui` for backdrop blur on Android and iOS before 26. Stay on `HazeMaterials` or plain color tints because CMP 1.11 changed `ShaderBrush`. iOS 26 Liquid Glass uses UIKit `UIGlassEffect` through `UIKitView` overlay placement already in Compose Multiplatform 1.11.1. No new third-party library.

**Storage**: None. Selected tab stays session `rememberSaveable`. Theme preference stays the existing DataStore value.

**Testing**: No new unit test. Android and iOS launch checks in [quickstart.md](./quickstart.md). Compile `:core:ui` and `:composeApp`.

**Target Platform**: Android minSdk 24 + iOS 17, shared UI. System Liquid Glass only on iOS 26+.

**Project Type**: Compose Multiplatform mobile app

**Performance Goals**: Backdrop blur or native glass runs only on the floating bar. Lists keep their current scroll restore. No extra repository read.

**Constraints**: No constitution amendment. No native iOS tab shell. No top-bar restyle. No hide-on-scroll for the bottom bar. `:feature:*` still must not depend on `:core:data`. MapLibre map may show through the bar even when native map pixels are not blurred. A UIKit overlay sits above the Compose canvas, so covering sheets and dialogs must hide that overlay. The shorter bar keeps the four labels on one line and keeps each tab tappable.

**Scale/Scope**: Root shell, `FoodNavigationBar`, inset plumbing, the nine screens in [contracts/floating-glass-nav.md](./contracts/floating-glass-nav.md), plus the product picker sheet and the recipe-delete dialog that must keep covering the bar.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | Spec checklist 16/16 after the second follow-up. This plan plus research, data model, contract, quickstart. |
| Clean Architecture boundaries | PASS | Chrome stays in `:core:ui` and `:composeApp`. Features only consume the inset and the cover signal. No domain or data change. |
| Stack constraints | PASS | Compose and Material 3 stay. Haze remains the backdrop-blur concern. UIKit Liquid Glass is a platform API, not a second UI stack. |
| SOLID / KISS / YAGNI | PASS | One bar, one inset local, one cover signal. No new module, Store, or navigation shell. |
| MVIKotlin | PASS | Tab selection stays in `AppNavHost`. Feature executors are unchanged. |
| Human-readable | PASS | `FoodNavigationBar` stays the shared bar. Screens add the inset to existing padding. |
| Constitution | PASS | No amendment. |

**Post-design re-check**: PASS — overlay shell, tighter inset, shorter 56.dp bar, Haze fallback, iOS 26 native glass, and cover hiding for sheets and dialogs. No new table, route, or feature dependency on `:core:data`.

## Project Structure

### Documentation (this feature)

```text
specs/017-floating-glass-nav/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── floating-glass-nav.md
└── tasks.md
```

### Source Code (repository root)

```text
gradle/libs.versions.toml                         # haze 1.7.2
core/ui/
├── build.gradle.kts                              # haze + haze-materials
└── src/
    ├── commonMain/kotlin/.../ui/components/
    │   ├── FoodNavigationBar.kt                  # floating bar, tighter inset, 56.dp height
    │   ├── FoodScaffold.kt                       # inset helper
    │   ├── FoodBottomBarInset.kt                 # LocalFoodBottomBarInset
    │   └── FoodBottomBarCover.kt                 # hide native overlay while covered
    ├── androidMain/...                           # disable_window_blurs read
    └── iosMain/...                               # Reduce Transparency + iOS 26 glass
composeApp/src/commonMain/kotlin/.../navigation/AppNavHost.kt
feature/home/.../HomeScreen.kt
feature/recipes/.../detail/RecipeDetailScreen.kt
feature/recipes/.../editor/RecipeEditorScreen.kt
feature/recipes/.../editor/ProductPickerBottomSheet.kt
feature/catalog/.../products/ProductCatalogScreen.kt
feature/catalog/.../products/CategoryGridScreen.kt
feature/catalog/.../products/ProductDetailScreen.kt
feature/addresses/.../list/AddressListScreen.kt
feature/addresses/.../picker/AddressPickerScreen.kt
feature/settings/.../SettingsScreen.kt
docs/design-system.md
.cursor/rules/design-system.mdc
```

**Structure Decision**: Keep the existing modules. Restyle the shared bar in `:core:ui`, overlay it from `AppNavHost`, add the inset on the screens that already own scrolling content, and hide the iOS 26 native overlay while a covering sheet or dialog is open.

## Complexity Tracking

No constitution violations.
