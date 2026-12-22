package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class GymRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing Ultimate Fitness House.")

    private fun sanitizeId(prefix: String): String {
        val raw = "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        return raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ---- Role & Account ----

    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (email?.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true) == true && emailVerified) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    suspend fun ensureUserAccount(isAdmin: Boolean): Result<UserAccount> {
        var path = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val email = (user.email ?: "member@ultimatefitness.in").take(120)
            val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: email.substringBefore("@")).take(100)
            val role = if (isAdmin) "ADMIN" else "MEMBER"
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "email" to email,
                    "displayName" to displayName,
                    "role" to role,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else if (isAdmin && snap.getString("role") != "ADMIN") {
                docRef.update(
                    mapOf(
                        "role" to "ADMIN",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val updated = docRef.get().await().toObject(
                UserAccount::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: UserAccount(id = uid, userId = uid, email = email, displayName = displayName, role = role)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Membership Plans ----

    fun observePlans(): Flow<List<MembershipPlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("plans")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MembershipPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.durationMonths }
                }
                .logFirestoreErrors(OperationType.LIST, "plans", uid)
        )
    }

    suspend fun savePlan(
        existingId: String?,
        name: String,
        durationMonths: Int,
        priceInr: Long,
        features: List<String>,
        badge: String,
        active: Boolean
    ): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: "plan_${durationMonths}m_${UUID.randomUUID().toString().take(6)}"
        val path = "plans/$docId"
        return try {
            requireUserId()
            require(name.trim().length in 2..80) { "Plan name must be 2–80 characters." }
            require(durationMonths in GymCatalogDefaults.validDurations) { "Duration must be 1, 3, 6, or 12 months." }
            require(priceInr in 1..500_000L) { "Price must be between ₹1 and ₹5,00,000." }
            val cleanFeatures = features.map { it.trim() }.filter { it.isNotBlank() }.take(10)
            val docRef = db.collection("plans").document(docId)
            if (existingId.isNullOrBlank()) {
                val payload = mutableMapOf<String, Any?>(
                    "name" to name.trim(),
                    "durationMonths" to durationMonths.toLong(),
                    "priceInr" to priceInr,
                    "features" to cleanFeatures,
                    "badge" to badge.trim().take(40).ifBlank { null },
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "name" to name.trim(),
                    "durationMonths" to durationMonths.toLong(),
                    "priceInr" to priceInr,
                    "features" to cleanFeatures,
                    "badge" to badge.trim().take(40),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlan(planId: String): Result<Unit> {
        val path = "plans/$planId"
        return try {
            requireUserId()
            db.collection("plans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedStandardPlans(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            val standard = listOf(
                Triple("plan_1m", "Starter Monthly", Triple(1, 1500L, "Flexible")),
                Triple("plan_3m", "Gold Quarterly", Triple(3, 4000L, "Popular")),
                Triple("plan_6m", "Platinum Half-Year", Triple(6, 7200L, "Save 20%")),
                Triple("plan_12m", "Elite Annual", Triple(12, 12999L, "Best Value"))
            )
            val featureMap = mapOf(
                1 to listOf("Full gym floor & cardio", "Locker room access", "Initial fitness assessment"),
                3 to listOf("Full gym & strength arena", "Personalized workout split", "Basic diet blueprint", "Body progress check-in"),
                6 to listOf("Priority trainer guidance", "Custom workout & diet plans", "Bi-weekly composition check", "Pause facility (7 days)"),
                12 to listOf("All Elite house privileges", "Quarterly 1-on-1 transformation review", "Custom nutrition coaching", "Guest pass (2/month)")
            )
            for ((id, name, meta) in standard) {
                val (months, price, badge) = meta
                val docRef = db.collection("plans").document(id)
                batch.set(
                    docRef,
                    mapOf(
                        "name" to name,
                        "durationMonths" to months.toLong(),
                        "priceInr" to price,
                        "features" to (featureMap[months] ?: emptyList()),
                        "badge" to badge,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "plans")
            Result.failure(e)
        }
    }

    // ---- Members ----

    fun observeAllMembers(): Flow<List<MemberProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("members")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MemberProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.fullName.lowercase() }
                }
                .logFirestoreErrors(OperationType.LIST, "members", uid)
        )
    }

    fun observeMyMemberProfile(): Flow<MemberProfile?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("members")
                .whereEqualTo("ownerUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MemberProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull()
                }
                .logFirestoreErrors(OperationType.LIST, "members", uid)
        )
    }

    suspend fun registerCurrentMember(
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
    ): Result<Unit> {
        var path = "members/unknown"
        return try {
            val uid = requireUserId()
            path = "members/$uid"
            val payload = mutableMapOf<String, Any?>(
                "ownerUid" to uid,
                "fullName" to fullName.trim().take(80),
                "email" to email.trim().take(120),
                "phone" to phone.trim().take(20),
                "gender" to gender,
                "age" to age.toLong(),
                "heightCm" to heightCm,
                "weightKg" to weightKg,
                "fitnessGoal" to fitnessGoal.trim().take(80),
                "emergencyContact" to emergencyContact.trim().take(80).ifBlank { null },
                "planId" to preferredPlan?.id?.takeIf { it.isNotBlank() },
                "planName" to preferredPlan?.name?.takeIf { it.isNotBlank() },
                "membershipStatus" to "PENDING",
                "totalFeesPaidInr" to 0L,
                "pendingFeeInr" to (preferredPlan?.priceInr ?: 0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("members").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOwnMemberProfile(
        memberId: String,
        fullName: String,
        phone: String,
        gender: String,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        fitnessGoal: String,
        emergencyContact: String
    ): Result<Unit> {
        val path = "members/$memberId"
        return try {
            requireUserId()
            val updates = mapOf(
                "fullName" to fullName.trim().take(80),
                "phone" to phone.trim().take(20),
                "gender" to gender,
                "age" to age.toLong(),
                "heightCm" to heightCm,
                "weightKg" to weightKg,
                "fitnessGoal" to fitnessGoal.trim().take(80),
                "emergencyContact" to emergencyContact.trim().take(80),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("members").document(memberId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpsertMember(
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
        pendingFeeInr: Long
    ): Result<String> {
        val memberId = existingMember?.id?.takeIf { it.isNotBlank() } ?: sanitizeId("mem")
        val path = "members/$memberId"
        return try {
            val adminUid = requireUserId()
            val effectiveStart = if (startDateEpochMs > 0L) startDateEpochMs else System.currentTimeMillis()
            val expiry = if (plan != null) {
                GymUtils.computeExpiryEpochMs(effectiveStart, plan.durationMonths.toInt())
            } else {
                existingMember?.expiryDateEpochMs ?: 0L
            }
            if (existingMember == null) {
                val payload = mutableMapOf<String, Any?>(
                    "ownerUid" to adminUid,
                    "fullName" to fullName.trim().take(80),
                    "email" to email.trim().take(120),
                    "phone" to phone.trim().take(20),
                    "gender" to gender,
                    "age" to age.toLong(),
                    "heightCm" to heightCm,
                    "weightKg" to weightKg,
                    "fitnessGoal" to fitnessGoal.trim().take(80),
                    "emergencyContact" to emergencyContact.trim().take(80).ifBlank { null },
                    "planId" to plan?.id?.takeIf { it.isNotBlank() },
                    "planName" to plan?.name?.takeIf { it.isNotBlank() },
                    "membershipStatus" to membershipStatus,
                    "startDateEpochMs" to if (plan != null) effectiveStart else null,
                    "expiryDateEpochMs" to if (expiry > 0L) expiry else null,
                    "totalFeesPaidInr" to 0L,
                    "pendingFeeInr" to pendingFeeInr.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                db.collection("members").document(memberId).set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "fullName" to fullName.trim().take(80),
                    "email" to email.trim().take(120),
                    "phone" to phone.trim().take(20),
                    "gender" to gender,
                    "age" to age.toLong(),
                    "heightCm" to heightCm,
                    "weightKg" to weightKg,
                    "fitnessGoal" to fitnessGoal.trim().take(80),
                    "emergencyContact" to emergencyContact.trim().take(80),
                    "membershipStatus" to membershipStatus,
                    "pendingFeeInr" to pendingFeeInr.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (plan != null) {
                    updates["planId"] = plan.id
                    updates["planName"] = plan.name
                    updates["startDateEpochMs"] = effectiveStart
                    updates["expiryDateEpochMs"] = expiry
                }
                db.collection("members").document(memberId).update(updates).await()
            }
            Result.success(memberId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMember(memberId: String): Result<Unit> {
        val path = "members/$memberId"
        return try {
            requireUserId()
            db.collection("members").document(memberId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Payments (INR) ----

    fun observeAllPayments(): Flow<List<PaymentRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("payments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.paidDateEpochMs }
                }
                .logFirestoreErrors(OperationType.LIST, "payments", uid)
        )
    }

    fun observeMyPayments(): Flow<List<PaymentRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("payments")
                .whereEqualTo("ownerUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.paidDateEpochMs }
                }
                .logFirestoreErrors(OperationType.LIST, "payments", uid)
        )
    }

    suspend fun recordPayment(
        member: MemberProfile,
        plan: MembershipPlan?,
        amountInr: Long,
        paymentMethod: String,
        status: String,
        referenceNo: String,
        notes: String,
        activateMembership: Boolean
    ): Result<Unit> {
        val paymentId = sanitizeId("pay")
        val path = "payments/$paymentId"
        return try {
            val adminUid = requireUserId()
            require(amountInr in 1..1_000_000L) { "Amount must be between ₹1 and ₹10,00,000." }
            val now = System.currentTimeMillis()
            val batch = db.batch()
            val paymentPayload = mutableMapOf<String, Any?>(
                "memberId" to member.id,
                "ownerUid" to member.ownerUid,
                "memberName" to member.fullName.take(80),
                "planId" to (plan?.id?.takeIf { it.isNotBlank() } ?: member.planId.takeIf { it.isNotBlank() }),
                "planName" to (plan?.name?.ifBlank { null } ?: member.planName.ifBlank { "Gym Membership" }),
                "amountInr" to amountInr,
                "paymentMethod" to paymentMethod,
                "status" to status,
                "referenceNo" to referenceNo.trim().take(80).ifBlank { null },
                "notes" to notes.trim().take(300).ifBlank { null },
                "paidDateEpochMs" to now,
                "createdByUid" to adminUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            batch.set(db.collection("payments").document(paymentId), paymentPayload)

            val memberUpdates = mutableMapOf<String, Any?>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (status == "PAID" || status == "PARTIAL") {
                val newPaid = (member.totalFeesPaidInr + amountInr).coerceAtLeast(0L)
                val basePending = if (plan != null && member.pendingFeeInr == 0L && status == "PARTIAL") {
                    plan.priceInr
                } else {
                    member.pendingFeeInr
                }
                val newPending = (basePending - amountInr).coerceAtLeast(0L)
                memberUpdates["totalFeesPaidInr"] = newPaid
                memberUpdates["pendingFeeInr"] = newPending
            }
            if (activateMembership && plan != null) {
                val startBase = if (member.membershipStatus == "ACTIVE" && member.expiryDateEpochMs > now) {
                    member.expiryDateEpochMs
                } else {
                    now
                }
                memberUpdates["planId"] = plan.id
                memberUpdates["planName"] = plan.name
                memberUpdates["membershipStatus"] = "ACTIVE"
                if (member.startDateEpochMs <= 0L || member.membershipStatus != "ACTIVE") {
                    memberUpdates["startDateEpochMs"] = now
                }
                memberUpdates["expiryDateEpochMs"] = GymUtils.computeExpiryEpochMs(
                    startBase,
                    plan.durationMonths.toInt()
                )
            } else if (activateMembership) {
                memberUpdates["membershipStatus"] = "ACTIVE"
            }
            batch.update(db.collection("members").document(member.id), memberUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePayment(paymentId: String): Result<Unit> {
        val path = "payments/$paymentId"
        return try {
            requireUserId()
            db.collection("payments").document(paymentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Attendance ----

    fun observeAllAttendance(): Flow<List<AttendanceRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("attendance")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.checkInEpochMs }
                }
                .logFirestoreErrors(OperationType.LIST, "attendance", uid)
        )
    }

    fun observeMyAttendance(): Flow<List<AttendanceRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("attendance")
                .whereEqualTo("ownerUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .logFirestoreErrors(OperationType.LIST, "attendance", uid)
        )
    }

    suspend fun markAttendance(
        member: MemberProfile,
        dateKey: String,
        status: String,
        notes: String = ""
    ): Result<Unit> {
        val docId = "att_${member.id.take(40)}_$dateKey".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "attendance/$docId"
        return try {
            val adminUid = requireUserId()
            val docRef = db.collection("attendance").document(docId)
            val existing = docRef.get().await()
            val now = System.currentTimeMillis()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "memberName" to member.fullName.take(80),
                        "dateKey" to dateKey,
                        "checkInEpochMs" to now,
                        "status" to status,
                        "markedByUid" to adminUid,
                        "notes" to notes.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "memberId" to member.id,
                    "ownerUid" to member.ownerUid,
                    "memberName" to member.fullName.take(80),
                    "dateKey" to dateKey,
                    "checkInEpochMs" to now,
                    "status" to status,
                    "markedByUid" to adminUid,
                    "notes" to notes.trim().take(200).ifBlank { null },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Workouts ----

    fun observeAllWorkouts(): Flow<List<WorkoutPlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("workouts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "workouts", uid)
        )
    }

    fun observeMyWorkouts(): Flow<List<WorkoutPlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("workouts")
                .whereIn("ownerUid", listOf(uid, "ALL"))
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { if (it.ownerUid == uid) 1 else 0 }
                }
                .logFirestoreErrors(OperationType.LIST, "workouts", uid)
        )
    }

    suspend fun saveWorkout(
        existingId: String?,
        targetMember: MemberProfile?,
        title: String,
        focusArea: String,
        difficulty: String,
        scheduleDays: String,
        exercises: List<String>,
        notes: String
    ): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: sanitizeId("wk")
        val path = "workouts/$docId"
        return try {
            requireUserId()
            require(title.trim().length in 2..100) { "Workout title must be 2–100 characters." }
            val cleanExercises = exercises.map { it.trim() }.filter { it.isNotBlank() }.take(20)
            val ownerUid = targetMember?.ownerUid ?: "ALL"
            val docRef = db.collection("workouts").document(docId)
            if (existingId.isNullOrBlank()) {
                val payload = mutableMapOf<String, Any?>(
                    "memberId" to targetMember?.id,
                    "ownerUid" to ownerUid,
                    "memberName" to targetMember?.fullName?.take(80),
                    "title" to title.trim(),
                    "focusArea" to focusArea.trim().take(60),
                    "difficulty" to difficulty,
                    "scheduleDays" to scheduleDays.trim().take(60),
                    "exercises" to cleanExercises,
                    "notes" to notes.trim().take(500).ifBlank { null },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "memberId" to (targetMember?.id ?: ""),
                    "ownerUid" to ownerUid,
                    "memberName" to (targetMember?.fullName?.take(80) ?: ""),
                    "title" to title.trim(),
                    "focusArea" to focusArea.trim().take(60),
                    "difficulty" to difficulty,
                    "scheduleDays" to scheduleDays.trim().take(60),
                    "exercises" to cleanExercises,
                    "notes" to notes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkout(workoutId: String): Result<Unit> {
        val path = "workouts/$workoutId"
        return try {
            requireUserId()
            db.collection("workouts").document(workoutId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Diets ----

    fun observeAllDiets(): Flow<List<DietPlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("diets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DietPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "diets", uid)
        )
    }

    fun observeMyDiets(): Flow<List<DietPlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("diets")
                .whereIn("ownerUid", listOf(uid, "ALL"))
                .snapshots()
                .map { snap ->
                    snap.toObjects(DietPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { if (it.ownerUid == uid) 1 else 0 }
                }
                .logFirestoreErrors(OperationType.LIST, "diets", uid)
        )
    }

    suspend fun saveDiet(
        existingId: String?,
        targetMember: MemberProfile?,
        title: String,
        goal: String,
        caloriesTarget: Long,
        proteinGrams: Long,
        carbsGrams: Long,
        fatGrams: Long,
        meals: List<String>,
        notes: String
    ): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: sanitizeId("dt")
        val path = "diets/$docId"
        return try {
            requireUserId()
            require(title.trim().length in 2..100) { "Diet title must be 2–100 characters." }
            require(caloriesTarget in 500..10_000L) { "Calories must be 500–10,000 kcal." }
            val cleanMeals = meals.map { it.trim() }.filter { it.isNotBlank() }.take(12)
            val ownerUid = targetMember?.ownerUid ?: "ALL"
            val docRef = db.collection("diets").document(docId)
            if (existingId.isNullOrBlank()) {
                val payload = mutableMapOf<String, Any?>(
                    "memberId" to targetMember?.id,
                    "ownerUid" to ownerUid,
                    "memberName" to targetMember?.fullName?.take(80),
                    "title" to title.trim(),
                    "goal" to goal.trim().take(60),
                    "caloriesTarget" to caloriesTarget,
                    "proteinGrams" to proteinGrams,
                    "carbsGrams" to carbsGrams,
                    "fatGrams" to fatGrams,
                    "meals" to cleanMeals,
                    "notes" to notes.trim().take(500).ifBlank { null },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "memberId" to (targetMember?.id ?: ""),
                    "ownerUid" to ownerUid,
                    "memberName" to (targetMember?.fullName?.take(80) ?: ""),
                    "title" to title.trim(),
                    "goal" to goal.trim().take(60),
                    "caloriesTarget" to caloriesTarget,
                    "proteinGrams" to proteinGrams,
                    "carbsGrams" to carbsGrams,
                    "fatGrams" to fatGrams,
                    "meals" to cleanMeals,
                    "notes" to notes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDiet(dietId: String): Result<Unit> {
        val path = "diets/$dietId"
        return try {
            requireUserId()
            db.collection("diets").document(dietId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Progress Logs ----

    fun observeAllProgressLogs(): Flow<List<ProgressLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("progress_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProgressLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .logFirestoreErrors(OperationType.LIST, "progress_logs", uid)
        )
    }

    fun observeMyProgressLogs(): Flow<List<ProgressLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("progress_logs")
                .whereEqualTo("ownerUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProgressLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .logFirestoreErrors(OperationType.LIST, "progress_logs", uid)
        )
    }

    suspend fun addProgressLog(
        member: MemberProfile,
        dateKey: String,
        weightKg: Double,
        bodyFatPct: Double?,
        chestCm: Double?,
        waistCm: Double?,
        bicepCm: Double?,
        notes: String
    ): Result<Unit> {
        val logId = sanitizeId("prog")
        val path = "progress_logs/$logId"
        return try {
            val uid = requireUserId()
            require(weightKg in 25.0..300.0) { "Weight must be 25–300 kg." }
            val payload = mutableMapOf<String, Any?>(
                "memberId" to member.id,
                "ownerUid" to member.ownerUid,
                "memberName" to member.fullName.take(80),
                "dateKey" to dateKey,
                "weightKg" to weightKg,
                "bodyFatPct" to bodyFatPct?.takeIf { it in 2.0..70.0 },
                "chestCm" to chestCm?.takeIf { it in 30.0..200.0 },
                "waistCm" to waistCm?.takeIf { it in 30.0..200.0 },
                "bicepCm" to bicepCm?.takeIf { it in 15.0..80.0 },
                "notes" to notes.trim().take(300).ifBlank { null },
                "recordedByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("progress_logs").document(logId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProgressLog(logId: String): Result<Unit> {
        val path = "progress_logs/$logId"
        return try {
            requireUserId()
            db.collection("progress_logs").document(logId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
