package com.sap.codelab.domain.model

/**
 * Domain model representing a location reminder data
 */
data class LocationReminder(
    val id: String,
    val memoId: Long,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Float = 200f,
    val locationName: String,
    val memoTitle: String,
    val memoDescription: String,
    val isActive: Boolean = true
)