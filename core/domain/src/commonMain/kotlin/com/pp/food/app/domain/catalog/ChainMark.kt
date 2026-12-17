package com.pp.food.app.domain.catalog

enum class ChainMark {
    Available,
    Unavailable,
    Unknown,
}

data class ChainOfferHit(
    val name: String,
    val available: Boolean,
)

fun normalizeProductName(value: String): String =
    value.trim().replace(Regex("\\s+"), " ").lowercase()

fun matchChainOffer(
    referenceName: String,
    hits: List<ChainOfferHit>,
    requestFailed: Boolean,
): ChainMark {
    if (requestFailed) return ChainMark.Unknown
    val wanted = normalizeProductName(referenceName)
    val matched = hits.filter { hit -> normalizeProductName(hit.name) == wanted }
    if (matched.isEmpty()) {
        return if (hits.isEmpty()) ChainMark.Unavailable else ChainMark.Unknown
    }
    return if (matched.any { hit -> hit.available }) {
        ChainMark.Available
    } else {
        ChainMark.Unavailable
    }
}
