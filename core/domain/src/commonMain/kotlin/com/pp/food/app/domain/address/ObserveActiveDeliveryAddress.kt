package com.pp.food.app.domain.address

import com.pp.food.app.domain.usecase.UseCase
import kotlinx.coroutines.flow.Flow

class ObserveActiveDeliveryAddress(
    private val addresses: DeliveryAddressRepository,
) : UseCase {
    operator fun invoke(): Flow<DeliveryAddress?> = addresses.observeActive()
}
