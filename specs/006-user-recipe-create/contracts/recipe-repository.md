# Contract: RecipeRepository (extended)

**Package**: `com.pp.food.app.domain.recipe`  
**Impl**: `:core:data` → `RecipeRepositoryImpl` (+ `RecipeCatalogSeeder` updated)  
**Consumers**: `:feature:home`, `:feature:recipes`

## Interface (logical)

```kotlin
sealed class RecipeListFilter {
    data object All : RecipeListFilter()
    data class Category(val name: String) : RecipeListFilter()
    data object Mine : RecipeListFilter()
}

data class PersonalRecipeDraft(
    val title: String,
    val description: String?,
    val category: String,
    val productIds: List<Long>,  // order = ingredient order
    val steps: List<String>,      // non-blank after trim
)

interface RecipeRepository {
    suspend fun ensureSeeded()

    fun observeRecipes(filter: RecipeListFilter): Flow<List<Recipe>>

    fun observeCategories(): Flow<List<String>>

    suspend fun getDetail(id: Long): RecipeDetail?

    /** Creates personal recipe; returns new id. Validates draft. */
    suspend fun createPersonalRecipe(draft: PersonalRecipeDraft): Long

    /** Updates existing personal recipe only. */
    suspend fun updatePersonalRecipe(id: Long, draft: PersonalRecipeDraft)

    /** Deletes personal recipe only; no-op or error if not user / missing. */
    suspend fun deletePersonalRecipe(id: Long)
}
```

Breaking change vs 004: `observeRecipes(category: String?)` → `observeRecipes(filter: RecipeListFilter)`. Call sites (HomeStore) must migrate.

## Behavioral contract

### Catalog `ensureSeeded`

1. Same version check as 004.
2. Upsert/delete **only** recipes with `is_user = 0`.
3. Must **never** delete or overwrite `is_user = 1` rows.

### `observeRecipes`

| Filter | Predicate |
|--------|-----------|
| `All` | all rows |
| `Category(name)` | `category = name` |
| `Mine` | `is_user = 1` |

Order: `category ASC`, `title ASC`, `id ASC`.

### `observeCategories`

Distinct non-blank culinary categories from **all** recipes (user + seeded). Does **not** emit «Мои» or «Все категории».

### `createPersonalRecipe` / `updatePersonalRecipe`

1. Validate: non-blank title; non-blank category; `productIds` size ≥ 1; ≥ 1 step with non-blank text after trim.
2. Persist `is_user = 1`, nutrition nulls, `source_key = user|{uuid}` on create (stable on update).
3. Replace ingredients: one row per productId with `product_id` set and `text` = current product name (or keep prior snapshot if product missing on update — prefer fail create if product missing; on update allow missing product by keeping snapshot text and nulling id if FK set null).
4. Replace steps by position.
5. Description: blank → null.

### `deletePersonalRecipe`

1. If id missing or `is_user = 0` → domain error or no-op (prefer explicit failure for wrong id; ignore/fail for seeded).
2. Cascade delete ingredients/steps.

### `getDetail`

Unchanged ordering rules; include `description`, `isUser`, ingredient `productId`.

## Errors (domain)

| Type | When |
|------|------|
| `RecipeSeedFailed` | Catalog seed failed (004) |
| `PersonalRecipeInvalid` | Validation failed |
| `PersonalRecipeNotFound` | Update/delete/edit target missing or not user |

No Android/iOS/SQL types on this interface.
