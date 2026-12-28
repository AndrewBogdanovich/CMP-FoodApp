# Contract: Product Catalog Publish

**Commands**:

- `python3 scripts/import_products_xlsx.py`
- `python3 -m pipeline.cli import-seed` from `scripts/product_pipeline`

Both commands publish the same artifacts.

## Outputs

| Artifact | Content |
|----------|---------|
| `core/data/src/commonMain/composeResources/files/products_catalog_seed.json` | `{ "version", "products" }` |
| `core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt` | Small reader plus `VERSION`. No product list. |

## Rules

1. Read products from the spreadsheet with the current column mapping.
2. If no products are parsed, stop and leave the previous JSON file and version untouched.
3. Compare canonical product rows with the current JSON `products` list.
4. If the rows match and both artifacts exist, leave the JSON file and `VERSION` unchanged.
5. If the rows differ, or the JSON file is missing, write a new JSON file and a new `VERSION`.
6. `VERSION` / JSON `version` format stays `YYYY-MM-DD.N`.
7. Do not write the product list into Kotlin source.

## CLI compatibility

`--input` / `--xlsx` still select the spreadsheet. `--output` / `--seed` may still point at `ProductsCatalogSeed.kt`. Publishing also writes the JSON file next to the data module resources. A seed-path override used by tests must not write the product list back into Kotlin.
