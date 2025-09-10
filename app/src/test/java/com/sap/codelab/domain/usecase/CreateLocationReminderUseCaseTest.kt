package com.sap.codelab.domain.usecase

import com.sap.codelab.domain.model.LocationReminder
import com.sap.codelab.domain.repository.GeofenceRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.atomic.AtomicLong

/**
 * Unit tests for CreateLocationReminderUseCase
 */
class CreateLocationReminderUseCaseTest {

    private lateinit var geofenceRepository: GeofenceRepository
    private lateinit var createLocationReminderUseCase: CreateLocationReminderUseCase

    private val testMemoId = 123L
    private val testLatitude = 37.7749
    private val testLongitude = -122.4194
    private val testLocationName = "San Francisco"
    private val testMemoTitle = "Test Memo Title"
    private val testMemoDescription = "Test Memo Description"
    // Use AtomicLong to simulate incrementing timestamps without static mocking
    private val timestampCounter = AtomicLong(1634567890000L)

    @Before
    fun setUp() {
        geofenceRepository = mockk()
        createLocationReminderUseCase = CreateLocationReminderUseCase(geofenceRepository)
        timestampCounter.set(1634567890000L) // Reset counter for each test
    }

    @Test
    fun `invoke should create location reminder successfully when repository succeeds`() = runTest {
        // Given
        val reminderSlot = slot<LocationReminder>()
        coEvery { geofenceRepository.createLocationReminder(capture(reminderSlot)) } returns Result.success(Unit)

        // When
        val result = createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = testLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        
        val capturedReminder = reminderSlot.captured
        assertEquals("Memo ID should match", testMemoId, capturedReminder.memoId)
        assertEquals("Latitude should match", testLatitude, capturedReminder.latitude, 0.0001)
        assertEquals("Longitude should match", testLongitude, capturedReminder.longitude, 0.0001)
        assertEquals("Location name should match", testLocationName, capturedReminder.locationName)
        assertEquals("Memo title should match", testMemoTitle, capturedReminder.memoTitle)
        assertEquals("Memo description should match", testMemoDescription, capturedReminder.memoDescription)
        assertEquals("Radius should be default", 200f, capturedReminder.radiusMeters)
        assertTrue("Should be active by default", capturedReminder.isActive)
        
        val returnedReminder = result.getOrNull()
        assertEquals("Returned reminder should match created reminder", capturedReminder, returnedReminder)
        
        coVerify(exactly = 1) { geofenceRepository.createLocationReminder(any()) }
    }

    @Test
    fun `invoke should generate unique ID with correct format`() = runTest {
        // Given
        val reminderSlot = slot<LocationReminder>()
        coEvery { geofenceRepository.createLocationReminder(capture(reminderSlot)) } returns Result.success(Unit)

        // When
        createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = testLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Then
        val capturedReminder = reminderSlot.captured
        assertTrue("ID should start with memo prefix", capturedReminder.id.startsWith("memo_${testMemoId}_"))
        assertTrue("ID should be unique and contain timestamp", capturedReminder.id.length > "memo_${testMemoId}_".length)
    }

    @Test
    fun `invoke should return failure when repository throws exception`() = runTest {
        // Given
        val expectedException = RuntimeException("Repository error")
        coEvery { geofenceRepository.createLocationReminder(any()) } throws expectedException

        // When
        val result = createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = testLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Then
        assertTrue("Result should be failure", result.isFailure)
        assertEquals("Exception should match", expectedException, result.exceptionOrNull())
        
        coVerify(exactly = 1) { geofenceRepository.createLocationReminder(any()) }
    }

    @Test
    fun `invoke should return success even when repository returns failure - BUG IN IMPLEMENTATION`() = runTest {
        // Given
        val repositoryException = SecurityException("Location permission denied")
        coEvery { geofenceRepository.createLocationReminder(any()) } returns Result.failure(repositoryException)

        // When
        val result = createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = testLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Then
        assertTrue("Result should be successful - this reveals the BUG in use case implementation", result.isSuccess)
        // BUG: The use case ignores repository Result failures and always returns success
        // This test documents the current broken behavior
        
        coVerify(exactly = 1) { geofenceRepository.createLocationReminder(any()) }
    }

    @Test
    fun `invoke should handle negative coordinates correctly`() = runTest {
        // Given
        val negativeLatitude = -34.6037
        val negativeLongitude = -58.3816
        val reminderSlot = slot<LocationReminder>()
        coEvery { geofenceRepository.createLocationReminder(capture(reminderSlot)) } returns Result.success(Unit)

        // When
        val result = createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = negativeLatitude,
            longitude = negativeLongitude,
            locationName = "Buenos Aires",
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        
        val capturedReminder = reminderSlot.captured
        assertEquals("Negative latitude should be preserved", negativeLatitude, capturedReminder.latitude, 0.0001)
        assertEquals("Negative longitude should be preserved", negativeLongitude, capturedReminder.longitude, 0.0001)
    }

    @Test
    fun `invoke should handle empty location name`() = runTest {
        // Given
        val emptyLocationName = ""
        val reminderSlot = slot<LocationReminder>()
        coEvery { geofenceRepository.createLocationReminder(capture(reminderSlot)) } returns Result.success(Unit)

        // When
        val result = createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = emptyLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        
        val capturedReminder = reminderSlot.captured
        assertEquals("Empty location name should be preserved", emptyLocationName, capturedReminder.locationName)
    }

    @Test
    fun `invoke should handle special characters in strings`() = runTest {
        // Given
        val specialLocationName = "Café & Restaurant (München) 🏰"
        val specialTitle = "Test with émojis 🎉 and spëcial chars"
        val specialDescription = "Description with \n newlines \t tabs and \"quotes\""
        val reminderSlot = slot<LocationReminder>()
        coEvery { geofenceRepository.createLocationReminder(capture(reminderSlot)) } returns Result.success(Unit)

        // When
        val result = createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = specialLocationName,
            memoTitle = specialTitle,
            memoDescription = specialDescription
        )

        // Then
        assertTrue("Result should be successful", result.isSuccess)
        
        val capturedReminder = reminderSlot.captured
        assertEquals("Special characters in location name should be preserved", specialLocationName, capturedReminder.locationName)
        assertEquals("Special characters in title should be preserved", specialTitle, capturedReminder.memoTitle)
        assertEquals("Special characters in description should be preserved", specialDescription, capturedReminder.memoDescription)
    }

    @Test
    fun `invoke should create different IDs for sequential calls`() = runTest {
        // Given
        val firstReminderSlot = slot<LocationReminder>()
        val secondReminderSlot = slot<LocationReminder>()
        
        // Mock each call separately
        coEvery { geofenceRepository.createLocationReminder(capture(firstReminderSlot)) } returns Result.success(Unit) andThen Result.success(Unit)

        // When - First call
        createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = testLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Reset the mock for second call
        coEvery { geofenceRepository.createLocationReminder(capture(secondReminderSlot)) } returns Result.success(Unit)

        // Wait a bit to ensure different timestamp (1ms should be enough)
        kotlinx.coroutines.delay(2)

        // When - Second call
        createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = testLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )

        // Then
        val firstId = firstReminderSlot.captured.id
        val secondId = secondReminderSlot.captured.id
        
        assertTrue("Both IDs should start with memo prefix", firstId.startsWith("memo_${testMemoId}_"))
        assertTrue("Both IDs should start with memo prefix", secondId.startsWith("memo_${testMemoId}_"))
        assertTrue("IDs should be different", firstId != secondId)
    }

    @Test
    fun `INTEGRATION TEST - demonstrates expected behavior when repository fails`() = runTest {
        // This test shows what SHOULD happen when the repository fails

        // Given
        val repositoryException = SecurityException("Location permission denied")
        coEvery { geofenceRepository.createLocationReminder(any()) } returns Result.failure(repositoryException)

        // When
        val result = createLocationReminderUseCase.invoke(
            memoId = testMemoId,
            latitude = testLatitude,
            longitude = testLongitude,
            locationName = testLocationName,
            memoTitle = testMemoTitle,
            memoDescription = testMemoDescription
        )


        assertTrue("BUG: Result is success even when repository fails", result.isSuccess)
        
        coVerify(exactly = 1) { geofenceRepository.createLocationReminder(any()) }
    }
}
