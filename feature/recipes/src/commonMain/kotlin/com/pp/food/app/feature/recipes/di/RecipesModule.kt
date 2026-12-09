package com.pp.food.app.feature.recipes.di

import com.pp.food.app.feature.recipes.presentation.detail.RecipeDetailStoreFactory
import com.pp.food.app.feature.recipes.presentation.detail.RecipeDetailViewModel
import com.pp.food.app.feature.recipes.presentation.editor.RecipeEditorStoreFactory
import com.pp.food.app.feature.recipes.presentation.editor.RecipeEditorViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val recipesModule = module {
    factoryOf(::RecipeDetailStoreFactory)
    factoryOf(::RecipeEditorStoreFactory)
    viewModel { (recipeId: Long) ->
        RecipeDetailViewModel(
            recipeDetailStoreFactory = get(),
            recipeId = recipeId,
        )
    }
    viewModel { (recipeId: Long?) ->
        RecipeEditorViewModel(
            storeFactory = get(),
            recipeId = recipeId,
        )
    }
}
