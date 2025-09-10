package com.sap.codelab.domain.model

/**
 * Domain model representing a location selected by the user
 */
data class SelectedLocation(
    val location: Location,
    val address: String
)
