package com.sap.codelab.domain.service

import com.sap.codelab.domain.model.LocationReminder

/**
 * Abstraction for notification services following clean architecture.
 * This interface belongs in the domain layer and should not have Android dependencies.
 */
interface NotificationService {
    /**
     * Shows a location reminder notification to the user
     */
    suspend fun showLocationReminderNotification(reminder: LocationReminder): Result<Unit>
    
    /**
     * Cancels a specific notification by reminder ID
     */
    suspend fun cancelNotification(reminderId: String): Result<Unit>
    
    /**
     * Checks if notification permissions are granted
     */
    fun hasNotificationPermission(): Boolean
}
