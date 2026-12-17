# Data Model: Restore Scroll Position

No new stored entity. Nothing is added to SQLDelight, DataStore, or a repository. The place is UI state owned by one screen visit.

## Screen visit

One `NavBackStackEntry` that Back can still pop to. Navigation Compose 2.9.2 already gives that entry a `SaveableStateHolder` id (`BackStackEntryIdViewModel`). The visit ends when the entry is popped, when the person dismisses it (the product picker closes, or Back leaves the screen), or when a new launch creates a new `NavController`. It is not a recipe, a product, an address, or a preference.

Switching the bottom tabs is not a transition of this visit. This feature does not record what the tab switch does to the holder.

## Scroll place

| Field | Rule |
| --- | --- |
| First visible item | Index remembered by `LazyListState` or `LazyGridState` |
| Shift | `firstVisibleItemScrollOffset` of that state, in pixels |
| Nested row | The same pair on that row’s own `LazyListState` or `ScrollState`. One place per row, not one place shared by every row |
| Top bar | `TopAppBarState` height offset and content offset from `rememberTopAppBarState`, only on a screen that already hides the bar |
| Fits the content | If the remembered index is past the rows that are actually shown, the list shows the closest place that still exists. The screen does not add blank space past the last row |

The place is written only by the person’s scroll and by the one allowed catalog reset below. It is not an intent and not a store field.

## Allowed reset

| Trigger | Rule |
| --- | --- |
| Catalog `browsing` flips during this composition | The catalog grid may `scrollToItem(0)`. `browsing` is `query.isBlank()`. This is the switch between category browse and search results |
| Same `browsing` value when the catalog destination re-enters | Must not scroll. A `remember` flag that is not saveable treats a fresh composition as “no previous value”, so the restored grid index is left alone |
| Explicit refresh a screen already has | May jump to the top. This feature does not add a refresh control and does not add a new jump |
| Back | Never a reset |

Search text on the catalog and on a category grid stays in the existing store. This model does not take it over.

## What is not a scroll place

- The address picker’s map camera.
- Whether the product picker sheet is open. That remains `RecipeEditorStore.pickerVisible`.
- Scroll after a bottom-tab change.
- Anything that should survive a new launch of the app.
