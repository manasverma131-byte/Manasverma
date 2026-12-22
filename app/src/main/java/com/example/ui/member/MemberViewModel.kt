package com.example.ui.member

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

data class MemberFeedback(
    val message: String,
    val isError: Boolean = false
)

class MemberViewModel(
    private val repository: GymRepository
) : ViewModel() {

    private val _feedback = MutableStateFlow<MemberFeedback?>(null)
    val feedback: StateFlow<MemberFeedback?> = _feedback.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val profileState: StateFlow<UiState<MemberProfile?>> =
        repository.observeMyMemberProfile()
            .map<MemberProfile?, UiState<MemberProfile?>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreMessage(error, "Failed to load your profile.")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val plansState: StateFlow<UiState<List<MembershipPlan>>> =
        repository.observePlans().asUiState("Failed to load membership plans.")

    val paymentsState: StateFlow<UiState<List<PaymentRecord>>> =
        repository.observeMyPayments().asUiState("Failed to load your payment records.")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeMyAttendance().asUiState("Failed to load your attendance.")

    val workoutsState: StateFlow<UiState<List<WorkoutPlan>>> =
        repository.observeMyWorkouts().asUiState("Failed to load your workout plans.")

    val dietsState: StateFlow<UiState<List<DietPlan>>> =
        repository.observeMyDiets().asUiState("Failed to load your diet plans.")

    val progressState: StateFlow<UiState<List<ProgressLog>>> =
        repository.observeMyProgressLogs().asUiState("Failed to load your progress logs.")

    private fun <T> Flow<List<T>>.asUiState(fallback: String): StateFlow<UiState<List<T>>> =
        map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreMessage(error, fallback)))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun clearFeedback() {
        _feedback.value = null
    }

    fun registerMember(
        fullName: String,
        email: String,
        phone: String,
        gender: String,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        fitnessGoal: String,
        emergencyContact: String,
        preferredPlan: MembershipPlan?
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.registerCurrentMember(
                fullName, email, phone, gender, age, heightCm, weightKg,
                fitnessGoal, emergencyContact, preferredPlan
            )
            _isBusy.value = false
            result
                .onSuccess {
                    _feedback.value = MemberFeedback("Welcome to Ultimate Fitness House! Profile submitted.")
                }
                .onFailure { err ->
                    _feedback.value = MemberFeedback(
                        friendlyFirestoreMessage(err, "Registration failed. Please check your details."),
                        isError = true
                    )
                }
        }
    }

    fun updateProfile(
        memberId: String,
        fullName: String,
        phone: String,
        gender: String,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        fitnessGoal: String,
        emergencyContact: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateOwnMemberProfile(
                memberId, fullName, phone, gender, age, heightCm, weightKg, fitnessGoal, emergencyContact
            )
            _isBusy.value = false
            result
                .onSuccess {
                    _feedback.value = MemberFeedback("Profile updated securely.")
                    onDone()
                }
                .onFailure { err ->
                    _feedback.value = MemberFeedback(
                        friendlyFirestoreMessage(err, "Failed to update profile."),
                        isError = true
                    )
                }
        }
    }

    fun logProgress(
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
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addProgressLog(
                member, dateKey, weightKg, bodyFatPct, chestCm, waistCm, bicepCm, notes
            )
            _isBusy.value = false
            result
                .onSuccess {
                    _feedback.value = MemberFeedback("Progress logged!")
                    onDone()
                }
                .onFailure { err ->
                    _feedback.value = MemberFeedback(
                        friendlyFirestoreMessage(err, "Failed to save progress log."),
                        isError = true
                    )
                }
        }
    }

    fun deleteProgressLog(logId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteProgressLog(logId)
            _isBusy.value = false
            result
                .onSuccess { _feedback.value = MemberFeedback("Progress entry removed.") }
                .onFailure { err ->
                    _feedback.value = MemberFeedback(
                        friendlyFirestoreMessage(err, "Failed to delete entry."),
                        isError = true
                    )
                }
        }
    }
}
