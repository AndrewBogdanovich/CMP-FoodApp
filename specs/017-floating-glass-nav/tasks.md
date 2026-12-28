---
description: "Tasks for the floating glass bottom navigation bar"
---

# Tasks: Floating Glass Bottom Navigation

**Input**: Design documents from `/specs/017-floating-glass-nav/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: plan.md and quickstart.md ask for compile checks and Android/iOS launch checks. Do not add unit or UI tests.

**Organization**: One phase per user story. US1 ships the floating glass bar and the four tabs. US2 lets content draw under the bar and keeps the last item reachable. US3 keeps the bar readable in Light, Dark, and reduced transparency. The 2026-12-28 follow-up tightens the inset and adds system Liquid Glass on iOS 26. The second follow-up shortens the bar itself to `56.dp`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US3)
- Include exact file paths in descriptions

## Path Conventions

- Shared chrome: `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/`
- Root shell: `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`
- Screens: `feature/*/src/commonMain/kotlin/com/pp/food/app/feature/`
- Do not add a Gradle module, a route, a Store, a DataStore key, or a constitution edit
- Do not restyle `FoodTopAppBar` or hide the bottom bar on scroll
- Do not replace the shared tab shell with a platform-only navigation shell

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Keep the change inside shared chrome, the root shell, and existing screens

- [X] T001 Confirm the work stays on branch `issue/18-floating-glass-nav`. Do not add a Gradle module, a route, a Store, a repository, a DataStore key, or a new Settings row. Do not edit `.specify/memory/constitution.md`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Haze is available in `:core:ui`, and screens can read one measured bottom inset

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T002 Add Haze `1.7.2` to `gradle/libs.versions.toml` and `core/ui/build.gradle.kts` as `dev.chrisbanes.haze:haze` and `dev.chrisbanes.haze:haze-materials`. Do not upgrade Compose Multiplatform, compile SDK, or min SDK
- [X] T003 Create `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodBottomBarInset.kt` with `LocalFoodBottomBarInset`. The local holds data-model.md `Bottom bar inset.Value` and follows data-model.md `Bottom bar inset.Lifetime`. Default is `0.dp` when no bar is published
- [X] T004 Add an inset helper on `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodScaffold.kt` that adds `LocalFoodBottomBarInset` to a screen’s existing bottom `PaddingValues`. Do not pad the feature viewport with that inset. Feature `innerPadding` stays the top app bar. Depends on T003

**Checkpoint**: `:core:ui` can depend on Haze, and screens can read the inset. Story work can begin

---

## Phase 3: User Story 1 - Switch sections with a floating glass bar (Priority: P1) 🎯 MVP

**Goal**: The four existing tabs sit in a floating glass bar over the content on Android and iOS. The follow-up tightens the inset and uses system Liquid Glass on iOS 26. The second follow-up shortens the bar itself.

**Independent Test**: Launch the app on Android and on iOS. Confirm the four labeled tabs sit in a floating bar closer to the edges than the first floating bar, the bar itself is shorter than the tall bar already shown in this feature, content is visible through the bar, and each tap opens the same section as today. On iOS 26 or later, confirm the bar uses the system Liquid Glass look.

### Implementation for User Story 1

- [X] T005 [US1] Restyle `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodNavigationBar.kt` as a floating bar. Keep data-model.md `Floating bar.Destinations` and data-model.md `Root destination.Label` for «Рецепты», «Каталог», «Адрес», «Настройки». Apply data-model.md `Floating bar.Placement` and the Glass value of data-model.md `Floating bar.Fill` with Haze `HazeMaterials` or a plain `FoodTheme` tint. Keep data-model.md `Floating bar.Selection` obvious. Do not use progressive blur, brush tints, or masks. Depends on T002
- [X] T006 [US1] Update `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt` so tab content draws full-bleed and `FoodNavigationBar` overlays the bottom. Mark the tab content as the Haze source. Measure the bar and publish data-model.md `Bottom bar inset.Value` through `LocalFoodBottomBarInset`. Keep cold start on data-model.md `Root destination.Id` Home and data-model.md `Root destination.Start screen` recipe list, keep the selected tab in `rememberSaveable`, and keep each tab’s nested `NavHost`. Apply data-model.md `Floating bar.Visibility`: the bar stays on nested screens and does not hide on scroll. Depends on T003, T005
- [X] T007 [US1] Compile `./gradlew :core:ui:compileDebugKotlinAndroid :composeApp:compileDebugKotlinAndroid`. Launch on Android and iOS and confirm the four tabs, the floating bar, and content visible through the bar. Depends on T006
- [X] T025 [US1] Tighten data-model.md `Floating bar.Placement` in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodNavigationBar.kt`: change the outer padding from `FoodTheme.spacing.lg` / `spacing.sm` to `spacing.md` horizontal and `spacing.xs` vertical. Keep `navigationBarsPadding()` so the bar stays clear of the home indicator or gesture area. Depends on T005
- [X] T026 [US1] Add `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodLiquidGlass.kt` as an expect composable that reports whether the system Liquid Glass look can be shown. Android actual returns false. iOS actual returns true only on iOS 26 or later. Depends on T005
- [X] T027 [US1] Implement the iOS 26 bar in `core/ui/src/iosMain/kotlin/com/pp/food/app/ui/components/FoodLiquidGlass.ios.kt` and wire it from `FoodNavigationBar.kt`. Use `UIVisualEffectView` with `UIGlassEffect` style regular, host it with `UIKitView` and `placedAsOverlay = true`, and put the four tab controls in the effect view’s `contentView`. Keep data-model.md `Floating bar.Destinations`, data-model.md `Root destination.Label`, and data-model.md `Floating bar.Selection`. Keep the same tab-click callbacks. Do not replace `AppNavHost` with a platform-only navigation shell. Depends on T025, T026
- [X] T028 [US1] Compile Android and iOS, launch both, and confirm the tighter inset, the four tabs, and Liquid Glass on iOS 26. Depends on T027
- [X] T038 [US1] Shorten data-model.md `Floating bar.Placement` in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodNavigationBar.kt`: set the Compose `NavigationBar` and the covered spacer to `56.dp` content height. Keep data-model.md `Root destination.Label` on one line and keep each tab tappable. If Material 3 `NavigationBarItem` clips at `56.dp`, tighten item padding and icon size so the icon and label still fit. Keep the current outer inset `spacing.md` / `spacing.xs`. Depends on T025
- [X] T039 [US1] Set the iOS 26 native bar in `core/ui/src/iosMain/kotlin/com/pp/food/app/ui/components/FoodLiquidGlass.ios.kt` to the same `56.dp` content height. Keep data-model.md `Floating bar.Destinations`, data-model.md `Root destination.Label`, and data-model.md `Floating bar.Selection`. Depends on T027
- [X] T040 [US1] Compile Android and iOS, launch both, and confirm the shorter bar, one-line labels, tappable tabs, and Liquid Glass on iOS 26. Depends on T038, T039

**Checkpoint**: User Story 1 is independently testable. Last-item clearance can still be incomplete until User Story 2

---

## Phase 4: User Story 2 - Content uses the bottom of the screen and stays reachable (Priority: P1)

**Goal**: Lists and the address map draw under the floating bar, and the last item or control stays tappable above the bar and the safe area. Covering sheets and dialogs still cover the bar.

**Independent Test**: On each root tab and on a nested screen such as recipe detail or a category grid, scroll to the end. Confirm content is visible under the bar and the last item can be tapped. Scroll down and confirm the bar stays.

### Implementation for User Story 2

- [X] T008 [P] [US2] In `feature/home/src/commonMain/kotlin/com/pp/food/app/feature/home/presentation/HomeScreen.kt`, let the list draw under the bar and add data-model.md `Bottom bar inset.Consumers` to list `contentPadding`. Keep loading and error states above the inset. Depends on T004, T006
- [X] T009 [P] [US2] In `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/detail/RecipeDetailScreen.kt`, add data-model.md `Bottom bar inset.Consumers` to list `contentPadding` and keep loading/error above the inset. Depends on T004, T006
- [X] T010 [P] [US2] In `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/RecipeEditorScreen.kt`, add data-model.md `Bottom bar inset.Consumers` to list `contentPadding`. Keep the existing `imePadding`. Keep loading/error above the inset. Depends on T004, T006
- [X] T011 [P] [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductCatalogScreen.kt`, let the grid draw under the bar and add data-model.md `Bottom bar inset.Consumers` to grid `contentPadding`. Keep empty/loading/error above the inset. Depends on T004, T006
- [X] T012 [P] [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/CategoryGridScreen.kt`, add data-model.md `Bottom bar inset.Consumers` to grid `contentPadding`. Keep empty/loading/error above the inset. Depends on T004, T006
- [X] T013 [P] [US2] In `feature/catalog/src/commonMain/kotlin/com/pp/food/app/feature/catalog/presentation/products/ProductDetailScreen.kt`, add data-model.md `Bottom bar inset.Consumers` to list `contentPadding`. Keep loading/error above the inset. Depends on T004, T006
- [X] T014 [P] [US2] In `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/list/AddressListScreen.kt`, add data-model.md `Bottom bar inset.Consumers` to list `contentPadding` and keep the empty-state action above the inset. Depends on T004, T006
- [X] T015 [P] [US2] In `feature/addresses/src/commonMain/kotlin/com/pp/food/app/feature/addresses/presentation/picker/AddressPickerScreen.kt`, let the map draw under the bar. Keep zoom controls and Save above data-model.md `Bottom bar inset.Value`. Depends on T004, T006
- [X] T016 [P] [US2] In `feature/settings/src/commonMain/kotlin/com/pp/food/app/feature/settings/presentation/SettingsScreen.kt`, let the scroll content end above data-model.md `Bottom bar inset.Value`. Depends on T004, T006
- [X] T017 [US2] Confirm nested screens still show the bar, scrolling does not hide it, and the product picker sheet still covers the bar. Do not change `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/ProductPickerBottomSheet.kt` covering behavior. Depends on T008–T016
- [X] T029 [US2] Add `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodBottomBarCover.kt` with a cover signal and `FoodCoverBottomBar()`. Provide the signal from `composeApp/src/commonMain/kotlin/com/pp/food/app/navigation/AppNavHost.kt`. While covered, hide the iOS 26 native overlay so data-model.md `Floating bar.Visibility` still lets a covering sheet or dialog cover the bar. Keep the measured inset. Depends on T006, T027
- [X] T030 [P] [US2] Call `FoodCoverBottomBar()` from `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/editor/ProductPickerBottomSheet.kt` while the sheet is shown. Depends on T029
- [X] T031 [P] [US2] Call `FoodCoverBottomBar()` from `feature/recipes/src/commonMain/kotlin/com/pp/food/app/feature/recipes/presentation/detail/RecipeDetailScreen.kt` while the delete confirm dialog is shown. Depends on T029
- [X] T032 [US2] Confirm the tighter bar still leaves last items reachable, and that the product picker sheet and the recipe-delete dialog still cover the bar on iOS 26. Depends on T028, T030, T031
- [X] T041 [US2] Confirm the shorter bar still publishes data-model.md `Bottom bar inset.Value` from the measured height, last items stay reachable, and the product picker sheet and the recipe-delete dialog still cover the bar on iOS 26. Depends on T040

**Checkpoint**: User Stories 1 and 2 both work. Last items stay reachable

---

## Phase 5: User Story 3 - The bar stays readable in Light, Dark, and reduced transparency (Priority: P2)

**Goal**: Labels stay readable in Light and Dark. When glass cannot be shown, or the device reduces transparency, the bar uses a denser fill

**Independent Test**: View the bar in Light and in Dark over a photo-heavy list and over the address map. Turn on reduced transparency, or use a device that cannot show the glass effect, and confirm the labels stay readable. Change the theme in Settings and confirm the bar updates with the rest of the app.

### Implementation for User Story 3

- [X] T018 [P] [US3] Add the Android reduce-blur read in `core/ui/src/androidMain/kotlin/com/pp/food/app/ui/components/FoodReduceTransparency.android.kt`. Read secure setting `disable_window_blurs`. If the read fails, treat transparency as not reduced
- [X] T019 [P] [US3] Add the iOS Reduce Transparency read in `core/ui/src/iosMain/kotlin/com/pp/food/app/ui/components/FoodReduceTransparency.ios.kt`. Read `UIAccessibility.isReduceTransparencyEnabled` and observe its change notification
- [X] T020 [US3] Add the common expect in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodReduceTransparency.kt` and wire it into `FoodNavigationBar.kt`. Use the Dense value of data-model.md `Floating bar.Fill` when blur cannot run or reduce-transparency is on. Keep data-model.md `Floating bar.Selection` and labels readable under data-model.md `Appearance` Light and Dark. Do not add a Settings row. Depends on T005, T018, T019
- [X] T021 [US3] Confirm Settings theme changes restyle the bar, the recipe-editor field stays editable with the keyboard open, and tabs work after the keyboard closes. Depends on T010, T016, T020
- [X] T033 [US3] On iOS 26, skip Liquid Glass when Reduce Transparency is on and use the Dense value of data-model.md `Floating bar.Fill` in `core/ui/src/commonMain/kotlin/com/pp/food/app/ui/components/FoodNavigationBar.kt`. Keep labels readable in Light and Dark. Depends on T020, T027
- [X] T034 [US3] Confirm Light and Dark still restyle the tighter bar, and that Reduce Transparency on iOS 26 uses the denser fill. Depends on T033
- [X] T042 [US3] Confirm Light and Dark still restyle the shorter bar, labels stay readable, and Reduce Transparency on iOS 26 still uses the denser fill. Depends on T040

**Checkpoint**: All user stories are independently functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Record the chrome rule and run the launch checks

- [X] T022 [P] Update `docs/design-system.md`, `.cursor/rules/design-system.mdc`, and `.cursor/skills/cmp-clean-architecture/SKILL.md` so `FoodNavigationBar` is the floating glass bar and scrolling screens add data-model.md `Bottom bar inset.Consumers`. Leave the collapsing top-bar rule unchanged
- [X] T023 Compile `./gradlew :core:ui:compileDebugKotlinAndroid :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinIosSimulatorArm64`
- [X] T024 Run [quickstart.md](./quickstart.md) on Android and on iOS. Leave this task open if the device checks are not run
- [X] T035 [P] Update `docs/design-system.md`, `.cursor/rules/design-system.mdc`, and `.cursor/skills/cmp-clean-architecture/SKILL.md` for the tighter inset and for Liquid Glass on iOS 26, with Haze remaining the Android and older-iOS glass path. Leave the collapsing top-bar rule unchanged. Depends on T025, T027
- [X] T036 Compile `./gradlew :core:ui:compileDebugKotlinAndroid :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinIosSimulatorArm64`. Depends on T032, T034
- [X] T037 Run the follow-up checks in [quickstart.md](./quickstart.md) on Android and on iOS 26. Leave this task open if the device checks are not run. Depends on T036
- [X] T043 [P] Update `docs/design-system.md`, `.cursor/rules/design-system.mdc`, and `.cursor/skills/cmp-clean-architecture/SKILL.md` so `FoodNavigationBar` uses the shorter `56.dp` content height. Leave the collapsing top-bar rule unchanged. Depends on T038, T039
- [X] T044 Compile `./gradlew :core:ui:compileDebugKotlinAndroid :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinIosSimulatorArm64`. Depends on T041, T042
- [X] T045 Run the shorter-bar checks in [quickstart.md](./quickstart.md) on Android and on iOS 26. Leave this task open if the device checks are not run. Depends on T044

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup. Blocks all user stories
- **User Story 1 (Phase 3)**: Depends on Foundational. MVP
- **User Story 2 (Phase 4)**: Depends on User Story 1 overlay and inset publication
- **User Story 3 (Phase 5)**: Depends on the User Story 1 bar. Can start after T005; T021 also needs editor and Settings inset work
- **Polish (Phase 6)**: Depends on the stories being delivered

### User Story Dependencies

- **User Story 1 (P1)**: After Foundational. No dependency on US2 or US3
- **User Story 2 (P1)**: After US1, because content can draw under the bar only after the overlay exists
- **User Story 3 (P2)**: After the US1 bar exists. Dense fill does not change destinations

### Within Each User Story

- Shared chrome before screen inset edits
- Screen inset tasks T008–T016 can run in parallel
- Platform reduce-transparency files T018 and T019 can run in parallel
- Follow-up cover callers T030 and T031 can run in parallel after T029

### Parallel Opportunities

- T008–T016 after T004 and T006
- T018 and T019 after T002
- T022 can start after the bar and inset helper exist
- T030 and T031 after T029
- T035 after T025 and T027
- T038 and T039 after the existing bar exists
- T043 after T038 and T039

---

## Parallel Example: User Story 2

```bash
Task: "HomeScreen.kt list contentPadding includes the inset"
Task: "ProductCatalogScreen.kt grid contentPadding includes the inset"
Task: "AddressPickerScreen.kt Save and zoom stay above the inset"
Task: "SettingsScreen.kt scroll content ends above the inset"
Task: "ProductPickerBottomSheet.kt covers the native overlay"
Task: "RecipeDetailScreen.kt delete dialog covers the native overlay"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. Stop and validate the floating glass bar and the four tabs
5. Continue to User Story 2 before treating last-item reachability as done

### Incremental Delivery

1. Setup + Foundational → Haze and inset local ready
2. User Story 1 → floating glass bar and four tabs
3. User Story 2 → content under the bar, last item reachable
4. User Story 3 → Light/Dark readability and dense fallback
5. Follow-up → tighter inset, iOS 26 Liquid Glass, covering overlays
6. Second follow-up → shorter 56.dp bar
7. Polish → docs, compile, quickstart

### Parallel Team Strategy

1. One person finishes Setup and Foundational
2. After US1:
   - Screen inset tasks T008–T016 in parallel
   - Platform fallback files T018–T019 in parallel
   - Cover callers T030–T031 in parallel after T029

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story
- Constrained chrome fields are cited from data-model.md
- Commit only when asked
- Stop at any checkpoint to validate that story independently
- T001–T024 are the first shipped slice. T025–T037 are the follow-up for the tighter inset and iOS 26 Liquid Glass. T038–T045 are the second follow-up for the shorter bar height
