package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val SUPPORT_EMAIL = "manasverma131@gmail.com"
const val PRIMARY_ADMIN_EMAIL = "manasverma131@gmail.com"

enum class PortalRole {
    MEMBER,
    ADMIN
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "MEMBER",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MembershipPlan(
    @DocumentId val id: String = "",
    val name: String = "",
    val durationMonths: Long = 1L,
    val priceInr: Long = 0L,
    val features: List<String> = emptyList(),
    val badge: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MemberProfile(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "Male",
    val age: Long = 24L,
    val heightCm: Double = 170.0,
    val weightKg: Double = 70.0,
    val fitnessGoal: String = "General Fitness",
    val emergencyContact: String = "",
    val planId: String = "",
    val planName: String = "",
    val membershipStatus: String = "PENDING",
    val startDateEpochMs: Long = 0L,
    val expiryDateEpochMs: Long = 0L,
    val totalFeesPaidInr: Long = 0L,
    val pendingFeeInr: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val memberId: String = "",
    val ownerUid: String = "",
    val memberName: String = "",
    val planId: String = "",
    val planName: String = "",
    val amountInr: Long = 0L,
    val paymentMethod: String = "UPI",
    val status: String = "PAID",
    val referenceNo: String = "",
    val notes: String = "",
    val paidDateEpochMs: Long = 0L,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val memberId: String = "",
    val ownerUid: String = "",
    val memberName: String = "",
    val dateKey: String = "",
    val checkInEpochMs: Long = 0L,
    val status: String = "PRESENT",
    val markedByUid: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutPlan(
    @DocumentId val id: String = "",
    val memberId: String = "",
    val ownerUid: String = "ALL",
    val memberName: String = "",
    val title: String = "",
    val focusArea: String = "",
    val difficulty: String = "Beginner",
    val scheduleDays: String = "",
    val exercises: List<String> = emptyList(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DietPlan(
    @DocumentId val id: String = "",
    val memberId: String = "",
    val ownerUid: String = "ALL",
    val memberName: String = "",
    val title: String = "",
    val goal: String = "",
    val caloriesTarget: Long = 2000L,
    val proteinGrams: Long = 120L,
    val carbsGrams: Long = 200L,
    val fatGrams: Long = 60L,
    val meals: List<String> = emptyList(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressLog(
    @DocumentId val id: String = "",
    val memberId: String = "",
    val ownerUid: String = "",
    val memberName: String = "",
    val dateKey: String = "",
    val weightKg: Double = 0.0,
    val bodyFatPct: Double? = null,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val bicepCm: Double? = null,
    val notes: String = "",
    val recordedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ExpirySeverity {
    NONE,
    EXPIRING_SOON,
    EXPIRED,
    PENDING_ACTIVATION
}

data class MembershipExpiryInfo(
    val daysRemaining: Long,
    val severity: ExpirySeverity,
    val label: String
)

object GymCatalogDefaults {
    val genders = listOf("Male", "Female", "Other")
    val fitnessGoals = listOf(
        "Weight Loss",
        "Lean Muscle Gain",
        "Strength & Power",
        "Athletic Conditioning",
        "General Fitness"
    )
    val paymentMethods = listOf("UPI", "Cash", "Card", "Bank Transfer")
    val paymentStatuses = listOf("PAID", "PENDING", "PARTIAL", "REFUNDED")
    val attendanceStatuses = listOf("PRESENT", "LATE", "ABSENT")
    val difficulties = listOf("Beginner", "Intermediate", "Advanced")
    val validDurations = listOf(1, 3, 6, 12)
}
