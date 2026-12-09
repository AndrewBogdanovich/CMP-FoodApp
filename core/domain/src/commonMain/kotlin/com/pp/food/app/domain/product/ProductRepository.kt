package com.pp.food.app.domain.product

import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    suspend fun ensureSeeded()

    fun observeCategories(): Flow<List<String>>

    /**
     * @param category null = all categories
     * @param query blank = no text filter; otherwise case-insensitive name contains
     */
    fun observeProducts(category: String?, query: String): Flow<List<Product>>

    suspend fun getById(id: Long): Product?
}

sealed class ProductRepositoryException(message: String, cause: Throwable? = null) :
    Exception(message, cause) {
    class SeedFailed(message: String, cause: Throwable? = null) :
        ProductRepositoryException(message, cause)
}
