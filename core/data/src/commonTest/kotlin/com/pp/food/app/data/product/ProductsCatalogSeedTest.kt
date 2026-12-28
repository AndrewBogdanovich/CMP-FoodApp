package com.pp.food.app.data.product

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProductsCatalogSeedTest {
    @Test
    fun decodesSeedShapeWithRequiredAndOptionalFields() {
        val catalog = json.decodeFromString<SeedProductCatalog>(FIXTURE)

        assertEquals("2026-12-09.4", catalog.version)
        assertEquals(2, catalog.products.size)

        val milk = catalog.products[0]
        assertEquals("dairy|Milk", milk.sourceKey)
        assertEquals("Milk", milk.name)
        assertEquals("dairy", milk.category)
        assertNull(milk.brand)
        assertNull(milk.kcal)
        assertNull(milk.proteinG)
        assertNull(milk.fatG)
        assertNull(milk.carbsG)
        assertNull(milk.netWeightG)
        assertNull(milk.volumeMl)
        assertNull(milk.priceByn)
        assertNull(milk.packText)
        assertNull(milk.imageUrl)

        val bread = catalog.products[1]
        assertEquals("bakery|Bread", bread.sourceKey)
        assertEquals("Bread", bread.name)
        assertEquals("bakery", bread.category)
        assertEquals("Local", bread.brand)
        assertEquals("250", bread.kcal)
        assertTrue(bread.sourceKey.isNotBlank())
        assertTrue(bread.name.isNotBlank())
        assertTrue(bread.category.isNotBlank())
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }

        const val FIXTURE = """
            {
              "version": "2026-12-09.4",
              "products": [
                {
                  "sourceKey": "dairy|Milk",
                  "name": "Milk",
                  "category": "dairy",
                  "brand": null,
                  "kcal": null,
                  "proteinG": null,
                  "fatG": null,
                  "carbsG": null,
                  "netWeightG": null,
                  "volumeMl": null,
                  "priceByn": null,
                  "packText": null,
                  "imageUrl": null
                },
                {
                  "sourceKey": "bakery|Bread",
                  "name": "Bread",
                  "category": "bakery",
                  "brand": "Local",
                  "kcal": "250",
                  "proteinG": "8",
                  "fatG": "3",
                  "carbsG": "49",
                  "netWeightG": "400",
                  "volumeMl": null,
                  "priceByn": "1.20",
                  "packText": "400 g",
                  "imageUrl": "https://example.test/bread.png",
                  "ignored": true
                }
              ]
            }
        """
    }
}
