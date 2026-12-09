package com.pp.food.app.domain.recipe

data class RecipeIngredient(
    val id: Long,
    val recipeId: Long,
    val position: Int,
    val text: String,
    val productId: Long? = null,
    /** True when productId was set but the product is no longer in the reference catalog. */
    val productUnavailable: Boolean = false,
)
