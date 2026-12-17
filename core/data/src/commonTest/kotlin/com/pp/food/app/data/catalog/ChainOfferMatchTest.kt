package com.pp.food.app.data.catalog

import com.pp.food.app.domain.catalog.ChainMark
import com.pp.food.app.domain.catalog.ChainOfferHit
import com.pp.food.app.domain.catalog.matchChainOffer
import kotlin.test.Test
import kotlin.test.assertEquals

class ChainOfferMatchTest {
    @Test
    fun equalAvailableNameIsAvailable() {
        val mark = matchChainOffer(
            referenceName = "Молоко 3.2%",
            hits = listOf(ChainOfferHit("Молоко 3.2%", available = true)),
            requestFailed = false,
        )
        assertEquals(ChainMark.Available, mark)
    }

    @Test
    fun equalUnavailableNameIsUnavailable() {
        val mark = matchChainOffer(
            referenceName = "Молоко 3.2%",
            hits = listOf(ChainOfferHit("Молоко 3.2%", available = false)),
            requestFailed = false,
        )
        assertEquals(ChainMark.Unavailable, mark)
    }

    @Test
    fun noHitsIsUnavailable() {
        val mark = matchChainOffer(
            referenceName = "Молоко 3.2%",
            hits = emptyList(),
            requestFailed = false,
        )
        assertEquals(ChainMark.Unavailable, mark)
    }

    @Test
    fun failedRequestIsUnknown() {
        val mark = matchChainOffer(
            referenceName = "Молоко 3.2%",
            hits = emptyList(),
            requestFailed = true,
        )
        assertEquals(ChainMark.Unknown, mark)
    }

    @Test
    fun otherNamesOnlyIsUnknown() {
        val mark = matchChainOffer(
            referenceName = "Молоко 3.2%",
            hits = listOf(ChainOfferHit("Кефир 1%", available = true)),
            requestFailed = false,
        )
        assertEquals(ChainMark.Unknown, mark)
    }

    @Test
    fun whitespaceAndCaseStillMatch() {
        val mark = matchChainOffer(
            referenceName = "  Молоко   3.2% ",
            hits = listOf(ChainOfferHit("молоко 3.2%", available = true)),
            requestFailed = false,
        )
        assertEquals(ChainMark.Available, mark)
    }
}
