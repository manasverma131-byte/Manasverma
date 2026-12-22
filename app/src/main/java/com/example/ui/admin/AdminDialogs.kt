package com.example.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DietPlan
import com.example.data.GymCatalogDefaults
import com.example.data.GymUtils
import com.example.data.MemberProfile
import com.example.data.MembershipPlan
import com.example.data.WorkoutPlan
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ufhTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = GoldBorderSubtle,
    focusedLabelColor = GoldChampagne,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = GoldPrimary
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberEditorDialog(
    existing: MemberProfile?,
    plans: List<MembershipPlan>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
        status: String,
        pendingFeeInr: Long
    ) -> Unit
) {
    var fullName by remember { mutableStateOf(existing?.fullName ?: "") }
    var email by remember { mutableStateOf(existing?.email ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var gender by remember { mutableStateOf(existing?.gender ?: "Male") }
    var age by remember { mutableStateOf(existing?.age?.toString() ?: "24") }
    var height by remember { mutableStateOf(existing?.heightCm?.toString() ?: "172") }
    var weight by remember { mutableStateOf(existing?.weightKg?.toString() ?: "72") }
    var goal by remember { mutableStateOf(existing?.fitnessGoal ?: GymCatalogDefaults.fitnessGoals.first()) }
    var emergency by remember { mutableStateOf(existing?.emergencyContact ?: "") }
    var status by remember { mutableStateOf(existing?.membershipStatus ?: "ACTIVE") }
    var selectedPlan by remember {
        mutableStateOf(plans.firstOrNull { it.id == existing?.planId })
    }
    var pendingFee by remember { mutableStateOf(existing?.pendingFeeInr?.toString() ?: "0") }
    var planExpanded by remember { mutableStateOf(false) }
    var goalExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                text = if (existing == null) "Add New Member" else "Edit Member",
                color = GoldChampagne,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = fullName, onValueChange = { fullName = it },
                    label = { Text("Full Name") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Phone Number") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GymCatalogDefaults.genders.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldChampagne
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = age, onValueChange = { age = it },
                        label = { Text("Age") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = height, onValueChange = { height = it },
                        label = { Text("Height cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight, onValueChange = { weight = it },
                        label = { Text("Wt kg") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = goalExpanded,
                    onExpandedChange = { goalExpanded = it }
                ) {
                    OutlinedTextField(
                        value = goal,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fitness Goal") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = goalExpanded) },
                        colors = ufhTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = goalExpanded,
                        onDismissRequest = { goalExpanded = false }
                    ) {
                        GymCatalogDefaults.fitnessGoals.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    goal = option
                                    goalExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = planExpanded,
                    onExpandedChange = { planExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedPlan?.let { "${it.name} (${it.durationMonths}m • ${GymUtils.formatInr(it.priceInr)})" }
                            ?: "No plan selected",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Membership Plan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planExpanded) },
                        colors = ufhTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = planExpanded,
                        onDismissRequest = { planExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("No plan") },
                            onClick = {
                                selectedPlan = null
                                planExpanded = false
                            }
                        )
                        plans.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.name} • ${p.durationMonths}m • ${GymUtils.formatInr(p.priceInr)}") },
                                onClick = {
                                    selectedPlan = p
                                    if (existing == null) pendingFee = p.priceInr.toString()
                                    planExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Membership Status", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ACTIVE", "PENDING", "EXPIRED").forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldChampagne
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = pendingFee, onValueChange = { pendingFee = it },
                    label = { Text("Pending Fee (INR ₹)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergency, onValueChange = { emergency = it },
                    label = { Text("Emergency Contact (optional)") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Save",
                loading = isBusy,
                onClick = {
                    val err = GymUtils.validateMemberForm(fullName, email, phone, age, height, weight)
                    if (err != null) {
                        errorMsg = err
                    } else {
                        onSave(
                            fullName, email, phone, gender,
                            age.toInt(), height.toDouble(), weight.toDouble(),
                            goal, emergency, selectedPlan, status,
                            pendingFee.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanEditorDialog(
    existing: MembershipPlan?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        durationMonths: Int,
        priceInr: Long,
        features: List<String>,
        badge: String,
        active: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var durationMonths by remember { mutableIntStateOf(existing?.durationMonths?.toInt() ?: 3) }
    var priceText by remember { mutableStateOf(existing?.priceInr?.toString() ?: "4000") }
    var badge by remember { mutableStateOf(existing?.badge ?: "") }
    var featuresText by remember {
        mutableStateOf(existing?.features?.joinToString("\n") ?: "Full gym & cardio access\nPersonal trainer orientation")
    }
    var active by remember { mutableStateOf(existing?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text(
                if (existing == null) "Create Membership Plan" else "Edit Plan",
                color = GoldChampagne,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Plan Name") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                Text("Duration (Months)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GymCatalogDefaults.validDurations.forEach { m ->
                        FilterChip(
                            selected = durationMonths == m,
                            onClick = { durationMonths = m },
                            label = { Text("${m}M") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldChampagne
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = priceText, onValueChange = { priceText = it },
                    label = { Text("Price (INR ₹)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = badge, onValueChange = { badge = it },
                    label = { Text("Badge (e.g. Popular, Best Value)") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = featuresText, onValueChange = { featuresText = it },
                    label = { Text("Features (one per line)") },
                    minLines = 3, maxLines = 6,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Plan Active", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = active,
                        onCheckedChange = { active = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary)
                    )
                }
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Save Plan",
                loading = isBusy,
                onClick = {
                    val price = priceText.toLongOrNull()
                    when {
                        name.trim().length < 2 -> errorMsg = "Enter a valid plan name."
                        price == null || price !in 1..500_000L -> errorMsg = "Enter a valid INR price (1–500000)."
                        else -> onSave(
                            name, durationMonths, price,
                            featuresText.lines().map { it.trim() }.filter { it.isNotBlank() },
                            badge, active
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPaymentDialog(
    members: List<MemberProfile>,
    plans: List<MembershipPlan>,
    preselectedMember: MemberProfile?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        member: MemberProfile,
        plan: MembershipPlan?,
        amountInr: Long,
        method: String,
        status: String,
        referenceNo: String,
        notes: String,
        activateMembership: Boolean
    ) -> Unit
) {
    var selectedMember by remember { mutableStateOf(preselectedMember ?: members.firstOrNull()) }
    var selectedPlan by remember {
        mutableStateOf(
            plans.firstOrNull { it.id == selectedMember?.planId } ?: plans.firstOrNull()
        )
    }
    var amountText by remember {
        mutableStateOf(
            (selectedMember?.pendingFeeInr?.takeIf { it > 0L } ?: selectedPlan?.priceInr ?: 1500L).toString()
        )
    }
    var method by remember { mutableStateOf("UPI") }
    var status by remember { mutableStateOf("PAID") }
    var referenceNo by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var activate by remember { mutableStateOf(true) }
    var memberExpanded by remember { mutableStateOf(false) }
    var planExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Text("Record Payment (INR)", color = GoldChampagne, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                }
                if (members.isEmpty()) {
                    Text("Please add a member first before recording payments.", color = TextSecondary)
                } else {
                    ExposedDropdownMenuBox(
                        expanded = memberExpanded,
                        onExpandedChange = { memberExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedMember?.fullName ?: "Select Member",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Member") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberExpanded) },
                            colors = ufhTextFieldColors(),
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = memberExpanded,
                            onDismissRequest = { memberExpanded = false }
                        ) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text("${m.fullName} (${m.membershipStatus})") },
                                    onClick = {
                                        selectedMember = m
                                        val linkedPlan = plans.firstOrNull { it.id == m.planId }
                                        if (linkedPlan != null) {
                                            selectedPlan = linkedPlan
                                            amountText = (m.pendingFeeInr.takeIf { it > 0 } ?: linkedPlan.priceInr).toString()
                                        }
                                        memberExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = planExpanded,
                        onExpandedChange = { planExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedPlan?.let { "${it.name} (${it.durationMonths}m • ${GymUtils.formatInr(it.priceInr)})" }
                                ?: "Custom / Renewal",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Plan") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planExpanded) },
                            colors = ufhTextFieldColors(),
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = planExpanded,
                            onDismissRequest = { planExpanded = false }
                        ) {
                            plans.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} • ${p.durationMonths}m • ${GymUtils.formatInr(p.priceInr)}") },
                                    onClick = {
                                        selectedPlan = p
                                        amountText = p.priceInr.toString()
                                        planExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountText, onValueChange = { amountText = it },
                        label = { Text("Amount (INR ₹)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                    )

                    Text("Method", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GymCatalogDefaults.paymentMethods.take(2).forEach { m ->
                            FilterChip(
                                selected = method == m, onClick = { method = m },
                                label = { Text(m) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer, selectedLabelColor = GoldChampagne
                                )
                            )
                        }
                        GymCatalogDefaults.paymentMethods.drop(2).forEach { m ->
                            FilterChip(
                                selected = method == m, onClick = { method = m },
                                label = { Text(if (m == "Bank Transfer") "Bank" else m) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer, selectedLabelColor = GoldChampagne
                                )
                            )
                        }
                    }

                    Text("Status", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PAID", "PARTIAL", "PENDING").forEach { st ->
                            FilterChip(
                                selected = status == st, onClick = { status = st },
                                label = { Text(st) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer, selectedLabelColor = GoldChampagne
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = referenceNo, onValueChange = { referenceNo = it },
                        label = { Text("UPI / Receipt Ref (optional)") }, singleLine = true,
                        colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes, onValueChange = { notes = it },
                        label = { Text("Notes (optional)") }, maxLines = 2,
                        colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Checkbox(
                            checked = activate,
                            onCheckedChange = { activate = it },
                            colors = CheckboxDefaults.colors(checkedColor = GoldPrimary)
                        )
                        Text(
                            "Activate / Extend membership expiry automatically",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (members.isNotEmpty()) {
                GoldPrimaryButton(
                    text = "Record",
                    loading = isBusy,
                    onClick = {
                        val m = selectedMember
                        val amount = amountText.toLongOrNull()
                        when {
                            m == null -> errorMsg = "Select a member."
                            amount == null || amount !in 1..1_000_000L -> errorMsg = "Enter a valid amount in INR."
                            else -> onSave(m, selectedPlan, amount, method, status, referenceNo, notes, activate)
                        }
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutEditorDialog(
    existing: WorkoutPlan?,
    members: List<MemberProfile>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        targetMember: MemberProfile?,
        title: String,
        focusArea: String,
        difficulty: String,
        scheduleDays: String,
        exercises: List<String>,
        notes: String
    ) -> Unit
) {
    var selectedMember by remember {
        mutableStateOf(
            if (existing?.ownerUid == "ALL" || existing == null) null
            else members.firstOrNull { it.id == existing.memberId }
        )
    }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var focusArea by remember { mutableStateOf(existing?.focusArea ?: "Strength & Hypertrophy") }
    var difficulty by remember { mutableStateOf(existing?.difficulty ?: "Intermediate") }
    var scheduleDays by remember { mutableStateOf(existing?.scheduleDays ?: "Mon - Sat") }
    var exercisesText by remember {
        mutableStateOf(
            existing?.exercises?.joinToString("\n")
                ?: "Bench Press 4x10\nIncline Dumbbell Press 3x12\nOverhead Press 3x10"
        )
    }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text(if (existing == null) "New Workout Plan" else "Edit Workout Plan", color = GoldChampagne) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMsg != null) Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = selectedMember?.fullName ?: "All Members (General)",
                        onValueChange = {}, readOnly = true,
                        label = { Text("Assign To") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ufhTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("All Members (General)") },
                            onClick = { selectedMember = null; expanded = false }
                        )
                        members.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.fullName) },
                                onClick = { selectedMember = m; expanded = false }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Routine Title") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = focusArea, onValueChange = { focusArea = it },
                    label = { Text("Focus Area") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GymCatalogDefaults.difficulties.forEach { d ->
                        FilterChip(
                            selected = difficulty == d, onClick = { difficulty = d },
                            label = { Text(d, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer, selectedLabelColor = GoldChampagne
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = scheduleDays, onValueChange = { scheduleDays = it },
                    label = { Text("Schedule Days") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exercisesText, onValueChange = { exercisesText = it },
                    label = { Text("Exercises (one per line)") },
                    minLines = 4, maxLines = 8,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Trainer Notes") }, maxLines = 3,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Save",
                loading = isBusy,
                onClick = {
                    if (title.trim().length < 2) errorMsg = "Enter a workout title."
                    else onSave(
                        selectedMember, title, focusArea, difficulty, scheduleDays,
                        exercisesText.lines().map { it.trim() }.filter { it.isNotBlank() }, notes
                    )
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietEditorDialog(
    existing: DietPlan?,
    members: List<MemberProfile>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        targetMember: MemberProfile?,
        title: String,
        goal: String,
        calories: Long,
        protein: Long,
        carbs: Long,
        fat: Long,
        meals: List<String>,
        notes: String
    ) -> Unit
) {
    var selectedMember by remember {
        mutableStateOf(
            if (existing?.ownerUid == "ALL" || existing == null) null
            else members.firstOrNull { it.id == existing.memberId }
        )
    }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var goal by remember { mutableStateOf(existing?.goal ?: "Lean Muscle Gain") }
    var calories by remember { mutableStateOf(existing?.caloriesTarget?.toString() ?: "2200") }
    var protein by remember { mutableStateOf(existing?.proteinGrams?.toString() ?: "150") }
    var carbs by remember { mutableStateOf(existing?.carbsGrams?.toString() ?: "230") }
    var fat by remember { mutableStateOf(existing?.fatGrams?.toString() ?: "65") }
    var mealsText by remember {
        mutableStateOf(
            existing?.meals?.joinToString("\n")
                ?: "Breakfast: Oats, whey/eggs & banana\nLunch: Paneer/chicken, brown rice & dal\nSnack: Roasted chana & black coffee\nDinner: Grilled protein & steamed veggies"
        )
    }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text(if (existing == null) "New Diet Plan" else "Edit Diet Plan", color = GoldChampagne) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMsg != null) Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = selectedMember?.fullName ?: "All Members (General)",
                        onValueChange = {}, readOnly = true,
                        label = { Text("Assign To") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ufhTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("All Members (General)") },
                            onClick = { selectedMember = null; expanded = false }
                        )
                        members.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.fullName) },
                                onClick = { selectedMember = m; expanded = false }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Diet Plan Title") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = goal, onValueChange = { goal = it },
                    label = { Text("Goal") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories, onValueChange = { calories = it },
                        label = { Text("kcal") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein, onValueChange = { protein = it },
                        label = { Text("Prot g") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs, onValueChange = { carbs = it },
                        label = { Text("Carbs g") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat, onValueChange = { fat = it },
                        label = { Text("Fat g") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = mealsText, onValueChange = { mealsText = it },
                    label = { Text("Meals (one per line)") },
                    minLines = 4, maxLines = 8,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Hydration & Notes") }, maxLines = 3,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Save",
                loading = isBusy,
                onClick = {
                    val cals = calories.toLongOrNull()
                    val p = protein.toLongOrNull()
                    val c = carbs.toLongOrNull()
                    val f = fat.toLongOrNull()
                    when {
                        title.trim().length < 2 -> errorMsg = "Enter a diet plan title."
                        cals == null || cals !in 500..10_000L -> errorMsg = "Calories must be 500–10,000 kcal."
                        p == null || p !in 10..600L -> errorMsg = "Protein must be 10–600 g."
                        c == null || c !in 0..1500L -> errorMsg = "Carbs must be 0–1,500 g."
                        f == null || f !in 0..400L -> errorMsg = "Fat must be 0–400 g."
                        else -> onSave(
                            selectedMember, title, goal, cals, p, c, f,
                            mealsText.lines().map { it.trim() }.filter { it.isNotBlank() }, notes
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressEntryDialog(
    members: List<MemberProfile>,
    preselectedMember: MemberProfile?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        member: MemberProfile,
        dateKey: String,
        weightKg: Double,
        bodyFatPct: Double?,
        chestCm: Double?,
        waistCm: Double?,
        bicepCm: Double?,
        notes: String
    ) -> Unit
) {
    var selectedMember by remember { mutableStateOf(preselectedMember ?: members.firstOrNull()) }
    var dateKey by remember { mutableStateOf(GymUtils.formatDateKey()) }
    var weight by remember { mutableStateOf(selectedMember?.weightKg?.toString() ?: "") }
    var bodyFat by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var bicep by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Log Progress Entry", color = GoldChampagne) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMsg != null) Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                if (preselectedMember == null && members.size > 1) {
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = selectedMember?.fullName ?: "Select Member",
                            onValueChange = {}, readOnly = true,
                            label = { Text("Member") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = ufhTextFieldColors(),
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.fullName) },
                                    onClick = { selectedMember = m; weight = m.weightKg.toString(); expanded = false }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = dateKey, onValueChange = { dateKey = it },
                    label = { Text("Date (YYYY-MM-DD)") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weight, onValueChange = { weight = it },
                        label = { Text("Weight kg*") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bodyFat, onValueChange = { bodyFat = it },
                        label = { Text("Body Fat %") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chest, onValueChange = { chest = it },
                        label = { Text("Chest cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waist, onValueChange = { waist = it },
                        label = { Text("Waist cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bicep, onValueChange = { bicep = it },
                        label = { Text("Bicep cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text("Notes (optional)") }, maxLines = 2,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Log",
                loading = isBusy,
                onClick = {
                    val m = selectedMember
                    val w = weight.toDoubleOrNull()
                    when {
                        m == null -> errorMsg = "Select a member."
                        !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateKey.trim()) -> errorMsg = "Use date format YYYY-MM-DD."
                        w == null || w !in 25.0..300.0 -> errorMsg = "Weight must be 25–300 kg."
                        else -> onSave(
                            m, dateKey.trim(), w,
                            bodyFat.toDoubleOrNull(), chest.toDoubleOrNull(),
                            waist.toDoubleOrNull(), bicep.toDoubleOrNull(), notes
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
