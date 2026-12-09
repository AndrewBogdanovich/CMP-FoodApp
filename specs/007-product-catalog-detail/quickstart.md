# Quickstart: Product Catalog Detail

**Feature**: `007-product-catalog-detail`

## Prerequisites

- Full `external_resources/products.xlsx` present (~8k products).
- Importer dependencies: `pip install openpyxl` (if needed).
- Android emulator/device and/or iOS simulator.

## Setup

```bash
# From repo root — regenerate seed after xlsx / importer changes
python3 scripts/import_products_xlsx.py \
  --input external_resources/products.xlsx \
  --output core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt
```

Build/run the CMP app as usual (Android Studio / Xcode / Gradle).

## Validation scenarios

### 1. Full catalog seeded (US1)

1. Fresh install or clear app data.
2. Launch app; wait for seed.
3. Open Catalog tab → product catalog list.
4. **Expect**: thousands of products / many categories; search finds a known name from the xlsx.
5. Kill and relaunch.
6. **Expect**: no obvious duplication (same search still single logical hits; category counts stable).

### 2. Standalone catalog + detail (US2 / US3)

1. Catalog tab → product catalog.
2. Filter by category and/or search.
3. Tap the **detail** control on a row (not only the row select if any).
4. **Expect**: full-screen detail with name + category; brand / KBJU / pack when present in source.
5. Back.
6. **Expect**: return to list.

### 3. Detail from recipe picker (US3)

1. Recipes → create personal recipe → open product picker.
2. Tap detail control on a product row.
3. **Expect**: full-screen detail; back returns to editor with picker still usable; selecting a product still adds it to the recipe separately from detail.

### 4. Missing optional fields

1. Open detail for a product known to lack brand or nutrition in the xlsx.
2. **Expect**: screen loads; absent fields omitted or marked unavailable; no crash.

### 5. Unknown id

1. If testable (debug) navigate to `product/{nonexistentId}`.
2. **Expect**: not-found state + back.

## References

- [data-model.md](./data-model.md)
- [contracts/product-catalog-seed.md](./contracts/product-catalog-seed.md)
- [contracts/navigation.md](./contracts/navigation.md)
- [spec.md](./spec.md)
