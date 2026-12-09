package com.pp.food.app.feature.catalog.presentation.products

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.product.Product
import com.pp.food.app.domain.product.ProductRepository
import kotlinx.coroutines.launch

interface ProductDetailStore :
    Store<ProductDetailStore.Intent, ProductDetailStore.State, Nothing> {
    sealed interface Intent {
        data object Retry : Intent
    }

    data class State(
        val productId: Long,
        val product: Product? = null,
        val isLoading: Boolean = true,
        val notFound: Boolean = false,
        val error: String? = null,
    )
}

class ProductDetailStoreFactory(
    private val storeFactory: StoreFactory,
    private val productRepository: ProductRepository,
) {
    fun create(productId: Long): ProductDetailStore =
        object :
            ProductDetailStore,
            Store<ProductDetailStore.Intent, ProductDetailStore.State, Nothing> by storeFactory.create(
                name = "ProductDetailStore",
                initialState = ProductDetailStore.State(productId = productId),
                bootstrapper = SimpleBootstrapper(Action.Load),
                executorFactory = { ExecutorImpl(productId) },
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Load : Action
    }

    private sealed interface Msg {
        data object Loading : Msg
        data class Loaded(val product: Product) : Msg
        data object NotFound : Msg
        data class Failed(val message: String) : Msg
    }

    private inner class ExecutorImpl(
        private val productId: Long,
    ) : CoroutineExecutor<ProductDetailStore.Intent, Action, ProductDetailStore.State, Msg, Nothing>() {
        override fun executeAction(action: Action) {
            when (action) {
                Action.Load -> onLoad()
            }
        }

        override fun executeIntent(intent: ProductDetailStore.Intent) {
            when (intent) {
                ProductDetailStore.Intent.Retry -> onLoad()
            }
        }

        private fun onLoad() {
            scope.launch {
                dispatch(Msg.Loading)
                try {
                    productRepository.ensureSeeded()
                    val product = productRepository.getById(productId)
                    if (product == null) {
                        dispatch(Msg.NotFound)
                    } else {
                        dispatch(Msg.Loaded(product))
                    }
                } catch (error: Exception) {
                    dispatch(Msg.Failed(error.message ?: "Не удалось загрузить продукт"))
                }
            }
        }
    }

    private object ReducerImpl : Reducer<ProductDetailStore.State, Msg> {
        override fun ProductDetailStore.State.reduce(msg: Msg): ProductDetailStore.State =
            when (msg) {
                Msg.Loading -> copy(isLoading = true, error = null, notFound = false)
                is Msg.Loaded -> copy(
                    isLoading = false,
                    product = msg.product,
                    notFound = false,
                    error = null,
                )
                Msg.NotFound -> copy(
                    isLoading = false,
                    product = null,
                    notFound = true,
                    error = null,
                )
                is Msg.Failed -> copy(
                    isLoading = false,
                    error = msg.message,
                    notFound = false,
                )
            }
    }
}
