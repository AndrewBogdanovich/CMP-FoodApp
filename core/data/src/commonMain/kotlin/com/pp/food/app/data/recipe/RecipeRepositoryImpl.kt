package com.pp.food.app.data.recipe

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.pp.food.app.data.db.AppDatabase
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.recipe.PersonalRecipeDraft
import com.pp.food.app.domain.recipe.Recipe
import com.pp.food.app.domain.recipe.RecipeDetail
import com.pp.food.app.domain.recipe.RecipeListFilter
import com.pp.food.app.domain.recipe.RecipeRepository
import com.pp.food.app.domain.recipe.RecipeRepositoryException
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RecipeRepositoryImpl(
    private val database: AppDatabase,
    private val dispatchers: DomainDispatchers,
    private val seeder: RecipeCatalogSeeder,
) : RecipeRepository {
    private val recipeQueries get() = database.recipeQueries
    private val ingredientQueries get() = database.recipeIngredientQueries
    private val stepQueries get() = database.recipeStepQueries
    private val productQueries get() = database.productQueries

    override suspend fun ensureSeeded() {
        withContext(dispatchers.io) {
            seeder.ensureSeeded()
        }
    }

    override fun observeRecipes(filter: RecipeListFilter): Flow<List<Recipe>> {
        val query = when (filter) {
            RecipeListFilter.All -> recipeQueries.selectAllOrdered()
            is RecipeListFilter.Category -> recipeQueries.selectByCategory(filter.name)
            RecipeListFilter.Mine -> recipeQueries.selectUserRecipes()
        }
        return query
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeCategories(): Flow<List<String>> =
        recipeQueries.selectDistinctCategories()
            .asFlow()
            .mapToList(dispatchers.io)

    override suspend fun getDetail(id: Long): RecipeDetail? =
        withContext(dispatchers.io) {
            val recipe = recipeQueries.selectById(id).executeAsOneOrNull()?.toDomain()
                ?: return@withContext null
            val ingredients = ingredientQueries
                .selectByRecipeId(id)
                .executeAsList()
                .map { row ->
                    val productMissing = row.product_id != null &&
                        productQueries.selectById(row.product_id).executeAsOneOrNull() == null
                    row.toDomain(productUnavailable = productMissing)
                }
            val steps = stepQueries
                .selectByRecipeId(id)
                .executeAsList()
                .map { it.toDomain() }
            RecipeDetail(
                recipe = recipe,
                ingredients = ingredients,
                steps = steps,
            )
        }

    override suspend fun createPersonalRecipe(draft: PersonalRecipeDraft): Long =
        withContext(dispatchers.io) {
            val normalized = validateDraft(draft, allowMissingProducts = false)
            database.transactionWithResult {
                val sourceKey = newUserSourceKey()
                recipeQueries.insertRecipe(
                    source_key = sourceKey,
                    title = normalized.title,
                    category = normalized.category,
                    description = normalized.description,
                    is_user = 1,
                    kcal = null,
                    protein = null,
                    fat = null,
                    carbs = null,
                    source_page = null,
                )
                val recipeId = recipeQueries.selectBySourceKey(sourceKey).executeAsOne().id
                replaceChildren(recipeId, normalized)
                recipeId
            }
        }

    override suspend fun updatePersonalRecipe(id: Long, draft: PersonalRecipeDraft) {
        withContext(dispatchers.io) {
            val normalized = validateDraft(draft, allowMissingProducts = true)
            database.transaction {
                val existing = recipeQueries.selectById(id).executeAsOneOrNull()
                    ?: throw RecipeRepositoryException.PersonalRecipeNotFound()
                if (existing.is_user == 0L) {
                    throw RecipeRepositoryException.PersonalRecipeNotFound(
                        "Нельзя изменить каталожный рецепт",
                    )
                }
                recipeQueries.updatePersonalRecipeById(
                    title = normalized.title,
                    category = normalized.category,
                    description = normalized.description,
                    id = id,
                )
                replaceChildren(id, normalized)
            }
        }
    }

    override suspend fun deletePersonalRecipe(id: Long) {
        withContext(dispatchers.io) {
            database.transaction {
                val existing = recipeQueries.selectById(id).executeAsOneOrNull()
                    ?: throw RecipeRepositoryException.PersonalRecipeNotFound()
                if (existing.is_user == 0L) {
                    throw RecipeRepositoryException.PersonalRecipeNotFound(
                        "Нельзя удалить каталожный рецепт",
                    )
                }
                recipeQueries.deletePersonalById(id)
            }
        }
    }

    private fun replaceChildren(recipeId: Long, draft: NormalizedDraft) {
        ingredientQueries.deleteByRecipeId(recipeId)
        draft.products.forEachIndexed { index, product ->
            ingredientQueries.insertIngredient(
                recipe_id = recipeId,
                position = index.toLong(),
                text = product.name,
                product_id = product.productId,
            )
        }

        stepQueries.deleteByRecipeId(recipeId)
        draft.steps.forEachIndexed { index, text ->
            stepQueries.insertStep(
                recipe_id = recipeId,
                position = index.toLong(),
                text = text,
            )
        }
    }

    private fun validateDraft(
        draft: PersonalRecipeDraft,
        allowMissingProducts: Boolean,
    ): NormalizedDraft {
        val title = draft.title.trim()
        if (title.isEmpty()) {
            throw RecipeRepositoryException.PersonalRecipeInvalid("Укажите название")
        }
        val category = draft.category.trim()
        if (category.isEmpty()) {
            throw RecipeRepositoryException.PersonalRecipeInvalid("Выберите категорию")
        }
        val description = draft.description?.trim()?.takeIf { it.isNotEmpty() }
        val productIds = draft.productIds.distinct()
        if (productIds.isEmpty()) {
            throw RecipeRepositoryException.PersonalRecipeInvalid("Добавьте хотя бы один продукт")
        }
        val products = productIds.map { id ->
            val row = productQueries.selectById(id).executeAsOneOrNull()
            if (row != null) {
                LinkedProduct(productId = row.id, name = row.name)
            } else if (allowMissingProducts) {
                val fallback = draft.productNameFallbacks[id]?.trim().orEmpty()
                if (fallback.isEmpty()) {
                    throw RecipeRepositoryException.PersonalRecipeInvalid(
                        "Продукт не найден в справочнике",
                    )
                }
                // Drop dangling id so the next save does not keep a dead FK.
                LinkedProduct(productId = null, name = fallback)
            } else {
                throw RecipeRepositoryException.PersonalRecipeInvalid(
                    "Продукт не найден в справочнике",
                )
            }
        }
        val steps = draft.steps.map { it.trim() }.filter { it.isNotEmpty() }
        if (steps.isEmpty()) {
            throw RecipeRepositoryException.PersonalRecipeInvalid("Добавьте хотя бы один шаг")
        }
        return NormalizedDraft(
            title = title,
            description = description,
            category = category,
            products = products,
            steps = steps,
        )
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun newUserSourceKey(): String = "user|${Uuid.random()}"

    private data class LinkedProduct(
        val productId: Long?,
        val name: String,
    )

    private data class NormalizedDraft(
        val title: String,
        val description: String?,
        val category: String,
        val products: List<LinkedProduct>,
        val steps: List<String>,
    )
}
