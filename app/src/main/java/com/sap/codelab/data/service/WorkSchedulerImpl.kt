package com.sap.codelab.data.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.sap.codelab.domain.service.WorkScheduler
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Schedules background work using Android's WorkManager.
 * Manages location reminder tasks that run when geofences are triggered.
 */
@Singleton
class WorkSchedulerImpl @Inject constructor(
    private val context: Context
) : WorkScheduler {
    
    private val workManager = WorkManager.getInstance(context)
    
    override fun scheduleLocationReminderWork(reminderId: String): Result<Unit> {
        return try {
            // Optimized constraints for faster execution
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .setRequiresBatteryNotLow(false)
                .setRequiresCharging(false)
                .setRequiresDeviceIdle(false)
                .setRequiresStorageNotLow(false)
                .build()

            val notificationWork = OneTimeWorkRequestBuilder<LocationReminderWorker>()
                .setInputData(
                    workDataOf(
                        LocationReminderWorker.KEY_REMINDER_ID to reminderId
                    )
                )
                .setConstraints(constraints)
                .addTag(reminderId) // Add tag for easy cancellation
                .build()

            workManager.enqueue(notificationWork)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override fun cancelLocationReminderWork(reminderId: String): Result<Unit> {
        return try {
            workManager.cancelAllWorkByTag(reminderId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
