# Research: Restore Scroll Position

## 1. Where the place is kept

**Decision**: Keep the scroll place in the `SaveableStateHolder` Navigation Compose 2.9.2 already installs for each `NavBackStackEntry`. Create list and scroll state with `rememberLazyListState`, `rememberLazyGridState`, and `rememberScrollState`. Leave the top bar on `rememberFoodAppBarScrollBehavior()`.

**Rationale**: `NavHost` builds one `rememberSaveableStateHolder()` and wraps the visible destination in `NavBackStackEntry.LocalOwnersProvider`. That provider calls `SaveableStateProvider` with an id stored on `BackStackEntryIdViewModel`. The id lives in the entry’s `SavedStateHandle`. `onCleared` calls `removeState` only when the entry leaves the back stack. Foundation’s list and scroll remember functions, and Material 3 1.9.0 `rememberTopAppBarState`, are `rememberSaveable`. A covered destination therefore already has a place to keep the first visible item, its shift, each nested row, and the bar’s height offset. The spec forbids DataStore and domain storage. A Store field would copy the same lifetime and would push every scroll pixel through an intent.

**Alternatives considered**: Save the index on the MVIKotlin store scoped to the entry. The lifetime matches, and the catalog search text already survives that way, but scroll is not a user intent. A new `FoodScrollState` component. The spec forbids a component added for one screen, and the foundation remember APIs are the component. `navigate(..., saveState/restoreState)` flags. Those restore a start destination after `popUpTo`, not the list inside an entry that was only covered.

## 2. Why Back currently loses the place

**Decision**: Treat `ProductCatalogScreen`’s `LaunchedEffect(browsing) { gridState.scrollToItem(0) }` as the catalog reset, and treat a list state created only inside a content branch as the loading hazard. Do not replace `NavHost`.

**Rationale**: `LaunchedEffect` runs again when the catalog destination re-enters composition, even when `browsing` did not change. `rememberLazyGridState` may restore the index first, and the effect then scrolls to item 0. That matches the issue: a search-mode change may still jump to the top, and Back must not. Other screens do not call `scrollToItem(0)`. Their risk is different. `LazyListState` clamps an index when the list is measured with no items. A state created inside the content branch is fine only when that branch is the first composition and it already has rows. A loading frame that measures an empty list clamps a restored index to 0, and the rows that arrive afterwards stay at the top. Hoisting the remember call to the destination, and composing the lazy list only in the branch that has rows, avoids the clamp. The remember call still sits in the entry’s `SaveableStateHolder`.

**Alternatives considered**: Delete the catalog effect. Changing between browse and search would no longer be allowed to jump to the top, and the spec allows that jump. Key the effect on a saveable “already applied” flag. A `remember` value that is not saveable is enough: after Back the value is null, so the effect does not scroll; a later change of `browsing` in the same composition does.

## 3. Nested rows and the product picker

**Decision**: A horizontal row keeps its own `rememberLazyListState` or `rememberScrollState`, called where the row is composed, with a stable identity (the category name on the catalog, one chips row on the recipe home, one chips row on the picker). The picker’s list state and chips state are created in `RecipeEditorScreen` and passed into `ProductPickerBottomSheet`. `pickerVisible` stays on `RecipeEditorStore`.

**Rationale**: `CategoryPreviewRow` and the recipe-home chips row today call the default remember inside a lazy item. That is already saveable for items that are composed, and the lazy layout saves those item states with the parent. Naming the state at the row keeps one pattern. The picker is a `ModalBottomSheet` on top of the editor. The editor entry stays on the back stack while product detail is open, and the store already remembers that the sheet was open. Creating the list state inside the sheet ties it to the popup composition. Creating it on the editor destination ties it to the same `SaveableStateHolder` as the editor’s own list.

**Alternatives considered**: One `Map` of row states on the catalog store. That is a second store of UI indexes. Leave the picker state inside the sheet and hope the popup registry saves it. The editor destination is the entry the spec names.

## 4. Top bar, Settings, tabs, and the next launch

**Decision**: Do not change `rememberFoodAppBarScrollBehavior`. Do not add a route above Settings. Do not edit the `when (selectedTab)` that swaps tab `NavHost`s. Do not write anything on process start.

**Rationale**: `enterAlwaysScrollBehavior` defaults to `rememberTopAppBarState()`, which is `rememberSaveable` in Material 3 1.9.0. When the list index is no longer cleared on entry, the bar’s saved height offset is the one captured with that list. `AddressPickerScreen` has no collapsing bar because the design-system rule already skips the map-first picker; its suggestions `LazyColumn` still gets a hoisted list state. Settings already calls `rememberScrollState()` and the bar helper at the screen. Nothing scrolls it to the top. There is no child route, and the spec does not add one. Switching tabs removes a `NavHost` from composition. The spec does not require that path to restore, and it does not ask for a clear-on-tab-switch either, so the `when` stays. A new launch creates new `NavController`s. This feature does not add a save of its own, so a new launch does not restore a place.

**Alternatives considered**: Manually set `TopAppBarState.heightOffset` from the list index. Two copies of one fact. A dummy Settings child used only to test Back. That is a new screen the spec excludes.

## 5. Where the rule is written

**Decision**: Add the sentence beside the existing collapsing-bar rule in `.cursor/rules/design-system.mdc`, `.cursor/skills/cmp-clean-architecture/SKILL.md` (the new-screen checklist and the screen-chrome section), and `docs/design-system.md`. Do not edit `.specify/memory/constitution.md`.

**Rationale**: Those three files are where a new scrolling screen is specified today. The constitution is layer principles, and the issue says not to amend it.

**Alternatives considered**: A new rule file. The spec says to put the sentence next to the bar rule, not in a fourth place. Editing the `.agents` copy of the skill. The issue names the `.cursor` skill.
