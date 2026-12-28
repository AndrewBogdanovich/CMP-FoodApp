# Research: Floating Glass Bottom Navigation

## 1. How the bar floats over content

**Decision**: Stop reserving a solid strip for the bottom bar. `AppNavHost` draws tab content full-bleed and overlays `FoodNavigationBar` at the bottom. The root no longer applies `padding(bottom = innerPadding.calculateBottomPadding())`.

**Rationale**: Today the root `FoodScaffold` owns `bottomBar`, and the content `Box` pads by that bar height. Lists therefore end above an opaque strip. The spec requires content to draw under a floating bar, with the last item still reachable. Overlaying the bar is the layout that makes both true. Feature screens keep their own `FoodScaffold` and top bar. The root still owns only the bottom chrome.

**Alternatives considered**: Keep `Scaffold.bottomBar` and make the bar translucent. The content would still stop above the bar, so rows would never pass under it. Hide the bar on nested screens. The spec keeps the bar on nested screens. Move each tab’s `NavHost` into its own overlay. One root overlay is enough.

## 2. Last item stays reachable

**Decision**: Publish the measured bar height, including the system navigation inset, as `LocalFoodBottomBarInset`. Scrolling screens add that value to bottom `contentPadding`. Pinned actions, empty/loading/error states, and the address-picker Save button add the same inset. The viewport itself is not padded, so content can still scroll under the bar.

**Rationale**: Feature `innerPadding` today is the top app bar only. The old root bottom padding was what kept the last row tappable. After that padding is removed, each screen must add end padding inside the scroller. A composition local keeps the inset in one place. `FoodScaffold` can expose a helper that adds the local to a screen’s existing `PaddingValues`.

**Alternatives considered**: Pad every screen’s root with the inset. That recreates the solid strip and stops content from drawing under the bar. Hard-code a bar height on each screen. The floating bar height includes the home indicator and can change. Put the inset on each Store. The inset is layout, not feature state.

## 3. Glass look without a stack upgrade

**Decision**: On Android and on iOS before 26, draw the glass with Haze `1.7.2` (`dev.chrisbanes.haze:haze` and `haze-materials`) inside `:core:ui`. Mark tab content as the Haze source. Apply a Haze material with a plain color tint from `FoodTheme`. Do not use progressive blur, brush tints, or masks.

**Rationale**: Compose Multiplatform 1.11.1 can blur a composable’s own pixels. It cannot blur the content behind an overlay. The spec’s glass look needs that backdrop. Haze 1.7.2 is the last stable 1.x line, matches compile SDK 36 and min SDK 24, and is known to run on CMP 1.11.1 when styles stay on `HazeMaterials` or plain tints. Haze 2.x needs a newer Compose Multiplatform than this repo has. Cloudy’s current line is an alpha. `blur-cmp` is a second new library with a native capture path this feature does not need. The constitution forbids an alternate library for an existing concern. Backdrop blur is a new concern, and Compose plus Material 3 stay the UI stack. MapLibre already sits outside the constitution table the same way.

**Alternatives considered**: Translucent fill with no blur. Content would show through, but the bar would not read as glass. Upgrade Compose Multiplatform to take Haze 2. That is a stack change this feature does not need. Hand-rolled `expect`/`actual` capture. Larger than one bar. Native iOS 26 `UITabBar` as the app shell. Out of spec, and it would split navigation.

## 4. Denser fill when glass cannot be shown

**Decision**: Use the denser fill when Haze cannot blur, when iOS Reduce Transparency is on, or when Android reports that window blurs are disabled. On iOS read `UIAccessibility.isReduceTransparencyEnabled` and observe its change notification. On Android read the readable secure setting `disable_window_blurs`. If that read fails, treat transparency as not reduced. Haze already draws a scrim on Android 11 and below. On iOS 26, Reduce Transparency also skips the system Liquid Glass look and uses the same denser fill.

**Rationale**: The spec requires a denser fill when the glass effect cannot be shown or the device reduces transparency. iOS has a public Reduce Transparency flag. Android has no public Reduce Transparency API. `disable_window_blurs` is the readable setting that turns window blur off. The fallback must keep labels readable in Light and Dark, using existing `FoodTheme` colors at a higher opacity.

**Alternatives considered**: Add an in-app transparency toggle. The spec forbids a new appearance setting. Ignore Android’s blur setting and only fall back when Haze cannot blur. That would miss a device that asked for less blur. Read undocumented Android 16 keys. Those are not a stable contract. Keep Liquid Glass when Reduce Transparency is on. The spec asks for a denser fill in that case.

## 5. Map, keyboard, sheets, and the top bar

**Decision**: Let the address map draw under the bar. Keep zoom controls and Save above the inset. Leave `imePadding` on the recipe editor and product picker as they are. Leave `ModalBottomSheet` and `AlertDialog` covering the bar. Do not restyle `FoodTopAppBar` and do not hide the bottom bar on scroll. When the iOS 26 native glass overlay is in use, hide that overlay while the product picker sheet or the recipe-delete dialog is on screen, so those overlays still cover the bar.

**Rationale**: MapLibre Compose hosts the map in a native interop view. A Compose backdrop may not blur those native pixels. A translucent bar still lets the map show through, which is what the spec requires. The editor already lifts its list with `imePadding`, so the focused field stays usable while the keyboard covers the bottom of the window. The product picker sheet already covers the screen. A native overlay sits above the Compose canvas, so the sheet and the delete dialog would otherwise appear under the bar. The top bar’s hide-on-scroll rule stays `rememberFoodAppBarScrollBehavior`.

**Alternatives considered**: Force the map to stop above the bar. The spec allows the map to draw under it. Lift the floating bar with the keyboard. The spec only requires that the field stay editable and that tabs work after the keyboard closes. Put glass on the top bar. Out of scope. Leave the native overlay visible under sheets. That would break FR-015.

## 6. What this feature does not add

**Decision**: No new module, route, Store, repository, or saved preference. Selected tab stays `rememberSaveable` in `AppNavHost`. Update `FoodNavigationBar`, the design-system notes, and the screens that must clear the floating bar.

**Rationale**: The four destinations and nested graphs already exist. The change is chrome and insets. Scroll restore on Back stays the rule already shipped. Tab switches still do not restore scroll.

**Alternatives considered**: A new navigation feature module. The bar is shared chrome in `:core:ui` and `:composeApp`. Persist the selected tab. The spec keeps it as session state.

## 7. Tighter floating inset

**Decision**: Reduce the bar’s outer padding from `FoodTheme.spacing.lg` / `spacing.sm` to `spacing.md` horizontal and `spacing.xs` vertical. Keep `navigationBarsPadding()` so the bar stays clear of the home indicator and the Android gesture area.

**Rationale**: The follow-up asks for slightly smaller insets. `md` is 12.dp and `xs` is 4.dp, one step down from the first floating bar’s 16.dp and 8.dp. The bar still floats and still does not touch the screen edges.

**Alternatives considered**: Keep 16.dp / 8.dp. That ignores the follow-up. Drop the inset to 0. The spec still requires the bar to float. Invent a one-off dp value. The design system already has the next smaller tokens.

## 8. System Liquid Glass on iOS 26

**Decision**: On iOS 26 and later, when Reduce Transparency is off, draw the floating bar as a native `UIVisualEffectView` with `UIGlassEffect` style regular. Host that view with `UIKitView` and `UIKitInteropProperties(placedAsOverlay = true)` so the glass samples the Compose content underneath. Put the four tab controls inside the effect view’s `contentView`, because Compose cannot draw above that overlay. Keep the same four labels and the same tab-click callbacks. Keep the Compose `NavigationBar` on Android and on iOS before 26. Do not replace the shared tab shell with SwiftUI `TabView` or `UITabBarController`.

**Rationale**: The spec now requires the system Liquid Glass look on iOS 26. That material is a UIKit effect, not a Compose shader. Compose Multiplatform 1.11.1 can place a UIKit view above the Metal canvas, which is what lets the glass sample Compose lists and maps. A SwiftUI or UIKit navigation shell would give automatic Liquid Glass, but the spec forbids replacing the shared tab shell. Kotlin/Native 2.4.20 already binds `UIGlassEffect`, and this machine’s SDK is 27.3. The deployment target stays iOS 17, so the native path is runtime-gated.

**Alternatives considered**: Imitate Liquid Glass with Haze on iOS 26. The spec asks for the system look. Put Compose tab icons above the native overlay. Compose cannot draw above that overlay, and icons behind the glass would be blurred with the backdrop. Drive the whole iOS app from `UITabBarController`. That splits navigation and is out of scope. Raise the deployment target to 26. The app still supports iOS 17.

## 9. Shorter bar height

**Decision**: Set the floating bar’s content height to `56.dp` on Android, on iOS before 26, and on the iOS 26 native Liquid Glass bar. Apply that height to the Compose `NavigationBar`, to the covered spacer that keeps the inset while the native overlay is hidden, and to `FoodLiquidGlassNavigationBar`. Keep the four labels on one line. If Material 3 `NavigationBarItem` clips at `56.dp`, tighten the item padding and icon size so the icon and label still fit. Keep the current outer inset `spacing.md` / `spacing.xs`. The measured `LocalFoodBottomBarInset` follows the shorter bar automatically.

**Rationale**: The tall bar already shown in this feature uses the Material 3 default `80.dp`. That is why it looks taller than tab bars in other apps. Material 2 bottom navigation was `56.dp`, and a classic iOS tab bar is about `49` points plus the home indicator. `56.dp` is short enough to read as a typical phone tab bar, while still leaving room for an icon and a one-line label such as «Настройки». The outer inset was the first follow-up and stays. The second follow-up is the bar’s own height.

**Alternatives considered**: Keep `80.dp` and only shrink the outer gap. That is the change the person rejected. Use `64.dp`. Shorter than `80.dp`, but still taller than a typical compact tab bar. Drop the labels and show icons only. The spec keeps the four labels. Invent a one-off height per platform. One shared height keeps Android and iOS aligned.
