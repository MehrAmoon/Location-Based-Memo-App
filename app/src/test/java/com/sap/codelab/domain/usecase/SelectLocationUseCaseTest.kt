package com.sap.codelab.domain.usecase

import android.content.Context
import com.sap.codelab.R
import com.sap.codelab.domain.model.Location
import com.sap.codelab.domain.model.SelectedLocation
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
 * Unit tests for SelectLocationUseCase
 */
class SelectLocationUseCaseTest {

    private lateinit var getAddressFromLocationUseCase: GetAddressFromLocationUseCase
    private lateinit var context: Context
    private lateinit var selectLocationUseCase: SelectLocationUseCase

    private val testLocation = Location(latitude = 37.7749, longitude = -122.4194)
    private val testAddress = "123 Main St, San Francisco, CA, USA"
    private val formattedCoordinates = "Lat: 37.7749, Lng: -122.4194"

    @Before
    fun setUp() {
        getAddressFromLocationUseCase = mockk()
        context = mockk()
        selectLocationUseCase = SelectLocationUseCase(getAddressFromLocationUseCase, context)

        // Mock the coordinates format string resource
        every { context.getString(R.string.coordinates_format, any<Double>(), any<Double>()) } returns formattedCoordinates
    }

    @Test
    fun `invoke should return success with address when address resolution succeeds`() = runTest {
        // Given
        coEvery { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) } returns Result.success(testAddress)

        // When
        val result = selectLocationUseCase.invoke(testLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match input", testLocation, selectedLocation.location)
        assertEquals("Address should match resolved address", testAddress, selectedLocation.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) }
        verify(exactly = 0) { context.getString(any(), any<Double>(), any<Double>()) } // Should not use fallback
    }

    @Test
    fun `invoke should return success with coordinates fallback when address resolution fails`() = runTest {
        // Given
        val addressException = RuntimeException("Geocoding service unavailable")
        coEvery { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) } returns Result.failure(addressException)

        // When
        val result = selectLocationUseCase.invoke(testLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match input", testLocation, selectedLocation.location)
        assertEquals("Address should be coordinates fallback", formattedCoordinates, selectedLocation.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) }
        verify(exactly = 1) { context.getString(R.string.coordinates_format, testLocation.latitude, testLocation.longitude) }
    }

    @Test
    fun `invoke should return success with empty address fallback when address resolution returns empty`() = runTest {
        // Given
        val emptyAddress = ""
        coEvery { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) } returns Result.success(emptyAddress)

        // When
        val result = selectLocationUseCase.invoke(testLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match input", testLocation, selectedLocation.location)
        assertEquals("Address should be empty from service", emptyAddress, selectedLocation.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) }
        verify(exactly = 0) { context.getString(any(), any<Double>(), any<Double>()) } // Success means no fallback
    }

    @Test
    fun `invoke should return failure when address use case throws exception and try-catch catches it`() = runTest {
        // Given
        val runtimeException = RuntimeException("Critical system error")
        coEvery { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) } throws runtimeException

        // When
        val result = selectLocationUseCase.invoke(testLocation)

        // Then
        assertTrue("Result should be failure", result.isFailure)
        assertEquals("Exception should be propagated", runtimeException, result.exceptionOrNull())
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) }
    }

    @Test
    fun `invoke should handle negative coordinates correctly`() = runTest {
        // Given
        val negativeLocation = Location(latitude = -34.6037, longitude = -58.3816)
        val buenosAiresAddress = "Buenos Aires, Argentina"
        coEvery { getAddressFromLocationUseCase.invoke(negativeLocation.latitude, negativeLocation.longitude) } returns Result.success(buenosAiresAddress)

        // When
        val result = selectLocationUseCase.invoke(negativeLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match negative coordinates", negativeLocation, selectedLocation.location)
        assertEquals("Address should be resolved", buenosAiresAddress, selectedLocation.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(negativeLocation.latitude, negativeLocation.longitude) }
    }

    @Test
    fun `invoke should handle zero coordinates correctly`() = runTest {
        // Given
        val nullIslandLocation = Location(latitude = 0.0, longitude = 0.0)
        val nullIslandAddress = "Gulf of Guinea"
        coEvery { getAddressFromLocationUseCase.invoke(0.0, 0.0) } returns Result.success(nullIslandAddress)

        // When
        val result = selectLocationUseCase.invoke(nullIslandLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match zero coordinates", nullIslandLocation, selectedLocation.location)
        assertEquals("Address should be resolved", nullIslandAddress, selectedLocation.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(0.0, 0.0) }
    }

    @Test
    fun `invoke should handle extreme coordinates and fallback correctly`() = runTest {
        // Given
        val extremeLocation = Location(latitude = 89.999, longitude = 179.999)
        val extremeCoordinatesFormat = "Lat: 89.9990, Lng: 179.9990"
        every { context.getString(R.string.coordinates_format, extremeLocation.latitude, extremeLocation.longitude) } returns extremeCoordinatesFormat
        coEvery { getAddressFromLocationUseCase.invoke(extremeLocation.latitude, extremeLocation.longitude) } returns Result.failure(RuntimeException("No address found"))

        // When
        val result = selectLocationUseCase.invoke(extremeLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match extreme coordinates", extremeLocation, selectedLocation.location)
        assertEquals("Address should be coordinates fallback", extremeCoordinatesFormat, selectedLocation.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(extremeLocation.latitude, extremeLocation.longitude) }
        verify(exactly = 1) { context.getString(R.string.coordinates_format, extremeLocation.latitude, extremeLocation.longitude) }
    }

    @Test
    fun `invoke should handle very long addresses correctly`() = runTest {
        // Given
        val veryLongAddress = "A".repeat(1000) + ", Very Long Street Name, " + "B".repeat(500) + " City, Country"
        coEvery { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) } returns Result.success(veryLongAddress)

        // When
        val result = selectLocationUseCase.invoke(testLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match input", testLocation, selectedLocation.location)
        assertEquals("Address should handle very long strings", veryLongAddress, selectedLocation.address)
        assertTrue("Address should be longer than 1000 characters", selectedLocation.address.length > 1000)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) }
    }

    @Test
    fun `invoke should handle special characters in addresses`() = runTest {
        // Given
        val specialCharAddress = "Café München 🏰, Straße des 17. Juni, Berlin, Deutschland"
        coEvery { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) } returns Result.success(specialCharAddress)

        // When
        val result = selectLocationUseCase.invoke(testLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should match input", testLocation, selectedLocation.location)
        assertEquals("Address should handle special characters", specialCharAddress, selectedLocation.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) }
    }

    @Test
    fun `invoke should use correct context string formatting for coordinates fallback`() = runTest {
        // Given
        val customCoordinatesFormat = "Custom format: 37.7749, -122.4194"
        every { context.getString(R.string.coordinates_format, testLocation.latitude, testLocation.longitude) } returns customCoordinatesFormat
        coEvery { getAddressFromLocationUseCase.invoke(testLocation.latitude, testLocation.longitude) } returns Result.failure(RuntimeException("Address failed"))

        // When
        val result = selectLocationUseCase.invoke(testLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Should use custom coordinates format", customCoordinatesFormat, selectedLocation.address)
        
        verify(exactly = 1) { context.getString(R.string.coordinates_format, testLocation.latitude, testLocation.longitude) }
    }

    @Test
    fun `invoke should handle multiple sequential calls correctly`() = runTest {
        // Given
        val nycLocation = Location(latitude = 40.7128, longitude = -74.0060)
        val londonLocation = Location(latitude = 51.5074, longitude = -0.1278)
        val nycAddress = "New York, NY, USA"
        val londonAddress = "London, UK"
        
        coEvery { getAddressFromLocationUseCase.invoke(nycLocation.latitude, nycLocation.longitude) } returns Result.success(nycAddress)
        coEvery { getAddressFromLocationUseCase.invoke(londonLocation.latitude, londonLocation.longitude) } returns Result.success(londonAddress)

        // When
        val nycResult = selectLocationUseCase.invoke(nycLocation)
        val londonResult = selectLocationUseCase.invoke(londonLocation)

        // Then
        assertTrue("NYC result should be successful", nycResult.isSuccess)
        assertTrue("London result should be successful", londonResult.isSuccess)
        
        val nycSelected = nycResult.getOrNull()!!
        val londonSelected = londonResult.getOrNull()!!
        
        assertEquals("NYC location should match", nycLocation, nycSelected.location)
        assertEquals("NYC address should match", nycAddress, nycSelected.address)
        assertEquals("London location should match", londonLocation, londonSelected.location)
        assertEquals("London address should match", londonAddress, londonSelected.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(nycLocation.latitude, nycLocation.longitude) }
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(londonLocation.latitude, londonLocation.longitude) }
    }

    @Test
    fun `invoke should handle mixed success and failure scenarios`() = runTest {
        // Given
        val successLocation = Location(latitude = 40.7128, longitude = -74.0060)
        val failureLocation = Location(latitude = 51.5074, longitude = -0.1278)
        val successAddress = "New York, NY, USA"
        val fallbackCoordinates = "Lat: 51.5074, Lng: -0.1278"
        
        coEvery { getAddressFromLocationUseCase.invoke(successLocation.latitude, successLocation.longitude) } returns Result.success(successAddress)
        coEvery { getAddressFromLocationUseCase.invoke(failureLocation.latitude, failureLocation.longitude) } returns Result.failure(RuntimeException("Failed"))
        every { context.getString(R.string.coordinates_format, failureLocation.latitude, failureLocation.longitude) } returns fallbackCoordinates

        // When
        val successResult = selectLocationUseCase.invoke(successLocation)
        val fallbackResult = selectLocationUseCase.invoke(failureLocation)

        // Then
        assertTrue("Success result should be successful", successResult.isSuccess)
        assertTrue("Fallback result should be successful", fallbackResult.isSuccess)
        
        val successSelected = successResult.getOrNull()!!
        val fallbackSelected = fallbackResult.getOrNull()!!
        
        assertEquals("Success address should be resolved", successAddress, successSelected.address)
        assertEquals("Fallback address should be coordinates", fallbackCoordinates, fallbackSelected.address)
        
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(successLocation.latitude, successLocation.longitude) }
        coVerify(exactly = 1) { getAddressFromLocationUseCase.invoke(failureLocation.latitude, failureLocation.longitude) }
        verify(exactly = 1) { context.getString(R.string.coordinates_format, failureLocation.latitude, failureLocation.longitude) }
    }

    @Test
    fun `invoke should handle precise coordinates with proper formatting`() = runTest {
        // Given
        val preciseLocation = Location(latitude = 37.774929412, longitude = -122.419416328)
        val preciseCoordinatesFormat = "Lat: 37.7749, Lng: -122.4194" // Formatted to 4 decimal places
        every { context.getString(R.string.coordinates_format, preciseLocation.latitude, preciseLocation.longitude) } returns preciseCoordinatesFormat
        coEvery { getAddressFromLocationUseCase.invoke(preciseLocation.latitude, preciseLocation.longitude) } returns Result.failure(RuntimeException("No address"))

        // When
        val result = selectLocationUseCase.invoke(preciseLocation)

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        val selectedLocation = result.getOrNull()!!
        assertEquals("Location should preserve precise coordinates", preciseLocation, selectedLocation.location)
        assertEquals("Address should be formatted coordinates", preciseCoordinatesFormat, selectedLocation.address)
        
        verify(exactly = 1) { context.getString(R.string.coordinates_format, preciseLocation.latitude, preciseLocation.longitude) }
    }
}
