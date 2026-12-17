package com.pp.food.app.feature.catalog.presentation.products

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.product.Product
import com.pp.food.app.domain.product.ProductRepository
import com.pp.food.app.domain.product.ProductRepositoryException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface CategoryGridStore :
    Store<CategoryGridStore.Intent, CategoryGridStore.State, CategoryGridStore.Label> {
    sealed interface Intent {
        data class QueryChanged(val query: String) : Intent
        data class OpenProduct(val productId: Long) : Intent
        data object Retry : Intent
    }

    data class State(
        val category: String,
        val query: String = "",
        val appliedQuery: String = "",
        val products: List<Product> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null,
    )

    sealed interface Label {
        data class OpenProduct(val productId: Long) : Label
    }
}

class CategoryGridStoreFactory(
    private val storeFactory: StoreFactory,
    private val productRepository: ProductRepository,
) {
    fun create(category: String): CategoryGridStore =
        object :
            CategoryGridStore,
            Store<CategoryGridStore.Intent, CategoryGridStore.State, CategoryGridStore.Label> by storeFactory.create(
                name = "CategoryGridStore",
                initialState = CategoryGridStore.State(category = category),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = { ExecutorImpl(category) },
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data class Query(val query: String) : Msg
        data class Products(val query: String, val products: List<Product>) : Msg
        data class Loading(val loading: Boolean) : Msg
        data class Error(val message: String?) : Msg
    }

    private inner class ExecutorImpl(
        private val category: String,
    ) : CoroutineExecutor<
            CategoryGridStore.Intent,
            Action,
            CategoryGridStore.State,
            Msg,
            CategoryGridStore.Label,
            >() {
        private var productsJob: Job? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onInit()
            }
        }

        override fun executeIntent(intent: CategoryGridStore.Intent) {
            when (intent) {
                is CategoryGridStore.Intent.QueryChanged -> onQueryChanged(intent.query)
                is CategoryGridStore.Intent.OpenProduct -> onOpenProduct(intent.productId)
                CategoryGridStore.Intent.Retry -> onInit()
            }
        }

        private fun onInit() {
            scope.launch {
                dispatch(Msg.Loading(true))
                try {
                    productRepository.ensureSeeded()
                    dispatch(Msg.Error(null))
                } catch (error: ProductRepositoryException.SeedFailed) {
                    dispatch(Msg.Error(error.message ?: "Не удалось загрузить каталог продуктов"))
                    dispatch(Msg.Loading(false))
                    return@launch
                } catch (error: Exception) {
                    dispatch(Msg.Error(error.message ?: "Не удалось загрузить каталог продуктов"))
                    dispatch(Msg.Loading(false))
                    return@launch
                }
                observeProducts(state().query)
            }
        }

        private fun onQueryChanged(query: String) {
            dispatch(Msg.Query(query))
            observeProducts(query)
        }

        private fun observeProducts(query: String) {
            productsJob?.cancel()
            productsJob = scope.launch {
                productRepository.observeProducts(category, query).collectLatest { products ->
                    if (state().query != query) return@collectLatest
                    dispatch(Msg.Products(query, products))
                    dispatch(Msg.Loading(false))
                }
            }
        }

        private fun onOpenProduct(productId: Long) {
            publish(CategoryGridStore.Label.OpenProduct(productId))
        }
    }

    private object ReducerImpl : Reducer<CategoryGridStore.State, Msg> {
        override fun CategoryGridStore.State.reduce(msg: Msg): CategoryGridStore.State =
            when (msg) {
                is Msg.Query -> copy(query = msg.query)
                is Msg.Products -> copy(products = msg.products, appliedQuery = msg.query)
                is Msg.Loading -> copy(isLoading = msg.loading)
                is Msg.Error -> copy(error = msg.message)
            }
    }
}
