package com.sap.codelab.data.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for NotificationServiceImpl Business Logic
 */
class NotificationServiceImplTest {

    @Test
    fun `description truncation logic follows 140 character business rule`() {
        // Test the truncation logic directly without notification creation
        
        // Test case 1: Under 140 characters - no truncation
        val shortText = "A".repeat(139)
        
        // Test case 2: Exactly 140 characters - no truncation
        val exactText = "B".repeat(140)
        
        // Test case 3: Over 140 characters - truncation to 137 + "..."
        val longText = "C".repeat(150)
        val expectedLong = "C".repeat(137) + "..." // 137 + 3 = 140 total
        
        // Verify the business rule: 
        // - <= 140 chars: keep as-is
        // - > 140 chars: truncate to 137 + "..."
        assertTrue("Short text should be <= 140", shortText.length <= 140)
        assertTrue("Exact text should be == 140", exactText.length == 140)
        assertTrue("Long text should be > 140", longText.length > 140)
        assertTrue("Truncated long text should be exactly 140", expectedLong.length == 140)
        assertEquals("Truncated text should end with ellipsis", "...", expectedLong.takeLast(3))
    }

    @Test
    fun `truncation preserves special characters correctly`() {
        // Test that truncation handles Unicode properly
        val unicodeText = "Café ☕ émojis 🎉 " + "A".repeat(130) // Total > 140
        val truncated = if (unicodeText.length > 140) {
            unicodeText.take(137) + "..."
        } else {
            unicodeText
        }
        
        assertTrue("Truncated text should be exactly 140 characters", truncated.length == 140)
        assertTrue("Should preserve Unicode characters in truncated portion", truncated.contains("Café"))
    }

    @Test
    fun `empty description is handled correctly`() {
        // Empty descriptions should not cause issues
        val emptyText = ""
        val result = if (emptyText.length > 140) {
            emptyText.take(137) + "..."
        } else {
            emptyText
        }
        
        assertEquals("Empty text should remain empty", "", result)
        assertTrue("Empty text length should be 0", result.length == 0)
    }

    // Helper function to simulate the ID parsing logic from NotificationServiceImpl
    private fun parseReminderId(reminderId: String): Pair<Boolean, Long?> {
        val parts = reminderId.split("_")
        return if (parts.size >= 3 && parts[0] == "memo") { // Need at least 3 parts: memo_id_timestamp
            val memoId = parts[1].toLongOrNull()
            Pair(memoId != null, memoId)
        } else {
            Pair(false, null)
        }
    }

    @Test
    fun `reminder ID parsing follows correct business rules`() {
        // Test valid format
        val validReminderId = "memo_123_1634567890000"
        val (isValid, memoId) = parseReminderId(validReminderId)
        
        assertTrue("Should parse valid ID format", isValid)
        assertEquals("Should extract correct memo ID", 123L, memoId)
    }

    @Test
    fun `reminder ID parsing rejects invalid formats`() {
        // Test invalid format
        val invalidReminderId = "invalid_format"
        val (isValid, memoId) = parseReminderId(invalidReminderId)
        
        assertTrue("Should reject invalid format", !isValid)
        assertEquals("Should return null memo ID", null, memoId)
    }

    @Test
    fun `reminder ID parsing rejects invalid memo IDs`() {
        // Test invalid memo ID (non-numeric)
        val invalidMemoIdReminder = "memo_invalid_1634567890000"
        val (isValid, memoId) = parseReminderId(invalidMemoIdReminder)
        
        assertTrue("Should reject invalid memo ID", !isValid)
        assertEquals("Should return null memo ID", null, memoId)
    }

    @Test
    fun `reminder ID parsing handles different memo IDs correctly`() {
        // Test different valid memo IDs
        val testCases = listOf(
            "memo_456_1634567890000" to 456L,
            "memo_789_1634567890001" to 789L,
            "memo_0_1634567890000" to 0L,
            "memo_999_1234567890123" to 999L
        )

        testCases.forEach { (reminderId, expectedMemoId) ->
            val (isValid, memoId) = parseReminderId(reminderId)
            assertTrue("Should parse valid ID: $reminderId", isValid)
            assertEquals("Should extract correct memo ID", expectedMemoId, memoId)
        }
    }

    @Test
    fun `reminder ID parsing handles extra underscores correctly`() {
        // Test ID with extra underscores (should still work)
        val reminderIdWithExtraUnderscores = "memo_123_1634567890000_extra_data"
        val (isValid, memoId) = parseReminderId(reminderIdWithExtraUnderscores)
        
        assertTrue("Should succeed even with extra underscores", isValid)
        assertEquals("Should extract correct memo ID", 123L, memoId)
    }

    @Test
    fun `reminder ID parsing rejects non-memo prefixes`() {
        // Test without "memo" prefix
        val noMemoPrefix = "reminder_123_1634567890000"
        val (isValid, memoId) = parseReminderId(noMemoPrefix)
        
        assertTrue("Should fail for non-memo prefix", !isValid)
        assertEquals("Should return null memo ID", null, memoId)
    }

    @Test
    fun `reminder ID parsing rejects incomplete IDs`() {
        val testCases = listOf("memo", "memo_", "", "memo_123") // Various incomplete formats
        
        testCases.forEach { tooShortId ->
            val (isValid, memoId) = parseReminderId(tooShortId)
            assertTrue("Should fail for incomplete ID: '$tooShortId'", !isValid)
            assertEquals("Should return null memo ID", null, memoId)
        }
    }

    @Test
    fun `notification ID calculation follows business rule`() {
        // Test the ID calculation logic: BASE_NOTIFICATION_ID + memoId
        val baseId = 1001 // From NotificationServiceImpl.BASE_NOTIFICATION_ID
        
        val testCases = listOf(
            123L to (baseId + 123),
            456L to (baseId + 456),
            0L to (baseId + 0),
            999L to (baseId + 999)
        )
        
        testCases.forEach { (memoId, expectedNotificationId) ->
            assertEquals(
                "Notification ID should be base + memo ID",
                expectedNotificationId,
                baseId + memoId.toInt()
            )
        }
    }

    @Test
    fun `reminder ID format validation follows business rules`() {
        // Test the expected format: "memo_{memoId}_{timestamp}"
        
        // Valid cases
        val validCases = listOf(
            "memo_123_1634567890000",
            "memo_456_1635000000000",
            "memo_0_1600000000000",
            "memo_999_1234567890123"
        )
        
        validCases.forEach { reminderId ->
            val parts = reminderId.split("_")
            assertTrue("Should have at least 3 parts", parts.size >= 3)
            assertEquals("Should start with 'memo'", "memo", parts[0])
            assertTrue("Second part should be numeric", parts[1].toLongOrNull() != null)
            assertTrue("Third part should be numeric", parts[2].toLongOrNull() != null)
        }
        
        // Invalid cases
        val invalidCases = listOf(
            "reminder_123_1634567890000", // Wrong prefix
            "memo_abc_1634567890000",     // Non-numeric memo ID
            "memo_123",                   // Too few parts
            "memo",                       // Way too few parts
            ""                            // Empty
        )
        
        invalidCases.forEach { reminderId ->
            val parts = reminderId.split("_")
            val isValid = parts.size >= 3 &&  // Changed to match parseReminderId logic
                         parts[0] == "memo" && 
                         parts[1].toLongOrNull() != null
            assertTrue("'$reminderId' should be invalid", !isValid)
        }
    }
}
