package com.sap.codelab.domain.usecase

import android.content.Context
import com.sap.codelab.R
import com.sap.codelab.domain.model.Location
import com.sap.codelab.domain.service.LocationService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GetCurrentLocationUseCase
 */
class GetCurrentLocationUseCaseTest {

    private lateinit var locationService: LocationService
    private lateinit var context: Context
    private lateinit var getCurrentLocationUseCase: GetCurrentLocationUseCase

    private val testLocation = Location(latitude = 37.7749, longitude = -122.4194)
    private val permissionDeniedMessage = "Location permission not granted"

    @Before
    fun setUp() {
        locationService = mockk()
        context = mockk()
        getCurrentLocationUseCase = GetCurrentLocationUseCase(locationService, context)

        // Mock the permission denied string resource
        every { context.getString(R.string.location_permission_not_granted) } returns permissionDeniedMessage
    }

    @Test
    fun `invoke should return success when permission granted and service succeeds`() = runTest {
        // Given
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.success(testLocation)

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Location should match service result", testLocation, result.getOrNull())
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should return failure when permission denied`() = runTest {
        // Given
        every { locationService.hasLocationPermission() } returns false

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be failure", result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue("Exception should be SecurityException", exception is SecurityException)
        assertEquals("Exception message should match permission denied message", permissionDeniedMessage, exception?.message)
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        verify(exactly = 1) { context.getString(R.string.location_permission_not_granted) }
        coVerify(exactly = 0) { locationService.getCurrentLocation() } // Should not call service
    }

    @Test
    fun `invoke should return failure when permission granted but service fails`() = runTest {
        // Given
        val serviceException = RuntimeException("GPS disabled")
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.failure(serviceException)

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be failure", result.isFailure)
        assertEquals("Exception should match service exception", serviceException, result.exceptionOrNull())
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should propagate service exceptions correctly when permission granted`() = runTest {
        // Given
        val networkException = java.net.SocketTimeoutException("Network timeout")
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.failure(networkException)

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be failure", result.isFailure)
        assertEquals("Should propagate network exception", networkException, result.exceptionOrNull())
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should handle location service returning security exception when permission check passes`() = runTest {
        // Given - Permission check passes but service still fails with SecurityException
        val serviceSecurityException = SecurityException("Location hardware unavailable")
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.failure(serviceSecurityException)

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be failure", result.isFailure)
        assertEquals("Should propagate service security exception", serviceSecurityException, result.exceptionOrNull())
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should return different locations from service`() = runTest {
        // Given
        val nycLocation = Location(latitude = 40.7128, longitude = -74.0060)
        val londonLocation = Location(latitude = 51.5074, longitude = -0.1278)
        
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returnsMany listOf(
            Result.success(nycLocation),
            Result.success(londonLocation)
        )

        // When
        val firstResult = getCurrentLocationUseCase.invoke()
        val secondResult = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("First result should be successful", firstResult.isSuccess)
        assertTrue("Second result should be successful", secondResult.isSuccess)
        assertEquals("First location should be NYC", nycLocation, firstResult.getOrNull())
        assertEquals("Second location should be London", londonLocation, secondResult.getOrNull())
        
        verify(exactly = 2) { locationService.hasLocationPermission() }
        coVerify(exactly = 2) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should handle extreme coordinate values from service`() = runTest {
        // Given
        val extremeLocation = Location(latitude = -89.999, longitude = 179.999)
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.success(extremeLocation)

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle extreme coordinates", extremeLocation, result.getOrNull())
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should handle zero coordinates from service`() = runTest {
        // Given
        val nullIslandLocation = Location(latitude = 0.0, longitude = 0.0)
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.success(nullIslandLocation)

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle zero coordinates", nullIslandLocation, result.getOrNull())
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should handle very precise coordinates from service`() = runTest {
        // Given
        val preciseLocation = Location(latitude = 37.774929412, longitude = -122.419416328)
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.success(preciseLocation)

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle precise coordinates", preciseLocation, result.getOrNull())
        
        verify(exactly = 1) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() }
    }

    @Test
    fun `invoke should use correct context string resource for permission denied`() = runTest {
        // Given
        val customPermissionMessage = "Custom permission denied message"
        every { locationService.hasLocationPermission() } returns false
        every { context.getString(R.string.location_permission_not_granted) } returns customPermissionMessage

        // When
        val result = getCurrentLocationUseCase.invoke()

        // Then
        assertTrue("Result should be failure", result.isFailure)
        val exception = result.exceptionOrNull()
        assertEquals("Should use custom permission message", customPermissionMessage, exception?.message)
        
        verify(exactly = 1) { context.getString(R.string.location_permission_not_granted) }
    }

    @Test
    fun `invoke should not call service when permission denied multiple times`() = runTest {
        // Given
        every { locationService.hasLocationPermission() } returns false

        // When
        getCurrentLocationUseCase.invoke()
        getCurrentLocationUseCase.invoke()
        getCurrentLocationUseCase.invoke()

        // Then
        verify(exactly = 3) { locationService.hasLocationPermission() }
        verify(exactly = 3) { context.getString(R.string.location_permission_not_granted) }
        coVerify(exactly = 0) { locationService.getCurrentLocation() } // Should never call service
    }

    @Test
    fun `invoke should handle permission state changes between calls`() = runTest {
        // Given
        every { locationService.hasLocationPermission() } returnsMany listOf(false, true)
        coEvery { locationService.getCurrentLocation() } returns Result.success(testLocation)

        // When
        val firstResult = getCurrentLocationUseCase.invoke() // Permission denied
        val secondResult = getCurrentLocationUseCase.invoke() // Permission granted

        // Then
        assertTrue("First result should be failure", firstResult.isFailure)
        assertTrue("First exception should be SecurityException", firstResult.exceptionOrNull() is SecurityException)
        
        assertTrue("Second result should be success", secondResult.isSuccess)
        assertEquals("Second result should contain location", testLocation, secondResult.getOrNull())
        
        verify(exactly = 2) { locationService.hasLocationPermission() }
        coVerify(exactly = 1) { locationService.getCurrentLocation() } // Only called once when permission granted
    }

    @Test
    fun `invoke should handle concurrent permission checks correctly`() = runTest {
        // Given
        every { locationService.hasLocationPermission() } returns true
        coEvery { locationService.getCurrentLocation() } returns Result.success(testLocation)

        // When - Simulate concurrent calls
        val results = listOf(
            getCurrentLocationUseCase.invoke(),
            getCurrentLocationUseCase.invoke(),
            getCurrentLocationUseCase.invoke()
        )

        // Then
        results.forEach { result ->
            assertTrue("All results should be successful", result.isSuccess)
            assertEquals("All results should contain same location", testLocation, result.getOrNull())
        }
        
        verify(exactly = 3) { locationService.hasLocationPermission() }
        coVerify(exactly = 3) { locationService.getCurrentLocation() }
    }
}
