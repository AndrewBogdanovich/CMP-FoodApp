# Contract: Floating glass bottom navigation

The root shell shows one floating bar over tab content. Destinations and nested routes stay as they are. See [data-model.md](../data-model.md).

## Root chrome

- `AppNavHost` draws the current tab full-bleed.
- `FoodNavigationBar` overlays the bottom. It is not a solid full-width strip.
- The four items stay «Рецепты», «Каталог», «Адрес», «Настройки».
- Cold start still selects «Рецепты».
- Nested screens keep the bar.
- Scroll does not hide the bar.
- The top app bar is unchanged.
- The bar uses data-model.md `Floating bar.Placement`, including the tighter inset and the shorter bar height.

## Inset

- The root publishes the measured bar inset, including the system navigation area.
- A scrolling screen lets its list or grid draw under the bar and adds the inset to bottom `contentPadding`.
- A pinned action, empty state, loading state, or error state sits above the inset.
- The address map may draw under the bar. Zoom controls and Save stay above the inset.
- Feature `FoodScaffold` `innerPadding` stays the top app bar. It does not grow a second opaque bottom strip.

## Glass and fallback

- On Android and on iOS before 26, the default fill is Glass from data-model.md `Floating bar.Fill`: content behind the bar remains visible, with backdrop blur when that effect can run.
- On iOS 26 and later, when Reduce Transparency is off, the fill is Liquid Glass from data-model.md `Floating bar.Fill`.
- Dense fill is used when blur cannot run, when iOS Reduce Transparency is on, or when Android reports window blurs disabled.
- Light and Dark both keep icons, labels, and the selected tab readable.
- Theme changes in Settings restyle the bar. No new setting is added.
- The shared Compose tab shell stays. This feature does not switch iOS to a platform-only navigation shell.

## Unchanged behavior

- Tab switch still swaps the four existing `NavHost`s and keeps each tab’s nested stack for the session.
- System Back still pops the nested stack first.
- Scroll restore on Back stays the existing visit rule.
- The product picker sheet still covers the screen, including the bar.
- The recipe-delete dialog still covers the screen, including the bar.
- Recipe editor and picker keep their existing keyboard padding.
- Catalog, address, recipe, and settings behavior do not change.

## Screens that must clear the inset

| Screen | How the last content stays reachable |
| --- | --- |
| `HomeScreen` | List `contentPadding` bottom includes the inset |
| `RecipeDetailScreen` | List `contentPadding` bottom includes the inset |
| `RecipeEditorScreen` | List `contentPadding` bottom includes the inset |
| `ProductCatalogScreen` | Grid `contentPadding` bottom includes the inset |
| `CategoryGridScreen` | Grid `contentPadding` bottom includes the inset |
| `ProductDetailScreen` | List `contentPadding` bottom includes the inset |
| `AddressListScreen` | List `contentPadding` bottom includes the inset; empty-state action sits above the inset |
| `AddressPickerScreen` | Map may draw under the bar; Save and zoom stay above the inset |
| `SettingsScreen` | Scroll content ends above the inset |
| Loading / error / empty on those screens | The state is not trapped under the bar |
