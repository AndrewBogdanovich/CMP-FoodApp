# Data Model: User Recipe Create

**Feature**: `006-user-recipe-create` | **Date**: 2026-12-05

## Domain entities

### Recipe (extended)

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | Nav arg |
| `sourceKey` | String | Catalog: `category\|title` normalized; user: `user\|{uuid}` |
| `title` | String | Required, non-blank |
| `category` | String | Culinary category (not «Мои») |
| `description` | String? | User recipes; null for seeded / unused |
| `isUser` | Boolean | Personal vs seeded catalog |
| `nutrition` | RecipeNutrition | Seeded may have values; personal → all null in v1 |
| `sourcePage` | Int? | Seeded only |

### RecipeDetail (extended)

| Field | Type | Notes |
|-------|------|--------|
| `recipe` | Recipe | Header |
| `ingredients` | List&lt;RecipeIngredient&gt; | Seeded: text lines; user: product-backed rows |
| `steps` | List&lt;RecipeStep&gt; | Ordered |

### RecipeIngredient (extended)

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | |
| `recipeId` | Long | |
| `position` | Int | 0-based |
| `text` | String | Display line; for user = product name snapshot |
| `productId` | Long? | Set for personal recipe links; null for seeded text ingredients |

### RecipeStep

Unchanged: `id`, `recipeId`, `position`, `text`.

### RecipeListFilter

| Value | Meaning |
|-------|---------|
| `All` | «Все категории» |
| `Category(name)` | Exact culinary `Recipe.category` |
| `Mine` | `isUser == true` («Мои») |

### Product

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | Local DB id |
| `sourceKey` | String | Stable import key |
| `name` | String | Display / search |
| `category` | String | Picker filter chip |

### ProductListFilter (presentation)

| Value | Meaning |
|-------|---------|
| `All` | No category predicate |
| `Category(name)` | Exact product category |

### Personal recipe write model

| Field | Validation |
|-------|------------|
| `title` | Non-blank |
| `description` | Optional |
| `category` | Non-blank; must be selectable from existing culinary categories at save time |
| `productIds` | Distinct, ≥1, each must exist (or allow stale id only on edit of orphan — prefer reject unknown on save) |
| `steps` | ≥1 non-blank texts; order preserved |

### ProductCatalogSourceVersion

Meta key `products_catalog_version` vs generated seed `VERSION`.

## Persistence (SQLDelight)

```sql
-- recipe: add columns (migration)
-- is_user INTEGER NOT NULL DEFAULT 0
-- description TEXT

-- recipe_ingredient: add
-- product_id INTEGER  -- nullable FK to product(id); ON DELETE SET NULL

CREATE TABLE product (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  source_key TEXT NOT NULL UNIQUE,
  name TEXT NOT NULL,
  category TEXT NOT NULL
);
```

### Query behavior

- Catalog seeder: upsert/delete **only** `is_user = 0` rows (and their ingredients/steps via cascade or explicit child replace).
- `observeRecipes(All)`: all rows, order category/title/id.
- `observeRecipes(Category)`: `category = ?`, any `is_user`.
- `observeRecipes(Mine)`: `is_user = 1`.
- `observeCategories`: distinct culinary `category` from all recipes (excludes virtual «Мои»).
- Product observe: filter by category + search `name` LIKE / contains (case-insensitive as platform allows).

## Relationships

```text
Product 1—* RecipeIngredient (optional)
Recipe 1—* RecipeIngredient
Recipe 1—* RecipeStep
Recipe.isUser distinguishes personal vs seeded
```

## State transitions (personal recipe)

```text
[Create form] --valid save--> Persisted --edit save--> Persisted
Persisted --confirm delete--> Gone
[Create/Edit] --cancel/back--> No write
```

## Migration notes

- Existing seeded rows: `is_user = 0`, `description = NULL`.
- Recipe catalog seeder must be updated in the same feature so re-seed cannot delete `is_user = 1`.
