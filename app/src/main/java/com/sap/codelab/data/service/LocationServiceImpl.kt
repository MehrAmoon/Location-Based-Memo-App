package com.sap.codelab.data.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.sap.codelab.R
import com.sap.codelab.domain.model.Location
import com.sap.codelab.domain.service.LocationService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Implementation of location services using Android's FusedLocationProvider.
 * Provides current device location with proper permission handling.
 */
class LocationServiceImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocationService {
    
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    
    override suspend fun getCurrentLocation(): Result<Location> {
        return try {
            if (!hasLocationPermission()) {
                return Result.failure(SecurityException(context.getString(R.string.location_permission_not_granted)))
            }
            
            val androidLocation = suspendCancellableCoroutine { continuation ->
                try {
                    // Try to get fresh current location first
                    fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        null
                    ).addOnSuccessListener { location ->
                        if (location != null) {
                            continuation.resume(location)
                        } else {
                            // Fallback to lastLocation
                            fusedLocationClient.lastLocation.addOnSuccessListener { lastLocation ->
                                if (lastLocation != null) {
                                    continuation.resume(lastLocation)
                                } else {
                                    continuation.cancel(Exception(context.getString(R.string.could_not_get_current_location)))
                                }
                            }.addOnFailureListener { exception ->
                                continuation.cancel(exception)
                            }
                        }
                    }.addOnFailureListener { exception ->
                        continuation.cancel(exception)
                    }
                } catch (e: SecurityException) {
                    continuation.cancel(e)
                }
            }
            
            Result.success(Location(androidLocation.latitude, androidLocation.longitude))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getAddressFromLocation(latitude: Double, longitude: Double): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                
                if (!Geocoder.isPresent()) {
                    return@withContext Result.success(context.getString(R.string.coordinates_format, latitude, longitude))
                }
                
                val geocoder = Geocoder(context, Locale.getDefault())
                
                // Try multiple times with delay if geocoding fails
                var attempt = 0
                while (attempt < 3) {
                    try {
                        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                        
                        if (!addresses.isNullOrEmpty()) {
                            val address = addresses[0]
                            
                            // Build a more readable address string
                            val addressLine = address.getAddressLine(0)
                            if (!addressLine.isNullOrBlank()) {
                                return@withContext Result.success(addressLine)
                            }
                            
                            // Fallback to building address from components
                            val components = mutableListOf<String>()
                            address.thoroughfare?.let { 
                                components.add(it)
                            }
                            address.locality?.let { 
                                components.add(it)
                            }
                            address.adminArea?.let { 
                                components.add(it)
                            }
                            address.countryName?.let { 
                                components.add(it)
                            }
                            
                            if (components.isNotEmpty()) {
                                val result = components.joinToString(", ")
                                return@withContext Result.success(result)
                            }
                        }
                    } catch (e: Exception) {
                        // Ignore geocoding errors and continue to next attempt
                    }
                    
                    attempt++
                    
                    // If this is not the last attempt, wait before retry
                    if (attempt < 3) {
                        delay(500) // Wait 500ms before retry
                    }
                }
                
                // If all geocoding attempts failed, return coordinates
                Result.success(context.getString(R.string.coordinates_format, latitude, longitude))
                
            } catch (e: Exception) {
                // Final fallback to coordinates
                Result.success(context.getString(R.string.coordinates_format, latitude, longitude))
            }
        }
    }
    
    override fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun Double.format(digits: Int) = "%.${digits}f".format(this)
}
