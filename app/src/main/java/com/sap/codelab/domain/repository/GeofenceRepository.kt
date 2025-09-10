package com.sap.codelab.domain.repository

import com.sap.codelab.domain.model.LocationReminder


/**
 * Domain interface for managing location-based reminders with geographic boundaries.
 * Provides operations to create, remove, and retrieve geofenced reminders.
 */
interface GeofenceRepository {

    /**
     * Creates a new geofenced location reminder and registers it with the system
     */
    suspend fun createLocationReminder(reminder: LocationReminder): Result<Unit>

    /**
     * Removes an existing location reminder and unregisters its geofence
     */
    suspend fun removeLocationReminder(reminderId: String): Result<Unit>

    /**
     * Retrieves all currently active location reminders
     */
    suspend fun getAllActiveReminders(): List<LocationReminder>

    /**
     * Finds a specific location reminder by its unique identifier
     */
    suspend fun getLocationReminderById(id: String): LocationReminder?
}