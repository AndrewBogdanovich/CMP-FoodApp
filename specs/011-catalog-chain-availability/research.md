# Research: Catalog Chain Availability

## 1. Catalog entry

**Decision**: The Catalog tab’s start destination is the existing reference product list (`catalog/products`). It has no back control. Product detail stays at `catalog/products/{productId}`. The store-card home and `catalog/store/{slug}` are removed.

**Rationale**: The spec requires one tab action to land on «Продукты», and no reachable store list. The iOS bug in FOODA-12 was the store route `catalog/{slug}` winning over `catalog/products`. That store route goes away with the home, so the product route no longer needs a sibling wildcard.

**Alternatives considered**: Keep the home and auto-navigate forward. That leaves a dead screen and a back stack. Rename the list route to `catalog`. Unnecessary while `catalog/products` is already the list.

## 2. Do not page store menus

**Decision**: Delete `loadFirstPage` / `loadNextPage` and the `menu/goods` plus `get-categories` client. Chain checks must not download a store’s category pages.

**Rationale**: That client is the separate per-store product feed. The spec replaces it with marks on the reference list. Probed on 2026-12-09, `POST /api/v2/menu/goods` still returns hundreds of categories even for coordinates that do not get delivery, so it is also a poor address signal.

**Alternatives considered**: Match reference products by crawling both menus in the background. That is the feed the user asked to stop loading, and it does not scale to the seeded catalog.

## 3. Whether a chain delivers to the address

**Decision**: `GET https://eda.yandex.by/api/v2/catalog/{slug}?latitude=&longitude=` with the same latitude and longitude headers the app already sends. Read `payload.foundPlace.locationParams`.

| `availableByLocation` | `availableSlug` | Meaning |
| --- | --- | --- |
| true | ignored | The brand slug delivers. Search that slug. |
| false | non-blank | Another place of this brand delivers. Search `availableSlug`. |
| false | null or blank | The chain does not deliver. Every product is unavailable. Do not search. |

Brand slugs remain `evroopt` and `evroopt_super`. A warehouse slug from `availableSlug` is a request parameter, not a new chain and not a stored store.

**Rationale**: Probed 2026-12-09. Minsk (`53.9023, 27.5619`) returns `availableByLocation: true` for both brands. Moscow (`55.7558, 37.6173`) returns `availableByLocation: false` and `availableSlug: null`. Brest (`52.0976, 23.7341`) returns false on the brand slug and a warehouse slug (`evroopt_wqxsv`, `evroopt_wtkzl`). Searching the brand slug at Brest still returned a Minsk product, so a search hit alone must not mean “available at this address”.

**Alternatives considered**: Treat empty `menu/goods` categories as “no delivery”. The probe returned 496 categories for Moscow and for `0,0`. Trust `locationParams` instead.

## 4. Whether the chain offers that product

**Decision**: After a serving slug is known, `POST https://eda.yandex.by/api/v1/menu/search` with JSON `place_slug` and `text`. `text` is the reference product’s full name. Headers stay `x-platform: desktop`, `X-Device-Id: food-app-poc-1`, plus latitude and longitude.

Match rule, after trim, collapsed whitespace, and lowercase:

- The call fails (network, timeout, non-2xx) → **unknown**.
- No products in the response → **unavailable**.
- A product whose normalized name equals the reference name and `available` is not false → **available**.
- A product whose normalized name equals the reference name and `available` is false, and no equal name is available → **unavailable**.
- Products came back but none have the equal name → **unknown**.

One chain’s failure does not change the other chain. Price fields on the payload are ignored.

**Rationale**: Probed 2026-12-09. The full name «Молоко питьевое «Савушкин продукт» 1.5%» returned one product with that name and `available: true` for `evroopt` and for the Brest warehouse slug. The query `zzzznotaproduct999` returned HTTP 200 and zero products. A short query `молоко` returned hundreds of products, so the text must be the full reference name and the match must be exact. Unknown when names disagree keeps a fuzzy hit from being shown as in stock.

**Alternatives considered**: Substring match. It would mark the wrong product available. Barcode match. Reference keys are `ean|…` or `edostavka|…`, and this search payload is what the probe showed we can compare by name. Crawling categories to read `available`. Rejected in decision 2.

## 5. How many products to check

**Decision**: The list renders from the local reference catalog immediately. The screen reports the product ids currently laid out. The store requests marks only for those ids, and for the product open on detail. Results for a previous address are dropped. An in-memory cache in the repository, keyed by latitude, longitude, brand slug, and normalized name, avoids repeat calls while scrolling back. Coverage (`GET /catalog/{slug}`) is cached per coordinates and brand so each row does not repeat it.

**Rationale**: `observeProducts` already loads every matching reference row. Searching all of them would be thousands of calls. The spec allows a row to stay unmarked as available until its check finishes, and forbids hiding products because of marks.

**Alternatives considered**: Check only detail. The spec requires marks on visible list rows. Persist the cache. Marks are derived and must follow the address; a process cache is enough.

## 6. No address, retry, and the Address tab

**Decision**: With no active address, the stores do not call the network. No chain is available. The list and detail show a prompt whose action asks the shell to switch to the Address tab. A failed check stays unknown and can be retried without clearing the reference products.

**Rationale**: Tabs are separate navigators. The feature must not embed the address flow. `AppNavHost` already owns `selectedTab`.

**Alternatives considered**: Push the address picker onto the catalog back stack. That duplicates the Address tab and fights the separate nav hosts.

## 7. What stays untouched

**Decision**: Recipe picker rows do not show marks and are not edited. The shared `ProductDetailScreen` used from the recipe editor may show the same marks, because it is the same detail. Do not add `SelectedStoreRepository` or change meal-plan ordering. FOODA-9 and FOODA-10 stay separate.

**Rationale**: Those items are out of scope. Nothing in the app writes a selected store today; this feature must not start.

**Alternatives considered**: Hide marks on detail when opened from the picker. That forks one screen for a non-goal.
