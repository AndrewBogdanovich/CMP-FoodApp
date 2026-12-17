package com.pp.food.app.data.product

import com.pp.food.app.data.db.AppDatabase
import com.pp.food.app.domain.product.ProductRepositoryException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ProductCatalogSeeder(
    private val database: AppDatabase,
) {
    private val mutex = Mutex()

    suspend fun ensureSeeded() = mutex.withLock {
        val currentVersion = database.metaQueries
            .selectMeta(META_KEY_PRODUCTS_CATALOG_VERSION)
            .executeAsOneOrNull()

        if (currentVersion == ProductsCatalogSeed.VERSION) {
            return@withLock
        }

        try {
            val catalog = ProductsCatalogSeed.catalog()
            database.transaction {
                val seedKeys = catalog.products.map { it.sourceKey }.toSet()
                val existingKeys = database.productQueries
                    .selectAllSourceKeys()
                    .executeAsList()
                    .toSet()

                // Leave recipe_ingredient.product_id dangling; getDetail marks productUnavailable.
                for (key in existingKeys - seedKeys) {
                    database.productQueries.deleteBySourceKey(key)
                }

                for (seed in catalog.products) {
                    upsertProduct(seed)
                }

                database.metaQueries.upsertMeta(
                    META_KEY_PRODUCTS_CATALOG_VERSION,
                    ProductsCatalogSeed.VERSION,
                )
            }
        } catch (error: Exception) {
            throw ProductRepositoryException.SeedFailed(
                message = "Не удалось загрузить каталог продуктов",
                cause = error,
            )
        }
    }

    private fun upsertProduct(seed: SeedProduct) {
        val existing = database.productQueries
            .selectBySourceKey(seed.sourceKey)
            .executeAsOneOrNull()

        if (existing == null) {
            database.productQueries.insertProduct(
                source_key = seed.sourceKey,
                name = seed.name,
                category = seed.category,
                brand = seed.brand,
                kcal = seed.kcal,
                protein_g = seed.proteinG,
                fat_g = seed.fatG,
                carbs_g = seed.carbsG,
                net_weight_g = seed.netWeightG,
                volume_ml = seed.volumeMl,
                price_byn = seed.priceByn,
                pack_text = seed.packText,
                image_url = seed.imageUrl,
            )
        } else {
            database.productQueries.updateProductBySourceKey(
                name = seed.name,
                category = seed.category,
                brand = seed.brand,
                kcal = seed.kcal,
                protein_g = seed.proteinG,
                fat_g = seed.fatG,
                carbs_g = seed.carbsG,
                net_weight_g = seed.netWeightG,
                volume_ml = seed.volumeMl,
                price_byn = seed.priceByn,
                pack_text = seed.packText,
                image_url = seed.imageUrl,
                source_key = seed.sourceKey,
            )
        }
    }

    companion object {
        const val META_KEY_PRODUCTS_CATALOG_VERSION = "products_catalog_version"
    }
}
