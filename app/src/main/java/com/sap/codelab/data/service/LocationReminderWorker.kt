package com.sap.codelab.data.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sap.codelab.data.repository.GeofenceRepositoryImpl
import com.sap.codelab.data.service.NotificationServiceImpl
import com.sap.codelab.domain.repository.GeofenceRepository
import com.sap.codelab.domain.service.NotificationService
import com.sap.codelab.presentation.navigation.AndroidNavigationIntentProvider


/**
 * Background worker that executes when a geofence is triggered.
 * Retrieves reminder data and displays notification to the user.
 */
class LocationReminderWorker(
    private val context: Context,
    private val workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    // We'll get these via static injection for now since WorkManager doesn't work well with complex Hilt setups
    private val notificationService: NotificationService by lazy {
        val navigationProvider = AndroidNavigationIntentProvider(context)
        NotificationServiceImpl(context, navigationProvider)
    }
    
    private val geofenceRepository: GeofenceRepository by lazy {
        GeofenceRepositoryImpl(context)
    }

    companion object {
        const val KEY_REMINDER_ID = "reminder_id"
    }

    override suspend fun doWork(): Result {
        val reminderId = inputData.getString(KEY_REMINDER_ID)
        
        if (reminderId == null) {
            return Result.failure()
        }

        return try {
            val reminder = geofenceRepository.getLocationReminderById(reminderId)

            if (reminder != null) {
                val notificationResult = notificationService.showLocationReminderNotification(reminder)
                
                if (notificationResult.isFailure) {
                    return Result.failure()
                }
                
                Result.success()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }
}