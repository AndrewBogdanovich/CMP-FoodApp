# Research: Open Catalog Products on iOS

## Decision: Move the store route off `catalog/{slug}`

**Decision**: Change the store destination from `catalog/{slug}` to `catalog/store/{slug}`. Keep the product list at `catalog/products` and product detail at `catalog/products/{productId}`. Leave `CatalogHomeStore`, `ProductCatalogScreen`, and `StoreCatalogScreen` unchanged.

**Rationale**: The Catalog tab registers three paths under the same prefix:

- `catalog/products` — product list, no arguments
- `catalog/products/{productId}` — product detail
- `catalog/{slug}` — store (`evroopt`, `evroopt_super`)

`navigate("catalog/products")` matches both the literal list route and `catalog/{slug}` with `slug = products`. Navigation Compose 2.9.2 on non-Android (`navigation-common` commonMain `NavDeepLink.parsePath`) sets `isExactDeepLink` with `uriRegex.contains(Regex(".*"))`. That regex matches every pattern, so the flag stays false for every route. `DeepLinkMatch.compareTo` in `NavDestination.nonAndroid.kt` then prefers the match with more arguments. The store route (one argument) outranks the literal list route (empty argument bundle).

The store destination treats an unknown slug as a mistake and calls `popBackStack()`. `RetailPlaceSlug.fromValue("products")` is null, so the tab returns to the Catalog home immediately. That is the reported “screen does not open” behavior. It is not a crash and not a missing click: `CatalogHomeStore` already publishes `OpenProductCatalog`, and the same `FoodCard` path opens stores.

On Android the same library line uses a string contains-check, so the literal route stays exact and wins. Android already opens the list. This feature does not need an Android-only code path.

`catalog/products/{productId}` has an extra segment, so the one-segment store pattern does not take detail. Detail is left as it is.

Putting a literal child next to `catalog/{one segment}` will hit the same iOS ranking again. Moving the wildcard to `catalog/store/{slug}` removes the collision for the product list and for any later single-segment `catalog/…` route.

**Alternatives considered**:

- Rename only the product list (for example `productCatalog`) and leave `catalog/{slug}` in place. Fixes this one tap, and the next literal under `catalog/` breaks the same way. Rejected.
- Teach the store screen to forward `slug = products` to the product list. Hides the mis-route and couples the store screen to the product catalog. Rejected.
- Exclude `products` with a custom `NavType` or a slug denylist. More code than a route rename, and it stays specific to one word. Rejected.
- Patch or upgrade Navigation Compose so `isExactDeepLink` is a real exact-match flag. The defect is in the dependency; upgrading is a stack change outside this bug, and a route that cannot collide does not need the library to rank matches. Rejected for v1.
- Add a `:composeApp` commonTest that builds a `NavGraph` and asserts the winner. The app module has no test source set. The check is one manual pass on the iOS simulator (see `quickstart.md`). Rejected for v1.

## Decision: Keep the unknown-slug pop

**Decision**: When a store route opens with a slug other than `evroopt` or `evroopt_super`, the tab still pops back to the Catalog home.

**Rationale**: That pop is correct for a bad store link. After the route move, `catalog/products` no longer arrives there, so the pop stops closing the product list.

**Alternatives considered**:

- Remove the pop and show an error on the store screen. Out of scope; the spec does not ask for a new error state.

## Decision: No saved-route migration

**Decision**: Do not migrate a restored back stack from `catalog/{slug}` to `catalog/store/{slug}`.

**Rationale**: Store routes are not a public deep link. A process restore that still holds the old store route can fail to resolve once after upgrade; the Catalog tab starts again at the Catalog home. The product list route string does not change.

**Alternatives considered**:

- Accept both the old and the new store patterns. Keeps the colliding pattern registered, so iOS can still prefer it for `catalog/products`. Rejected.
