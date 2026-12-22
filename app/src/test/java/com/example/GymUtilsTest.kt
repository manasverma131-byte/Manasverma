package com.example

import com.example.data.AttendanceRecord
import com.example.data.ExpirySeverity
import com.example.data.GymUtils
import com.example.data.MemberProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GymUtilsTest {

    @Test
    fun formatInr_formatsWithRupeeSymbol() {
        val formatted = GymUtils.formatInr(12999L)
        assertTrue("Expected rupee symbol in $formatted", formatted.contains("₹"))
        assertTrue("Expected 12,999 in $formatted", formatted.contains("12,999"))
    }

    @Test
    fun computeBmi_andCategory() {
        val bmi = GymUtils.computeBmi(weightKg = 72.0, heightCm = 175.0)
        assertEquals(23.5, bmi, 0.1)
        assertEquals("Normal", GymUtils.bmiCategory(bmi))
        assertEquals("Underweight", GymUtils.bmiCategory(17.2))
        assertEquals("Overweight", GymUtils.bmiCategory(27.5))
    }

    @Test
    fun computeExpiryInfo_detectsExpiringSoonAndExpired() {
        val now = 1_700_000_000_000L
        val day = 86_400_000L

        val expiringSoon = MemberProfile(
            membershipStatus = "ACTIVE",
            expiryDateEpochMs = now + 4 * day
        )
        assertEquals(ExpirySeverity.EXPIRING_SOON, GymUtils.computeExpiryInfo(expiringSoon, now).severity)

        val expired = MemberProfile(
            membershipStatus = "ACTIVE",
            expiryDateEpochMs = now - 2 * day
        )
        assertEquals(ExpirySeverity.EXPIRED, GymUtils.computeExpiryInfo(expired, now).severity)
        assertEquals("EXPIRED", GymUtils.effectiveMembershipStatus(expired, now))

        val pending = MemberProfile(membershipStatus = "PENDING")
        assertEquals(ExpirySeverity.PENDING_ACTIVATION, GymUtils.computeExpiryInfo(pending, now).severity)
    }

    @Test
    fun validateMemberForm_catchesInvalidFields() {
        assertNull(
            GymUtils.validateMemberForm(
                fullName = "Rohan Verma",
                email = "rohan@example.com",
                phone = "9876543210",
                ageText = "26",
                heightText = "178",
                weightText = "75"
            )
        )
        assertNotNull(
            GymUtils.validateMemberForm("R", "bad", "123", "5", "50", "10")
        )
    }

    @Test
    fun computeStreakDays_countsConsecutiveDays() {
        val today = GymUtils.formatDateKey()
        val y1 = GymUtils.shiftDateKey(today, -1)
        val y2 = GymUtils.shiftDateKey(today, -2)
        val gap = GymUtils.shiftDateKey(today, -5)
        val records = listOf(
            AttendanceRecord(dateKey = today, status = "PRESENT"),
            AttendanceRecord(dateKey = y1, status = "LATE"),
            AttendanceRecord(dateKey = y2, status = "PRESENT"),
            AttendanceRecord(dateKey = gap, status = "PRESENT")
        )
        assertEquals(3, GymUtils.computeStreakDays(records))
    }
}
