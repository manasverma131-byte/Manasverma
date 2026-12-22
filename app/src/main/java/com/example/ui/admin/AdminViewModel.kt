package com.example.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRecord
import com.example.data.DietPlan
import com.example.data.GymRepository
import com.example.data.MemberProfile
import com.example.data.MembershipPlan
import com.example.data.PaymentRecord
import com.example.data.ProgressLog
import com.example.data.UiState
import com.example.data.WorkoutPlan
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminFeedback(
    val message: String,
    val isError: Boolean = false
)

class AdminViewModel(
    private val repository: GymRepository
) : ViewModel() {

    private val _feedback = MutableStateFlow<AdminFeedback?>(null)
    val feedback: StateFlow<AdminFeedback?> = _feedback.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val membersState: StateFlow<UiState<List<MemberProfile>>> =
        repository.observeAllMembers().asUiState("Failed to load members")

    val plansState: StateFlow<UiState<List<MembershipPlan>>> =
        repository.observePlans().asUiState("Failed to load membership plans")

    val paymentsState: StateFlow<UiState<List<PaymentRecord>>> =
        repository.observeAllPayments().asUiState("Failed to load payment records")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeAllAttendance().asUiState("Failed to load attendance")

    val workoutsState: StateFlow<UiState<List<WorkoutPlan>>> =
        repository.observeAllWorkouts().asUiState("Failed to load workout plans")

    val dietsState: StateFlow<UiState<List<DietPlan>>> =
        repository.observeAllDiets().asUiState("Failed to load diet plans")

    val progressLogsState: StateFlow<UiState<List<ProgressLog>>> =
        repository.observeAllProgressLogs().asUiState("Failed to load progress logs")

    private fun <T> Flow<List<T>>.asUiState(fallbackError: String): StateFlow<UiState<List<T>>> =
        map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreMessage(error, fallbackError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    fun clearFeedback() {
        _feedback.value = null
    }

    private fun runMutation(
        successMsg: String,
        action: suspend () -> Result<*>,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = action()
            _isBusy.value = false
            result
                .onSuccess {
                    _feedback.value = AdminFeedback(successMsg, isError = false)
                    onSuccess?.invoke()
                }
                .onFailure { err ->
                    _feedback.value = AdminFeedback(
                        friendlyFirestoreMessage(err, "Operation failed. Please retry."),
                        isError = true
                    )
                }
        }
    }

    fun seedStandardPlans() {
        runMutation(
            successMsg = "Standard 1, 3, 6 & 12 month plans created.",
            action = { repository.seedStandardPlans() }
        )
    }

    fun savePlan(
        existingId: String?,
        name: String,
        durationMonths: Int,
        priceInr: Long,
        features: List<String>,
        badge: String,
        active: Boolean,
        onDone: () -> Unit
    ) {
        runMutation(
            successMsg = if (existingId == null) "Plan created." else "Plan updated.",
            action = {
                repository.savePlan(existingId, name, durationMonths, priceInr, features, badge, active)
            },
            onSuccess = onDone
        )
    }

    fun deletePlan(planId: String) {
        runMutation(
            successMsg = "Plan deleted.",
            action = { repository.deletePlan(planId) }
        )
    }

    fun upsertMember(
        existingMember: MemberProfile?,
        fullName: String,
        email: String,
        phone: String,
        gender: String,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        fitnessGoal: String,
        emergencyContact: String,
        plan: MembershipPlan?,
        membershipStatus: String,
        startDateEpochMs: Long,
        pendingFeeInr: Long,
        onDone: () -> Unit
    ) {
        runMutation(
            successMsg = if (existingMember == null) "Member added." else "Member updated.",
            action = {
                repository.adminUpsertMember(
                    existingMember = existingMember,
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    gender = gender,
                    age = age,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    fitnessGoal = fitnessGoal,
                    emergencyContact = emergencyContact,
                    plan = plan,
                    membershipStatus = membershipStatus,
                    startDateEpochMs = startDateEpochMs,
                    pendingFeeInr = pendingFeeInr
                )
            },
            onSuccess = onDone
        )
    }

    fun deleteMember(memberId: String) {
        runMutation(
            successMsg = "Member removed.",
            action = { repository.deleteMember(memberId) }
        )
    }

    fun recordPayment(
        member: MemberProfile,
        plan: MembershipPlan?,
        amountInr: Long,
        paymentMethod: String,
        status: String,
        referenceNo: String,
        notes: String,
        activateMembership: Boolean,
        onDone: () -> Unit
    ) {
        runMutation(
            successMsg = "Payment recorded in INR.",
            action = {
                repository.recordPayment(
                    member = member,
                    plan = plan,
                    amountInr = amountInr,
                    paymentMethod = paymentMethod,
                    status = status,
                    referenceNo = referenceNo,
                    notes = notes,
                    activateMembership = activateMembership
                )
            },
            onSuccess = onDone
        )
    }

    fun deletePayment(paymentId: String) {
        runMutation(
            successMsg = "Payment deleted.",
            action = { repository.deletePayment(paymentId) }
        )
    }

    fun markAttendance(member: MemberProfile, dateKey: String, status: String) {
        runMutation(
            successMsg = "${member.fullName}: marked $status",
            action = { repository.markAttendance(member, dateKey, status) }
        )
    }

    fun saveWorkout(
        existingId: String?,
        targetMember: MemberProfile?,
        title: String,
        focusArea: String,
        difficulty: String,
        scheduleDays: String,
        exercises: List<String>,
        notes: String,
        onDone: () -> Unit
    ) {
        runMutation(
            successMsg = if (existingId == null) "Workout plan created." else "Workout plan updated.",
            action = {
                repository.saveWorkout(existingId, targetMember, title, focusArea, difficulty, scheduleDays, exercises, notes)
            },
            onSuccess = onDone
        )
    }

    fun deleteWorkout(workoutId: String) {
        runMutation(
            successMsg = "Workout plan deleted.",
            action = { repository.deleteWorkout(workoutId) }
        )
    }

    fun saveDiet(
        existingId: String?,
        targetMember: MemberProfile?,
        title: String,
        goal: String,
        caloriesTarget: Long,
        proteinGrams: Long,
        carbsGrams: Long,
        fatGrams: Long,
        meals: List<String>,
        notes: String,
        onDone: () -> Unit
    ) {
        runMutation(
            successMsg = if (existingId == null) "Diet plan created." else "Diet plan updated.",
            action = {
                repository.saveDiet(
                    existingId, targetMember, title, goal,
                    caloriesTarget, proteinGrams, carbsGrams, fatGrams, meals, notes
                )
            },
            onSuccess = onDone
        )
    }

    fun deleteDiet(dietId: String) {
        runMutation(
            successMsg = "Diet plan deleted.",
            action = { repository.deleteDiet(dietId) }
        )
    }

    fun addProgressLog(
        member: MemberProfile,
        dateKey: String,
        weightKg: Double,
        bodyFatPct: Double?,
        chestCm: Double?,
        waistCm: Double?,
        bicepCm: Double?,
        notes: String,
        onDone: () -> Unit
    ) {
        runMutation(
            successMsg = "Progress log saved.",
            action = {
                repository.addProgressLog(
                    member, dateKey, weightKg, bodyFatPct, chestCm, waistCm, bicepCm, notes
                )
            },
            onSuccess = onDone
        )
    }

    fun deleteProgressLog(logId: String) {
        runMutation(
            successMsg = "Progress log deleted.",
            action = { repository.deleteProgressLog(logId) }
        )
    }
}
