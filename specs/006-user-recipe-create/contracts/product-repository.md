# Contract: ProductRepository

**Package**: `com.pp.food.app.domain.product`  
**Impl**: `:core:data` → `ProductRepositoryImpl` (+ `ProductCatalogSeeder`)  
**Consumers**: `:feature:recipes` (editor / picker) via domain only

## Interface (logical)

```kotlin
interface ProductRepository {
    suspend fun ensureSeeded()

    fun observeCategories(): Flow<List<String>>

    /**
     * @param category null = all categories
     * @param query trim; blank = no text filter; otherwise name contains (case-insensitive)
     */
    fun observeProducts(category: String?, query: String): Flow<List<Product>>

    suspend fun getById(id: Long): Product?
}
```

## Behavioral contract

### `ensureSeeded`

1. Compare `meta.products_catalog_version` to generated seed `VERSION`.
2. If equal → return.
3. Else transactional sync: delete products whose `source_key` not in seed; upsert seed rows (same pattern as recipes).
4. On failure → `ProductSeedFailed` (domain).

### `observeCategories`

Distinct non-blank product categories, ascending. UI may add «Все» for picker.

### `observeProducts`

1. Emit on product table changes.
2. Category filter exact match when non-null.
3. Query filter on `name` when non-blank.
4. Order: `category ASC`, `name ASC`, `id ASC`.
5. Suggestions = same list (no separate suggest API in v1).

### `getById`

Unknown → null (editor uses for name snapshot / validation).

## Errors

| Type | When |
|------|------|
| `ProductSeedFailed` | Seed unreadable / transaction failed |

## Non-goals

- Linking to retail/store product IDs
- Remote search
- Creating products from the UI
