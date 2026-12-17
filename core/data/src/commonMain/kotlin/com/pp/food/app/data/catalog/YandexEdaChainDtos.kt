package com.pp.food.app.data.catalog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CatalogPlaceResponse(
    val payload: CatalogPlacePayload? = null,
)

@Serializable
internal data class CatalogPlacePayload(
    val foundPlace: FoundPlaceDto? = null,
)

@Serializable
internal data class FoundPlaceDto(
    val locationParams: LocationParamsDto? = null,
)

@Serializable
internal data class LocationParamsDto(
    val availableByLocation: Boolean = false,
    val availableSlug: String? = null,
)

@Serializable
internal data class MenuSearchRequest(
    @SerialName("place_slug") val placeSlug: String,
    val text: String,
)

@Serializable
internal data class MenuSearchResponse(
    val blocks: List<SearchBlockDto> = emptyList(),
)

@Serializable
internal data class SearchBlockDto(
    val payload: SearchPayloadDto? = null,
)

@Serializable
internal data class SearchPayloadDto(
    val products: List<SearchProductDto> = emptyList(),
)

@Serializable
internal data class SearchProductDto(
    val name: String? = null,
    val available: Boolean? = null,
)
