package com.pp.food.app.domain.recipe

sealed class RecipeListFilter {
    data object All : RecipeListFilter()
    data class Category(val name: String) : RecipeListFilter()
    data object Mine : RecipeListFilter()
}
