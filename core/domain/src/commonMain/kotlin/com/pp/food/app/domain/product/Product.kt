package com.pp.food.app.domain.product

data class Product(
    val id: Long,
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
