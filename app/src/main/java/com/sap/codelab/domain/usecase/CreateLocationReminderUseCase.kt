package com.sap.codelab.domain.usecase

import com.sap.codelab.domain.model.LocationReminder
import com.sap.codelab.domain.repository.GeofenceRepository
import javax.inject.Inject


/**
 * Use case that orchestrates the creation of location-based reminders.
 */
class CreateLocationReminderUseCase @Inject constructor(
    private val geofenceRepository: GeofenceRepository
) {
    suspend operator fun invoke(
        memoId: Long,
        latitude: Double,
        longitude: Double,
        locationName: String,
        memoTitle: String,
        memoDescription: String
    ): Result<LocationReminder> {
        return try {
            val reminder = LocationReminder(
                id = "memo_${memoId}_${System.currentTimeMillis()}",
                memoId = memoId,
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                memoTitle = memoTitle,
                memoDescription = memoDescription
            )

            geofenceRepository.createLocationReminder(reminder)
            Result.success(reminder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}