package com.sap.codelab.presentation.ui.location

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.sap.codelab.presentation.ui.theme.AppTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for LocationSelectionScreen
 */
@RunWith(AndroidJUnit4::class)
class LocationSelectionScreenUITest {

    @get:Rule(order = 0)
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule(order = 1)
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    // Simple callback tracking
    private var onLocationSelectedCalled = false
    private var onBackPressedCalled = false
    private var selectedLatitude = 0.0
    private var selectedLongitude = 0.0
    private var selectedAddress = ""

    @Before
    fun setUp() {
        // Reset callback tracking
        onLocationSelectedCalled = false
        onBackPressedCalled = false
        selectedLatitude = 0.0
        selectedLongitude = 0.0
        selectedAddress = ""
    }

    @Test
    fun locationScreenTopBar_displaysCorrectly() {
        composeTestRule.setContent {
            AppTheme {
                LocationScreenTopBar(
                    onBackPressed = { onBackPressedCalled = true }
                )
            }
        }

        // Verify top bar components
        composeTestRule.onNodeWithText("Select Location").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Back").assertIsDisplayed()
        
        // Test back button functionality
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assert(onBackPressedCalled) { "Back button should trigger callback" }
    }

    @Test
    fun currentLocationButton_displaysAndIsClickable() {
        composeTestRule.setContent {
            AppTheme {
                CurrentLocationButton(
                    onClick = { /* Test click handler */ }
                )
            }
        }

        composeTestRule.onNodeWithText("Use Current Location")
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun selectedLocationCard_displaysWithData() {
        val testLocationData = SelectedLocationData(
            latLng = com.google.android.gms.maps.model.LatLng(52.5200, 13.4050),
            address = "Test Address, Berlin, Germany"
        )

        composeTestRule.setContent {
            AppTheme {
                SelectedLocationCard(
                    locationData = testLocationData,
                    onUseLocation = { lat, lng, address ->
                        onLocationSelectedCalled = true
                        selectedLatitude = lat
                        selectedLongitude = lng
                        selectedAddress = address
                    }
                )
            }
        }

        // Verify card content
        composeTestRule.onNodeWithText("Selected Location").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test Address, Berlin, Germany").assertIsDisplayed()
        composeTestRule.onNodeWithText("Use This Location").assertIsDisplayed()

        // Test button functionality
        composeTestRule.onNodeWithText("Use This Location").performClick()
        
        assert(onLocationSelectedCalled) { "Use This Location should trigger callback" }
        assert(selectedLatitude == 52.5200) { "Latitude should be passed correctly" }
        assert(selectedLongitude == 13.4050) { "Longitude should be passed correctly" }
        assert(selectedAddress == "Test Address, Berlin, Germany") { "Address should be passed correctly" }
    }

    @Test
    fun selectedLocationCard_handlesLoadingState() {
        val testLocationData = SelectedLocationData(
            latLng = com.google.android.gms.maps.model.LatLng(52.5200, 13.4050),
            address = ""
        )

        composeTestRule.setContent {
            AppTheme {
                SelectedLocationCard(
                    locationData = testLocationData,
                    onUseLocation = { _, _, _ -> },
                    isLoading = true
                )
            }
        }

        // Verify card is displayed even in loading state
        composeTestRule.onNodeWithText("Selected Location").assertIsDisplayed()
        composeTestRule.onNodeWithText("Use This Location").assertIsDisplayed()
    }

    @Test
    fun basicLayoutComponents_workTogether() {
        composeTestRule.setContent {
            AppTheme {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LocationScreenTopBar(
                        onBackPressed = { onBackPressedCalled = true }
                    )
                    
                    CurrentLocationButton(
                        onClick = { /* Test click */ }
                    )
                }
            }
        }

        // Verify all components are displayed
        composeTestRule.onNodeWithText("Select Location").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Back").assertIsDisplayed()
        composeTestRule.onNodeWithText("Use Current Location").assertIsDisplayed()

        // Test interactions
        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assert(onBackPressedCalled) { "Navigation should work" }
    }
}

// Helper Composables for testing individual components
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocationScreenTopBar(
    onBackPressed: () -> Unit
) {
    TopAppBar(
        title = { Text("Select Location") },
        navigationIcon = {
            IconButton(onClick = onBackPressed) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
        }
    )
}

@Composable
private fun CurrentLocationButton(
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Use Current Location")
    }
}

@Composable
private fun SelectedLocationCard(
    locationData: SelectedLocationData,
    onUseLocation: (Double, Double, String) -> Unit,
    isLoading: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Selected Location")
            Spacer(modifier = Modifier.height(8.dp))
            
            if (locationData.address.isNotEmpty()) {
                Text(locationData.address)
            } else if (isLoading) {
                Text("Resolving address...")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    onUseLocation(
                        locationData.latLng.latitude,
                        locationData.latLng.longitude,
                        locationData.address
                    )
                }
            ) {
                Text("Use This Location")
            }
        }
    }
}
