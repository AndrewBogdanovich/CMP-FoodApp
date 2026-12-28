package com.pp.food.app.data.product

import foodapp.core.data.generated.resources.Res
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Catalog version marker. Product rows live in
 * composeResources/files/products_catalog_seed.json, published by
 * scripts/import_products_xlsx.py.
 */
internal object ProductsCatalogSeed {
    const val VERSION: String = "2026-12-28.1"

    suspend fun catalog(): SeedProductCatalog {
        val payload = Res.readBytes("files/products_catalog_seed.json").decodeToString()
        val catalog = json.decodeFromString<SeedProductCatalog>(payload)
        require(catalog.version == VERSION) {
            "JSON catalog version ${catalog.version} does not match $VERSION"
        }
        require(catalog.products.isNotEmpty()) {
            "JSON catalog has no products"
        }
        return catalog
    }

    private val json = Json { ignoreUnknownKeys = true }
}

@Serializable
internal data class SeedProductCatalog(
    val version: String,
    val products: List<SeedProduct>,
)

@Serializable
internal data class SeedProduct(
    val sourceKey: String,
    val name: String,
    val category: String,
    val brand: String? = null,
    val kcal: String? = null,
    val proteinG: String? = null,
    val fatG: String? = null,
    val carbsG: String? = null,
    val netWeightG: String? = null,
    val volumeMl: String? = null,
    val priceByn: String? = null,
    val packText: String? = null,
    val imageUrl: String? = null,
)
