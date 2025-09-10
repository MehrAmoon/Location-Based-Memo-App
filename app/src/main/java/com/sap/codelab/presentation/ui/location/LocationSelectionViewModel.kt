package com.sap.codelab.presentation.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.sap.codelab.domain.model.Location
import com.sap.codelab.domain.usecase.GetCurrentLocationUseCase
import com.sap.codelab.domain.usecase.SelectLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


/**
 * Data class representing a selected location with coordinates and resolved address.
 */
data class SelectedLocationData(
    val latLng: LatLng,
    val address: String
)


/**
 * Enum tracking the state of address resolution from coordinates.
 */
enum class AddressResolutionState {
    RESOLVING,
    RESOLVED,
    FAILED
}


/**
 * UI state data class containing all location selection screen state.
 * Manages selected location, current location, loading states, and errors.
 */
data class LocationSelectionUiState(
    val selectedLocation: SelectedLocationData? = null,
    val currentLocation: LatLng? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val addressState: AddressResolutionState = AddressResolutionState.RESOLVED
)


/**
 * ViewModel that manages state for location selection and address resolution.
 * Coordinates between UI and domain layer for current location fetching and map interactions.
 */
@HiltViewModel
class LocationSelectionViewModel @Inject constructor(
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val selectLocationUseCase: SelectLocationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationSelectionUiState())
    val uiState: StateFlow<LocationSelectionUiState> = _uiState.asStateFlow()

    // Auto-fetch current location when ViewModel is created
    fun getCurrentLocationIfPermitted(hasPermission: Boolean) {
        if (hasPermission) {
            viewModelScope.launch {
                getCurrentLocation()
            }
        }
    }

    private suspend fun getCurrentLocation() {
        _uiState.value = _uiState.value.copy(isLoading = true)

        getCurrentLocationUseCase()
            .onSuccess { location ->
                val latLng = LatLng(location.latitude, location.longitude)
                _uiState.value = _uiState.value.copy(
                    currentLocation = latLng,
                    isLoading = false,
                    error = null
                )
            }
            .onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message
                )
            }
    }

    fun selectLocation(latLng: LatLng) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                addressState = AddressResolutionState.RESOLVING
            )

            // Resolve address using the use case
            val location = Location(latLng.latitude, latLng.longitude)
            selectLocationUseCase(location)
                .onSuccess { selectedLocation ->
                    _uiState.value = _uiState.value.copy(
                        selectedLocation = SelectedLocationData(latLng, selectedLocation.address),
                        isLoading = false,
                        addressState = AddressResolutionState.RESOLVED
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        selectedLocation = SelectedLocationData(latLng, ""),
                        isLoading = false,
                        addressState = AddressResolutionState.FAILED
                    )
                }
        }
    }

    fun useCurrentLocation() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            getCurrentLocationUseCase()
                .onSuccess { location ->
                    val latLng = LatLng(location.latitude, location.longitude)
                    selectLocation(latLng)
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }
}