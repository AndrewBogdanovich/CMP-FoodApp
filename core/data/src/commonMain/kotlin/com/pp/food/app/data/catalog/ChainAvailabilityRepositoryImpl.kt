package com.pp.food.app.data.catalog

import com.pp.food.app.data.log.AppLogger
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.address.GeoPoint
import com.pp.food.app.domain.catalog.ChainAvailability
import com.pp.food.app.domain.catalog.ChainAvailabilityRepository
import com.pp.food.app.domain.catalog.ChainMark
import com.pp.food.app.domain.catalog.ChainOfferHit
import com.pp.food.app.domain.catalog.RetailPlaceSlug
import com.pp.food.app.domain.catalog.matchChainOffer
import com.pp.food.app.domain.catalog.normalizeProductName
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

class ChainAvailabilityRepositoryImpl(
    private val httpClient: HttpClient,
    private val dispatchers: DomainDispatchers,
) : ChainAvailabilityRepository {
    private val cacheMutex = Mutex()
    private val httpSlots = Semaphore(permits = 2)
    private val coverageCache = mutableMapOf<CoverageKey, Coverage>()
    private val markCache = mutableMapOf<MarkKey, ChainMark>()

    override suspend fun marksFor(productName: String, location: GeoPoint): List<ChainAvailability> =
        withContext(dispatchers.io) {
            RetailPlaceSlug.entries.map { chain ->
                ChainAvailability(
                    chain = chain,
                    mark = markFor(chain, productName, location),
                )
            }
        }

    private suspend fun markFor(
        chain: RetailPlaceSlug,
        productName: String,
        location: GeoPoint,
    ): ChainMark {
        val key = MarkKey(
            chain = chain,
            latitude = location.latitude,
            longitude = location.longitude,
            name = normalizeProductName(productName),
        )
        cacheMutex.withLock { markCache[key] }?.let { return it }
        val coverage = coverageFor(chain, location)
        val mark = when (coverage) {
            Coverage.Failed -> ChainMark.Unknown
            Coverage.Closed -> ChainMark.Unavailable
            is Coverage.Open -> search(coverage.placeSlug, productName, location)
        }
        if (mark != ChainMark.Unknown) {
            cacheMutex.withLock { markCache[key] = mark }
        }
        return mark
    }

    private suspend fun coverageFor(chain: RetailPlaceSlug, location: GeoPoint): Coverage {
        val key = CoverageKey(chain, location.latitude, location.longitude)
        cacheMutex.withLock { coverageCache[key] }?.let { return it }
        val coverage = httpSlots.withPermit { fetchCoverage(chain, location) }
        if (coverage != Coverage.Failed) {
            cacheMutex.withLock { coverageCache[key] = coverage }
        }
        return coverage
    }

    private suspend fun fetchCoverage(chain: RetailPlaceSlug, location: GeoPoint): Coverage =
        try {
            val response = httpClient.get("$BASE_URL/api/v2/catalog/${chain.value}") {
                applyHeaders(location)
                parameter("latitude", location.latitude.toString())
                parameter("longitude", location.longitude.toString())
            }
            if (!response.status.isSuccess()) {
                AppLogger.e("catalog/${chain.value} failed: HTTP ${response.status}")
                Coverage.Failed
            } else {
                val params = response.body<CatalogPlaceResponse>().payload?.foundPlace?.locationParams
                val warehouse = params?.availableSlug?.takeIf { slug -> slug.isNotBlank() }
                when {
                    params?.availableByLocation == true -> Coverage.Open(chain.value)
                    warehouse != null -> Coverage.Open(warehouse)
                    else -> Coverage.Closed
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            AppLogger.e("catalog/${chain.value} failed", error)
            Coverage.Failed
        }

    private suspend fun search(placeSlug: String, productName: String, location: GeoPoint): ChainMark =
        httpSlots.withPermit {
            try {
                val response = httpClient.post("$BASE_URL/api/v1/menu/search") {
                    applyHeaders(location)
                    contentType(ContentType.Application.Json)
                    setBody(MenuSearchRequest(placeSlug = placeSlug, text = productName))
                }
                if (!response.status.isSuccess()) {
                    val body = response.bodyAsText()
                    AppLogger.e("menu/search failed: HTTP ${response.status}, $body")
                    return@withPermit matchChainOffer(productName, emptyList(), requestFailed = true)
                }
                val hits = response.body<MenuSearchResponse>().blocks
                    .flatMap { block -> block.payload?.products.orEmpty() }
                    .mapNotNull { product ->
                        val name = product.name ?: return@mapNotNull null
                        ChainOfferHit(name = name, available = product.available != false)
                    }
                matchChainOffer(productName, hits, requestFailed = false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                AppLogger.e("menu/search failed", error)
                matchChainOffer(productName, emptyList(), requestFailed = true)
            }
        }

    private fun io.ktor.client.request.HttpRequestBuilder.applyHeaders(location: GeoPoint) {
        header("Accept", "application/json")
        header("x-platform", "desktop")
        header("X-Device-Id", DEVICE_ID)
        header("latitude", location.latitude.toString())
        header("longitude", location.longitude.toString())
    }

    private data class CoverageKey(
        val chain: RetailPlaceSlug,
        val latitude: Double,
        val longitude: Double,
    )

    private data class MarkKey(
        val chain: RetailPlaceSlug,
        val latitude: Double,
        val longitude: Double,
        val name: String,
    )

    private sealed interface Coverage {
        data class Open(val placeSlug: String) : Coverage
        data object Closed : Coverage
        data object Failed : Coverage
    }

    private companion object {
        const val BASE_URL = "https://eda.yandex.by"
        const val DEVICE_ID = "food-app-poc-1"
    }
}
