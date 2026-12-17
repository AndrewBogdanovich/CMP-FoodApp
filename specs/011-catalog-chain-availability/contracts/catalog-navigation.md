# Contract: Catalog navigation

Catalog is a bottom-nav tab. Its navigator starts on the reference product list.

## Routes

| Screen | Route | Arguments |
| --- | --- | --- |
| Product list | `catalog/products` | none. Start destination. |
| Product detail | `catalog/products/{productId}` | `productId` long |

`Routes.PRODUCT_CATALOG` and `Routes.CATALOG_PRODUCT_DETAIL` stay those strings. `Routes.catalogProductDetail` still returns `catalog/products/` plus the id.

Remove `Routes.CATALOG` (`catalog`) as a destination, `Routes.STORE_CATALOG`, and `Routes.storeCatalog`. Do not register `catalog/{slug}` or `catalog/store/{slug}`.

The recipe editor’s `product/{productId}` route is unchanged. It opens the same `ProductDetailScreen`.

## List

- Title «Продукты».
- No back control. This screen is the tab root.
- Search, category chips, empty state «Ничего не найдено», and the existing row content stay.
- Each visible row also shows Евроопт and Евроопт Супер with the mark from [chain-availability.md](./chain-availability.md).
- Opening a row still publishes `OpenProduct` and navigates to detail. Back from detail returns to the list with the same search and category.
- When there is no active address, a prompt says an address is needed and its action emits a label the shell handles by selecting the Address tab. The catalog navigator does not push the address flow.

## Detail

- Existing product fields stay.
- The same two chain marks are shown when the product loaded and an address is active.
- Not-found («Продукт не найден») shows no available chain.
- The same address prompt and shell label are used when there is no active address.
- Retry repeats the product load and the chain check. It does not leave the screen.

## Shell

`AppNavHost` switches `selectedTab` to Address when the catalog list or detail emits the set-address label. No other tab behavior changes.

## Removed

The store-card home and both per-store product lists cannot be opened. Their composables, stores, view models, and Koin registrations are deleted.
