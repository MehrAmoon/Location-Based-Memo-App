package com.sap.codelab.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.sap.codelab.R
import com.sap.codelab.domain.model.LocationReminder
import com.sap.codelab.domain.service.NotificationService
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Service for managing location reminder notifications.
 * Creates, displays, and cancels notifications when users enter geofenced areas.
 */
@Singleton
class NotificationServiceImpl @Inject constructor(
    private val context: Context,
    private val navigationIntentProvider: NavigationIntentProvider
) : NotificationService {
    
    companion object {
        private const val CHANNEL_ID = "location_reminders"
        private const val BASE_NOTIFICATION_ID = 1001
    }

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    override suspend fun showLocationReminderNotification(reminder: LocationReminder): Result<Unit> {
        return try {
            
            // Use navigation provider to get the intent (UI layer responsibility)
            val pendingIntent = navigationIntentProvider.createMemoViewIntent(reminder.memoId)

            // Truncate description to 140 characters as per requirements
            val truncatedDescription = if (reminder.memoDescription.length > 140) {
                reminder.memoDescription.take(137) + context.getString(R.string.text_truncated_suffix)
            } else {
                reminder.memoDescription
            }

            // Format the location info for subtitle
            val locationSubtitle = context.getString(R.string.notification_location_subtitle, reminder.locationName)
            
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(context.getString(R.string.notification_title_format, reminder.memoTitle))
                .setContentText(truncatedDescription)
                .setSubText(locationSubtitle)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(truncatedDescription)
                        .setBigContentTitle(context.getString(R.string.notification_big_content_title, reminder.memoTitle))
                        .setSummaryText(context.getString(R.string.notification_summary_text))
                )
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setTimeoutAfter(0)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 300, 100, 300, 100, 300))
                .setLights(0xFF3F51B5.toInt(), 1000, 500)
                .setColor(0xFF3F51B5.toInt())
                .setShowWhen(true)
                .setWhen(System.currentTimeMillis())
                .build()

            val notificationId = BASE_NOTIFICATION_ID + reminder.memoId.toInt()
            notificationManager.notify(notificationId, notification)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelNotification(reminderId: String): Result<Unit> {
        return try {
            // Extract memo ID from reminder ID format: "memo_{memoId}_{timestamp}"
            val parts = reminderId.split("_")
            if (parts.size >= 2 && parts[0] == "memo") {
                val memoId = parts[1].toLongOrNull()
                if (memoId != null) {
                    val notificationId = BASE_NOTIFICATION_ID + memoId.toInt()
                    notificationManager.cancel(notificationId)
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalArgumentException(context.getString(R.string.invalid_memo_id_error, reminderId)))
                }
            } else {
                Result.failure(IllegalArgumentException(context.getString(R.string.invalid_reminder_id_format_error, reminderId)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationManager.areNotificationsEnabled()
        } else {
            true
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_description)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 100, 300, 100, 300)
                enableLights(true)
                lightColor = 0xFF3F51B5.toInt()
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
}

/**
 * Interface to provide navigation intents from the presentation layer
 * This ensures the data layer doesn't depend on UI components
 */
interface NavigationIntentProvider {
    fun createMemoViewIntent(memoId: Long): PendingIntent
}
