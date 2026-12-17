# Contract: Catalog browse

The Catalog tab starts on the category browse screen. Chain marks follow [specs/011-catalog-chain-availability/contracts/chain-availability.md](../../011-catalog-chain-availability/contracts/chain-availability.md). This feature does not change that contract.

## Routes

| Screen | Route | Arguments |
| --- | --- | --- |
| Category browse | `catalog/products` | none. Start destination. |
| Category grid | `catalog/category/{category}` | `category` string, one percent-encoded path segment of the raw category name |
| Product detail | `catalog/products/{productId}` | `productId` long |

`Routes.PRODUCT_CATALOG` and `Routes.CATALOG_PRODUCT_DETAIL` stay. Add `Routes.CATEGORY_GRID` and `Routes.categoryGrid(category)`.

Encoding is UTF-8 percent-encoding in common code. The helper encodes before `navigate` and decodes the argument it reads. A category that contains a space, a comma, or `/` is still one segment.

Do not register `catalog/{category}`, `catalog/{slug}`, or `catalog/store/{slug}`.

The recipe editor’s `product/{productId}` route is unchanged. It opens the same `ProductDetailScreen`.

## Browse

- Title «Продукты». No back control.
- Search field above the scroller.
- Empty query: adaptive grid. First cells are one `FoodCard` per shown category, text is the category name, no category image. Then, in the same category order, a full-width header and a full-width horizontal row.
- Header: category name and a text button «Все». «Все» is shown even when the row has fewer than 10 products.
- Row: at most the first 10 products of that category (`Category preview` in data-model.md). Each cell is `CatalogProductTile`.
- Non-empty query: the same screen replaces cards, headers, and rows with an adaptive grid of `searchResults`. The search field stays. The title stays «Продукты».
- Clearing the query restores the cards and rows.
- Empty search says «Ничего не найдено».
- Seed failure keeps the existing error and retry.
- Opening a card or «Все» navigates to `Routes.categoryGrid` for that name.
- Opening a tile navigates to `Routes.catalogProductDetail`.

## Category grid

- Title is the category name. Back pops to browse.
- Own search field above an adaptive grid of that category’s products.
- Search does not change the browse query and does not show products from other categories.
- Empty results say «Ничего не найдено».
- Opening a tile navigates to `Routes.catalogProductDetail`. Back returns to this entry, with the same query.
- The ViewModel is scoped to this back-stack entry.

## Product tile

`CatalogProductTile` shows the product image when `imageUrl` is present, the product name, and `ChainMarks` when marks are supplied. It does not show a price. It does not repeat the category name. A missing mark list means the address is absent and the tile shows no chain as «есть». An empty mark list means the check has not finished: `ChainMarks` shows «…», not «есть».

## Marks and address

Visible product ids on the browse screen and on the category grid are reported to that screen’s store. The store calls `ChainAvailabilityRepository.marksFor` only for those ids, the same way the catalog list does today. Detail is unchanged.

`addressRequired` shows the existing address prompt and a control that emits the set-address label. `availabilityFailed` shows «Повторить проверку». Neither control pushes the address flow inside the catalog navigator.

`AppNavHost` sets `selectedTab` to Address when browse, the category grid, or catalog detail emits that label. The recipe detail path keeps the same callback it has now.

## Left alone

- `ChainAvailabilityRepository` and its HTTP calls
- `ProductRepository` queries
- Product detail fields and the not-found copy «Продукт не найден»
- `ProductPickerBottomSheet` and `MetaChip` outside this screen
- No selected store is written
