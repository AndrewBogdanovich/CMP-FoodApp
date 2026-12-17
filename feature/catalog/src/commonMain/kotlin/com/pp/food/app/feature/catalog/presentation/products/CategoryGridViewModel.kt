package com.pp.food.app.feature.catalog.presentation.products

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class CategoryGridViewModel(
    storeFactory: CategoryGridStoreFactory,
    category: String,
) : ViewModel() {
    private val store = storeFactory.create(category)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<CategoryGridStore.State> = store.stateFlow

    val labels: Flow<CategoryGridStore.Label> = store.labels

    fun onIntent(intent: CategoryGridStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
