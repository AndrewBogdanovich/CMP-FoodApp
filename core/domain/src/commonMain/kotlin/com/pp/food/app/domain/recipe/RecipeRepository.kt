package com.pp.food.app.domain.recipe

import kotlinx.coroutines.flow.Flow

data class PersonalRecipeDraft(
    val title: String,
    val description: String?,
    val category: String,
    val productIds: List<Long>,
    /**
     * Display names for product ids that may be missing from the catalog after a re-seed
     * (orphan links). Used on update so Save still works.
     */
    val productNameFallbacks: Map<Long, String> = emptyMap(),
    val steps: List<String>,
)

interface RecipeRepository {
    suspend fun ensureSeeded()

    fun observeRecipes(filter: RecipeListFilter): Flow<List<Recipe>>

    fun observeCategories(): Flow<List<String>>

    suspend fun getDetail(id: Long): RecipeDetail?

    suspend fun createPersonalRecipe(draft: PersonalRecipeDraft): Long

    suspend fun updatePersonalRecipe(id: Long, draft: PersonalRecipeDraft)

    suspend fun deletePersonalRecipe(id: Long)
}

sealed class RecipeRepositoryException(message: String, cause: Throwable? = null) :
    Exception(message, cause) {
    class SeedFailed(message: String, cause: Throwable? = null) :
        RecipeRepositoryException(message, cause)

    class PersonalRecipeInvalid(message: String) :
        RecipeRepositoryException(message)

    class PersonalRecipeNotFound(message: String = "Рецепт не найден") :
        RecipeRepositoryException(message)
}
