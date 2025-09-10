package com.sap.codelab.view.create

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.sap.codelab.R
import com.sap.codelab.domain.service.PermissionManager
import com.sap.codelab.databinding.ActivityCreateMemoBinding
import com.sap.codelab.presentation.ui.location.LocationSelectionActivity
import com.sap.codelab.utils.extensions.empty
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Activity that allows a user to create a new Memo.
 */
@AndroidEntryPoint
internal class CreateMemo : AppCompatActivity() {

    private lateinit var binding: ActivityCreateMemoBinding
    private lateinit var model: CreateMemoViewModel

    @Inject
    lateinit var permissionManager: PermissionManager
    
    private var isRestoringState = false

    // Location selection launcher
    private val locationSelectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.let { data ->
                val latitude = data.getDoubleExtra(LocationSelectionActivity.EXTRA_LATITUDE, 0.0)
                val longitude = data.getDoubleExtra(LocationSelectionActivity.EXTRA_LONGITUDE, 0.0)
                val locationName = data.getStringExtra(LocationSelectionActivity.EXTRA_LOCATION_NAME) ?: getString(R.string.unknown_location)

                model.updateLocation(latitude, longitude, locationName)
                updateLocationDisplay(locationName)
            }
        }
    }

    // Permission launchers
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            // Check if we need background location permission
            requestBackgroundLocationIfNeeded()
        } else {
            showLocationPermissionDeniedMessage()
            binding.contentCreateMemo.locationReminderSwitch.isChecked = false
        }
    }

    private val backgroundLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            requestNotificationPermissionIfNeeded()
        } else {
            showBackgroundLocationPermissionDialog()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // All permissions granted, proceed with location selection
            launchLocationSelection()
        } else {
            showNotificationPermissionDialog()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateMemoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        model = ViewModelProvider(this)[CreateMemoViewModel::class.java]

        setupUI()
        observeViewModel()
    }


    private fun setupUI() {
        binding.contentCreateMemo.run {
            // Restore state first without triggering listeners
            isRestoringState = true
            
            // Restore switch state and UI visibility
            val reminderEnabled = model.locationReminderEnabled
            locationReminderSwitch.isChecked = reminderEnabled
            selectedLocationLayout.visibility = if (reminderEnabled) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
            
            // Restore location display if location is selected
            model.currentLocationName?.let { locationName ->
                selectedLocationText.text = locationName
            } ?: run {
                selectedLocationText.text = getString(R.string.no_location_selected)
            }
            
            isRestoringState = false
            
            // Setup location reminder switch
            locationReminderSwitch.setOnCheckedChangeListener { _, isChecked ->
                if (!isRestoringState) {
                    model.setLocationReminderEnabled(isChecked)
                    
                    // Show/hide the selected location section
                    selectedLocationLayout.visibility = if (isChecked) {
                        android.view.View.VISIBLE
                    } else {
                        android.view.View.GONE
                    }
                    
                    if (isChecked) {
                        requestPermissionsAndProceed()
                    } else {
                        // Reset location display when disabled
                        selectedLocationText.text = getString(R.string.no_location_selected)
                    }
                }
            }
            
            // Setup select location button
            selectLocationButton.setOnClickListener {
                requestPermissionsAndProceed()
            }
        }
    }


    private fun observeViewModel() {
        lifecycleScope.launch {
            model.locationSelected.collect { location ->
                location?.let { (lat, lng) ->
                    // Update display with coordinates if no location name is available
                    val displayText = model.currentLocationName 
                        ?: getString(R.string.coordinates_format, lat, lng)
                    updateLocationDisplay(displayText)
                }
            }
        }
    }

    private fun requestPermissionsAndProceed() {
        when {
            permissionManager.hasAllRequiredPermissions() -> {
                launchLocationSelection()
            }
            !permissionManager.hasLocationPermission() -> {
                if (permissionManager.shouldShowLocationRationale(this)) {
                    showLocationRationaleDialog()
                } else {
                    requestLocationPermissions()
                }
            }
            !permissionManager.hasBackgroundLocationPermission() -> {
                requestBackgroundLocationIfNeeded()
            }
            !permissionManager.hasNotificationPermission() -> {
                requestNotificationPermissionIfNeeded()
            }
        }
    }

    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun requestBackgroundLocationIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !permissionManager.hasBackgroundLocationPermission()) {
            if (permissionManager.shouldShowBackgroundLocationRationale(this)) {
                showBackgroundLocationRationaleDialog()
            } else {
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
        } else {
            requestNotificationPermissionIfNeeded()
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionManager.hasNotificationPermission()) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            launchLocationSelection()
        }
    }

    private fun launchLocationSelection() {
        locationSelectionLauncher.launch(
            LocationSelectionActivity.createIntent(this)
        )
    }

    private fun updateLocationDisplay(locationText: String) {
        binding.contentCreateMemo.selectedLocationText.text = locationText
    }

    // Permission rationale dialogs
    private fun showLocationRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.location_permission_dialog_title))
            .setMessage(getString(R.string.location_permission_dialog_message))
            .setPositiveButton(getString(R.string.grant_permission)) { _, _ ->
                requestLocationPermissions()
            }
            .setNegativeButton(getString(R.string.cancel)) { _, _ ->
                binding.contentCreateMemo.locationReminderSwitch.isChecked = false
            }
            .show()
    }

    private fun showBackgroundLocationRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.background_location_dialog_title))
            .setMessage(getString(R.string.background_location_dialog_message))
            .setPositiveButton(getString(R.string.continue_text)) { _, _ ->
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
            .setNegativeButton(getString(R.string.skip)) { _, _ ->
                requestNotificationPermissionIfNeeded()
            }
            .show()
    }

    private fun showBackgroundLocationPermissionDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.background_location_needed_title))
            .setMessage(getString(R.string.background_location_needed_message))
            .setPositiveButton(getString(R.string.open_settings)) { _, _ ->
                permissionManager.openAppSettings(this)
            }
            .setNegativeButton(getString(R.string.continue_without)) { _, _ ->
                requestNotificationPermissionIfNeeded()
            }
            .show()
    }

    private fun showNotificationPermissionDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.notification_permission_dialog_title))
            .setMessage(getString(R.string.notification_permission_dialog_message))
            .setPositiveButton(getString(R.string.open_settings)) { _, _ ->
                permissionManager.openAppSettings(this)
            }
            .setNegativeButton(getString(R.string.continue_text)) { _, _ ->
                launchLocationSelection()
            }
            .show()
    }

    private fun showLocationPermissionDeniedMessage() {
        Snackbar.make(
            binding.root,
            getString(R.string.location_permission_snackbar_message),
            Snackbar.LENGTH_LONG
        ).setAction(getString(R.string.settings)) {
            permissionManager.openAppSettings(this)
        }.show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_create_memo, menu)
        return true
    }

    /**
     * Handles actionbar interactions.
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_save -> {
                saveMemo()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }


    /**
     * Saves the memo if the input is valid; otherwise shows the corresponding error messages.
     */
    private fun saveMemo() {
        binding.contentCreateMemo.run {
            model.updateMemo(memoTitle.text.toString(), memoDescription.text.toString())
            if (model.isMemoValid()) {
                model.saveMemo()
                setResult(RESULT_OK)
                finish()
            } else {
                memoTitleContainer.error =
                    getErrorMessage(model.hasTitleError(), R.string.memo_title_empty_error)
                memoDescription.error =
                    getErrorMessage(model.hasTextError(), R.string.memo_text_empty_error)
            }
        }
    }

    /**
     * Returns the error message if there is an error, or an empty string otherwise.
     *
     * @param hasError          - whether there is an error.
     * @param errorMessageResId - the resource id of the error message to show.
     * @return the error message if there is an error, or an empty string otherwise.
     */
    private fun getErrorMessage(hasError: Boolean, @StringRes errorMessageResId: Int): String {
        return if (hasError) {
            getString(errorMessageResId)
        } else {
            String.empty()
        }
    }

}
