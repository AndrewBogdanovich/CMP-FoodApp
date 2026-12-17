package com.pp.food.app.feature.catalog.presentation.products

import com.pp.food.app.domain.product.Product
import kotlin.math.round

private val NameMeasure = Regex(
    """(\d+(?:[.,]\d+)?)\s*(кг|гр|г|мл|л)\b""",
    RegexOption.IGNORE_CASE,
)

internal fun productQuantityLabel(product: Product): String {
    NameMeasure.findAll(product.name).lastOrNull()?.let { match ->
        return formatNamedMeasure(match.groupValues[1], match.groupValues[2])
    }
    product.volumeMl?.toAmount()?.let { volume ->
        return if (volume < 10.0) formatLiters(volume) else formatMilliliters(volume)
    }
    product.netWeightG?.toAmount()?.let { grams ->
        return formatGrams(grams)
    }
    return ""
}

internal fun productPriceLabel(product: Product): String {
    val amount = product.priceByn
        ?.replace("р.", "", ignoreCase = true)
        ?.replace("byn", "", ignoreCase = true)
        ?.trim()
        ?.toAmount()
        ?: return ""
    if (amount <= 0.0) return ""
    return "${formatDecimal(amount)} р."
}

private fun formatNamedMeasure(number: String, unit: String): String {
    val amount = number.toAmount() ?: return "$number $unit"
    return when (unit.lowercase()) {
        "кг" -> formatKilograms(amount)
        "гр", "г" -> formatGrams(amount)
        "мл" -> formatMilliliters(amount)
        else -> formatLiters(amount)
    }
}

private fun formatGrams(grams: Double): String =
    if (grams >= 1000.0) formatKilograms(grams / 1000.0) else "${formatDecimal(grams)} г"

private fun formatKilograms(kilograms: Double): String = "${formatDecimal(kilograms)} кг"

private fun formatMilliliters(milliliters: Double): String =
    if (milliliters >= 1000.0) formatLiters(milliliters / 1000.0) else "${formatDecimal(milliliters)} мл"

private fun formatLiters(liters: Double): String = "${formatDecimal(liters)} л"

private fun formatDecimal(value: Double): String {
    val scaled = round(value * 100.0).toLong()
    val whole = scaled / 100
    val fraction = (scaled % 100).toInt()
    if (fraction == 0) return whole.toString()
    val digits = fraction.toString().padStart(2, '0').trimEnd('0')
    return "$whole,$digits"
}

private fun String.toAmount(): Double? =
    replace(',', '.').toDoubleOrNull()
