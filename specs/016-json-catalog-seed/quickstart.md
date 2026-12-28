# Quickstart: Product Catalog JSON Seed

**Feature**: `016-json-catalog-seed`

## Prerequisites

- `external_resources/products.xlsx` present
- `pip install openpyxl` if needed
- Android emulator/device and/or iOS simulator

## Publish

From the repository root:

```bash
python3 scripts/import_products_xlsx.py
```

Or from `scripts/product_pipeline`:

```bash
python3 -m pipeline.cli import-seed
```

**Expect**:

- `core/data/src/commonMain/composeResources/files/products_catalog_seed.json` exists
- the JSON `version` matches `ProductsCatalogSeed.VERSION`
- `ProductsCatalogSeed.kt` has no product-list string
- a second publish with the same spreadsheet reports `changed=false` and leaves the version unchanged

## Automated checks

```bash
python3 -m unittest scripts.product_pipeline.tests.test_import_seed
./gradlew :core:data:testDebugUnitTest
```

**Expect**: import-seed version tests pass; the product JSON parse test accepts the seed shape.

## App checks

### 1. Fresh catalog load (US2)

1. Clear app data or use a fresh install.
2. Launch on Android and on iOS.
3. Open Catalog → products.
4. **Expect**: products from the JSON catalog appear offline.

### 2. Same version restart (US2)

1. Kill and relaunch with the same catalog version.
2. **Expect**: catalog still loads; products are not duplicated.

### 3. Screens unchanged (US3)

1. Search the catalog, open a product, open the recipe product picker.
2. **Expect**: the same screens and product fields as before this feature.

### 4. Broken JSON (edge)

1. Temporarily rename or empty the JSON file in a local build.
2. Launch.
3. **Expect**: the existing catalog-load failure, not a silent empty catalog.
4. Restore the file.

## References

- [data-model.md](./data-model.md)
- [contracts/product-catalog-seed.md](./contracts/product-catalog-seed.md)
- [contracts/product-catalog-publish.md](./contracts/product-catalog-publish.md)
- [spec.md](./spec.md)
