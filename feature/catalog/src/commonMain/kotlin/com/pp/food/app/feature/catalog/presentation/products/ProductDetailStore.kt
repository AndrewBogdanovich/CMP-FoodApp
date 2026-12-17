package com.pp.food.app.feature.catalog.presentation.products

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.address.DeliveryAddressRepository
import com.pp.food.app.domain.address.GeoPoint
import com.pp.food.app.domain.catalog.ChainAvailability
import com.pp.food.app.domain.catalog.ChainAvailabilityRepository
import com.pp.food.app.domain.catalog.ChainMark
import com.pp.food.app.domain.product.Product
import com.pp.food.app.domain.product.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface ProductDetailStore :
    Store<ProductDetailStore.Intent, ProductDetailStore.State, ProductDetailStore.Label> {
    sealed interface Intent {
        data object Retry : Intent
        data object SetAddress : Intent
    }

    data class State(
        val productId: Long,
        val product: Product? = null,
        val isLoading: Boolean = true,
        val notFound: Boolean = false,
        val error: String? = null,
        val marks: List<ChainAvailability> = emptyList(),
        val addressRequired: Boolean = false,
        val availabilityFailed: Boolean = false,
    )

    sealed interface Label {
        data object SetAddress : Label
    }
}

class ProductDetailStoreFactory(
    private val storeFactory: StoreFactory,
    private val productRepository: ProductRepository,
    private val deliveryAddressRepository: DeliveryAddressRepository,
    private val chainAvailabilityRepository: ChainAvailabilityRepository,
) {
    fun create(productId: Long): ProductDetailStore =
        object :
            ProductDetailStore,
            Store<ProductDetailStore.Intent, ProductDetailStore.State, ProductDetailStore.Label> by storeFactory.create(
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
        data class Address(val required: Boolean) : Msg
        data class Marks(val marks: List<ChainAvailability>) : Msg
    }

    private inner class ExecutorImpl(
        private val productId: Long,
    ) : CoroutineExecutor<
        ProductDetailStore.Intent,
        Action,
        ProductDetailStore.State,
        Msg,
        ProductDetailStore.Label,
        >() {
        private var addressJob: Job? = null
        private var marksJob: Job? = null
        private var generation: Int = 0
        private var location: GeoPoint? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Load -> onLoad()
            }
        }

        override fun executeIntent(intent: ProductDetailStore.Intent) {
            when (intent) {
                ProductDetailStore.Intent.Retry -> onLoad()
                ProductDetailStore.Intent.SetAddress -> onSetAddress()
            }
        }

        private fun onLoad() {
            if (addressJob == null) {
                addressJob = scope.launch { observeAddress() }
            }
            scope.launch {
                dispatch(Msg.Loading)
                try {
                    productRepository.ensureSeeded()
                    val product = productRepository.getById(productId)
                    if (product == null) {
                        dispatch(Msg.NotFound)
                    } else {
                        dispatch(Msg.Loaded(product))
                        requestMarks()
                    }
                } catch (error: Exception) {
                    dispatch(Msg.Failed(error.message ?: "Не удалось загрузить продукт"))
                }
            }
        }

        private suspend fun observeAddress() {
            deliveryAddressRepository.observeActive().collectLatest { address ->
                onAddressChanged(address?.let { GeoPoint(it.latitude, it.longitude) })
            }
        }

        private fun onAddressChanged(point: GeoPoint?) {
            generation += 1
            location = point
            dispatch(Msg.Address(required = point == null))
            if (point != null && state().product != null) {
                requestMarks()
            }
        }

        private fun requestMarks() {
            val point = location ?: return
            val product = state().product ?: return
            val requestGeneration = generation
            marksJob?.cancel()
            marksJob = scope.launch {
                val marks = chainAvailabilityRepository.marksFor(product.name, point)
                if (requestGeneration == generation) {
                    dispatch(Msg.Marks(marks))
                }
            }
        }

        private fun onSetAddress() {
            publish(ProductDetailStore.Label.SetAddress)
        }
    }

    private object ReducerImpl : Reducer<ProductDetailStore.State, Msg> {
        override fun ProductDetailStore.State.reduce(msg: Msg): ProductDetailStore.State =
            when (msg) {
                Msg.Loading -> copy(
                    isLoading = true,
                    error = null,
                    notFound = false,
                    marks = emptyList(),
                    availabilityFailed = false,
                )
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
                    marks = emptyList(),
                    availabilityFailed = false,
                )
                is Msg.Failed -> copy(
                    isLoading = false,
                    error = msg.message,
                    notFound = false,
                )
                is Msg.Address -> copy(
                    addressRequired = msg.required,
                    marks = emptyList(),
                    availabilityFailed = false,
                )
                is Msg.Marks -> copy(
                    marks = msg.marks,
                    availabilityFailed = msg.marks.any { availability ->
                        availability.mark == ChainMark.Unknown
                    },
                )
            }
    }
}
