# Research: Catalog Category Browse

## 1. Catalog root layout

**Decision**: With an empty search, `ProductCatalogScreen` is one scrolling grid. Category cards are the first cells. After the cards, each category is a full-width header (name and «Все») and a full-width horizontal row of at most 10 products. A non-empty search replaces those cells with product cells only. The search field, the address prompt, and retry stay above the scroller.

**Rationale**: The spec asks for every category card first, then the same categories again with a one-row preview. One lazy grid scrolls both. A non-lazy wrap of every card would measure categories that are off screen.

**Alternatives considered**: Keep the current vertical list and add a chip. That is the layout this feature replaces. A separate horizontal strip of cards above a second vertical list nests two vertical scrollers.

## 2. Where the first 10 come from

**Decision**: Do not add a SQL query. `selectDistinctCategories` is the card and section order (`category ASC`, blank names excluded). `selectAllOrdered` and `selectByCategory` both use `category ASC, name ASC, id ASC`. The root store observes `observeProducts(category = null, query)` and, when the query is blank, groups that list by category and takes 10. The category screen observes `observeProducts(category, query)` and shows the whole list.

**Rationale**: The first 10 of a category in the full ordered list are the same 10 `selectByCategory` returns. The repository already trims the query and matches `product.name` without case. The spec’s search is that match.

**Alternatives considered**: A new `LIMIT 10` query per category. That is a second source of order for a cap `take(10)` already expresses. Loading every product is the cost the catalog list already pays.

## 3. Category route

**Decision**: Add `catalog/category/{category}`. The argument is one percent-encoded path segment of the raw category name, including spaces, commas, and `/`. Read it back with the matching decode. Keep `catalog/products` as the start destination and `catalog/products/{productId}` as detail. Do not register `catalog/{category}`.

**Rationale**: On iOS, Navigation Compose 2.9.2 ranks a one-segment wildcard `catalog/{slug}` above the literal `catalog/products`, then an unknown slug pops the tab. A three-segment `catalog/category/...` does not compete with the two-segment root or with `catalog/products/{productId}`, whose second segment is the literal `products`. Encoding keeps a category that contains `/` as one segment.

**Alternatives considered**: Pass the name only in memory on the previous entry. The grid would break if that entry were recreated. Use the product id of the first product as the route. The category name is the identity the spec uses.

## 4. Two stores

**Decision**: `ProductCatalogStore` owns the root: categories, previews, root query, search results, marks for products laid out on that screen, `addressRequired`, and `availabilityFailed`. `CategoryGridStore` is created with the decoded category name and owns that screen’s query, products, and the same mark and address fields. Each ViewModel is scoped to its `NavBackStackEntry`.

**Rationale**: Back from detail must restore the opener’s search text (spec FR-008). A single store would mix the root query with the grid query. The existing detail store already restores itself the same way.

**Alternatives considered**: One store with a selected category, and the grid as a mode of the root. Popping detail would still work, but opening the grid would overwrite the root, and «Все» could not keep an independent query.

## 5. Marks

**Decision**: Reuse `ChainAvailabilityRepository`, `ChainMarks`, and the detail store. The root and the grid report the product ids of laid-out cells, including search results and preview rows, and request marks only for those ids. Pending is not «есть». No address hides available marks and shows the existing prompt; the prompt’s label still asks `AppNavHost` to select the Address tab. Retry repeats unknown marks and leaves products on screen.

**Rationale**: FOODA-13 already defines the mark. This feature only changes where products are shown.

**Alternatives considered**: Check every preview product even when the section is off screen. The spec requires marks on products the person can see, and the current list already limits work to laid-out rows.

## 6. Grid columns and chrome

**Decision**: Product grids and the category-card cells use `GridCells.Adaptive` with a 160dp minimum. Do not use `GridCells.Fixed` with two or more columns. The product cell is a feature composable `CatalogProductTile` (`FoodCard`, existing product image request, name, `ChainMarks`). «Все» is a Material text button tinted with `FoodTheme`, not a new design-system component. Both scrollable screens use `rememberFoodAppBarScrollBehavior` on `FoodScaffold` and `FoodTopAppBar`.

**Rationale**: The design-system detekt rule rejects a fixed multi-column grid because it breaks on a narrow phone. The tile is catalog-specific because it includes chain marks, so it stays next to `ChainMarks` instead of moving into `:core:ui`. `FoodSpacing` has no grid-minimum token; 160dp is the minimum the grid rule already documents.

**Alternatives considered**: A new `FoodProductTile` in `:core:ui`. Nothing outside Catalog shows chain marks. A fixed two-column grid. It fails the design-system rule.

## 7. What is not rebuilt

**Decision**: No change to `ProductRepository`, `ChainAvailabilityRepository`, product detail fields, the recipe route `product/{productId}`, or `ProductPickerBottomSheet`. The chip row is removed only from `ProductCatalogScreen`. `MetaChip` stays for recipes and other screens.

**Rationale**: The spec keeps search matching, chain rules, detail, and the picker. The chips were the old way to pick a category on this screen.
