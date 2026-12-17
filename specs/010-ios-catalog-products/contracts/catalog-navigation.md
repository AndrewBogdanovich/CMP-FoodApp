# Contract: Catalog tab navigation

The Catalog tab is the only surface this feature changes. Callers outside `AppNavHost` do not build these route strings.

## Routes

| Entry | Route | Arguments |
|---|---|---|
| Catalog home | `catalog` | none |
| Product list | `catalog/products` | none |
| Product detail | `catalog/products/{productId}` | `productId` long |
| Store | `catalog/store/{slug}` | `slug` string, `evroopt` or `evroopt_super` |

`Routes.storeCatalog` MUST return `catalog/store/` plus the slug value. It MUST NOT return `catalog/` plus the slug value.

## Outcomes

- Navigating to `catalog/products` opens the product list and leaves it visible. It MUST NOT resolve to the store destination.
- Back from the product list returns to the Catalog home.
- Navigating to `catalog/store/evroopt` or `catalog/store/evroopt_super` opens that store.
- A store route whose slug is anything else, including `products`, returns to the Catalog home without crashing.
- Product detail from the product list still uses `catalog/products/{productId}`.
- The recipe product picker and the recipe `product/{productId}` route are not part of this contract.

## What stays put

`CatalogHomeScreen` still sends `OpenProductCatalog` and `OpenStore`. `ProductCatalogScreen` and `StoreCatalogScreen` keep their current content. No new empty state, search, or stored field.
