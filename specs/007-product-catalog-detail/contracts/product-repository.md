# Contract: ProductRepository (007)

**Owner**: `:core:domain` interface / `:core:data` impl  
**Consumers**: `:feature:catalog` (list + detail), `:feature:recipes` (picker)

## API (unchanged surface)

```kotlin
interface ProductRepository {
    suspend fun ensureSeeded()
    fun observeCategories(): Flow<List<String>>
    fun observeProducts(category: String?, query: String): Flow<List<Product>>
    suspend fun getById(id: Long): Product?
}
```

- `category == null` → all categories.
- `query` blank → no name filter; else case-insensitive contains on `name`.
- `getById` → `null` if missing (detail not-found).

## Product payload

Returned `Product` MUST include extended optional fields per [data-model.md](../data-model.md). Callers treat blank/null as absent for UI.

## Seeding

`ensureSeeded()` compares meta `products_catalog_version` to `ProductsCatalogSeed.VERSION` and upserts/deletes per [product-catalog-seed.md](./product-catalog-seed.md). Failures surface as `ProductRepositoryException.SeedFailed`.

## Non-goals

- Write APIs for user-created products
- Pagination API in v1 (SQL filter/search sufficient)
- Remote sync
