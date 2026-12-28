# Data Model: Product Catalog JSON Seed

This feature does not add a SQLDelight table or a domain entity. It changes the published catalog artifact and keeps the existing local product rows.

## Product spreadsheet

Maintained source of product rows: `external_resources/products.xlsx`.

Publishing reads the same columns as today: `name`, `category`, optional `source_key`, `brand`, `kcal`, `protein_g`, `fat_g`, `carbs_g`, `net_weight_g`, `volume_ml`, `price_byn`, `pack_text`, `image_url`.

The app does not open the spreadsheet.

## JSON catalog file

Published app catalog: `products_catalog_seed.json`.

| Field | Rule |
|-------|------|
| `version` | Non-blank catalog version string. Must equal `ProductsCatalogSeed.VERSION`. |
| `products` | Non-empty list of seed products after a successful publish. |

The file is UTF-8 JSON. Publishing replaces the whole file. The app only reads it.

## Seed product

One published product row. Field names stay the current seed names.

| Field | Rule |
|-------|------|
| `sourceKey` | Required stable id. |
| `name` | Required. |
| `category` | Required. |
| `brand` | Optional. Blank source cell → `null`. |
| `kcal` | Optional. |
| `proteinG` | Optional. |
| `fatG` | Optional. |
| `carbsG` | Optional. |
| `netWeightG` | Optional. |
| `volumeMl` | Optional. |
| `priceByn` | Optional. |
| `packText` | Optional. |
| `imageUrl` | Optional. |

Identity remains `sourceKey`. Duplicate spreadsheet keys keep the last row.

## Catalog version

Marker stored in three places that must agree after publishing:

1. `ProductsCatalogSeed.VERSION`
2. JSON `version`
3. After a successful seed, SQLDelight meta `products_catalog_version`

Format stays `YYYY-MM-DD.N`. If product rows are unchanged, the version stays unchanged.

## Local product catalog

Existing SQLDelight `product` rows and meta key `products_catalog_version`. Refresh rules stay:

- same version → do not read the JSON file again
- new version → upsert by `source_key`, delete local keys missing from the JSON file
- recipe ingredients that pointed at a removed product keep the existing unavailable behavior

## Relationships

- Spreadsheet → publishing → JSON catalog file + `ProductsCatalogSeed.VERSION`
- JSON catalog file → seeder → local product catalog
- Screens read only the local product catalog
