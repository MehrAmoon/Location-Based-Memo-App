package com.sap.codelab.view.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sap.codelab.model.Memo
import com.sap.codelab.repository.Repository
import com.sap.codelab.utils.coroutines.ScopeProvider
import com.sap.codelab.utils.extensions.empty
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for matching CreateMemo view. Handles user interactions.
 */
@HiltViewModel
internal class CreateMemoViewModel @Inject constructor(
) : ViewModel() {

    private var memoTitle: String = ""
    private var memoDescription: String = ""
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null
    private var selectedLocationName: String? = null
    private var isLocationReminderEnabled: Boolean = false

    private val _locationSelected = MutableStateFlow<Pair<Double, Double>?>(null)
    val locationSelected: StateFlow<Pair<Double, Double>?> = _locationSelected

    private val _memoSaved = MutableStateFlow<Long?>(null)

    // Public getters for location data
    val currentLocationName: String? get() = selectedLocationName
    val locationReminderEnabled: Boolean get() = isLocationReminderEnabled


    /**
     * Saves the memo in it's current state.
     */
    fun saveMemo() {
        val memo = Memo(
            id = 0, // Auto-generated
            title = memoTitle,
            description = memoDescription,
            reminderDate = System.currentTimeMillis(),
            reminderLatitude = if (isLocationReminderEnabled) selectedLatitude else null,
            reminderLongitude = if (isLocationReminderEnabled) selectedLongitude else null,
            locationName = if (isLocationReminderEnabled) selectedLocationName else null,
            isDone = false
        )

        // Save memo with geofence (if location reminder enabled)
        ScopeProvider.application.launch(Dispatchers.Default) {
            val memoId = Repository.saveMemoWithGeofence(memo)
            _memoSaved.value = memoId
        }
    }

    /**
     * Call this method to update the memo. This is usually needed when the user changed his input.
     */
    fun updateMemo(title: String, description: String) {
        memoTitle = title
        memoDescription = description
    }

    /**
     * Call this method to update the location data.
     */
    fun updateLocation(latitude: Double, longitude: Double, locationName: String? = null) {
        selectedLatitude = latitude
        selectedLongitude = longitude
        selectedLocationName = locationName
        _locationSelected.value = Pair(latitude, longitude)
    }

    /**
     * Call this method when want to enable the location reminder.
     */
    fun setLocationReminderEnabled(enabled: Boolean) {
        isLocationReminderEnabled = enabled
        if (!enabled) {
            // Clear location data if disabled
            selectedLatitude = null
            selectedLongitude = null
            selectedLocationName = null
            _locationSelected.value = null
        }
    }


    /**
     * @return true if the title and content are not blank; false otherwise.
     */
    fun isMemoValid(): Boolean {
        return memoTitle.isNotBlank() && memoDescription.isNotBlank()
    }


    /**
     * @return true if the memo text is blank, false otherwise.
     */
    fun hasTextError(): Boolean {
        return memoDescription.isBlank()
    }


    /**
     * @return true if the memo title is blank, false otherwise.
     */
    fun hasTitleError(): Boolean {
        return memoTitle.isBlank()
    }

}