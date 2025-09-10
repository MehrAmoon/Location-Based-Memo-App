package com.sap.codelab.domain.usecase

import com.sap.codelab.domain.service.LocationService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GetAddressFromLocationUseCase
 * 
 * This use case is a simple delegation wrapper around LocationService.
 * Tests verify proper delegation and result propagation.
 */
class GetAddressFromLocationUseCaseTest {

    private lateinit var locationService: LocationService
    private lateinit var getAddressFromLocationUseCase: GetAddressFromLocationUseCase

    private val testLatitude = 37.7749
    private val testLongitude = -122.4194
    private val testAddress = "123 Main St, San Francisco, CA, USA"

    @Before
    fun setUp() {
        locationService = mockk()
        getAddressFromLocationUseCase = GetAddressFromLocationUseCase(locationService)
    }

    @Test
    fun `invoke should return success when service returns success`() = runTest {
        // Given
        coEvery { locationService.getAddressFromLocation(testLatitude, testLongitude) } returns Result.success(testAddress)

        // When
        val result = getAddressFromLocationUseCase.invoke(testLatitude, testLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Address should match service result", testAddress, result.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(testLatitude, testLongitude) }
    }

    @Test
    fun `invoke should return failure when service returns failure`() = runTest {
        // Given
        val serviceException = RuntimeException("Geocoding service unavailable")
        coEvery { locationService.getAddressFromLocation(testLatitude, testLongitude) } returns Result.failure(serviceException)

        // When
        val result = getAddressFromLocationUseCase.invoke(testLatitude, testLongitude)

        // Then
        assertTrue("Result should be failure", result.isFailure)
        assertEquals("Exception should match service exception", serviceException, result.exceptionOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(testLatitude, testLongitude) }
    }

    @Test
    fun `invoke should return success with coordinates fallback`() = runTest {
        // Given
        val coordinatesString = "37.7749, -122.4194"
        coEvery { locationService.getAddressFromLocation(testLatitude, testLongitude) } returns Result.success(coordinatesString)

        // When
        val result = getAddressFromLocationUseCase.invoke(testLatitude, testLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should return coordinates fallback", coordinatesString, result.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(testLatitude, testLongitude) }
    }

    @Test
    fun `invoke should handle negative coordinates correctly`() = runTest {
        // Given
        val negativeLatitude = -34.6037
        val negativeLongitude = -58.3816
        val addressInBuenosAires = "Buenos Aires, Argentina"
        coEvery { locationService.getAddressFromLocation(negativeLatitude, negativeLongitude) } returns Result.success(addressInBuenosAires)

        // When
        val result = getAddressFromLocationUseCase.invoke(negativeLatitude, negativeLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle negative coordinates", addressInBuenosAires, result.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(negativeLatitude, negativeLongitude) }
    }

    @Test
    fun `invoke should handle zero coordinates`() = runTest {
        // Given
        val zeroLatitude = 0.0
        val zeroLongitude = 0.0
        val nullIslandAddress = "Gulf of Guinea"
        coEvery { locationService.getAddressFromLocation(zeroLatitude, zeroLongitude) } returns Result.success(nullIslandAddress)

        // When
        val result = getAddressFromLocationUseCase.invoke(zeroLatitude, zeroLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle zero coordinates", nullIslandAddress, result.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(zeroLatitude, zeroLongitude) }
    }

    @Test
    fun `invoke should handle extreme coordinate values`() = runTest {
        // Given - Near the poles and international date line
        val extremeLatitude = 89.999
        val extremeLongitude = 179.999
        val extremeAddress = "Arctic Ocean"
        coEvery { locationService.getAddressFromLocation(extremeLatitude, extremeLongitude) } returns Result.success(extremeAddress)

        // When
        val result = getAddressFromLocationUseCase.invoke(extremeLatitude, extremeLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle extreme coordinates", extremeAddress, result.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(extremeLatitude, extremeLongitude) }
    }

    @Test
    fun `invoke should handle invalid coordinates gracefully`() = runTest {
        // Given - Invalid coordinates (outside valid ranges)
        val invalidLatitude = 91.0 // Invalid: latitude must be -90 to 90
        val invalidLongitude = 181.0 // Invalid: longitude must be -180 to 180
        val invalidCoordinatesException = IllegalArgumentException("Invalid coordinates")
        coEvery { locationService.getAddressFromLocation(invalidLatitude, invalidLongitude) } returns Result.failure(invalidCoordinatesException)

        // When
        val result = getAddressFromLocationUseCase.invoke(invalidLatitude, invalidLongitude)

        // Then
        assertTrue("Result should be failure for invalid coordinates", result.isFailure)
        assertEquals("Exception should indicate invalid coordinates", invalidCoordinatesException, result.exceptionOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(invalidLatitude, invalidLongitude) }
    }

    @Test
    fun `invoke should propagate service exceptions correctly`() = runTest {
        // Given
        val networkException = java.net.UnknownHostException("Network unavailable")
        coEvery { locationService.getAddressFromLocation(testLatitude, testLongitude) } returns Result.failure(networkException)

        // When
        val result = getAddressFromLocationUseCase.invoke(testLatitude, testLongitude)

        // Then
        assertTrue("Result should be failure", result.isFailure)
        assertEquals("Should propagate network exception", networkException, result.exceptionOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(testLatitude, testLongitude) }
    }

    @Test
    fun `invoke should handle empty address string from service`() = runTest {
        // Given
        val emptyAddress = ""
        coEvery { locationService.getAddressFromLocation(testLatitude, testLongitude) } returns Result.success(emptyAddress)

        // When
        val result = getAddressFromLocationUseCase.invoke(testLatitude, testLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle empty address", emptyAddress, result.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(testLatitude, testLongitude) }
    }

    @Test
    fun `invoke should handle very long address strings`() = runTest {
        // Given
        val veryLongAddress = "A".repeat(1000) + ", Very Long Street Name, " + "B".repeat(500) + " City"
        coEvery { locationService.getAddressFromLocation(testLatitude, testLongitude) } returns Result.success(veryLongAddress)

        // When
        val result = getAddressFromLocationUseCase.invoke(testLatitude, testLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle very long addresses", veryLongAddress, result.getOrNull())
        assertTrue("Address should be longer than 1000 characters", result.getOrNull()!!.length > 1000)
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(testLatitude, testLongitude) }
    }

    @Test
    fun `invoke should handle special characters in address`() = runTest {
        // Given
        val specialCharAddress = "Café München 🏰, Straße des 17. Juni, Berlin, Deutschland"
        coEvery { locationService.getAddressFromLocation(testLatitude, testLongitude) } returns Result.success(specialCharAddress)

        // When
        val result = getAddressFromLocationUseCase.invoke(testLatitude, testLongitude)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        assertEquals("Should handle special characters", specialCharAddress, result.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(testLatitude, testLongitude) }
    }

    @Test
    fun `invoke should handle multiple sequential calls correctly`() = runTest {
        // Given
        val firstCoords = Pair(40.7128, -74.0060) // New York
        val secondCoords = Pair(51.5074, -0.1278) // London
        val nycAddress = "New York, NY, USA"
        val londonAddress = "London, UK"
        
        coEvery { locationService.getAddressFromLocation(firstCoords.first, firstCoords.second) } returns Result.success(nycAddress)
        coEvery { locationService.getAddressFromLocation(secondCoords.first, secondCoords.second) } returns Result.success(londonAddress)

        // When
        val firstResult = getAddressFromLocationUseCase.invoke(firstCoords.first, firstCoords.second)
        val secondResult = getAddressFromLocationUseCase.invoke(secondCoords.first, secondCoords.second)

        // Then
        assertTrue("First result should be successful", firstResult.isSuccess)
        assertTrue("Second result should be successful", secondResult.isSuccess)
        assertEquals("First address should be NYC", nycAddress, firstResult.getOrNull())
        assertEquals("Second address should be London", londonAddress, secondResult.getOrNull())
        
        coVerify(exactly = 1) { locationService.getAddressFromLocation(firstCoords.first, firstCoords.second) }
        coVerify(exactly = 1) { locationService.getAddressFromLocation(secondCoords.first, secondCoords.second) }
    }

    @Test
    fun `invoke should verify correct parameter passing to service`() = runTest {
        // Given
        val preciseLatitude = 37.774929
        val preciseLongitude = -122.419416
        val address = "Precise Location Address"
        coEvery { locationService.getAddressFromLocation(preciseLatitude, preciseLongitude) } returns Result.success(address)

        // When
        getAddressFromLocationUseCase.invoke(preciseLatitude, preciseLongitude)

        // Then - Verify exact parameters were passed
        coVerify(exactly = 1) { 
            locationService.getAddressFromLocation(
                eq(preciseLatitude), 
                eq(preciseLongitude)
            ) 
        }
    }
}
