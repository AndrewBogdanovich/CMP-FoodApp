# Contract: Product Catalog Seed

**Authoring source**: `external_resources/products.xlsx` (sheet `products`) — **source of truth**  
**Runtime artifact**: generated `:core:data` payload `ProductsCatalogSeed` (version + products)  
**Producer**: `scripts/import_products_xlsx.py`  
**Consumer**: `ProductCatalogSeeder` in `:core:data`

Until the real spreadsheet is supplied, a small fixture workbook (or equivalent committed seed) MUST follow this contract so implement/tests can run. Replacing the file and re-running the importer must be enough to refresh the catalog.

## XLSX columns (input)

| Column | Required | Mapping |
|--------|----------|---------|
| `name` | yes | `Product.name` |
| `category` | yes | `Product.category` |
| `source_key` | no | Stable key; if blank → derive from `normalize(category) + "|" + normalize(name)` |
| `id` | no | Ignored at runtime (local DB assigns id); may exist in authoring sheets |

Extra columns in a future real file are ignored by the importer unless this contract is extended.

## Generated payload (logical)

```kotlin
object ProductsCatalogSeed {
    const val VERSION: String
    val products: List<SeedProduct>
}

data class SeedProduct(
    val sourceKey: String,
    val name: String,
    val category: String,
)
```

## Transform rules

1. **sourceKey** = provided non-blank `source_key`, else `normalize(category) + "|" + normalize(name)` (trim + collapse whitespace).
2. Skip rows with blank `name` or `category`.
3. Duplicate sourceKeys in one sheet → last row wins (importer logs warning).
4. `VERSION` bumped when content changes (e.g. date-based `2026-12-05.1`).

## Versioning workflow

1. Edit / replace `external_resources/products.xlsx`.
2. Run importer → regenerate seed + new `VERSION`.
3. Ship in app build; seeder syncs on version mismatch.

No in-app download of xlsx; no CMS.

## Non-goals

- Runtime Excel parsing
- Merging with store/delivery catalog
- Quantities, barcodes, nutrition columns in v1 (may be added later without changing SoT role of the file)
