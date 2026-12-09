package com.pp.food.app.data.recipe

import com.pp.food.app.data.db.AppDatabase
import com.pp.food.app.domain.recipe.RecipeRepositoryException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RecipeCatalogSeeder(
    private val database: AppDatabase,
) {
    private val mutex = Mutex()

    suspend fun ensureSeeded() = mutex.withLock {
        val currentVersion = database.metaQueries
            .selectMeta(META_KEY_RECIPES_CATALOG_VERSION)
            .executeAsOneOrNull()

        if (currentVersion == RecipesCatalogSeed.VERSION) {
            return
        }

        try {
            val catalog = RecipesCatalogSeed.catalog()
            database.transaction {
                val seedKeys = catalog.recipes.map { it.sourceKey }.toSet()
                val existingKeys = database.recipeQueries
                    .selectAllCatalogSourceKeys()
                    .executeAsList()
                    .toSet()

                for (key in existingKeys - seedKeys) {
                    database.recipeQueries.deleteBySourceKey(key)
                }

                for (seed in catalog.recipes) {
                    upsertRecipe(seed)
                }

                database.metaQueries.upsertMeta(
                    META_KEY_RECIPES_CATALOG_VERSION,
                    RecipesCatalogSeed.VERSION,
                )
            }
        } catch (error: Exception) {
            throw RecipeRepositoryException.SeedFailed(
                message = "Не удалось загрузить каталог рецептов",
                cause = error,
            )
        }
    }

    private fun upsertRecipe(seed: SeedRecipe) {
        val existing = database.recipeQueries
            .selectBySourceKey(seed.sourceKey)
            .executeAsOneOrNull()

        val recipeId = if (existing == null) {
            database.recipeQueries.insertRecipe(
                source_key = seed.sourceKey,
                title = seed.title,
                category = seed.category,
                description = null,
                is_user = 0,
                kcal = seed.kcal,
                protein = seed.protein,
                fat = seed.fat,
                carbs = seed.carbs,
                source_page = seed.sourcePage?.toLong(),
            )
            database.recipeQueries.selectBySourceKey(seed.sourceKey).executeAsOne().id
        } else if (existing.is_user != 0L) {
            // Never overwrite personal recipes that somehow share a key.
            return
        } else {
            database.recipeQueries.updateRecipeBySourceKey(
                title = seed.title,
                category = seed.category,
                description = null,
                is_user = 0,
                kcal = seed.kcal,
                protein = seed.protein,
                fat = seed.fat,
                carbs = seed.carbs,
                source_page = seed.sourcePage?.toLong(),
                source_key = seed.sourceKey,
            )
            existing.id
        }

        database.recipeIngredientQueries.deleteByRecipeId(recipeId)
        seed.ingredients.forEachIndexed { index, text ->
            database.recipeIngredientQueries.insertIngredient(
                recipe_id = recipeId,
                position = index.toLong(),
                text = text,
                product_id = null,
            )
        }

        database.recipeStepQueries.deleteByRecipeId(recipeId)
        seed.steps.forEachIndexed { index, text ->
            database.recipeStepQueries.insertStep(
                recipe_id = recipeId,
                position = index.toLong(),
                text = text,
            )
        }
    }

    companion object {
        const val META_KEY_RECIPES_CATALOG_VERSION = "recipes_catalog_version"
    }
}
