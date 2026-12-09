package com.pp.food.app.feature.recipes.presentation.detail

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class RecipeDetailViewModel(
    recipeDetailStoreFactory: RecipeDetailStoreFactory,
    recipeId: Long,
) : ViewModel() {
    private val store = recipeDetailStoreFactory.create(recipeId)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<RecipeDetailStore.State> = store.stateFlow

    val labels: Flow<RecipeDetailStore.Label> = store.labels

    fun onIntent(intent: RecipeDetailStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
