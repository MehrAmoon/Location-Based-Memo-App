package com.sap.codelab.domain.usecase

import android.content.Context
import com.sap.codelab.domain.model.Location
import com.sap.codelab.domain.service.LocationService
import com.sap.codelab.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Use case for getting the current location of the device
 */
class GetCurrentLocationUseCase @Inject constructor(
    private val locationService: LocationService,
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke(): Result<Location> {
        return if (locationService.hasLocationPermission()) {
            locationService.getCurrentLocation()
        } else {
            Result.failure(SecurityException(context.getString(R.string.location_permission_not_granted)))
        }
    }
}
