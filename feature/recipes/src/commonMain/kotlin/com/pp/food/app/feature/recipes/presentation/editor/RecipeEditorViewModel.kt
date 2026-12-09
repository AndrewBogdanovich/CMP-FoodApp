package com.pp.food.app.feature.recipes.presentation.editor

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class RecipeEditorViewModel(
    storeFactory: RecipeEditorStoreFactory,
    recipeId: Long?,
) : ViewModel() {
    private val store = storeFactory.create(recipeId)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<RecipeEditorStore.State> = store.stateFlow

    val labels: Flow<RecipeEditorStore.Label> = store.labels

    fun onIntent(intent: RecipeEditorStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
