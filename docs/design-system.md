# Design system — Quiet Pantry

**Module**: `:core:ui` · prefix `Food` · commonMain  
**Stack**: Compose Multiplatform + Material 3 (constitution bridge)

## Concept
Editorial food product UI: warm paper backgrounds, deep ink-navy accents, open chrome  
(AppBar keeps `background`; the bottom bar floats over content with a glass fill).

## Tokens (`FoodTheme.*`)
| Token | Type |
|---|---|
| `colors` | `FoodColors` light/dark |
| `spacing` | `FoodSpacing` |
| `shapes` | `FoodShapes` |
| `elevation` | `FoodElevation` |
| typography | `FoodTypography` via MaterialTheme |

## Chrome
- `FoodTopAppBar` → `colors.background` / `onBackground`
- `FoodNavigationBar` → floating glass bar, inset from the screen edges with `spacing.md` / `spacing.xs`, content height `56.dp`. Android and iOS before 26 use Haze backdrop blur with a `FoodTheme` tint. iOS 26 and later use the system Liquid Glass material unless Reduce Transparency is on. Dense fill is used when blur cannot run or the device reduces transparency.
- Root `AppNavHost` draws tab content full-bleed and publishes `LocalFoodBottomBarInset`.
- Screens: `FoodScaffold` + consume `PaddingValues`; root insets empty (edge-to-edge). Feature `innerPadding` stays the top app bar. Scrolling screens add `LocalFoodBottomBarInset` to bottom `contentPadding`. Pinned actions and empty/loading/error states use `foodBottomBarClearance()`. Do not pad the feature viewport with that inset.

### Collapsing AppBar on scroll
**Rule:** any screen whose main content scrolls vertically must hide the AppBar while
scrolling down and restore it on scroll up (`enterAlways`).

| Piece | API |
|---|---|
| Behavior | `rememberFoodAppBarScrollBehavior()` |
| Scaffold | `FoodScaffold(nestedScrollConnection = scrollBehavior.nestedScrollConnection, …)` |
| AppBar | `FoodTopAppBar(…, scrollBehavior = scrollBehavior)` |

**Skip** only when there is no meaningful vertical list/scroll (map-first picker, pure empty/loading).  
Do not hand-roll collapse — use the helpers in `:core:ui`.

A scrolling screen keeps its `rememberLazyListState` / `rememberLazyGridState` / `rememberScrollState` (and each nested row) for as long as its back-stack entry exists. Do not scroll to the start on entry. Do not store the index in DataStore, domain, or a Store. The top bar stays `rememberFoodAppBarScrollBehavior`.

```kotlin
val scrollBehavior = rememberFoodAppBarScrollBehavior()
FoodScaffold(
    nestedScrollConnection = scrollBehavior.nestedScrollConnection,
    topBar = { FoodTopAppBar(title = "…", scrollBehavior = scrollBehavior) },
) { padding ->
    LazyColumn(Modifier = Modifier.padding(padding)) { /* … */ }
}
```

## Components
`FoodCard`, `FoodPrimaryButton`, `FoodTextField`, `MetaChip`, `NutritionPill`,  
`SettingsOptionRow`, `FoodLoadingState` / `Empty` / `Error`,  
`rememberFoodAppBarScrollBehavior`

Do not hardcode colors/dp in feature screens — use `FoodTheme`.
