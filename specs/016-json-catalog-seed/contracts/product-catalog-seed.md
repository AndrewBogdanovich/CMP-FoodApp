# Contract: Product Catalog JSON Seed

**Authoring source**: `external_resources/products.xlsx` — source of truth  
**Published catalog**: `core/data/src/commonMain/composeResources/files/products_catalog_seed.json`  
**Version marker**: `ProductsCatalogSeed.VERSION`  
**Consumer**: `ProductCatalogSeeder`

This contract replaces the generated Kotlin payload string from `007`. Product fields and local refresh rules stay the same.

## JSON shape

```json
{
  "version": "2026-12-09.4",
  "products": [
    {
      "sourceKey": "edostavka|2209389",
      "name": "…",
      "category": "…",
      "brand": null,
      "kcal": null,
      "proteinG": null,
      "fatG": null,
      "carbsG": null,
      "netWeightG": null,
      "volumeMl": null,
      "priceByn": null,
      "packText": null,
      "imageUrl": null
    }
  ]
}
```

`SeedProductCatalog` and `SeedProduct` keep these field names. Unknown JSON keys are ignored.

## Runtime read

1. Compare meta `products_catalog_version` to `ProductsCatalogSeed.VERSION`.
2. If they match, do not read the JSON file.
3. If they differ, read `files/products_catalog_seed.json`, decode it, and require `catalog.version == ProductsCatalogSeed.VERSION`.
4. Upsert and delete by `sourceKey` in one transaction, then store the new meta version.
5. Any read, parse, or version-mismatch error becomes the existing seed failure.

`catalog()` may become suspending because the file read is suspending. Callers stay inside `ensureSeeded()`.

## Non-goals

- Runtime spreadsheet parsing
- Recipe catalog JSON
- Catalog UI, search, or product-field changes
