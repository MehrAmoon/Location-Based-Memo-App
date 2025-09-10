package com.sap.codelab.presentation.ui.location

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sap.codelab.presentation.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Modern Compose-based location selection activity.
 */
@AndroidEntryPoint
class LocationSelectionActivity : ComponentActivity() {

    companion object {
        const val EXTRA_LATITUDE = "latitude"
        const val EXTRA_LONGITUDE = "longitude"
        const val EXTRA_LOCATION_NAME = "location_name"

        fun createIntent(context: Context) = Intent(context, LocationSelectionActivity::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                LocationSelectionScreen(
                    onLocationSelected = { lat, lng, name ->
                        setResult(RESULT_OK, Intent().apply {
                            putExtra(EXTRA_LATITUDE, lat)
                            putExtra(EXTRA_LONGITUDE, lng)
                            putExtra(EXTRA_LOCATION_NAME, name)
                        })
                        finish()
                    },
                    onBackPressed = { finish() }
                )
            }
        }
    }
}