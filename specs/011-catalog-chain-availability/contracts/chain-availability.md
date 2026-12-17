# Contract: Chain availability

Domain types and the two HTTP reads that implement [data-model.md](../data-model.md). Host `https://eda.yandex.by`. Unofficial consumer API, no account. Use the shared Ktor client. Ignore unknown JSON fields.

## Domain

```kotlin
enum class ChainMark { Available, Unavailable, Unknown }

data class ChainAvailability(
    val chain: RetailPlaceSlug,
    val mark: ChainMark,
)

interface ChainAvailabilityRepository {
    suspend fun marksFor(productName: String, location: GeoPoint): List<ChainAvailability>
}
```

`marksFor` returns one entry for `Evroopt` and one for `EvrooptSuper`. A failure of one chain sets that chain to `Unknown` and still returns the other. The method does not persist a selected store.

Name compare lives next to `ChainMark` as a pure function the data layer calls:

```kotlin
fun normalizeProductName(value: String): String

fun matchChainOffer(
    referenceName: String,
    hits: List<ChainOfferHit>,
    requestFailed: Boolean,
): ChainMark

data class ChainOfferHit(val name: String, val available: Boolean)
```

`requestFailed` is true for transport failure and non-2xx. Rules are research.md §4. `normalizeProductName` is trim, collapse whitespace, lowercase.

Pending is not in this contract. Callers that have not received a result yet show no `Available` mark.

## 1. Does the chain deliver here?

`GET /api/v2/catalog/{slug}?latitude={latitude}&longitude={longitude}`

`slug` is `evroopt` or `evroopt_super`.

Headers:

| Header | Value |
| --- | --- |
| `Accept` | `application/json` |
| `x-platform` | `desktop` |
| `X-Device-Id` | `food-app-poc-1` |
| `latitude` | the same latitude |
| `longitude` | the same longitude |

Read `payload.foundPlace.locationParams.availableByLocation` and `availableSlug`.

| Result | Next step |
| --- | --- |
| HTTP failure | That chain is `Unknown`. Do not search. |
| `availableByLocation == true` | Search `place_slug` = the brand slug. |
| else `availableSlug` is non-blank | Search `place_slug` = `availableSlug`. |
| else | That chain is `Unavailable` for this product. Do not search. |

Cache this outcome per latitude, longitude, and brand slug for the process.

## 2. Does that place offer the product?

`POST /api/v1/menu/search`

Headers: `Content-Type: application/json`, plus the same `x-platform`, `X-Device-Id`, `latitude`, and `longitude`.

```json
{
  "place_slug": "<serving slug from step 1>",
  "text": "<reference product name>"
}
```

`text` is the reference name as stored, not a shortened query.

Read every `blocks[].payload.products[]` element’s `name` and `available`. Missing `available` counts as available for the hit flag (`available != false`). Feed those hits to `matchChainOffer`. Ignore price, pictures, and ids.

Cache the resulting `ChainMark` per latitude, longitude, brand slug, and normalized reference name.

## UI words

Shown with the chain label, using existing `FoodTheme` text. No new design-system component. No price.

| Mark | Word |
| --- | --- |
| `Available` | есть |
| `Unavailable` | нет |
| `Unknown` | неизвестно |
| not loaded yet | no «есть»; a neutral pending cue is allowed |

When any visible product’s mark is `Unknown` after a failed call, the list offers retry for those checks. Detail retry repeats that product’s check. Retry does not clear the reference list.

## Out of scope

- `POST /api/v2/menu/goods` and `get-categories`
- Price, cart, checkout
- A third chain, or storing `availableSlug` as the person’s selected store
- Marks on recipe picker rows
- Filtering or sorting the reference list by mark
