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

interface ProductCatalogStore :
    Store<ProductCatalogStore.Intent, ProductCatalogStore.State, ProductCatalogStore.Label> {
    sealed interface Intent {
        data class QueryChanged(val query: String) : Intent
        data class CategorySelected(val category: String?) : Intent
        data class OpenProduct(val productId: Long) : Intent
        data object Retry : Intent
    }

    data class State(
        val categories: List<String> = emptyList(),
        val selectedCategory: String? = null,
        val query: String = "",
        val products: List<Product> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null,
    )

    sealed interface Label {
        data class OpenProduct(val productId: Long) : Label
    }
}

class ProductCatalogStoreFactory(
    private val storeFactory: StoreFactory,
    private val productRepository: ProductRepository,
) {
    fun create(): ProductCatalogStore =
        object :
            ProductCatalogStore,
            Store<ProductCatalogStore.Intent, ProductCatalogStore.State, ProductCatalogStore.Label> by storeFactory.create(
                name = "ProductCatalogStore",
                initialState = ProductCatalogStore.State(),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data class Categories(val categories: List<String>) : Msg
        data class Category(val category: String?) : Msg
        data class Query(val query: String) : Msg
        data class Products(val products: List<Product>) : Msg
        data class Loading(val loading: Boolean) : Msg
        data class Error(val message: String?) : Msg
    }

    private inner class ExecutorImpl :
        CoroutineExecutor<
            ProductCatalogStore.Intent,
            Action,
            ProductCatalogStore.State,
            Msg,
            ProductCatalogStore.Label,
            >() {
        private var productsJob: Job? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onInit()
            }
        }

        override fun executeIntent(intent: ProductCatalogStore.Intent) {
            when (intent) {
                is ProductCatalogStore.Intent.QueryChanged -> onQueryChanged(intent.query)
                is ProductCatalogStore.Intent.CategorySelected -> onCategorySelected(intent.category)
                is ProductCatalogStore.Intent.OpenProduct -> onOpenProduct(intent.productId)
                ProductCatalogStore.Intent.Retry -> onInit()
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
                observeProducts()
                scope.launch {
                    productRepository.observeCategories().collectLatest { categories ->
                        dispatch(Msg.Categories(categories))
                    }
                }
            }
        }

        private fun onQueryChanged(query: String) {
            dispatch(Msg.Query(query))
            observeProducts()
        }

        private fun onCategorySelected(category: String?) {
            dispatch(Msg.Category(category))
            observeProducts()
        }

        private fun observeProducts() {
            val category = state().selectedCategory
            val query = state().query
            productsJob?.cancel()
            productsJob = scope.launch {
                dispatch(Msg.Loading(true))
                productRepository.observeProducts(category, query).collectLatest { products ->
                    dispatch(Msg.Products(products))
                    dispatch(Msg.Loading(false))
                }
            }
        }

        private fun onOpenProduct(productId: Long) {
            publish(ProductCatalogStore.Label.OpenProduct(productId))
        }
    }

    private object ReducerImpl : Reducer<ProductCatalogStore.State, Msg> {
        override fun ProductCatalogStore.State.reduce(msg: Msg): ProductCatalogStore.State =
            when (msg) {
                is Msg.Categories -> copy(categories = msg.categories)
                is Msg.Category -> copy(selectedCategory = msg.category)
                is Msg.Query -> copy(query = msg.query)
                is Msg.Products -> copy(products = msg.products)
                is Msg.Loading -> copy(isLoading = msg.loading)
                is Msg.Error -> copy(error = msg.message)
            }
    }
}
