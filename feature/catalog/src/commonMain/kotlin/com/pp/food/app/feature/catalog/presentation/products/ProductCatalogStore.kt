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
        data class OpenCategory(val category: String) : Intent
        data class OpenProduct(val productId: Long) : Intent
        data object Retry : Intent
    }

    data class CategoryPreview(
        val category: String,
        val products: List<Product>,
    )

    data class State(
        val query: String = "",
        val searchQueryApplied: String = "",
        val categories: List<String> = emptyList(),
        val previews: List<CategoryPreview> = emptyList(),
        val searchResults: List<Product> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null,
    )

    sealed interface Label {
        data class OpenCategory(val category: String) : Label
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
        data class Previews(val previews: List<ProductCatalogStore.CategoryPreview>) : Msg
        data class Query(val query: String) : Msg
        data class SearchResults(val query: String, val products: List<Product>) : Msg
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
        private var catalogJob: Job? = null
        private var searchJob: Job? = null
        private var categoriesJob: Job? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onInit()
            }
        }

        override fun executeIntent(intent: ProductCatalogStore.Intent) {
            when (intent) {
                is ProductCatalogStore.Intent.QueryChanged -> onQueryChanged(intent.query)
                is ProductCatalogStore.Intent.OpenCategory -> onOpenCategory(intent.category)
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
                startCategoryObservation()
                observeCatalog()
                val query = state().query
                if (query.isNotBlank()) {
                    observeSearch(query)
                }
            }
        }

        private fun startCategoryObservation() {
            if (categoriesJob != null) return
            categoriesJob = scope.launch {
                productRepository.observeCategories().collectLatest { categories ->
                    dispatch(Msg.Categories(categories))
                }
            }
        }

        private fun observeCatalog() {
            catalogJob?.cancel()
            catalogJob = scope.launch {
                productRepository.observeProducts(category = null, query = "").collectLatest { products ->
                    dispatch(Msg.Previews(categoryPreviews(products)))
                    dispatch(Msg.Loading(false))
                }
            }
        }

        private fun onQueryChanged(query: String) {
            dispatch(Msg.Query(query))
            searchJob?.cancel()
            searchJob = null
            if (query.isNotBlank()) {
                observeSearch(query)
            }
        }

        private fun observeSearch(query: String) {
            searchJob?.cancel()
            searchJob = scope.launch {
                productRepository.observeProducts(category = null, query = query).collectLatest { products ->
                    if (state().query != query) return@collectLatest
                    dispatch(Msg.SearchResults(query, products))
                }
            }
        }

        private fun onOpenCategory(category: String) {
            publish(ProductCatalogStore.Label.OpenCategory(category))
        }

        private fun onOpenProduct(productId: Long) {
            publish(ProductCatalogStore.Label.OpenProduct(productId))
        }
    }

    private object ReducerImpl : Reducer<ProductCatalogStore.State, Msg> {
        override fun ProductCatalogStore.State.reduce(msg: Msg): ProductCatalogStore.State =
            when (msg) {
                is Msg.Categories -> copy(categories = msg.categories.filter { it.isNotBlank() })
                is Msg.Previews -> copy(previews = msg.previews)
                is Msg.Query -> copy(
                    query = msg.query,
                    searchResults = if (msg.query.isBlank()) emptyList() else searchResults,
                    searchQueryApplied = if (msg.query.isBlank()) "" else searchQueryApplied,
                )
                is Msg.SearchResults -> copy(
                    searchResults = msg.products,
                    searchQueryApplied = msg.query,
                )
                is Msg.Loading -> copy(isLoading = msg.loading)
                is Msg.Error -> copy(error = msg.message)
            }
    }
}

internal fun categoryPreviews(products: List<Product>): List<ProductCatalogStore.CategoryPreview> {
    val grouped = linkedMapOf<String, MutableList<Product>>()
    for (product in products) {
        if (product.category.isBlank()) continue
        val bucket = grouped.getOrPut(product.category) { mutableListOf() }
        if (bucket.size < 10) {
            bucket.add(product)
        }
    }
    return grouped.map { (category, items) ->
        ProductCatalogStore.CategoryPreview(category, items.toList())
    }
}
