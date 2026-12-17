# Contract: Scroll restore

Back returns a scrolling screen to the place in [data-model.md](../data-model.md). The mechanism is the `NavBackStackEntry` `SaveableStateHolder` already installed by Navigation Compose 2.9.2. No new route. No new store field. No DataStore.

System Back and the back gesture do the same thing. Android and iOS do the same thing.

## Rule for every screen

- The destination composable creates the vertical state with `rememberLazyListState`, `rememberLazyGridState`, or `rememberScrollState`, above the loading / empty / content branch.
- The lazy or scroll container is composed only in the branch that shows rows. A loading or empty branch must not measure that container with zero items.
- A nested horizontal row creates its own `rememberLazyListState` or `rememberScrollState`. On the catalog, the row identity is the category name. The state is not recreated because the product count changed.
- `rememberFoodAppBarScrollBehavior()` stays the top bar. It is not given a new collapse policy. A screen that does not hide the bar does not start hiding it.
- Nothing calls `scrollToItem(0)` or `scrollTo(0)` because the destination entered composition.

## Screens

| Screen | Vertical state | Also restored | Top bar |
| --- | --- | --- | --- |
| `HomeScreen` | `LazyColumn` state, hoisted | Chips `ScrollState`, hoisted and passed into the chips row | Existing `enterAlways` |
| `RecipeDetailScreen` | `LazyColumn` state, hoisted | — | Existing `enterAlways` |
| `RecipeEditorScreen` | `LazyColumn` state, hoisted | Editor chips `ScrollState`, hoisted. Picker list state and picker chips state, created here and passed into `ProductPickerBottomSheet` | Existing `enterAlways` |
| `ProductPickerBottomSheet` | Receives the list state | Receives the chips state. Opens when `pickerVisible` is already true | No app bar |
| `ProductCatalogScreen` | `LazyGridState`, already hoisted | Each `CategoryPreviewRow` keeps its own `LazyListState` | Existing `enterAlways` |
| `CategoryGridScreen` | `LazyGridState`, hoisted | — | Existing `enterAlways` |
| `ProductDetailScreen` | `LazyColumn` state, hoisted. Same screen from the catalog and from a recipe | — | Existing `enterAlways` |
| `AddressListScreen` | `LazyColumn` state, hoisted | — | Existing `enterAlways` |
| `AddressPickerScreen` | Suggestions `LazyColumn` state, hoisted | Map camera is not part of this contract | None. Stays map-first |
| `SettingsScreen` | `ScrollState`, already at the screen | No child route is added | Existing `enterAlways` |

`ProductCatalogScreen` is the only reset. `LaunchedEffect` may `scrollToItem(0)` only when `browsing` changes inside the current composition. `browsing` is `state.query.isBlank()`. Re-entering the destination with the same value must not scroll. Search text is still the store’s query.

## Back chains

These are the chains [quickstart.md](../quickstart.md) runs. Each covered screen shows the same first visible item and the same shift it had. A row the person scrolled shows that row’s own place. A bar that was collapsed is collapsed, and a bar that was expanded is expanded.

1. Recipes, scrolled, including the chips row → recipe → Back.
2. Recipe, scrolled → product → Back → Back. The recipe and then the recipe list are both restored.
3. Editor, scrolled, picker open, picker list and chips scrolled → product → Back. The editor place, the open picker, and the picker list and chips are restored.
4. Catalog, scrolled, including one category preview row → category → Back.
5. Category grid, scrolled → product → Back → Back.
6. Catalog search with text, results scrolled → product → Back. The text and the grid place both remain.
7. Address list, scrolled → address picker → Back.

## Out of scope

- Scroll across the tabs «Рецепты», «Каталог», «Адрес», and «Настройки». `AppNavHost`’s `when (selectedTab)` is not changed.
- A place that survives launching the app again.
- A new `Food*` component.
- A constitution amendment.
- A child screen of Settings.

## Written rule

The same sentence is added beside the collapsing-bar rule in:

- `.cursor/rules/design-system.mdc`
- `.cursor/skills/cmp-clean-architecture/SKILL.md` (new-screen checklist and screen chrome)
- `docs/design-system.md`

The sentence says: a scrolling screen keeps its `rememberLazyListState` / `rememberLazyGridState` / `rememberScrollState` (and each nested row) for as long as its back-stack entry exists; do not scroll to the start on entry; do not store the index in DataStore, domain, or a Store; the top bar stays `rememberFoodAppBarScrollBehavior`.
