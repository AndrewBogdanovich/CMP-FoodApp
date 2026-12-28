# Quickstart: Floating Glass Bottom Navigation

Proves [spec.md](./spec.md) against [contracts/floating-glass-nav.md](./contracts/floating-glass-nav.md). Run the checks on Android and on iOS.

## Prerequisites

- Repo root, branch `issue/18-floating-glass-nav`
- Android device or emulator, and/or iOS simulator
- Enough recipes and catalog products to scroll past the first screen
- Address picker reachable from the Address tab
- For the Liquid Glass check, an iOS 26 or later simulator or device

## Build

```bash
./gradlew :core:ui:compileDebugKotlinAndroid :composeApp:compileDebugKotlinAndroid
./gradlew :composeApp:compileKotlinIosSimulatorArm64
```

**Expect**: both compiles succeed. No new unit test is required; the bar is visual chrome.

## Floating bar and tabs

1. Launch the app. Expect «Рецепты» selected and a floating bar inset from the screen edges.
2. Confirm the bar is not a solid full-width strip and that content is visible through it.
3. Confirm the bar sits closer to the left, right, and bottom edges than the first floating bar in this feature, and that it still does not touch those edges.
4. Confirm the bar itself is shorter than the tall bar already shown in this feature, the four labels stay on one line, and each tab is still tappable.
5. Tap «Каталог», «Адрес», «Настройки», and «Рецепты». Each opens the same section as before.
6. Open a recipe, switch to Catalog, then back to Recipes. Expect the recipe still open.
7. On iOS 26 or later, confirm the bar uses the system Liquid Glass look. On Android and on iOS before 26, confirm the shared glass-like look.

Pass on both platforms in under 30 seconds for the four taps.

## Content under the bar

1. On Recipes, Catalog, a category grid, recipe detail, product detail, the address list, and Settings, scroll to the end.
2. Expect rows or tiles to pass under the bar and remain visible through it.
3. Expect the last item to sit fully above the bar and to be tappable.
4. Scroll down and back up. Expect the bar to stay visible.
5. Open the address picker. Expect the map to reach under the bar, and zoom plus Save to stay tappable.

## Nested screens, empty states, keyboard, sheet

1. Open recipe detail, the recipe editor, a category grid, product detail, and the address picker. Expect the bar on each screen.
2. Open a tab with an empty, loading, or error state if you can reach one. Expect the bar and tab switching to remain available.
3. Focus a field in the recipe editor. Expect the field to stay editable. Close the keyboard and switch tabs.
4. Open the product picker. Expect the sheet to cover the bar, as today.
5. Open a user recipe and start delete. Expect the confirm dialog to cover the bar.

## Light, Dark, fallback

1. In Settings, choose Light, then Dark. Expect the bar to follow the theme and labels to stay readable over a list and over the map.
2. On iOS, turn on Reduce Transparency. Expect a denser bar fill and readable labels.
3. On an Android version or device that cannot blur, expect the same denser fill.

## Non-regression

- Top app bars still hide on scroll where they already do.
- Back still restores scroll on a nested visit.
- No new tab, no new Settings row, and no change to catalog, address, recipe, or settings flows.
