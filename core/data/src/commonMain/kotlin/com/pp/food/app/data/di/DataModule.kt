package com.pp.food.app.data.di

import com.pp.food.app.data.address.DeliveryAddressRepositoryImpl
import com.pp.food.app.data.address.GeocodingRepositoryImpl
import com.pp.food.app.data.catalog.ChainAvailabilityRepositoryImpl
import com.pp.food.app.data.db.DatabaseDriverFactory
import com.pp.food.app.data.db.createAppDatabase
import com.pp.food.app.data.network.createHttpClient
import com.pp.food.app.data.prefs.AppPreferences
import com.pp.food.app.data.prefs.PreferencesPathProducer
import com.pp.food.app.data.prefs.createDataStore
import com.pp.food.app.data.product.ProductCatalogSeeder
import com.pp.food.app.data.product.ProductRepositoryImpl as ReferenceProductRepositoryImpl
import com.pp.food.app.data.recipe.RecipeCatalogSeeder
import com.pp.food.app.data.recipe.RecipeRepositoryImpl
import com.pp.food.app.data.settings.ThemeRepositoryImpl
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.address.DeliveryAddressRepository
import com.pp.food.app.domain.address.ObserveActiveDeliveryAddress
import com.pp.food.app.domain.address.GeocodingRepository
import com.pp.food.app.domain.catalog.ChainAvailabilityRepository
import com.pp.food.app.domain.product.ProductRepository as ReferenceProductRepository
import com.pp.food.app.domain.recipe.RecipeRepository
import com.pp.food.app.domain.settings.ThemeRepository
import org.koin.dsl.module

val dataModule = module {
    single { DomainDispatchers() }
    single { createHttpClient() }
    single { createAppDatabase(get<DatabaseDriverFactory>()) }
    single { createDataStore { get<PreferencesPathProducer>().producePath() } }
    single { AppPreferences(get()) }
    single { RecipeCatalogSeeder(get()) }
    single { ProductCatalogSeeder(get()) }
    single<DeliveryAddressRepository> { DeliveryAddressRepositoryImpl(get(), get()) }
    factory { ObserveActiveDeliveryAddress(get()) }
    single<GeocodingRepository> { GeocodingRepositoryImpl(get(), get()) }
    single<ChainAvailabilityRepository> { ChainAvailabilityRepositoryImpl(get(), get()) }
    single<ReferenceProductRepository> {
        ReferenceProductRepositoryImpl(get(), get(), get())
    }
    single<RecipeRepository> { RecipeRepositoryImpl(get(), get(), get()) }
    single<ThemeRepository> { ThemeRepositoryImpl(get()) }
}
