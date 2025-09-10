package com.sap.codelab.domain.usecase

import com.sap.codelab.domain.service.LocationService
import javax.inject.Inject

/**
 * Use case for resolving an address from geographical coordinates
 */
class GetAddressFromLocationUseCase @Inject constructor(
    private val locationService: LocationService
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): Result<String> {
        return locationService.getAddressFromLocation(latitude, longitude)
    }
}
