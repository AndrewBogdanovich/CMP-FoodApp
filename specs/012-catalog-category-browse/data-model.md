# Data Model: Catalog Category Browse

No new stored entity. Categories and products are the reference catalog. Search text is ephemeral.

## Category

| Field | Rule |
| --- | --- |
| Name | `Product.category`, compared as the stored string |
| Shown | Only when at least one product has that name, and the name is not blank |
| Order | Ascending name, the order `selectDistinctCategories` already returns |
| Picture | None. The card shows the name |

The card, the section, and the category grid are three views of one name. They do not each hold a copy that can drift.

## Reference product

Existing `Product`: `id`, `sourceKey`, `name`, `category`, `brand`, nutrition and pack fields, `imageUrl`. This feature reads `id`, `name`, `category`, and `imageUrl`. It does not write products.

Order inside a category is `name ASC, id ASC`.

## Category preview

| Field | Rule |
| --- | --- |
| Category | One shown category |
| Products | The first 10 products of that category, or all of them when there are fewer than 10 |
| Order | The category’s existing order. Not popularity and not recency |

«Все» is shown for every preview, including when the preview already holds every product of the category.

## Catalog root

`ProductCatalogStore.State`

| Field | Rule |
| --- | --- |
| `query` | Root search text. Empty means browse mode |
| `categories` | Shown category names, in category order |
| `previews` | Category name → preview products. Used only when `query` is blank |
| `searchResults` | Products whose names contain `query`, ignoring case, from every category. Used only when `query` is not blank |
| `marks` | Product id → chain marks for the current address. Absent or pending is not available |
| `visibleIds` | Product ids laid out on this screen |
| `addressRequired` | True when there is no active delivery address |
| `availabilityFailed` | True when a visible product has an unknown mark |
| `isLoading` / `error` | The existing catalog seed states |

Transitions:

| Event | Result |
| --- | --- |
| Query becomes non-blank | Show `searchResults`. Do not show cards or previews |
| Query cleared | Show cards and previews again |
| Address replaced | Drop `marks`, then load marks for `visibleIds` at the new coordinates. Categories and products stay |
| Address cleared | `addressRequired`, drop marks, no chain shown as available |
| Retry | Re-request unknown marks for `visibleIds`. Products stay |

## Category grid

`CategoryGridStore.State`

| Field | Rule |
| --- | --- |
| `category` | Decoded route argument. Fixed for this back-stack entry |
| `query` | Search text for this category only |
| `products` | Every product in `category` whose name contains `query`, ignoring case. Blank query means the whole category |
| `marks`, `visibleIds`, `addressRequired`, `availabilityFailed` | Same rules as the root, for this screen’s laid-out products |
| `isLoading` / `error` | The existing catalog seed states |

A category that matches no products shows «Ничего не найдено». It does not fall back to another category.

Transitions:

| Event | Result |
| --- | --- |
| Open from a card or «Все» | New entry, blank `query`, full category |
| Query edited | Replace `products` with that category’s matches. Do not change the root query |
| Back | Entry is popped. The root entry keeps its own `query` |
| Open product and back | This entry stays, so `query` and `products` stay |
| Address replaced or cleared | Same mark rules as the root |

## Chain availability

Unchanged from FOODA-13. For one product, one of Евроопт or Евроопт Супер, and one address: available, unavailable, or unknown. Unknown covers pending, failure, and “cannot be determined”, and is never shown as available. Marks are not stored on the product and do not filter `previews`, `searchResults`, or `products`.

## What is not stored

- A selected store
- Category artwork
- A new category or product
- The root query on the category entry, or the category query on the root entry
