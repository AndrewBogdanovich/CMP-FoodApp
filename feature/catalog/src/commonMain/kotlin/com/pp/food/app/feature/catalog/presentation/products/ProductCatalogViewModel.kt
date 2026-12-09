package com.pp.food.app.feature.catalog.presentation.products

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class ProductCatalogViewModel(
    storeFactory: ProductCatalogStoreFactory,
) : ViewModel() {
    private val store = storeFactory.create()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ProductCatalogStore.State> = store.stateFlow

    val labels: Flow<ProductCatalogStore.Label> = store.labels

    fun onIntent(intent: ProductCatalogStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
