# Feature Specification: Restore Scroll Position

**Feature Branch**: `013-restore-scroll-position`

**Created**: 2026-12-17

**Status**: Draft

**GitHub**: #8

**Input**: User description: "Specify specs/013-restore-scroll-position for GitHub issue #8. When the user navigates back, every screen whose main content scrolls reopens at the same place: the same first visible item and offset, nested horizontal rows, and the same collapsed or expanded top bar. The position lives only with that screen visit that Back can still return to. It is not a saved preference and does not survive an app restart. Android and iOS, system Back and the back gesture. A jump to the top is allowed only when the user changes the content themselves (a new catalog search or browse mode, or an explicit refresh the screen already offers). Returning with Back must not do that. Catalog search text already remains, and the scroll must remain with it. A list that was empty or loading and then shows rows still opens at the saved position. Screens: recipe home (vertical list and horizontal row), recipe detail, recipe editor and the product picker if it was open, product catalog (grid and category preview rows), category grid, product detail from catalog or from a recipe, address list and address picker, settings. Out of scope: scroll across bottom-tab switches, scroll across app launches, a new shared component for a single screen, and any change to the project constitution. Record the rule beside the existing top-bar collapse guidance used when adding a screen."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Back opens the screen where you left it (Priority: P1)

A person scrolls a screen, opens something on top of it, and goes back. The screen shows the same place again: the same first visible item, shifted by the same amount. This is one rule for every scrolling screen, not a repair of a single screen. A screen opened for the first time still starts at the top. Only the visit that Back can still return to keeps its place.

**Why this priority**: Losing the place on every Back is the problem. Without this, the later details have nothing to attach to.

**Independent Test**: On Android and on iOS, using both the system Back control and the back gesture, walk each chain below and confirm the screen underneath is at the same place. A newly opened screen still starts at the top.

**Acceptance Scenarios**:

1. **Given** the person has scrolled the recipe list, **When** they open a recipe and go back, **Then** the recipe list shows the same first visible item with the same shift, and does not jump to the top.
2. **Given** the person has scrolled a recipe, **When** they open a product from that recipe and go back, **Then** the recipe shows the same place. **When** they go back once more, **Then** the recipe list still shows the place from scenario 1.
3. **Given** the person has scrolled the recipe editor, and the product picker is open with its own list scrolled, **When** they open a product from that picker and go back, **Then** the editor shows the same place, the picker is still open, and the picker’s list shows the same place.
4. **Given** the person has scrolled the catalog, **When** they open a category and go back, **Then** the catalog shows the same place.
5. **Given** the person has scrolled a category grid, **When** they open a product and go back, **Then** the category grid shows the same place. **When** they go back once more, **Then** the catalog still shows the place from scenario 4.
6. **Given** the person has searched the catalog, scrolled the results, and the search text is still in the field, **When** they open a product from those results and go back, **Then** the same search text is still there and the results show the same place.
7. **Given** the person has scrolled the catalog with no search and opens a product from the catalog itself, **When** they go back, **Then** the catalog shows the same place.
8. **Given** the person has scrolled the address list, **When** they open address selection and go back, **Then** the address list shows the same place.
9. **Given** the person has scrolled Settings, **When** a screen is opened on top of Settings and they go back, **Then** Settings shows the same place. No screen opens above Settings today, so the v1 check is that Settings is under the same rule as the address list and is not exempt. The moment a screen does open above it, this scenario is the check.
10. **Given** the same chains, **When** the person uses the system Back control on one trial and the back gesture on another, **Then** both return to the same place. The same chains pass on Android and on iOS.

---

### User Story 2 - Horizontal rows and the top bar match that place (Priority: P1)

On a screen that also has a horizontal row, that row’s place comes back with the screen. On a screen whose top bar hides as the person scrolls, the bar is collapsed or expanded to match the restored place. A screen that does not hide its top bar does not gain that behavior.

**Why this priority**: A list that returns to the right item while its row or its top bar snaps back still feels like the place was lost.

**Independent Test**: Scroll a horizontal row on the recipe home and a category preview row on the catalog, open a screen on top, and go back. On a screen whose top bar hides with scroll, collapse the bar, go forward, and go back.

**Acceptance Scenarios**:

1. **Given** the person has scrolled a horizontal row on the recipe home, **When** they open a recipe and go back, **Then** that row shows the same first visible item and the same shift, together with the vertical place from User Story 1.
2. **Given** the person has scrolled a category preview row on the catalog, **When** they open that category or a product and go back to the catalog, **Then** that preview row shows the same place, together with the catalog’s vertical place.
3. **Given** a screen hides its top bar as the person scrolls, and the bar is collapsed at the current place, **When** they open a screen on top and go back, **Then** the bar is collapsed to match that place.
4. **Given** the same screen and the bar is expanded because the person is at a place that shows it, **When** they open a screen on top and go back, **Then** the bar is expanded to match that place.
5. **Given** a scrolling screen does not hide its top bar, **When** the person goes back to it, **Then** the scroll place is restored and the top bar is not given a new hide-on-scroll behavior.

---

### User Story 3 - Only the person’s own change jumps to the top (Priority: P1)

Going back never jumps a list to the top. A jump to the top is allowed only when the person changes what the screen is showing: a new catalog search, a switch between catalog browse and search results, or an explicit refresh that the screen already offers. A list that first shows nothing or a loading state, and then shows its rows, still opens at the saved place after Back.

**Why this priority**: Restoring the place is wrong if a new search stays stuck halfway down an old list, and it is also wrong if loading rows after Back throws the person to the top.

**Independent Test**: Change the catalog search and confirm the list may start at the top. Open a result, go back, and confirm the text and the place both remain. On a list that loads after it is shown, go forward, go back, and confirm the saved place once the rows are there.

**Acceptance Scenarios**:

1. **Given** the catalog is showing a search or the category browse, **When** the person changes the search text or switches between browse and search results, **Then** the list may jump to the top.
2. **Given** that jump has happened, **When** the person then scrolls, opens a product, and goes back, **Then** the list stays at the scrolled place and the search text is unchanged. Back itself does not jump to the top.
3. **Given** a screen already offers an explicit refresh of its content, **When** the person uses that refresh, **Then** the list may jump to the top. This feature does not add a refresh control to a screen that does not have one.
4. **Given** the person returns to a screen with Back, **When** the screen appears, **Then** that return is not treated as a new search, a browse-mode switch, or a refresh, and the list does not jump to the top.
5. **Given** the person had scrolled a list, opened something on top, and the list shows nothing or a loading state before its rows appear again, **When** the rows appear after Back, **Then** the list shows the saved place, not the top.

---

### Edge Cases

- Closing a screen, or dismissing the product picker, ends that visit. The next time the person opens it, it starts at the top. The place is kept only while Back can still return to that visit.
- Leaving the app and opening it again does not restore any scroll place from the previous session. Each screen starts as a new visit.
- Switching the bottom tabs «Рецепты», «Каталог», «Адрес», and «Настройки» is not required to keep or restore scroll. Each tab has its own navigation. This feature does not define tab-switch behavior.
- Settings has no screen above it today. It still follows the same rule, so a later screen on top must not reset it.
- A screen whose main content does not scroll is outside this rule.
- Several horizontal rows on one screen each keep their own place.
- The product card follows the same rule whether it was opened from the catalog or from a recipe.
- The address picker’s own list follows the same rule when a screen is opened on top of the picker. Going back from the picker to the address list restores the address list, and ends the picker visit.
- A very long list, a very short list, and a list of one row all follow the same rule. Nothing is scrolled past the ends of the list to recreate an old place that no longer fits.
- If the rows after a return are shorter than the saved place, the screen shows the closest place that still exists, not an empty gap past the end.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Every screen whose main content scrolls MUST keep its scroll place while that visit can still be reached with Back, and MUST show that place when the person goes back to it.
- **FR-002**: The screens in v1 MUST be the recipe home, recipe detail, the recipe editor, the product picker list while the picker is open, the product catalog, a category grid, the product card, the address list, the address picker, and Settings. The rule MUST be the same for all of them. No screen in this list is an exception.
- **FR-003**: “The same place” MUST mean the same first visible item and the same shift of that item. Each nested horizontal row the person had scrolled MUST restore its own place the same way.
- **FR-004**: Where a top bar hides as the person scrolls, going back MUST show that bar collapsed or expanded to match the restored place. A screen that does not hide its top bar MUST NOT gain hide-on-scroll from this feature.
- **FR-005**: A screen opened as a new visit MUST start at the top. Going back MUST NOT start a new visit and MUST NOT clear the place.
- **FR-006**: The system Back control and the back gesture MUST restore the same place. The behavior MUST be the same on Android and on iOS.
- **FR-007**: The catalog MAY jump to the top when the person changes the search text or switches between category browse and search results. Going back to a catalog search MUST keep the search text that is already kept today and MUST keep the scroll place with it.
- **FR-008**: An explicit refresh that a screen already offers MAY jump that screen to the top. This feature MUST NOT add a refresh control.
- **FR-009**: Returning with Back MUST NOT be treated as a search change, a browse-mode switch, or a refresh.
- **FR-010**: When a list shows nothing or a loading state and then shows its rows after Back, the rows MUST appear at the saved place, not at the top.
- **FR-011**: When the saved place is past the end of the rows that are actually shown, the screen MUST show the closest place that still exists.
- **FR-012**: Dismissing the product picker, or leaving a screen so that Back can no longer return to it, MUST end that visit. A later new visit starts at the top.
- **FR-013**: The scroll place MUST last only as long as that visit. It MUST NOT be saved as a preference, MUST NOT be part of a recipe, product, or address, and MUST NOT be restored when the person launches the app again.
- **FR-014**: Switching among the bottom tabs «Рецепты», «Каталог», «Адрес», and «Настройки» is out of scope. This feature MUST NOT require scroll to survive a tab switch.
- **FR-015**: The rule MUST be written where a person reads the instructions for adding a screen, beside the existing rule that the top bar hides while scrolling, including the design-system guidance and the checklist for a new screen. A new scrolling screen added after that MUST be expected to follow this rule. The project constitution MUST NOT be changed.
- **FR-016**: v1 MUST NOT add a new shared visual component for the sake of one screen.

### Key Entities

- **Screen visit**: One opening of a scrolling screen that Back can still return to. It holds that screen’s vertical place, the place of each nested horizontal row, and, where the top bar hides with scroll, whether the bar is collapsed. It ends when Back can no longer return to it, when the person dismisses it, or when the app is started again. It is not a recipe, a product, an address, or a preference.
- **Scroll place**: The first visible item and how far that item is shifted, for one vertical or horizontal run of content. A place past the end of the content that is actually shown resolves to the closest place that still exists.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On Android and on iOS, 100% of the Back chains in User Story 1 restore the same first visible item and the same shift, for both the system Back control and the back gesture.
- **SC-002**: In those same chains, 100% of horizontal rows the person had scrolled show that row’s own place again.
- **SC-003**: On every screen whose top bar hides with scroll, the bar matches the restored place (collapsed or expanded) in 100% of those trials. Screens that do not hide the bar gain 0 new hide-on-scroll behaviors.
- **SC-004**: Changing the catalog search or switching between browse and search results may start at the top. After the person scrolls those results, opens a product, and goes back, the search text and the scroll place both remain in 100% of trials.
- **SC-005**: For a list that shows nothing or a loading state and then shows rows after Back, the saved place is visible once the rows appear in 100% of trials.
- **SC-006**: After the person launches the app again, 0 scroll places from the previous launch are restored. A tab switch is not counted as a failed restore.
- **SC-007**: A person adding a screen can find this rule beside the existing top-bar rule, the constitution is unchanged, and 0 new shared components exist only to serve one screen.

## Assumptions

- The person is the same shopper who already browses recipes, the catalog, addresses, and settings. No new role is introduced.
- A new visit starts at the top. Restoration applies only to a visit that Back can still reach.
- “The same shift” means the first visible item sits at the same position on screen as when the person left, within the limits of the content that is actually shown.
- The top bar hides with scroll only on screens that already do that. This feature does not decide a new screen should hide its bar.
- “Explicit refresh” is a reload action the screen already has. Catalog search and the switch between category browse and search results are the content changes called out for the catalog. No new search behavior is introduced beyond keeping the scroll place when Back returns to an unchanged search.
- Search text on the catalog already remains when the person opens a product and goes back. This feature keeps that, and adds the scroll place.
- The product picker keeps its list place only while it stays open as part of the editor visit. Dismissing the picker ends that place.
- The bottom tabs are «Рецепты», «Каталог», «Адрес», and «Настройки». What happens to scroll when the person switches tabs is unchanged and is not specified here.
- Settings is included so that a future screen above it does not reset the list. v1 does not add that screen.
- If fewer rows are shown than when the person left, the closest surviving place is the end of the list, not a blank region past the last row.
- The written rule lives with the existing top-bar guidance and the new-screen checklist. It does not add a principle to the constitution.
