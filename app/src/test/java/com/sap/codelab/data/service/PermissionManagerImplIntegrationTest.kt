package com.sap.codelab.data.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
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
 * Integration tests for PermissionManagerImpl
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PermissionManagerImplIntegrationTest {

    private lateinit var context: Context
    private lateinit var permissionManager: PermissionManagerImpl

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        permissionManager = PermissionManagerImpl(context)
    }

    @Test
    fun `should integrate with real Android permission system for location permissions`() {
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
        val serviceResult = permissionManager.hasLocationPermission()
        
        assertEquals("Framework should deny FINE permission", PackageManager.PERMISSION_DENIED, frameworkFineResult)
        assertEquals("Framework should deny COARSE permission", PackageManager.PERMISSION_DENIED, frameworkCoarseResult)
        assertFalse("Service should match framework denial", serviceResult)
        
        // Grant FINE location permission
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        
        val newFrameworkResult = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val newServiceResult = permissionManager.hasLocationPermission()
        
        assertEquals("Framework should grant FINE permission", PackageManager.PERMISSION_GRANTED, newFrameworkResult)
        assertTrue("Service should match framework grant for FINE", newServiceResult)
    }

    @Test
    fun `should handle FINE location permission correctly`() {
        val shadowApp = ShadowApplication.getInstance()
        
        // Test 1: FINE location granted
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowApp.denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        
        val finePermissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        
        assertEquals("FINE should be granted", PackageManager.PERMISSION_GRANTED, finePermissionCheck)
        assertTrue("Service should accept FINE location permission", permissionManager.hasLocationPermission())
        
        // Test 2: No permissions
        shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowApp.denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)
        
        assertFalse("Service should reject when no permission", permissionManager.hasLocationPermission())
    }

    @Test
    fun `should handle background location permission with API level awareness`() {
        val shadowApp = ShadowApplication.getInstance()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ behavior
            shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            shadowApp.denyPermissions(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            
            assertTrue("Should have foreground location", permissionManager.hasLocationPermission())
            assertFalse("Should not have background location without explicit grant", 
                permissionManager.hasBackgroundLocationPermission())
            
            // Grant background location
            shadowApp.grantPermissions(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            assertTrue("Should have background location when explicitly granted", 
                permissionManager.hasBackgroundLocationPermission())
        } else {
            // Android 9 and below behavior
            shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            assertTrue("Should have background permission via regular location on older Android", 
                permissionManager.hasBackgroundLocationPermission())
        }
    }

    @Test
    fun `should handle notification permission with API level awareness`() {
        val shadowApp = ShadowApplication.getInstance()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ behavior
            shadowApp.denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
            assertFalse("Should not have notification permission when denied on Android 13+", 
                permissionManager.hasNotificationPermission())
            
            shadowApp.grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
            assertTrue("Should have notification permission when granted on Android 13+", 
                permissionManager.hasNotificationPermission())
        } else {
            // Android 12 and below behavior
            assertTrue("Should always have notification permission on older Android", 
                permissionManager.hasNotificationPermission())
        }
    }

    @Test
    fun `should correctly evaluate all required permissions`() {
        val shadowApp = ShadowApplication.getInstance()
        
        // Initially no permissions
        shadowApp.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
        assertFalse("Should not have all permissions initially", 
            permissionManager.hasAllRequiredPermissions())
        
        // Grant location
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        
        // Check what additional permissions are needed based on API level
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            shadowApp.grantPermissions(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            shadowApp.grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        assertTrue("Should have all required permissions when all granted", 
            permissionManager.hasAllRequiredPermissions())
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
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            assertEquals("BACKGROUND_LOCATION constant should match Android framework",
                "android.permission.ACCESS_BACKGROUND_LOCATION", 
                Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            assertEquals("POST_NOTIFICATIONS constant should match Android framework",
                "android.permission.POST_NOTIFICATIONS", 
                Manifest.permission.POST_NOTIFICATIONS)
        }
        
        assertEquals("PERMISSION_GRANTED should be 0", 0, PackageManager.PERMISSION_GRANTED)
        assertEquals("PERMISSION_DENIED should be -1", -1, PackageManager.PERMISSION_DENIED)
    }

    @Test
    fun `should integrate with real Android Context for permission checking`() {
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
        
        val servicePermissionCheck = permissionManager.hasLocationPermission()
        
        // Both should agree on permission state (initially denied in test environment)
        assertEquals("Service should use provided context for permission checking",
            directPermissionCheck == PackageManager.PERMISSION_GRANTED,
            servicePermissionCheck)
    }

    @Test
    fun `should handle API level constants correctly`() {
        // Test Android API level constants used by the service
        assertEquals("API level Q should be 29", 29, Build.VERSION_CODES.Q)
        assertEquals("API level TIRAMISU should be 33", 33, Build.VERSION_CODES.TIRAMISU)
        
        // Test version comparison logic that the service uses
        val isAndroid10Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val isAndroid13Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        
        assertTrue("Should have reasonable SDK_INT", Build.VERSION.SDK_INT > 0)
        assertTrue("Q should be less than TIRAMISU", Build.VERSION_CODES.Q < Build.VERSION_CODES.TIRAMISU)
        
        // Verify the logic the service uses
        if (isAndroid10Plus) {
            assertTrue("Should be at least Android 10 for testing", Build.VERSION.SDK_INT >= 29)
        }
        
        if (isAndroid13Plus) {
            assertTrue("Should be at least Android 13 for testing", Build.VERSION.SDK_INT >= 33)
        }
    }

    @Test
    fun `request code constants should be unique and reasonable`() {
        // Verify request codes are unique and well-defined
        val locationCode = PermissionManagerImpl.REQUEST_LOCATION_PERMISSION
        val backgroundCode = PermissionManagerImpl.REQUEST_BACKGROUND_LOCATION_PERMISSION
        val notificationCode = PermissionManagerImpl.REQUEST_NOTIFICATION_PERMISSION
        
        assertTrue("Location code should be positive", locationCode > 0)
        assertTrue("Background code should be positive", backgroundCode > 0)
        assertTrue("Notification code should be positive", notificationCode > 0)
        
        val codes = setOf(locationCode, backgroundCode, notificationCode)
        assertEquals("All request codes should be unique", 3, codes.size)
        
        // Verify expected values
        assertEquals("Location request code should match", 1001, locationCode)
        assertEquals("Background request code should match", 1002, backgroundCode)
        assertEquals("Notification request code should match", 1003, notificationCode)
    }

    @Test
    fun `permission logic should follow FINE location pattern`() {
        val shadowApp = ShadowApplication.getInstance()
        
        // Test location permission logic based on actual implementation
        // The implementation only checks ACCESS_FINE_LOCATION
        val testScenarios = listOf(
            Pair(false, false), // No FINE permission -> false
            Pair(true, true),   // FINE permission -> true
        )
        
        testScenarios.forEach { (hasFine, expectedResult) ->
            // Set up permissions  
            if (hasFine) {
                shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            } else {
                shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            
            // Test result
            val result = permissionManager.hasLocationPermission()
            assertEquals("FINE=$hasFine should result in $expectedResult", 
                expectedResult, result)
        }
    }

    @Test
    fun `should preserve domain model integrity`() {
        // Test that the service correctly implements domain interface
        val service = PermissionManagerImpl(context)
        
        // Verify service is properly constructed
        assertNotNull("Service should be constructed", service)
        
        // Verify it implements the domain interface
        assertTrue("Should implement PermissionManager interface", 
            service is com.sap.codelab.domain.service.PermissionManager)
        
        // Test that permission methods exist and return correct types
        val hasLocation = service.hasLocationPermission()
        val hasBackground = service.hasBackgroundLocationPermission()
        val hasNotification = service.hasNotificationPermission()
        val hasAll = service.hasAllRequiredPermissions()
        
        assertTrue("Location permission should be boolean", hasLocation is Boolean)
        assertTrue("Background permission should be boolean", hasBackground is Boolean)
        assertTrue("Notification permission should be boolean", hasNotification is Boolean)
        assertTrue("All permissions should be boolean", hasAll is Boolean)
    }

    @Test
    fun `Robolectric permission simulation should work correctly for all permission types`() {
        // Test that Robolectric permission simulation works for all permission types
        val shadowApp = ShadowApplication.getInstance()
        
        val permissionsToTest = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissionsToTest.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToTest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        permissionsToTest.forEach { permission ->
            // Initial state should be denied
            val initialState = ContextCompat.checkSelfPermission(context, permission)
            assertEquals("Initial $permission should be denied", PackageManager.PERMISSION_DENIED, initialState)
            
            // Grant and verify
            shadowApp.grantPermissions(permission)
            val grantedState = ContextCompat.checkSelfPermission(context, permission)
            assertEquals("Granted $permission should be granted", PackageManager.PERMISSION_GRANTED, grantedState)
            
            // Deny and verify
            shadowApp.denyPermissions(permission)
            val deniedState = ContextCompat.checkSelfPermission(context, permission)
            assertEquals("Denied $permission should be denied", PackageManager.PERMISSION_DENIED, deniedState)
        }
    }

    @Test
    fun `should handle permission state changes dynamically`() {
        val shadowApp = ShadowApplication.getInstance()
        
        // Test dynamic permission state changes
        assertFalse("Should not have location permission initially", permissionManager.hasLocationPermission())
        
        // Grant location permission
        shadowApp.grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        assertTrue("Should detect granted permission", permissionManager.hasLocationPermission())
        
        // Test all required permissions logic
        assertFalse("Should not have all permissions with only location", permissionManager.hasAllRequiredPermissions())
        
        // Grant additional permissions based on API level
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            shadowApp.grantPermissions(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            shadowApp.grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        assertTrue("Should have all required permissions when all granted", 
            permissionManager.hasAllRequiredPermissions())
        
        // Revoke location permission
        shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        assertFalse("Should detect revoked permission", permissionManager.hasLocationPermission())
        assertFalse("Should not have all permissions when location revoked", 
            permissionManager.hasAllRequiredPermissions())
    }
}