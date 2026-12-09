package com.pp.food.app.feature.catalog.di

import com.pp.food.app.domain.catalog.RetailPlaceSlug
import com.pp.food.app.feature.catalog.presentation.home.CatalogHomeStoreFactory
import com.pp.food.app.feature.catalog.presentation.home.CatalogHomeViewModel
import com.pp.food.app.feature.catalog.presentation.products.ProductCatalogStoreFactory
import com.pp.food.app.feature.catalog.presentation.products.ProductCatalogViewModel
import com.pp.food.app.feature.catalog.presentation.products.ProductDetailStoreFactory
import com.pp.food.app.feature.catalog.presentation.products.ProductDetailViewModel
import com.pp.food.app.feature.catalog.presentation.store.StoreCatalogStoreFactory
import com.pp.food.app.feature.catalog.presentation.store.StoreCatalogViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val catalogModule = module {
    factoryOf(::CatalogHomeStoreFactory)
    viewModelOf(::CatalogHomeViewModel)

    factoryOf(::StoreCatalogStoreFactory)
    viewModel { (slug: RetailPlaceSlug) ->
        StoreCatalogViewModel(
            storeCatalogStoreFactory = get(),
            slug = slug,
        )
    }

    factoryOf(::ProductCatalogStoreFactory)
    viewModelOf(::ProductCatalogViewModel)

    factoryOf(::ProductDetailStoreFactory)
    viewModel { (productId: Long) ->
        ProductDetailViewModel(
            storeFactory = get(),
            productId = productId,
        )
    }
}
