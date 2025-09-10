package com.sap.codelab.domain.usecase

import android.content.Context
import com.sap.codelab.domain.model.Location
import com.sap.codelab.domain.model.SelectedLocation
import com.sap.codelab.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Use case for selecting a location and resolving its address
 */
class SelectLocationUseCase @Inject constructor(
    private val getAddressFromLocationUseCase: GetAddressFromLocationUseCase,
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke(location: Location): Result<SelectedLocation> {
        return try {
            val addressResult = getAddressFromLocationUseCase(location.latitude, location.longitude)
            val address = addressResult.getOrElse { 
                context.getString(R.string.coordinates_format, location.latitude, location.longitude)
            }
            
            Result.success(
                SelectedLocation(
                    location = location,
                    address = address
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
