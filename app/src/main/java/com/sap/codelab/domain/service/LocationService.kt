package com.sap.codelab.domain.service

import com.sap.codelab.domain.model.Location

/**
 * Abstraction for location services following clean architecture.
 * This interface belongs in the domain layer and should not have Android dependencies.
 */
interface LocationService {
    /**
     * Gets the current location of the device
     */
    suspend fun getCurrentLocation(): Result<Location>
    
    /**
     * Resolves an address string from latitude and longitude coordinates
     */
    suspend fun getAddressFromLocation(latitude: Double, longitude: Double): Result<String>
    
    /**
     * Checks if location permissions are granted
     */
    fun hasLocationPermission(): Boolean
}
