package com.pp.food.app.data.product

import com.pp.food.app.data.db.Product as ProductRow
import com.pp.food.app.domain.product.Product

internal fun ProductRow.toDomain(): Product =
    Product(
        id = id,
        sourceKey = source_key,
        name = name,
        category = category,
        brand = brand.nullIfBlank(),
        kcal = kcal.nullIfBlank(),
        proteinG = protein_g.nullIfBlank(),
        fatG = fat_g.nullIfBlank(),
        carbsG = carbs_g.nullIfBlank(),
        netWeightG = net_weight_g.nullIfBlank(),
        volumeMl = volume_ml.nullIfBlank(),
        priceByn = price_byn.nullIfBlank(),
        packText = pack_text.nullIfBlank(),
        imageUrl = image_url.nullIfBlank(),
    )

private fun String?.nullIfBlank(): String? =
    this?.trim()?.takeIf { it.isNotEmpty() }
