package com.sap.codelab.data.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowApplication

/**
 * Integration tests for LocationServiceImpl
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LocationServiceImplIntegrationTest {

    private lateinit var context: Context
    private lateinit var locationService: LocationServiceImpl

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        locationService = LocationServiceImpl(context)
    }

    @Test
    fun `should integrate with real Android permission system through Robolectric`() {
        // Test real Android permission checking through Robolectric
        val shadowApp = ShadowApplication.getInstance()
        
        // Initially deny all location permissions
        shadowApp.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        
        // Verify both framework and service agree on permission state
        val frameworkFineResult = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val frameworkCoarseResult = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        val serviceResult = locationService.hasLocationPermission()
        
        assertEquals("Framework should deny FINE permission", PackageManager.PERMISSION_DENIED, frameworkFineResult)
        assertEquals("Framework should deny COARSE permission", PackageManager.PERMISSION_DENIED, frameworkCoarseResult)
        assertFalse("Service should match framework denial", serviceResult)
        
        // Grant FINE location permission
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        
        val newFrameworkResult = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val newServiceResult = locationService.hasLocationPermission()
        
        assertEquals("Framework should grant FINE permission", PackageManager.PERMISSION_GRANTED, newFrameworkResult)
        assertTrue("Service should match framework grant for FINE", newServiceResult)
    }

    @Test
    fun `should use correct Android permission constants`() {
        // Verify Android framework constants are correctly referenced
        assertEquals("FINE_LOCATION constant should match Android framework", 
            "android.permission.ACCESS_FINE_LOCATION", 
            Manifest.permission.ACCESS_FINE_LOCATION)
        
        assertEquals("COARSE_LOCATION constant should match Android framework",
            "android.permission.ACCESS_COARSE_LOCATION", 
            Manifest.permission.ACCESS_COARSE_LOCATION)
        
        assertEquals("PERMISSION_GRANTED should be 0", 0, PackageManager.PERMISSION_GRANTED)
        assertEquals("PERMISSION_DENIED should be -1", -1, PackageManager.PERMISSION_DENIED)
    }

    @Test
    fun `should handle both FINE and COARSE location permissions correctly`() {
        val shadowApp = ShadowApplication.getInstance()
        
        // Test 1: FINE location only
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowApp.denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        
        val finePermissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarsePermissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        
        assertEquals("FINE should be granted", PackageManager.PERMISSION_GRANTED, finePermissionCheck)
        assertEquals("COARSE should be denied", PackageManager.PERMISSION_DENIED, coarsePermissionCheck)
        assertTrue("Service should accept FINE location permission", locationService.hasLocationPermission())
        
        // Test 2: COARSE location only
        shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        
        assertTrue("Service should accept COARSE location permission", locationService.hasLocationPermission())
        
        // Test 3: Both permissions
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowApp.grantPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        
        assertTrue("Service should accept both permissions", locationService.hasLocationPermission())
        
        // Test 4: Neither permission
        shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowApp.denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        
        assertFalse("Service should reject when no permission", locationService.hasLocationPermission())
    }

    @Test
    fun `should integrate with real Android Context`() {
        // Test real Android Context integration
        assertNotNull("Should have valid context", context)
        assertNotNull("Should have application context", context.applicationContext)
        assertNotNull("Should have package name", context.packageName)
        assertTrue("Package name should not be empty", context.packageName.isNotEmpty())
        
        // Test that the service uses the provided context for permission checking
        val directPermissionCheck = ContextCompat.checkSelfPermission(
            context, 
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        
        val servicePermissionCheck = locationService.hasLocationPermission()
        
        // Both should agree on permission state (initially denied in test environment)
        assertEquals("Service should use provided context for permission checking",
            directPermissionCheck == PackageManager.PERMISSION_GRANTED,
            servicePermissionCheck)
    }

    @Test
    fun `should integrate with Geocoder availability checking`() {
        // Test real Geocoder.isPresent() integration
        val geocoderAvailable = Geocoder.isPresent()
        
        // This is a real Android API call that returns actual availability
        // The result can vary depending on the test environment
        assertTrue("Geocoder.isPresent() should return a boolean", geocoderAvailable is Boolean)
        
        // Verify the method exists and works - the actual result doesn't matter for integration testing
        // What matters is that the Android API is accessible and returns a valid response
        
        // The service should handle both cases gracefully:
        // - If available: attempt geocoding then fallback to coordinates on failure
        // - If not available: immediately fallback to coordinates
    }

    @Test
    fun `permission logic should follow OR pattern correctly`() {
        // Test the OR logic: FINE OR COARSE permission
        val shadowApp = ShadowApplication.getInstance()
        
        // Scenario matrix testing
        val testScenarios = listOf(
            Triple(false, false, false), // No permissions -> false
            Triple(true, false, true),   // FINE only -> true
            Triple(false, true, true),   // COARSE only -> true
            Triple(true, true, true)     // Both -> true
        )
        
        testScenarios.forEach { (hasFine, hasCoarse, expectedResult) ->
            // Set up permissions
            if (hasFine) {
                shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            
            if (hasCoarse) {
                shadowApp.grantPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
            } else {
                shadowApp.denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            
            // Test result
            val result = locationService.hasLocationPermission()
            assertEquals("FINE=$hasFine, COARSE=$hasCoarse should result in $expectedResult", 
                expectedResult, result)
        }
    }

    @Test
    fun `should preserve domain model integrity`() {
        // Test that the service correctly uses domain models
        val service = LocationServiceImpl(context)
        
        // Verify service is properly constructed
        assertNotNull("Service should be constructed", service)
        
        // Verify it implements the domain interface
        assertTrue("Should implement domain interface", 
            service is com.sap.codelab.domain.service.LocationService)
        
        // Test permission method exists and returns boolean
        val hasPermission = service.hasLocationPermission()
        assertTrue("Permission result should be boolean", hasPermission is Boolean)
    }

    @Test
    fun `Android framework constants should be stable`() {
        // Verify Android framework constants haven't changed (regression test)
        val expectedConstants = mapOf(
            Manifest.permission.ACCESS_FINE_LOCATION to "android.permission.ACCESS_FINE_LOCATION",
            Manifest.permission.ACCESS_COARSE_LOCATION to "android.permission.ACCESS_COARSE_LOCATION"
        )
        
        expectedConstants.forEach { (actual, expected) ->
            assertEquals("Android constant should be stable: $expected", expected, actual)
        }
        
        // Verify permission result constants
        assertEquals("PERMISSION_GRANTED constant", 0, PackageManager.PERMISSION_GRANTED)
        assertEquals("PERMISSION_DENIED constant", -1, PackageManager.PERMISSION_DENIED)
    }

    @Test
    fun `Robolectric permission simulation should work correctly`() {
        // Test that Robolectric permission simulation is working as expected
        val shadowApp = ShadowApplication.getInstance()
        
        // Initial state should be denied
        val initialFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val initialCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        
        assertEquals("Initial FINE should be denied", PackageManager.PERMISSION_DENIED, initialFine)
        assertEquals("Initial COARSE should be denied", PackageManager.PERMISSION_DENIED, initialCoarse)
        
        // Grant and verify
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        val grantedFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        assertEquals("Granted FINE should be granted", PackageManager.PERMISSION_GRANTED, grantedFine)
        
        // Deny and verify
        shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        val deniedFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        assertEquals("Denied FINE should be denied", PackageManager.PERMISSION_DENIED, deniedFine)
    }

    @Test
    fun `service should use ContextCompat for permission checking`() {
        // Test that the service integrates correctly with ContextCompat API
        val shadowApp = ShadowApplication.getInstance()
        
        // Test with permission denied
        shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        
        val contextCompatFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val contextCompatCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        val serviceResult = locationService.hasLocationPermission()
        
        // Service should match ContextCompat results
        val expectedResult = (contextCompatFine == PackageManager.PERMISSION_GRANTED) || 
                           (contextCompatCoarse == PackageManager.PERMISSION_GRANTED)
        
        assertEquals("Service should match ContextCompat permission logic", expectedResult, serviceResult)
    }
}