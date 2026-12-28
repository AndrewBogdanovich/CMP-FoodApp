# Feature Specification: Floating Glass Bottom Navigation

**Feature Branch**: `017-floating-glass-nav`

**Created**: 2026-12-28

**Updated**: 2026-12-28

**Status**: Draft

**GitHub**: #18

**Input**: User description: "Specify a Food App feature named floating-glass-nav. The person using the app keeps the same four bottom destinations: Recipes, Catalog, Address, and Settings. The bottom bar floats over the content: content remains visible through the bar, lists and maps may scroll under it, and the last item stays reachable above the safe area. The bar stays visible on nested screens and does not hide while scrolling. Light and Dark both keep labels readable; if the glass effect cannot be shown or the device reduces transparency, the bar uses a denser fill. Follow-up: make the floating bar sit closer to the screen edges, and on iOS 26 and later use the system Liquid Glass look. Android and iOS before 26 keep the shared glass-like look. Second follow-up: the bar itself is too tall compared with other apps; make the bar shorter, not only the gap around it. A platform-only navigation shell, new tabs, top-bar glass, and changes to catalog, address, recipe, or settings behavior stay out of scope. No new persisted data."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Switch sections with a floating glass bar (Priority: P1)

A person opens Food App and moves among «Рецепты», «Каталог», «Адрес», and «Настройки» with a bottom bar that floats over the screen. The bar is inset from the sides and from the bottom edge, and that inset is tighter than the first floating bar already shown in this feature. The bar itself is shorter than the tall bar already shown in this feature, closer to the height of a typical phone tab bar. Content shows through the bar, so the bar looks like glass sitting on the screen rather than a solid strip that cuts the screen off. On iOS 26 and later, that glass is the system Liquid Glass look. On Android and on iOS before 26, the bar keeps the shared glass-like look. The four destinations, their labels, and the selected-tab behavior stay the same as today.

**Why this priority**: The floating glass bar is the change the person asked for. Without it, later spacing and readability work have nothing to attach to.

**Independent Test**: Launch the app on Android and on iOS. Confirm the four labeled tabs sit in a floating bar closer to the edges than the first floating bar, the bar itself is shorter than the tall bar already shown in this feature, content is visible through the bar, and each tap opens the same section as today. On iOS 26 or later, confirm the bar uses the system Liquid Glass look.

**Acceptance Scenarios**:

1. **Given** the app is launched, **When** the main screen appears, **Then** a floating bottom bar shows «Рецепты», «Каталог», «Адрес», and «Настройки», and «Рецепты» is selected.
2. **Given** the floating bar is visible, **When** the person looks at the bar, **Then** the bar does not span as a solid full-width strip, content behind it remains visible, and the selected tab is still obvious.
3. **Given** the person is on any root tab, **When** they tap «Каталог», «Адрес», «Настройки», or «Рецепты», **Then** that section appears and the matching tab is selected.
4. **Given** the person has opened a nested screen in a tab, **When** they switch to another tab and later return, **Then** that tab still shows the nested screen they left, the same way tab switches work today.
5. **Given** the first floating bar already shown in this feature, **When** the updated bar appears, **Then** the bar sits closer to the left, right, and bottom edges, while remaining inset from those edges and clear of the home indicator or gesture area.
6. **Given** iOS 26 or later, **When** the person views the bar, **Then** the bar uses the system Liquid Glass look and content behind it remains visible.
7. **Given** Android, or iOS before 26, **When** the person views the bar, **Then** the bar keeps the shared floating glass-like look and the same four destinations.
8. **Given** the tall floating bar already shown in this feature, **When** the updated bar appears, **Then** the bar itself is shorter, closer to the height of a typical phone tab bar, the four labels stay on one line, and each tab remains tappable.

---

### User Story 2 - Content uses the bottom of the screen and stays reachable (Priority: P1)

Lists, maps, and other screen content draw under the floating bar. The person can scroll a list so that rows pass behind the bar and remain visible through it. The last item, the last control, and primary actions stay reachable above the bar and the device safe area. Nested screens keep the bar. Scrolling does not hide the bar.

**Why this priority**: A floating bar that still reserves an opaque strip, or that covers the last row, does not deliver the requested layout.

**Independent Test**: On each root tab and on a nested screen such as recipe detail or a category grid, scroll to the end. Confirm content is visible under the bar and the last item can be tapped. Scroll down and confirm the bar stays.

**Acceptance Scenarios**:

1. **Given** a scrolling list on a root tab, **When** the person scrolls, **Then** list content passes under the floating bar and remains visible through it.
2. **Given** the person has scrolled to the end of a list, **When** they look at the last item, **Then** that item is fully reachable and tappable above the bar and the home indicator or gesture area.
3. **Given** the address map, **When** the person uses map controls and the address actions already on that screen, **Then** those controls stay tappable and are not covered by the bar.
4. **Given** a nested screen such as recipe detail, recipe editor, category grid, product detail, or address picker, **When** that screen is open, **Then** the floating bar stays visible and the last content on that screen stays reachable.
5. **Given** a scrolling screen, **When** the person scrolls down and then up, **Then** the floating bar stays visible the whole time.
6. **Given** a screen that is empty, loading, or showing an error, **When** that state is on screen, **Then** the bar stays visible and the person can still switch tabs.

---

### User Story 3 - The bar stays readable in Light, Dark, and reduced transparency (Priority: P2)

The bar follows the app appearance the person already chose: System, Light, or Dark. Icons and labels stay readable over busy photos, maps, and lists. If the device cannot show the glass effect, or the person has reduced transparency, the bar uses a denser fill so the labels remain readable. Switching tabs, opening nested screens, and changing the theme do not change which destinations exist.

**Why this priority**: A glass bar that hides its own labels is unusable. Readability is required, but the floating destinations in User Story 1 are the first slice of value.

**Independent Test**: View the bar in Light and in Dark over a photo-heavy list and over the address map. Turn on reduced transparency, or use a device that cannot show the glass effect, and confirm the labels stay readable. Change the theme in Settings and confirm the bar updates with the rest of the app.

**Acceptance Scenarios**:

1. **Given** Light appearance, **When** the person views the bar over a list, a photo, or the map, **Then** the four labels and icons are readable and the selected tab is distinct.
2. **Given** Dark appearance, **When** the person views the same screens, **Then** the four labels and icons are readable and the selected tab is distinct.
3. **Given** the person changes System, Light, or Dark in Settings, **When** they return to any tab, **Then** the bar matches the new appearance with the rest of the app.
4. **Given** the device reduces transparency, or the glass effect cannot be shown, **When** the bar appears, **Then** it uses a denser fill and the labels remain readable.
5. **Given** the on-screen keyboard is open on a screen that already shows it, **When** the person types, **Then** they can still finish the field and switch tabs after the keyboard closes, and the bar does not cover the field they are editing.

---

### Edge Cases

- The home indicator on iOS and the gesture area on Android do not clip the bar, the labels, or the last content item.
- A very short list, an empty list, a loading state, and an error state all keep the bar and remain usable.
- Busy content under the bar, including recipe photos, catalog tiles, and the address map, does not make the selected tab unreadable.
- The product picker sheet, dialogs, and other overlays that already cover the screen keep their current covering behavior. The bar does not appear on top of an overlay that already hides the rest of the screen.
- Rotating the device, if the app already allows it, keeps the bar floating and the last content reachable.
- Switching tabs does not need to restore scroll. Scroll restore on Back stays the rule already shipped for visits inside a tab.
- The top bar keeps its current look and its current hide-on-scroll behavior. This feature does not restyle it.
- Desktop and web are out of scope. The same floating bar is required on Android and on iOS.
- iOS before 26 does not show the system Liquid Glass look. Those devices keep the shared glass-like bar.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The app MUST keep exactly four bottom destinations: «Рецепты», «Каталог», «Адрес», and «Настройки». Cold start MUST still select «Рецепты».
- **FR-002**: Tapping a destination MUST open the same section and keep the same per-tab nested screens as today.
- **FR-003**: The bottom bar MUST float over the content, inset from the screen edges, on Android and on iOS. That inset MUST be smaller than the first floating bar already shown in this feature, while the bar MUST remain clear of the home indicator or gesture area.
- **FR-018**: The bar itself MUST be shorter than the tall floating bar already shown in this feature, closer to the height of a typical phone tab bar. The four labels MUST stay on one line, and each tab MUST remain tappable.
- **FR-004**: The bar MUST have a glass-like look: content behind the bar MUST remain visible through the bar.
- **FR-005**: On iOS 26 and later, the bar MUST use the system Liquid Glass look. On Android and on iOS before 26, the bar MUST keep the shared floating glass-like look. This feature MUST NOT replace the shared tab shell with a platform-only navigation shell.
- **FR-006**: Screen content, including lists and the address map, MUST be allowed to draw under the floating bar.
- **FR-007**: The last item, the last control, and primary actions on a screen MUST remain reachable and tappable above the bar and the device safe area.
- **FR-008**: The bar MUST stay visible on nested screens, including recipe detail, recipe editor, category grid, product detail, and address picker.
- **FR-009**: The bar MUST stay visible while the person scrolls. v1 MUST NOT hide the bar on scroll.
- **FR-010**: Icons, labels, and the selected tab MUST stay readable in Light and in Dark, including over busy content.
- **FR-011**: When the glass effect cannot be shown, or the device reduces transparency, the bar MUST use a denser fill and MUST keep labels readable.
- **FR-012**: Changing the existing appearance preference MUST restyle the bar with the rest of the app. This feature MUST NOT add a new appearance setting.
- **FR-013**: Empty, loading, and error states MUST keep the bar and MUST leave tab switching available.
- **FR-014**: The on-screen keyboard MUST NOT leave the person unable to edit the focused field or to switch tabs after the keyboard closes.
- **FR-015**: Overlays that already cover the screen, such as the product picker sheet, MUST keep covering the bar as they do today.
- **FR-016**: This feature MUST NOT add tabs, change catalog, address, recipe, or settings behavior, restyle the top bar, or persist any new data.
- **FR-017**: The selected tab MUST remain session state only. It MUST NOT become a saved preference.

### Key Entities

- **Root destination**: One of the four bottom tabs the person already uses: «Рецепты», «Каталог», «Адрес», and «Настройки».
- **Floating bar**: The bottom control that shows those destinations, sits over the content, and lets the content show through.
- **Appearance**: The existing System, Light, or Dark choice that already restyles the app, including this bar.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On Android and on iOS, a person can open all four destinations from the floating bar in under 30 seconds, and each destination shows the same section as before this feature.
- **SC-002**: In 10 of 10 trials on each platform, content is visible through the bar while a list is scrolled, and the last list item can be tapped.
- **SC-003**: On recipe detail, category grid, product detail, recipe editor, and address picker, the bar stays visible in 10 of 10 trials, and the last content on that screen stays reachable.
- **SC-004**: Scrolling down and back up leaves the bar visible in 10 of 10 trials. The bar hides on scroll in 0 of those trials.
- **SC-005**: In Light and in Dark, a reviewer can read all four labels and identify the selected tab over a list, a photo, and the address map.
- **SC-006**: With reduced transparency, or on a device that cannot show the glass effect, the four labels remain readable in 10 of 10 trials.
- **SC-007**: A reviewer finds 0 new tabs, 0 new saved preferences, and 0 changes to catalog, address, recipe, or settings behavior introduced by this feature.
- **SC-008**: A reviewer comparing the updated bar with the first floating bar in this feature sees a smaller gap from the left, right, and bottom edges in 10 of 10 trials, and the bar still does not touch those edges.
- **SC-009**: On iOS 26 or later, a reviewer identifies the bar as the system Liquid Glass look in 10 of 10 trials. On Android and on iOS before 26, the same reviewer still sees content through the shared glass-like bar.
- **SC-010**: A reviewer comparing the updated bar with the tall floating bar already shown in this feature sees a shorter bar in 10 of 10 trials on Android and on iOS. The four labels stay on one line, and each tab can still be tapped.

## Assumptions

- The person is the same shopper who already uses the four bottom tabs. No new role is introduced.
- “Glass-like” means the content behind the bar stays visible through the bar. Android and iOS before 26 keep that shared look. They do not need to match a vendor screenshot pixel for pixel.
- “Liquid Glass” is the system glass look available on iOS 26 and later. The person asked for that look on iOS after seeing the first floating bar.
- The tighter inset is the first follow-up request to bring the bar closer to the screen edges. The bar still floats and still stays clear of the home indicator or gesture area.
- The second follow-up asks to make the bar itself shorter, because the tall bar already shown in this feature does not match the height of tab bars in other apps. “Typical phone tab bar” means a compact bar that still shows the four labels on one line and keeps each tab tappable. The spec does not name a pixel height.
- The bar stays on nested screens because that is how the current shell works.
- The bar stays visible while scrolling because hide-on-scroll was not requested.
- “Last item stays reachable” means the person can scroll far enough that the last item sits fully above the bar and can be tapped.
- Reduced transparency is the device accessibility setting that asks for less see-through chrome. If that setting is off and the glass effect can be shown, the bar stays glass-like, or Liquid Glass on iOS 26 and later.
- Theme preference, tab destinations, nested navigation, and scroll restore on Back already exist. This feature restyles and repositions the bottom bar around them.
- The top bar continues to hide on scroll where it already does. This feature does not add that behavior to the bottom bar.
- Android and iOS are the only platforms in scope.
- A platform-only navigation shell stays out of scope. The four existing tabs and nested screens stay in the current app shell.
