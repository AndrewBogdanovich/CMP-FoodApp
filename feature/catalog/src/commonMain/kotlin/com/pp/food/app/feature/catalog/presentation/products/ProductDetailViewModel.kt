package com.pp.food.app.feature.catalog.presentation.products

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow

class ProductDetailViewModel(
    storeFactory: ProductDetailStoreFactory,
    productId: Long,
) : ViewModel() {
    private val store = storeFactory.create(productId)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ProductDetailStore.State> = store.stateFlow

    fun onIntent(intent: ProductDetailStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
