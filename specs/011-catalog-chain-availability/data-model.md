# Data Model: Catalog Chain Availability

No new table and no new preference. Reference products and delivery addresses stay as they are.

## Reference product

Unchanged `domain.product.Product`: `id`, `sourceKey`, `name`, `category`, and the existing optional fields. Chain availability is not a column. The list still comes from `ProductRepository.observeProducts(category, query)`.

## Delivery address

Unchanged `DeliveryAddress`. Absence of an active address means no chain may be marked available. Coordinates used for a check are `latitude` and `longitude` of the active address. `displayLine()` is not required on the product row.

## Retail chain

Unchanged `RetailPlaceSlug`:

| Value | Label |
| --- | --- |
| `evroopt` | Евроопт |
| `evroopt_super` | Евроопт Супер |

Both are always reported. The person does not pick one. A warehouse slug returned as `availableSlug` is not a third chain and is not stored.

## Chain mark

`ChainMark` in `domain.catalog`:

| Value | Meaning |
| --- | --- |
| `Available` | The chain delivers to the active coordinates, and a search hit has the same normalized name with `available != false`. |
| `Unavailable` | The chain does not deliver here, or the serving place has no product with that name, or the equal-name hit is not available. |
| `Unknown` | The coverage call or the search failed, or the search returned products but none with the equal name. |

Pending is not a `ChainMark`. It is the absence of a mark for the current address. The UI must not present pending as `Available`.

Normalization for the name compare: trim, collapse internal whitespace to a single space, then lowercase. The same function is used on the reference name and on each search hit.

## Chain availability

One result per chain for one product name and one `GeoPoint`:

- `chain`: `RetailPlaceSlug`
- `mark`: `ChainMark`

`ChainAvailabilityRepository.marksFor(productName, location)` returns both chains. It does not throw away a successful chain because the other failed. It does not persist the result. An in-memory cache may reuse a result for the same coordinates, brand, and normalized name until the process drops it. A new coordinate pair is a cache miss.

## Screen state

`ProductCatalogStore` keeps the existing categories, query, and reference products. It adds:

- `addressRequired`: true when there is no active address
- `marks`: product id → both chain marks, only for the current address
- `availabilityFailed`: true when a finished mark for a visible product is `Unknown` because a call failed, so retry is offered

Changing the address clears `marks` before new results are applied. Search and category changes do not clear reference-product identity rules: the SQL list is still the list. Marks for ids no longer on screen may stay in memory; they must not add or remove rows.

`ProductDetailStore` keeps the loaded reference product and adds the two marks for that product and the current address, plus the same `addressRequired` flag. Not-found detail has no marks and no available chain.

## Transitions

```text
no address
  → addressRequired, no network, no Available marks

address set
  → rows visible, marks pending
  → coverage for each brand
       closed → Unavailable for that brand (no search)
       serves → search full product name on the serving slug
            match → Available or Unavailable
            failure or ambiguous names → Unknown

address replaced
  → drop marks from the previous coordinates, then the address-set path

retry
  → repeat coverage and search for chains that are Unknown
  → leave reference products on screen
```

## Validation

- A mark is never `Available` without an active address, a serving place, and an equal normalized name.
- `Unknown` is never displayed as available.
- Marks do not change which reference products match the current search and category.
- Browsing catalog does not write a selected store.
