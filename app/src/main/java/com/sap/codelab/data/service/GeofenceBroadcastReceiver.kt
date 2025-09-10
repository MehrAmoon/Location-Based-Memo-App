package com.sap.codelab.data.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.sap.codelab.data.service.WorkSchedulerImpl
import com.sap.codelab.domain.service.WorkScheduler

/**
 * BroadcastReceiver that handles geofence transition events from the Android system.
 * Schedules background work to show location reminder notifications when users enter geofence areas.
 */
class GeofenceBroadcastReceiver : BroadcastReceiver() {

    // Create work scheduler - ideally this would be injected but BroadcastReceiver doesn't work well with DI
    private fun createWorkScheduler(context: Context): WorkScheduler {
        return WorkSchedulerImpl(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)

        if (geofencingEvent == null) {
            return
        }

        if (geofencingEvent.hasError()) {
            return
        }

        val geofenceTransition = geofencingEvent.geofenceTransition
        
        when (geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                val triggeringGeofences = geofencingEvent.triggeringGeofences
                val workScheduler = createWorkScheduler(context)
                
                triggeringGeofences?.forEach { geofence ->
                    workScheduler.scheduleLocationReminderWork(geofence.requestId)
                }
            }
        }
    }
}