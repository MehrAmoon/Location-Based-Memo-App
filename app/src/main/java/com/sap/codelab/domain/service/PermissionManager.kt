package com.sap.codelab.domain.service

import android.app.Activity

/**
 * Permission manager interface for Android applications.
 * Includes both permission checking and permission requesting functionality.
 */
interface PermissionManager {
    /**
     * Checks if location permission is granted
     */
    fun hasLocationPermission(): Boolean
    
    /**
     * Checks if background location permission is granted
     */
    fun hasBackgroundLocationPermission(): Boolean
    
    /**
     * Checks if notification permission is granted
     */
    fun hasNotificationPermission(): Boolean
    
    /**
     * Checks if all required permissions are granted
     */
    fun hasAllRequiredPermissions(): Boolean
    /**
     * Checks if should show rationale for location permission
     */
    fun shouldShowLocationRationale(activity: Activity): Boolean
    
    /**
     * Checks if should show rationale for background location permission
     */
    fun shouldShowBackgroundLocationRationale(activity: Activity): Boolean
    
    /**
     * Opens app settings page
     */
    fun openAppSettings(activity: Activity)
    
    /**
     * Requests location permissions
     */
    fun requestLocationPermissions(activity: Activity)
    
    /**
     * Requests background location permission
     */
    fun requestBackgroundLocationPermission(activity: Activity)
    
    /**
     * Requests notification permission
     */
    fun requestNotificationPermission(activity: Activity)
}
