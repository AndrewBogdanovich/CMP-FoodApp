package com.pp.food.app.domain.address

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield

class ObserveActiveDeliveryAddressTest {
    @Test
    fun collectorReceivesNullThenAddressThenNull() = runBlocking {
        val address = DeliveryAddress(
            id = 1L,
            city = "Минск",
            street = "Немига",
            house = "5",
            building = null,
            latitude = 53.9,
            longitude = 27.56,
            isActive = true,
            createdAtEpochMs = 0L,
        )
        val active = MutableStateFlow<DeliveryAddress?>(null)
        val emissions = mutableListOf<DeliveryAddress?>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            ObserveActiveDeliveryAddress(ReadOnlyActive(active))().collect { emissions += it }
        }
        assertEquals(listOf<DeliveryAddress?>(null), emissions)
        active.value = address
        yield()
        active.value = null
        yield()
        assertEquals(listOf<DeliveryAddress?>(null, address, null), emissions)
        assertEquals("Минск", emissions[1]?.city)
        assertEquals("Немига", emissions[1]?.street)
        assertEquals("5", emissions[1]?.house)
        job.cancel()
    }

    private class ReadOnlyActive(
        private val active: MutableStateFlow<DeliveryAddress?>,
    ) : DeliveryAddressRepository {
        override fun observeActive(): Flow<DeliveryAddress?> = active

        override fun observeAll(): Flow<List<DeliveryAddress>> = fail("observeAll")

        override suspend fun count(): Int = fail("count")

        override suspend fun saveAsActive(draft: NewDeliveryAddress): DeliveryAddress =
            fail("saveAsActive")

        override suspend fun setActive(id: Long): Unit = fail("setActive")

        override suspend fun delete(id: Long): Unit = fail("delete")
    }
}
