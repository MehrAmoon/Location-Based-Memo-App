package com.sap.codelab.data.repository

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.sap.codelab.data.service.GeofenceBroadcastReceiver
import com.sap.codelab.domain.model.LocationReminder
import com.sap.codelab.domain.repository.GeofenceRepository
import com.sap.codelab.R
import com.sap.codelab.repository.Repository
import com.sap.codelab.utils.await
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Repository implementation for managing location-based geofences using Google Play Services.
 * Creates, removes, and tracks geofences for location reminder functionality.
 */
@Singleton
class GeofenceRepositoryImpl @Inject constructor(
    private val context: Context
) : GeofenceRepository {

    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)
    private val activeReminders = mutableMapOf<String, LocationReminder>()

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    @RequiresPermission(Manifest.permission.ACCESS_FINE_LOCATION)
    override suspend fun createLocationReminder(reminder: LocationReminder): Result<Unit> {
        return try {

            if (!hasLocationPermission()) {
                return Result.failure(SecurityException(context.getString(R.string.location_permission_not_granted)))
            }


            val geofence = buildGeofence(reminder)
            val geofencingRequest = buildGeofencingRequest(geofence)


            geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent).await()

            // Store reminder locally
            activeReminders[reminder.id] = reminder

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeLocationReminder(reminderId: String): Result<Unit> {
        return try {
            geofencingClient.removeGeofences(listOf(reminderId)).await()
            activeReminders.remove(reminderId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllActiveReminders(): List<LocationReminder> {
        return activeReminders.values.toList()
    }

    override suspend fun getLocationReminderById(id: String): LocationReminder? {

        val reminder = activeReminders[id]
        if (reminder != null) {
            return reminder
        }

        // Try to reconstruct from database
        val reconstructedReminder = reconstructReminderFromDatabase(id)
        if (reconstructedReminder != null) {
            activeReminders[id] = reconstructedReminder
            return reconstructedReminder
        }

        return null
    }

    private fun buildGeofence(reminder: LocationReminder): Geofence {
        return Geofence.Builder()
            .setRequestId(reminder.id)
            .setCircularRegion(
                reminder.latitude,
                reminder.longitude,
                reminder.radiusMeters
            )
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .setLoiteringDelay(0) // Trigger immediately when entering, don't wait
            .setNotificationResponsiveness(1000) // Check every 1 second (more responsive)
            .build()
    }

    private fun buildGeofencingRequest(geofence: Geofence): GeofencingRequest {
        return GeofencingRequest.Builder()
            .setInitialTrigger(0) // No initial trigger - only when user physically enters the area
            .addGeofence(geofence)
            .build()
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun reconstructReminderFromDatabase(reminderId: String): LocationReminder? {
        return try {

            // Parse the reminder ID format: "memo_{memoId}_{timestamp}"
            val parts = reminderId.split("_")
            if (parts.size < 3 || parts[0] != "memo") {
                null
            } else {
                val memoId = parts[1].toLongOrNull()
                if (memoId == null) {
                    null
                } else {

                    // Get memo from database
                    val memo = Repository.getMemoById(memoId)
                    if (memo.reminderLatitude == null || memo.reminderLongitude == null || memo.isDone) {
                        null
                    } else {

                        // Reconstruct the LocationReminder
                        val reconstructedReminder = LocationReminder(
                            id = reminderId,
                            memoId = memoId,
                            latitude = memo.reminderLatitude!!,
                            longitude = memo.reminderLongitude!!,
                            radiusMeters = 200f, // Default radius
                            locationName = memo.locationName ?: context.getString(R.string.unknown_location_fallback),
                            memoTitle = memo.title,
                            memoDescription = memo.description
                        )

                        reconstructedReminder
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
