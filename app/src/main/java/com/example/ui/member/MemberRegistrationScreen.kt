package com.example.ui.member

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GymCatalogDefaults
import com.example.data.GymUtils
import com.example.data.MembershipPlan
import com.example.ui.admin.ufhTextFieldColors
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.SupportFooterCard
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberRegistrationScreen(
    initialName: String,
    email: String,
    plans: List<MembershipPlan>,
    isBusy: Boolean,
    errorBanner: String?,
    onRegister: (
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
    ) -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var ageText by remember { mutableStateOf("24") }
    var heightText by remember { mutableStateOf("172") }
    var weightText by remember { mutableStateOf("70") }
    var goal by remember { mutableStateOf(GymCatalogDefaults.fitnessGoals.first()) }
    var emergency by remember { mutableStateOf("") }
    var selectedPlan by remember(plans) { mutableStateOf(plans.firstOrNull { it.active }) }
    var goalExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val bmi = GymUtils.computeBmi(
        weightText.toDoubleOrNull() ?: 0.0,
        heightText.toDoubleOrNull() ?: 0.0
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ufh_logo),
                        contentDescription = "Ultimate Fitness House",
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Member Registration", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(email, style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                    }
                }
                IconButton(onClick = onSignOut) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = GoldChampagne)
                }
            }

            if (!errorBanner.isNullOrBlank()) ErrorStateBanner(message = errorBanner)
            if (!validationError.isNullOrBlank()) ErrorStateBanner(message = validationError!!)

            LuxuryCard(highlightGold = true) {
                Text("Personal Details", style = MaterialTheme.typography.titleMedium, color = GoldChampagne)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = fullName, onValueChange = { fullName = it },
                    label = { Text("Full Name *") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth().testTag("reg_full_name")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Mobile Number *") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth().testTag("reg_phone")
                )
                Spacer(Modifier.height(10.dp))
                Text("Gender", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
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
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText, onValueChange = { ageText = it },
                        label = { Text("Age") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText, onValueChange = { heightText = it },
                        label = { Text("Height cm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightText, onValueChange = { weightText = it },
                        label = { Text("Wt kg") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = ufhTextFieldColors(), modifier = Modifier.weight(1f)
                    )
                }
                if (bmi > 0.0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Estimated BMI: $bmi (${GymUtils.bmiCategory(bmi)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldChampagne
                    )
                }
                Spacer(Modifier.height(10.dp))
                ExposedDropdownMenuBox(expanded = goalExpanded, onExpandedChange = { goalExpanded = it }) {
                    OutlinedTextField(
                        value = goal, onValueChange = {}, readOnly = true,
                        label = { Text("Primary Fitness Goal") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = goalExpanded) },
                        colors = ufhTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = goalExpanded, onDismissRequest = { goalExpanded = false }) {
                        GymCatalogDefaults.fitnessGoals.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = { goal = option; goalExpanded = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = emergency, onValueChange = { emergency = it },
                    label = { Text("Emergency Contact (optional)") }, singleLine = true,
                    colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                )
            }

            if (plans.any { it.active }) {
                LuxuryCard {
                    Text("Preferred Membership Plan (INR)", style = MaterialTheme.typography.titleMedium, color = GoldChampagne)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your gym admin will verify payment and activate your membership.",
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        plans.filter { it.active }.forEach { plan ->
                            val selected = selectedPlan?.id == plan.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedPlan = plan },
                                color = if (selected) GoldContainer else SlateSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) GoldPrimary else GoldBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(plan.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                            if (plan.badge.isNotBlank()) {
                                                Spacer(Modifier.width(6.dp))
                                                StatusBadge(text = plan.badge)
                                            }
                                        }
                                        Text("${plan.durationMonths} Month${if (plan.durationMonths > 1) "s" else ""}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            GymUtils.formatInr(plan.priceInr),
                                            fontFamily = OswaldFontFamily,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldChampagne
                                        )
                                        if (selected) {
                                            Spacer(Modifier.width(8.dp))
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = GoldPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            GoldPrimaryButton(
                text = "Complete Registration",
                icon = Icons.Rounded.PersonAdd,
                loading = isBusy,
                modifier = Modifier.fillMaxWidth(),
                testTag = "complete_registration_button",
                onClick = {
                    val err = GymUtils.validateMemberForm(
                        fullName = fullName,
                        email = email,
                        phone = phone,
                        ageText = ageText,
                        heightText = heightText,
                        weightText = weightText
                    )
                    if (err != null) {
                        validationError = err
                    } else {
                        validationError = null
                        onRegister(
                            fullName, email, phone, gender,
                            ageText.toInt(), heightText.toDouble(), weightText.toDouble(),
                            goal, emergency, selectedPlan
                        )
                    }
                }
            )

            SupportFooterCard()
            Spacer(Modifier.height(12.dp))
        }
    }
}
