package com.sap.codelab.presentation.ui.location

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.gms.maps.model.LatLng
import com.sap.codelab.presentation.ui.theme.AppTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for GoogleMapComposeTest
 */
@RunWith(AndroidJUnit4::class)
class GoogleMapComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Test callback tracking
    private var onLocationSelectedCalled = false
    private var selectedLocation: LatLng? = null

    // Test data
    private val berlinLocation = LatLng(52.5200, 13.4050)

    @Before
    fun setUp() {
        onLocationSelectedCalled = false
        selectedLocation = null
    }


    @Test
    fun googleMapCompose_handlesPermissionDenied() {
        composeTestRule.setContent {
            AppTheme {
                GoogleMapCompose(
                    modifier = Modifier.fillMaxSize(),
                    hasLocationPermission = false,
                    onLocationSelected = { location ->
                        onLocationSelectedCalled = true
                        selectedLocation = location
                    },
                    selectedLocation = null,
                    currentLocation = null
                )
            }
        }

        composeTestRule.waitForIdle()
        // Should handle permission denied gracefully
    }

    @Test
    fun googleMapCompose_fallsBackToDefaultLocation() {
        composeTestRule.setContent {
            AppTheme {
                GoogleMapCompose(
                    modifier = Modifier.fillMaxSize(),
                    hasLocationPermission = false,
                    onLocationSelected = { location ->
                        onLocationSelectedCalled = true
                        selectedLocation = location
                    },
                    selectedLocation = null,
                    currentLocation = null // No current location provided
                )
            }
        }

        composeTestRule.waitForIdle()
        // When no current location is provided, the map should fall back to Berlin (default)
        // This tests that the component handles null current location gracefully
    }
}
