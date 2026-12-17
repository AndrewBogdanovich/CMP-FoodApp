# Quickstart: Restore Scroll Position

Proves [spec.md](./spec.md) against [contracts/scroll-restore.md](./contracts/scroll-restore.md). Run the chains on Android and on iOS. On each chain, try the system Back control once and the back gesture once.

## Prerequisites

- Repo root
- Android: debug install on a device or emulator
- iOS: `iosApp/iosApp.xcodeproj`, scheme `iosApp`, arm64 simulator
- Enough recipes and catalog products to scroll past the first screen
- At least two saved addresses, so the address list scrolls

There is no new automated test.

## Recipes

1. Open **Рецепты**. Scroll the list and scroll the chips row. Open a recipe. Go back.
2. Expect the same first recipe and the same chips position.
3. Open that recipe, scroll it, open a product, go back, then go back again.
4. Expect the recipe at its scrolled place, then the recipe list still at the place from step 1.

Pass when both Back affordances do this on both platforms, and the top bar is collapsed or expanded as it was when you left.

## Editor and picker

1. Open the recipe editor and scroll it.
2. Open the product picker. Scroll its list and its chips. Open a product. Go back.
3. Expect the editor at its place, the picker still open, and the picker’s list and chips at their places.

Pass when dismissing the picker and opening it again starts the picker list at the top. That new open is a new visit.

## Catalog

1. Open **Каталог**. Scroll the grid and scroll one category’s horizontal row. Open that category. Go back.
2. Expect the grid and that row at the same place.
3. Scroll the category grid, open a product, go back, then go back again.
4. Expect the category grid, then the catalog, at the places you left.
5. On the catalog, type a search, scroll the results, open a product, and go back.
6. Expect the same search text and the same result place.
7. Change the search so the screen switches between category browse and results, or back. The grid may jump to the top. Scroll, open a product, and go back. Expect no jump on that Back.

Pass when a search change may jump to the top and Back does not.

## Addresses

1. Open **Адрес**. Scroll the list. Open address selection. Go back.
2. Expect the address list at the same place.

The map on the picker is not checked.

## Settings and the boundaries

1. Open **Настройки** and scroll. There is no screen above it. Expect the list not to jump to the top on its own. Do not add a screen to test this.
2. Scroll **Рецепты**, switch to **Каталог**, and switch back. This is not a failure if the place is gone, and not a failure if it is still there.
3. Force-quit the app and open it again. Expect no restored scroll place from the previous launch.

## Loading

1. On a list that can show a loading state before its rows (catalog or recipes), scroll, open a screen on top, and go back.
2. If a loading state appears before the rows, expect the saved place once the rows are visible, not the top.

Pass when steps 1–2 hold on both platforms.
