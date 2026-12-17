package com.pp.food.app.domain.catalog

import com.pp.food.app.domain.address.GeoPoint

data class ChainAvailability(
    val chain: RetailPlaceSlug,
    val mark: ChainMark,
)

interface ChainAvailabilityRepository {
    /**
     * One mark for Евроопт and one for Евроопт Супер.
     * A failure of one chain does not drop the other.
     */
    suspend fun marksFor(productName: String, location: GeoPoint): List<ChainAvailability>
}
