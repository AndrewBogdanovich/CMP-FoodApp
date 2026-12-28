# Data Model: Floating Glass Bottom Navigation

This feature adds no SQLDelight table, no domain entity, and no DataStore key. The values below are UI chrome for the current session.

## Root destination

One of the four existing tabs.

| Id | Label | Start screen |
| --- | --- | --- |
| Home | Рецепты | Recipe list |
| Catalog | Каталог | Product catalog |
| Address | Адрес | Address list |
| Settings | Настройки | Settings |

Rules:

- Cold start selects Home.
- The selected destination stays in memory for the session. It is not a preference.
- Switching destination keeps that tab’s nested screens, as today.

## Floating bar

The bottom control that shows the four destinations.

| Field | Rule |
| --- | --- |
| Destinations | Exactly the four root destinations, in the order above. |
| Placement | Floats over content, inset from the left, right, and bottom edges. The inset is smaller than the first floating bar in this feature, and the bar stays clear of the home indicator or gesture area. The bar itself is shorter than the tall bar already shown in this feature, closer to a typical phone tab bar. Labels stay on one line. |
| Fill | Glass: content behind the bar stays visible, with backdrop blur when the effect can run. Liquid Glass: the system glass look on iOS 26 and later when Reduce Transparency is off. Dense: higher-opacity fill when blur cannot run or the device reduces transparency. |
| Visibility | Always shown on root and nested screens. Scroll does not hide it. A covering sheet or dialog hides the bar’s native overlay so that overlay still covers the bar. |
| Selection | The current destination is visually distinct. Labels stay readable in Light and Dark. |

## Bottom bar inset

The height the rest of the UI must clear so the last item stays tappable.

| Field | Rule |
| --- | --- |
| Value | Measured floating-bar height plus the system navigation inset. |
| Lifetime | Current composition only. Recalculated when the bar is measured. |
| Consumers | Scroll `contentPadding`, pinned actions, empty/loading/error states, address-picker Save and map controls. |

The inset is not stored. A new launch measures it again.

## Appearance

The existing System / Light / Dark preference. It restyles the bar with the rest of the app. This feature does not add a new appearance field.

## Relationships

- One selected root destination is shown in the floating bar.
- The floating bar produces one bottom bar inset.
- Appearance chooses Light or Dark colors for the bar fill, labels, and selected state.
- Reduce-transparency, blur capability, and iOS version choose Glass, Liquid Glass, or Dense fill. They do not change destinations.
- A covering sheet or dialog does not change the selected destination. It only covers the bar for as long as it is on screen.
