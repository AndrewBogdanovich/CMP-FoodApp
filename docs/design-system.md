# Design system — Quiet Pantry

**Module**: `:core:ui` · prefix `Food` · commonMain  
**Stack**: Compose Multiplatform + Material 3 (constitution bridge)

## Concept
Editorial food product UI: warm paper backgrounds, deep ink-navy accents, open chrome  
(AppBar + bottom nav share `background` so the app doesn’t feel boxed).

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
- `FoodNavigationBar` → `colors.background` + hairline `outlineSubtle`
- Screens: `FoodScaffold` + consume `PaddingValues`; root insets empty (edge-to-edge)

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
