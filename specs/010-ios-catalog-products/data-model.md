# Data Model: Open Catalog Products on iOS

No new stored data. FR-010 forbids anything that must survive restart. The entities below are the ones the spec already names; this feature only changes how the Catalog tab addresses the store.

## Catalog home

The Catalog tab start screen. It shows the «Продукты» card («Справочник для рецептов») and one card per store.

- Route: `catalog` (unchanged)
- Transitions: tap «Продукты» → product list; tap a store card → store catalog; back from either child → this screen

## Product list

The existing offline recipe product catalog, title «Продукты». Search, category chips, empty text «Ничего не найдено», loading, and error stay as they are.

- Route: `catalog/products` (unchanged)
- Detail route: `catalog/products/{productId}` (unchanged)
- Validation: opening this route must show this screen, including when the list body is empty, loading, or has no matches

## Store catalog

A retail store opened from a Catalog home card. Slugs stay `evroopt` and `evroopt_super` (`RetailPlaceSlug`). An unknown slug still returns to the Catalog home.

- Route: `catalog/store/{slug}` (was `catalog/{slug}`)
- Built only through `Routes.storeCatalog(slug)`, which inserts `slug.value`
- Relationship: must not be a match for the product list route

## State transitions

1. Catalog home → product list → Catalog home (back)
2. Catalog home → product list → product detail → product list (unchanged detail path)
3. Catalog home → store catalog → Catalog home (back)
4. Leave the Catalog tab and return: the tab starts at the Catalog home again, and «Продукты» opens the product list again
