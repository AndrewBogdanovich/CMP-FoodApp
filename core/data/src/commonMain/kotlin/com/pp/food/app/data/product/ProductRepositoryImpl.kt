package com.pp.food.app.data.product

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.pp.food.app.data.db.AppDatabase
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.product.Product
import com.pp.food.app.domain.product.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ProductRepositoryImpl(
    private val database: AppDatabase,
    private val dispatchers: DomainDispatchers,
    private val seeder: ProductCatalogSeeder,
) : ProductRepository {
    private val productQueries get() = database.productQueries

    override suspend fun ensureSeeded() {
        withContext(dispatchers.io) {
            seeder.ensureSeeded()
        }
    }

    override fun observeCategories(): Flow<List<String>> =
        productQueries.selectDistinctCategories()
            .asFlow()
            .mapToList(dispatchers.io)

    override fun observeProducts(category: String?, query: String): Flow<List<Product>> {
        val normalizedQuery = query.trim()
        val baseQuery = if (category == null) {
            productQueries.selectAllOrdered()
        } else {
            productQueries.selectByCategory(category)
        }
        return baseQuery
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows ->
                rows.asSequence()
                    .map { it.toDomain() }
                    .filter { product ->
                        normalizedQuery.isEmpty() ||
                            product.name.contains(normalizedQuery, ignoreCase = true)
                    }
                    .toList()
            }
    }

    override suspend fun getById(id: Long): Product? =
        withContext(dispatchers.io) {
            productQueries.selectById(id).executeAsOneOrNull()?.toDomain()
        }
}
