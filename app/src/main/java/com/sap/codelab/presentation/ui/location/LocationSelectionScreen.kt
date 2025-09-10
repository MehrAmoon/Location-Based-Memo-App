package com.sap.codelab.presentation.ui.location

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.sap.codelab.R
import kotlinx.coroutines.launch


/**
 * Compose screen for selecting locations using an interactive Google Maps interface.
 * Handles location permissions and allows users to pick coordinates for location reminders.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionScreen(
    onLocationSelected: (Double, Double, String) -> Unit,
    onBackPressed: () -> Unit,
    viewModel: LocationSelectionViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasLocationPermission by remember {
        mutableStateOf(
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Auto-fetch current location when screen loads
    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            viewModel.getCurrentLocationIfPermitted(hasLocationPermission)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        // Get current location when permission is granted
        if (hasLocationPermission) {
            viewModel.getCurrentLocationIfPermitted(hasLocationPermission)
        }
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.select_location_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back_content_description))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Error display
            uiState.error?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = error.ifEmpty { stringResource(R.string.could_not_get_current_location) },
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Selected location info card
            uiState.selectedLocation?.let { location ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.selected_location_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when (uiState.addressState) {
                                AddressResolutionState.RESOLVING -> stringResource(R.string.resolving_address)
                                AddressResolutionState.RESOLVED -> location.address
                                AddressResolutionState.FAILED -> {
                                    val lat = location.latLng.latitude
                                    val lng = location.latLng.longitude
                                    stringResource(R.string.coordinates_format, lat, lng)
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            OutlinedButton(
                                onClick = {
                                    onLocationSelected(
                                        location.latLng.latitude,
                                        location.latLng.longitude,
                                        location.address
                                    )
                                }
                            ) {
                                Text(stringResource(R.string.use_this_location))
                            }
                        }
                    }
                }
            }

            // Map
            GoogleMapCompose(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                hasLocationPermission = hasLocationPermission,
                onLocationSelected = { latLng ->
                    viewModel.selectLocation(latLng)
                },
                selectedLocation = uiState.selectedLocation?.latLng,
                currentLocation = uiState.currentLocation
            )

            // Current location button
            Button(
                onClick = {
                    if (hasLocationPermission) {
                        scope.launch {
                            viewModel.useCurrentLocation()
                        }
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.use_current_location))
            }
        }
    }
}

@Composable
fun GoogleMapCompose(
    modifier: Modifier = Modifier,
    hasLocationPermission: Boolean,
    onLocationSelected: (LatLng) -> Unit,
    selectedLocation: LatLng?,
    currentLocation: LatLng?
) {
    val defaultLocation = LatLng(52.5200, 13.4050) // Berlin city center fallback
    val initialLocation = currentLocation ?: defaultLocation
    
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialLocation, 12f)
    }

    // Animate camera to selected location when it changes
    LaunchedEffect(selectedLocation) {
        selectedLocation?.let { location ->
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(location, 15f),
                1000  // Animation duration in ms
            )
        }
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            isMyLocationEnabled = hasLocationPermission
        ),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = true,
            myLocationButtonEnabled = false
        ),
        onMapClick = { latLng ->
            onLocationSelected(latLng)
        }
    ) {
        selectedLocation?.let { location ->
            Marker(
                state = MarkerState(position = location),
                title = stringResource(R.string.selected_location_marker)
            )
        }
    }
}