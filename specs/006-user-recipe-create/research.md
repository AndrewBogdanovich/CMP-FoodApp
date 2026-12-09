# Research: User Recipe Create

**Feature**: `006-user-recipe-create` | **Date**: 2026-12-05

## 1. Personal recipes vs seeded catalog storage

**Decision**: Store personal recipes in the same `recipe` table with `is_user = 1` (and nullable/optional `description`). Catalog seeder upsert/delete only rows where `is_user = 0`.

**Rationale**: Spec requires one list experience with culinary chips + «Мои». Shared table keeps `observeRecipes` / detail navigation simple. Current `RecipeCatalogSeeder` deletes keys missing from seed — without an ownership flag it would wipe user recipes on every re-seed.

**Alternatives considered**:
- Separate `user_recipe` tables — clearer isolation, but duplicates list/detail query paths and chip merging
- `source_key` prefix `user|` only — fragile; seeder must special-case string prefixes forever

## 2. List filter for «Мои»

**Decision**: Introduce domain `RecipeListFilter`: `All`, `Category(name)`, `Mine`. Home chips: «Все категории», culinary names from `observeCategories()` (distinct categories across recipes, including user), plus «Мои». «Мои» is not stored as `category = "Мои"`.

**Rationale**: Matches brainstorm (culinary category from catalog categories + visibility under «Мои»). Avoids colliding with a real culinary category named «Мои».

**Alternatives considered**:
- Force `category = "Мои"` on save — conflicts with FR culinary category choice (spec 5-B)
- Separate «Мои» tab — out of scope; chips already exist on list

## 3. Ingredients: product links vs free text

**Decision**: Extend `recipe_ingredient` with nullable `product_id`. Seeded recipes keep `text` lines and `product_id = null`. Personal recipes store `product_id` (+ denormalized `text` = product name at link time for orphan display). No quantity columns in v1.

**Rationale**: Spec forbids free-text ingredients for personal recipes but seeded catalog still uses text lines (004). One table avoids parallel ingredient models; denormalized name satisfies “unavailable product” edge case.

**Alternatives considered**:
- Separate `recipe_product` link table only for users — cleaner FK story, more mappers
- Replace all ingredients with products only — would break 004 seeded text ingredients

## 4. Product reference catalog (not store catalog)

**Decision**: New `product` entity + `ProductRepository` + SQLDelight `product` table + generated `ProductsCatalogSeed` from `external_resources/products.xlsx` via `scripts/import_products_xlsx.py`. Independent of `:feature:catalog` / retail API products.

**Rationale**: Spec explicitly separates reference products from shop listings. Mirror 004 seed workflow (xlsx SoT → generated payload → versioned seeder) for consistency and offline CMP.

**Alternatives considered**:
- Runtime parse xlsx — rejected by constitution/stack simplicity and iOS parity
- Reuse Euroopt/store products — wrong dataset and requires network

## 5. Product xlsx not yet available

**Decision**: Define seed contract with minimum columns `name`, `category` (+ optional stable `source_key` / `id`). Ship a small fixture `external_resources/products.xlsx` (or generated fixture seed) so implement/tests can proceed; replace file and re-import when the real spreadsheet arrives without changing app runtime shape.

**Rationale**: Spec assumes file later; plan must not block. Same versioning workflow as recipes.

**Alternatives considered**:
- Hard-code products in Kotlin until file arrives — harder to keep SoT discipline
- Block feature on file — conflicts with “делай дальше” / YAGNI-friendly fixture

## 6. Create/edit UI ownership

**Decision**: `:feature:recipes` owns `RecipeEditorScreen` (create + edit) and product bottom sheet UI. Home only adds app-bar navigation + «Мои» chip. Detail gains edit/delete entry points when `recipe.isUser`.

**Rationale**: Editor is closer to detail than to Home list; avoids bloating HomeStore. One editor Store for create/edit (id null vs id set).

**Alternatives considered**:
- New `:feature:recipe-editor` module — premature for one screen
- Editor inside Home — mixes list and large form state

## 7. Product picker state

**Decision**: Product picker is a modal bottom sheet driven by editor intents (open/close, query, category filter, toggle selection). Prefer a focused `ProductPicker` component + editor Store handling picker intents (or a small nested store if editor state becomes unreadable — only if needed).

**Rationale**: YAGNI — one Store first; constitution requires named intent handlers, not a dump in `when`.

**Alternatives considered**:
- Separate ProductPickerStore always — more wiring before proven need
- Navigate to full-screen picker — worse UX than requested bottom sheet

## 8. Validation

**Decision**: Enforce save rules in domain use case or repository write API: non-blank title, ≥1 product link, ≥1 non-blank step, category in allowed culinary set (from distinct catalog/user categories already used — practically: non-blank category chosen from `observeCategories()` union, and for first user recipe when only seeded categories exist, those categories). Description optional/blank → store null or empty consistently (prefer null).

**Rationale**: Spec FR-003; keep UI from being sole validator.

## 9. Delete confirmation

**Decision**: Presentation-level confirm dialog before calling `deletePersonalRecipe(id)`. No soft-delete in v1.

**Rationale**: Spec FR-013; KISS.
