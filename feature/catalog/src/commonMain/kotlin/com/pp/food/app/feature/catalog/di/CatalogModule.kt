package com.pp.food.app.feature.catalog.di

import com.pp.food.app.feature.catalog.presentation.products.CategoryGridStoreFactory
import com.pp.food.app.feature.catalog.presentation.products.CategoryGridViewModel
import com.pp.food.app.feature.catalog.presentation.products.ProductCatalogStoreFactory
import com.pp.food.app.feature.catalog.presentation.products.ProductCatalogViewModel
import com.pp.food.app.feature.catalog.presentation.products.ProductDetailStoreFactory
import com.pp.food.app.feature.catalog.presentation.products.ProductDetailViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val catalogModule = module {
    factoryOf(::ProductCatalogStoreFactory)
    viewModelOf(::ProductCatalogViewModel)

    factoryOf(::CategoryGridStoreFactory)
    viewModel { (category: String) ->
        CategoryGridViewModel(
            storeFactory = get(),
            category = category,
        )
    }

    factoryOf(::ProductDetailStoreFactory)
    viewModel { (productId: Long) ->
        ProductDetailViewModel(
            storeFactory = get(),
            productId = productId,
        )
    }
}
