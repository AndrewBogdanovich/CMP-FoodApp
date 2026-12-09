package com.pp.food.app.feature.catalog.presentation.home

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.catalog.CatalogStoreCard
import com.pp.food.app.domain.catalog.RetailPlaceSlug

interface CatalogHomeStore :
    Store<CatalogHomeStore.Intent, CatalogHomeStore.State, CatalogHomeStore.Label> {
    sealed interface Intent {
        data class OpenStore(val slug: RetailPlaceSlug) : Intent
        data object OpenProductCatalog : Intent
    }

    data class State(
        val cards: List<CatalogStoreCard> = CatalogStores.cards,
    )

    sealed interface Label {
        data class OpenStore(val slug: RetailPlaceSlug) : Label
        data object OpenProductCatalog : Label
    }
}

class CatalogHomeStoreFactory(
    private val storeFactory: StoreFactory,
) {
    fun create(): CatalogHomeStore =
        object :
            CatalogHomeStore,
            Store<CatalogHomeStore.Intent, CatalogHomeStore.State, CatalogHomeStore.Label> by storeFactory.create(
                name = "CatalogHomeStore",
                initialState = CatalogHomeStore.State(),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Msg

    private inner class ExecutorImpl :
        CoroutineExecutor<
            CatalogHomeStore.Intent,
            Nothing,
            CatalogHomeStore.State,
            Msg,
            CatalogHomeStore.Label,
            >() {
        override fun executeIntent(intent: CatalogHomeStore.Intent) {
            when (intent) {
                is CatalogHomeStore.Intent.OpenStore -> onOpenStore(intent.slug)
                CatalogHomeStore.Intent.OpenProductCatalog -> onOpenProductCatalog()
            }
        }

        private fun onOpenStore(slug: RetailPlaceSlug) {
            publish(CatalogHomeStore.Label.OpenStore(slug))
        }

        private fun onOpenProductCatalog() {
            publish(CatalogHomeStore.Label.OpenProductCatalog)
        }
    }

    private object ReducerImpl : Reducer<CatalogHomeStore.State, Msg> {
        override fun CatalogHomeStore.State.reduce(msg: Msg): CatalogHomeStore.State = this
    }
}
