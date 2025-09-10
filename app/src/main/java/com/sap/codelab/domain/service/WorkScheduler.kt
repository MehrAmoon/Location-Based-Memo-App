package com.sap.codelab.domain.service

/**
 * Abstraction for work scheduling following clean architecture.
 * This interface belongs in the domain layer and should not have Android dependencies.
 */
interface WorkScheduler {
    /**
     * Schedules work to process a location reminder notification
     */
    fun scheduleLocationReminderWork(reminderId: String): Result<Unit>
    
    /**
     * Cancels scheduled work for a specific reminder
     */
    fun cancelLocationReminderWork(reminderId: String): Result<Unit>
}
