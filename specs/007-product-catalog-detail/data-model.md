# Data Model: Product Catalog Detail

**Feature**: `007-product-catalog-detail` | **Date**: 2026-12-09

## Domain entities

### Product (extended)

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | Local DB id; nav arg for detail |
| `sourceKey` | String | Stable import key (UNIQUE) |
| `name` | String | Required; list + detail |
| `category` | String | Required; filter chip |
| `brand` | String? | Detail when non-blank |
| `kcal` | String? | Detail when non-blank |
| `proteinG` | String? | Detail when non-blank |
| `fatG` | String? | Detail when non-blank |
| `carbsG` | String? | Detail when non-blank |
| `netWeightG` | String? | Detail when non-blank |
| `packText` | String? | Detail when non-blank (human pack line) |

Display rule: treat blank/whitespace as absent.

### ProductListFilter (presentation — unchanged)

| Value | Meaning |
|-------|---------|
| `All` | No category predicate |
| `Category(name)` | Exact `Product.category` |

Query string: case-insensitive name contains (existing repository contract).

### ProductCatalogSourceVersion

Meta key `products_catalog_version` vs generated seed `VERSION` (unchanged mechanics; new VERSION when full xlsx imported).

## Persistence (SQLDelight)

```sql
-- migration 3.sqm (additive)
ALTER TABLE product ADD COLUMN brand TEXT;
ALTER TABLE product ADD COLUMN kcal TEXT;
ALTER TABLE product ADD COLUMN protein_g TEXT;
ALTER TABLE product ADD COLUMN fat_g TEXT;
ALTER TABLE product ADD COLUMN carbs_g TEXT;
ALTER TABLE product ADD COLUMN net_weight_g TEXT;
ALTER TABLE product ADD COLUMN pack_text TEXT;
```

`Product.sq`: extend `insertProduct` / `updateProductBySourceKey` to set all columns; `select*` return full row.

### Query behavior

- `observeCategories` / `observeProducts(category, query)` / `getById` — same semantics as 006; mappers include new fields.
- Seeder: upsert by `source_key`; delete keys missing from new seed; bump meta version.

## Validation / invariants

- Seed rows without `name` or `category` skipped (importer).
- Detail with unknown `id` → null from repository → not-found UI.
- Extra xlsx columns ignored by importer.

## Relationships

- `RecipeIngredient.productId` → `Product.id` (existing); orphan handling unchanged.
- No FK from product to stores/places in v1.
