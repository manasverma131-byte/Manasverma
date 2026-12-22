package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

object GymUtils {

    private val indiaLocale = Locale.forLanguageTag("en-IN")
    private const val DAY_MS = 86_400_000L

    fun formatInr(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(indiaLocale)
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun formatDateKey(epochMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(epochMs))
    }

    fun formatDisplayDate(epochMs: Long): String {
        if (epochMs <= 0L) return "Not set"
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
        return sdf.format(Date(epochMs))
    }

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(dateKey) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.DAY_OF_YEAR, deltaDays)
            sdf.format(cal.time)
        } catch (_: Exception) {
            formatDateKey()
        }
    }

    fun computeExpiryEpochMs(startEpochMs: Long, durationMonths: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startEpochMs
        cal.add(Calendar.MONTH, durationMonths)
        return cal.timeInMillis
    }

    fun computeExpiryInfo(
        member: MemberProfile,
        nowEpochMs: Long = System.currentTimeMillis()
    ): MembershipExpiryInfo {
        if (member.membershipStatus == "PENDING") {
            return MembershipExpiryInfo(
                daysRemaining = 0L,
                severity = ExpirySeverity.PENDING_ACTIVATION,
                label = "Awaiting activation"
            )
        }
        if (member.expiryDateEpochMs <= 0L) {
            return MembershipExpiryInfo(
                daysRemaining = 0L,
                severity = ExpirySeverity.PENDING_ACTIVATION,
                label = "No plan assigned"
            )
        }
        val diffMs = member.expiryDateEpochMs - nowEpochMs
        val days = ceil(diffMs.toDouble() / DAY_MS.toDouble()).toLong()
        return when {
            days < 0L || member.membershipStatus == "EXPIRED" -> MembershipExpiryInfo(
                daysRemaining = days,
                severity = ExpirySeverity.EXPIRED,
                label = if (days < 0L) "Expired ${-days}d ago" else "Expired today"
            )
            days <= 7L -> MembershipExpiryInfo(
                daysRemaining = days,
                severity = ExpirySeverity.EXPIRING_SOON,
                label = if (days == 0L) "Expires today" else "Expires in ${days}d"
            )
            else -> MembershipExpiryInfo(
                daysRemaining = days,
                severity = ExpirySeverity.NONE,
                label = "$days days left"
            )
        }
    }

    fun computeBmi(weightKg: Double, heightCm: Double): Double {
        if (weightKg <= 0.0 || heightCm <= 0.0) return 0.0
        val heightM = heightCm / 100.0
        val raw = weightKg / (heightM * heightM)
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun bmiCategory(bmi: Double): String = when {
        bmi <= 0.0 -> "—"
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Normal"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }

    fun effectiveMembershipStatus(
        member: MemberProfile,
        nowEpochMs: Long = System.currentTimeMillis()
    ): String {
        if (member.membershipStatus == "ACTIVE" &&
            member.expiryDateEpochMs > 0L &&
            member.expiryDateEpochMs < nowEpochMs
        ) {
            return "EXPIRED"
        }
        return member.membershipStatus
    }

    fun computeStreakDays(records: List<AttendanceRecord>): Int {
        val presentDates = records
            .filter { it.status == "PRESENT" || it.status == "LATE" }
            .map { it.dateKey }
            .distinct()
            .sortedDescending()
        if (presentDates.isEmpty()) return 0
        var streak = 0
        var expected = formatDateKey()
        val yesterday = shiftDateKey(expected, -1)
        if (presentDates.first() != expected && presentDates.first() != yesterday) {
            return 0
        }
        expected = presentDates.first()
        for (dateKey in presentDates) {
            if (dateKey == expected) {
                streak++
                expected = shiftDateKey(expected, -1)
            } else if (dateKey < expected) {
                break
            }
        }
        return max(streak, 0)
    }

    fun validateMemberForm(
        fullName: String,
        email: String,
        phone: String,
        ageText: String,
        heightText: String,
        weightText: String
    ): String? {
        if (fullName.trim().length < 2) return "Full name must be at least 2 characters."
        if (!email.trim().contains("@") || email.trim().length < 5) return "Enter a valid email address."
        val digits = phone.filter { it.isDigit() }
        if (digits.length < 7 || digits.length > 15) return "Enter a valid phone number (7–15 digits)."
        val age = ageText.toIntOrNull()
        if (age == null || age !in 12..100) return "Age must be between 12 and 100."
        val height = heightText.toDoubleOrNull()
        if (height == null || height !in 80.0..250.0) return "Height must be between 80 and 250 cm."
        val weight = weightText.toDoubleOrNull()
        if (weight == null || weight !in 25.0..300.0) return "Weight must be between 25 and 300 kg."
        return null
    }
}
