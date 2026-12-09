# Contract: Product Catalog Seed (007 extension)

**Authoring source**: `external_resources/products.xlsx` (sheet `products`) — **source of truth**  
**Runtime artifact**: generated `:core:data` payload `ProductsCatalogSeed`  
**Producer**: `scripts/import_products_xlsx.py`  
**Consumer**: `ProductCatalogSeeder`

Supersedes the column set in `006` seed contract for fields listed below; workflow unchanged.

## XLSX columns (input)

| Column | Required | Mapping |
|--------|----------|---------|
| `name` | yes | `Product.name` |
| `category` | yes | `Product.category` |
| `source_key` | no | Stable key; if blank → `normalize(category) + "|" + normalize(name)` |
| `brand` | no | `Product.brand` |
| `kcal` | no | `Product.kcal` |
| `protein_g` | no | `Product.proteinG` |
| `fat_g` | no | `Product.fatG` |
| `carbs_g` | no | `Product.carbsG` |
| `net_weight_g` | no | `Product.netWeightG` |
| `pack_text` | no | `Product.packText` |
| `id` | no | Ignored at runtime |

All other columns in the spreadsheet are **ignored**.

## Generated payload (logical)

```kotlin
object ProductsCatalogSeed {
    const val VERSION: String
    fun catalog(): SeedProductCatalog
}

data class SeedProductCatalog(
    val version: String,
    val products: List<SeedProduct>,
)

data class SeedProduct(
    val sourceKey: String,
    val name: String,
    val category: String,
    val brand: String?,
    val kcal: String?,
    val proteinG: String?,
    val fatG: String?,
    val carbsG: String?,
    val netWeightG: String?,
    val packText: String?,
)
```

## Transform rules

1. **sourceKey** = non-blank `source_key`, else `normalize(category) + "|" + normalize(name)`.
2. Skip rows with blank `name` or `category`.
3. Optional fields: blank → `null` in seed.
4. Duplicate `sourceKey` → last row wins (warn).
5. Strip characters illegal for generated Kotlin string literals (escape as today).
6. `VERSION` bumped on each successful import (e.g. `2026-12-09.1`).

## Versioning workflow

1. Ensure `external_resources/products.xlsx` is the full catalog.
2. Run importer → regenerate seed + new `VERSION`.
3. App seeder syncs on version mismatch (transactional upsert/delete by `source_key`).

## Non-goals

- Runtime Excel parsing
- Importing price, availability, URLs, allergens, ingredients, storage, images into seed for v1
