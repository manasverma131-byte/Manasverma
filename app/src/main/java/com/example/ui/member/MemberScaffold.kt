package com.example.ui.member

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AttendanceRecord
import com.example.data.DietPlan
import com.example.data.ExpirySeverity
import com.example.data.GymCatalogDefaults
import com.example.data.GymUtils
import com.example.data.MemberProfile
import com.example.data.MembershipPlan
import com.example.data.PaymentRecord
import com.example.data.ProgressLog
import com.example.data.SUPPORT_EMAIL
import com.example.data.UiState
import com.example.data.WorkoutPlan
import com.example.ui.admin.ProgressEntryDialog
import com.example.ui.admin.ufhTextFieldColors
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KpiTile
import com.example.ui.components.LoadingStateView
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ReminderBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedGoldTabs
import com.example.ui.components.StatusBadge
import com.example.ui.components.SupportFooterCard
import com.example.ui.components.WeightTrendChart
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

private enum class MemberTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    PLANS("Fees", Icons.Rounded.Payments, Icons.Outlined.Payments),
    ATTENDANCE("Attend", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    PROGRAMS("Train", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberScaffold(
    viewModel: MemberViewModel,
    member: MemberProfile,
    onSignOut: () -> Unit
) {
    val plansState by viewModel.plansState.collectAsStateWithLifecycle()
    val paymentsState by viewModel.paymentsState.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()
    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val dietsState by viewModel.dietsState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val attendance = (attendanceState as? UiState.Success)?.data ?: emptyList()
    val progressLogs = (progressState as? UiState.Success)?.data ?: emptyList()

    var currentTab by remember { mutableStateOf(MemberTab.HOME) }
    var programSubTab by remember { mutableIntStateOf(0) }
    var showProgressDialog by remember { mutableStateOf(false) }
    var confirmDeleteLog by remember { mutableStateOf<ProgressLog?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it.message)
            viewModel.clearFeedback()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        val useRail = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = CharcoalSurface,
                    contentColor = TextPrimary,
                    header = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ufh_logo),
                            contentDescription = "Ultimate Fitness House",
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 8.dp)
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                ) {
                    MemberTab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color(0xFF141108),
                                selectedTextColor = GoldChampagne,
                                indicatorColor = GoldPrimary,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = ObsidianBlack,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = SlateSurface,
                            contentColor = GoldChampagne,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = ObsidianBlack,
                            titleContentColor = TextPrimary
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_ufh_logo),
                                    contentDescription = "Ultimate Fitness House",
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = when (currentTab) {
                                            MemberTab.HOME -> "Ultimate Fitness House"
                                            MemberTab.PLANS -> "Plans & INR Fees"
                                            MemberTab.ATTENDANCE -> "My Attendance"
                                            MemberTab.PROGRAMS -> "Workouts & Diet"
                                            MemberTab.PROFILE -> "Progress & Profile"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = member.fullName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("member_sign_out_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Sign out",
                                    tint = GoldChampagne
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = CharcoalSurface,
                            contentColor = TextPrimary
                        ) {
                            MemberTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF141108),
                                        selectedTextColor = GoldChampagne,
                                        indicatorColor = GoldPrimary,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("member_nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentTab == MemberTab.PROFILE) {
                        FloatingActionButton(
                            onClick = { showProgressDialog = true },
                            containerColor = GoldPrimary,
                            contentColor = Color(0xFF141108),
                            modifier = Modifier.testTag("member_log_progress_fab")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Log progress")
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 860.dp)

                    when (currentTab) {
                        MemberTab.HOME -> MemberHomeTab(
                            modifier = contentModifier,
                            member = member,
                            attendance = attendance,
                            progressLogs = progressLogs,
                            onLogProgress = { showProgressDialog = true },
                            onOpenPrograms = { currentTab = MemberTab.PROGRAMS },
                            onOpenFees = { currentTab = MemberTab.PLANS }
                        )

                        MemberTab.PLANS -> MemberPlansAndFeesTab(
                            modifier = contentModifier,
                            member = member,
                            plansState = plansState,
                            paymentsState = paymentsState
                        )

                        MemberTab.ATTENDANCE -> MemberAttendanceTab(
                            modifier = contentModifier,
                            attendanceState = attendanceState
                        )

                        MemberTab.PROGRAMS -> MemberProgramsTab(
                            modifier = contentModifier,
                            subTab = programSubTab,
                            onSubTabChange = { programSubTab = it },
                            workoutsState = workoutsState,
                            dietsState = dietsState
                        )

                        MemberTab.PROFILE -> MemberProfileAndProgressTab(
                            modifier = contentModifier,
                            member = member,
                            progressState = progressState,
                            isBusy = isBusy,
                            onLogProgress = { showProgressDialog = true },
                            onDeleteLog = { confirmDeleteLog = it },
                            onUpdateProfile = { name, phone, gender, age, height, weight, goal, emergency, done ->
                                viewModel.updateProfile(
                                    member.id, name, phone, gender, age, height, weight, goal, emergency, done
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (showProgressDialog) {
        ProgressEntryDialog(
            members = listOf(member),
            preselectedMember = member,
            isBusy = isBusy,
            onDismiss = { showProgressDialog = false },
            onSave = { m, dateKey, wt, bf, chest, waist, bicep, notes ->
                viewModel.logProgress(
                    m, dateKey, wt, bf, chest, waist, bicep, notes,
                    onDone = { showProgressDialog = false }
                )
            }
        )
    }

    confirmDeleteLog?.let { log ->
        AlertDialog(
            onDismissRequest = { confirmDeleteLog = null },
            containerColor = CharcoalSurface,
            title = { Text("Delete Entry", color = GoldChampagne) },
            text = { Text("Remove weigh-in (${log.weightKg} kg on ${log.dateKey})?", color = TextPrimary) },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteProgressLog(log.id); confirmDeleteLog = null }) {
                    Text("Delete", color = ErrorCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteLog = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun MemberHomeTab(
    modifier: Modifier,
    member: MemberProfile,
    attendance: List<AttendanceRecord>,
    progressLogs: List<ProgressLog>,
    onLogProgress: () -> Unit,
    onOpenPrograms: () -> Unit,
    onOpenFees: () -> Unit
) {
    val expiry = remember(member) { GymUtils.computeExpiryInfo(member) }
    val effStatus = remember(member) { GymUtils.effectiveMembershipStatus(member) }
    val streak = remember(attendance) { GymUtils.computeStreakDays(attendance) }
    val presentCount = remember(attendance) { attendance.count { it.status == "PRESENT" || it.status == "LATE" } }
    val latestWeight = progressLogs.maxByOrNull { it.dateKey }?.weightKg ?: member.weightKg
    val bmi = GymUtils.computeBmi(latestWeight, member.heightCm)

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gym_hero),
                    contentDescription = "Ultimate Fitness House",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.94f), ObsidianBlack.copy(alpha = 0.4f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = effStatus)
                        Text(
                            text = member.fitnessGoal,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldChampagne
                        )
                    }
                    Column {
                        Text(
                            text = member.planName.ifBlank { "Membership Pending" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (member.expiryDateEpochMs > 0L)
                                "Valid till ${GymUtils.formatDisplayDate(member.expiryDateEpochMs)} • ${expiry.label}"
                            else expiry.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldChampagne
                        )
                    }
                }
            }
        }

        if (expiry.severity != ExpirySeverity.NONE) {
            item {
                ReminderBanner(
                    title = when (expiry.severity) {
                        ExpirySeverity.EXPIRED -> "Membership Expired"
                        ExpirySeverity.EXPIRING_SOON -> "Renewal Reminder"
                        else -> "Activation Pending"
                    },
                    message = when (expiry.severity) {
                        ExpirySeverity.EXPIRED -> "Your plan expired. Contact the front desk or $SUPPORT_EMAIL to renew in INR."
                        ExpirySeverity.EXPIRING_SOON -> "${expiry.label}. Renew early to keep your gym streak going!"
                        else -> "Your registration is saved. Complete fee verification at Ultimate Fitness House to activate."
                    },
                    isCritical = expiry.severity == ExpirySeverity.EXPIRED,
                    actionText = "View Fees",
                    onAction = onOpenFees
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiTile(
                        label = "Streak",
                        value = "${streak}d",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = WarningAmber,
                        subtitle = "$presentCount sessions total",
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Weight / BMI",
                        value = String.format(java.util.Locale.US, "%.1f kg", latestWeight),
                        icon = Icons.Rounded.MonitorWeight,
                        accent = GoldPrimary,
                        subtitle = "BMI $bmi (${GymUtils.bmiCategory(bmi)})",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiTile(
                        label = "Fees Paid",
                        value = GymUtils.formatInr(member.totalFeesPaidInr),
                        icon = Icons.Rounded.CurrencyRupee,
                        accent = SuccessEmerald,
                        subtitle = "Verified receipts",
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Pending Fee",
                        value = GymUtils.formatInr(member.pendingFeeInr),
                        icon = Icons.Rounded.Payments,
                        accent = if (member.pendingFeeInr > 0L) WarningAmber else SuccessEmerald,
                        subtitle = if (member.pendingFeeInr > 0L) "Due at desk" else "All clear",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Today's Focus")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldPrimaryButton(
                    text = "Log Weight",
                    icon = Icons.Rounded.ShowChart,
                    onClick = onLogProgress,
                    modifier = Modifier.weight(1f),
                    testTag = "member_home_log_weight"
                )
                GoldPrimaryButton(
                    text = "My Workouts",
                    icon = Icons.Rounded.FitnessCenter,
                    onClick = onOpenPrograms,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SupportFooterCard()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MemberPlansAndFeesTab(
    modifier: Modifier,
    member: MemberProfile,
    plansState: UiState<List<MembershipPlan>>,
    paymentsState: UiState<List<PaymentRecord>>
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LuxuryCard(highlightGold = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("MY MEMBERSHIP", style = MaterialTheme.typography.labelMedium, color = GoldPrimary)
                        Text(member.planName.ifBlank { "No Plan Assigned" }, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    }
                    StatusBadge(text = GymUtils.effectiveMembershipStatus(member))
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Start Date", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(GymUtils.formatDisplayDate(member.startDateEpochMs), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Expiry Date", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(GymUtils.formatDisplayDate(member.expiryDateEpochMs), style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Paid: ${GymUtils.formatInr(member.totalFeesPaidInr)}", style = MaterialTheme.typography.bodySmall, color = SuccessEmerald)
                    Text("Pending: ${GymUtils.formatInr(member.pendingFeeInr)}", style = MaterialTheme.typography.bodySmall, color = if (member.pendingFeeInr > 0) WarningAmber else TextSecondary)
                }
            }
        }

        item { SectionHeader(title = "My Payment Receipts (INR)") }
        when (paymentsState) {
            is UiState.Loading -> item { LoadingStateView("Loading receipts...") }
            is UiState.Error -> item { ErrorStateBanner(paymentsState.message) }
            is UiState.Success -> {
                if (paymentsState.data.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No payment receipts yet",
                            subtitle = "Payments recorded by Ultimate Fitness House admin appear here automatically.",
                            icon = Icons.Rounded.CurrencyRupee
                        )
                    }
                } else {
                    items(paymentsState.data, key = { it.id }) { p ->
                        LuxuryCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.planName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("${p.paymentMethod} • ${GymUtils.formatDisplayDate(p.paidDateEpochMs)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    if (p.referenceNo.isNotBlank()) {
                                        Text("Ref: ${p.referenceNo}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        GymUtils.formatInr(p.amountInr),
                                        fontFamily = OswaldFontFamily,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldChampagne
                                    )
                                    StatusBadge(text = p.status)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "Membership Plans (1, 3, 6 & 12 Months)") }
        when (plansState) {
            is UiState.Loading -> item { LoadingStateView("Loading plans...") }
            is UiState.Error -> item { ErrorStateBanner(plansState.message) }
            is UiState.Success -> {
                val activePlans = plansState.data.filter { it.active }
                if (activePlans.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "Plans coming soon",
                            subtitle = "Contact $SUPPORT_EMAIL for current membership pricing.",
                            icon = Icons.Rounded.CalendarMonth
                        )
                    }
                } else {
                    items(activePlans, key = { it.id }) { plan ->
                        LuxuryCard(highlightGold = plan.durationMonths >= 6L) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(plan.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                        if (plan.badge.isNotBlank()) {
                                            Spacer(Modifier.width(8.dp))
                                            StatusBadge(text = plan.badge)
                                        }
                                    }
                                    Text("${plan.durationMonths} Month${if (plan.durationMonths > 1) "s" else ""}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text(
                                    GymUtils.formatInr(plan.priceInr),
                                    fontFamily = OswaldFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldChampagne
                                )
                            }
                            if (plan.features.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                plan.features.forEach { f ->
                                    Text("• $f", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            SupportFooterCard()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MemberAttendanceTab(
    modifier: Modifier,
    attendanceState: UiState<List<AttendanceRecord>>
) {
    when (attendanceState) {
        is UiState.Loading -> LoadingStateView("Loading attendance history...")
        is UiState.Error -> Box(modifier.padding(16.dp)) { ErrorStateBanner(attendanceState.message) }
        is UiState.Success -> {
            val records = attendanceState.data
            val present = records.count { it.status == "PRESENT" }
            val late = records.count { it.status == "LATE" }
            val streak = GymUtils.computeStreakDays(records)
            LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile("Present", present.toString(), Icons.Rounded.CheckCircle, accent = SuccessEmerald, modifier = Modifier.weight(1f))
                        KpiTile("Late", late.toString(), Icons.Rounded.CalendarMonth, accent = WarningAmber, modifier = Modifier.weight(1f))
                        KpiTile("Streak", "${streak}d", Icons.Rounded.LocalFireDepartment, accent = GoldPrimary, modifier = Modifier.weight(1f))
                    }
                }
                item { SectionHeader(title = "Check-In History") }
                if (records.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No check-ins recorded yet",
                            subtitle = "Your gym attendance marked by trainers will appear here in real time.",
                            icon = Icons.Rounded.CalendarMonth
                        )
                    }
                } else {
                    items(records, key = { it.id }) { rec ->
                        LuxuryCard(padding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(rec.dateKey, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    if (rec.notes.isNotBlank()) {
                                        Text(rec.notes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                                StatusBadge(text = rec.status)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberProgramsTab(
    modifier: Modifier,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    workoutsState: UiState<List<WorkoutPlan>>,
    dietsState: UiState<List<DietPlan>>
) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_workout_banner),
                contentDescription = "Training programs",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(ObsidianBlack.copy(alpha = 0.9f), ObsidianBlack.copy(alpha = 0.35f))))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("TRAINING BLUEPRINTS", style = MaterialTheme.typography.labelMedium, color = GoldPrimary)
                Text("Workouts & Nutrition", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            }
        }
        Spacer(Modifier.height(12.dp))
        SegmentedGoldTabs(
            options = listOf("Workout Plans", "Diet Plans"),
            selectedIndex = subTab,
            onSelect = onSubTabChange
        )
        Spacer(Modifier.height(12.dp))

        if (subTab == 0) {
            when (workoutsState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> ErrorStateBanner(workoutsState.message)
                is UiState.Success -> if (workoutsState.data.isEmpty()) {
                    EmptyStateView(
                        title = "No workout plans assigned",
                        subtitle = "Your trainer will publish personalized or house workouts right here.",
                        icon = Icons.Rounded.FitnessCenter
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(workoutsState.data, key = { it.id }) { wk ->
                            LuxuryCard(highlightGold = wk.ownerUid != "ALL") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(wk.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${wk.focusArea} • ${wk.scheduleDays}", style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                                    }
                                    StatusBadge(text = wk.difficulty)
                                }
                                Spacer(Modifier.height(8.dp))
                                wk.exercises.forEach { ex ->
                                    Text("• $ex", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (wk.notes.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("Coach note: ${wk.notes}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            when (dietsState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> ErrorStateBanner(dietsState.message)
                is UiState.Success -> if (dietsState.data.isEmpty()) {
                    EmptyStateView(
                        title = "No diet plans assigned",
                        subtitle = "Your customized calorie & macro plan will appear here once assigned.",
                        icon = Icons.Rounded.Restaurant
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(dietsState.data, key = { it.id }) { dt ->
                            LuxuryCard(highlightGold = dt.ownerUid != "ALL") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dt.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${dt.goal} • ${dt.caloriesTarget} kcal/day", style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                                    }
                                    StatusBadge(text = if (dt.ownerUid == "ALL") "GENERAL" else "PERSONAL")
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("P: ${dt.proteinGrams}g", style = MaterialTheme.typography.labelSmall, color = SuccessEmerald)
                                    Text("C: ${dt.carbsGrams}g", style = MaterialTheme.typography.labelSmall, color = GoldChampagne)
                                    Text("F: ${dt.fatGrams}g", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                                }
                                Spacer(Modifier.height(8.dp))
                                dt.meals.forEach { meal ->
                                    Text("• $meal", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (dt.notes.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text("Note: ${dt.notes}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberProfileAndProgressTab(
    modifier: Modifier,
    member: MemberProfile,
    progressState: UiState<List<ProgressLog>>,
    isBusy: Boolean,
    onLogProgress: () -> Unit,
    onDeleteLog: (ProgressLog) -> Unit,
    onUpdateProfile: (
        fullName: String,
        phone: String,
        gender: String,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        fitnessGoal: String,
        emergencyContact: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var fullName by remember(member) { mutableStateOf(member.fullName) }
    var phone by remember(member) { mutableStateOf(member.phone) }
    var gender by remember(member) { mutableStateOf(member.gender) }
    var ageText by remember(member) { mutableStateOf(member.age.toString()) }
    var heightText by remember(member) { mutableStateOf(member.heightCm.toString()) }
    var weightText by remember(member) { mutableStateOf(member.weightKg.toString()) }
    var goal by remember(member) { mutableStateOf(member.fitnessGoal) }
    var emergency by remember(member) { mutableStateOf(member.emergencyContact) }
    var formError by remember { mutableStateOf<String?>(null) }

    val logs = (progressState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Body Progress Tracker",
                actionLabel = "+ Log",
                onAction = onLogProgress
            )
        }
        item { WeightTrendChart(logs = logs) }

        if (logs.isNotEmpty()) {
            items(logs.take(10), key = { it.id }) { log ->
                LuxuryCard(padding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.dateKey, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            val metrics = listOfNotNull(
                                log.bodyFatPct?.let { "BF $it%" },
                                log.chestCm?.let { "Chest ${it}cm" },
                                log.waistCm?.let { "Waist ${it}cm" },
                                log.bicepCm?.let { "Bicep ${it}cm" }
                            )
                            if (metrics.isNotEmpty()) {
                                Text(metrics.joinToString(" • "), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            if (log.notes.isNotBlank()) {
                                Text(log.notes, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                        }
                        Text(
                            "${log.weightKg} kg",
                            fontFamily = OswaldFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldChampagne
                        )
                        if (log.recordedByUid == member.ownerUid) {
                            IconButton(onClick = { onDeleteLog(log) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete log", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "My Profile",
                actionLabel = if (editing) "Cancel" else "Edit",
                onAction = { editing = !editing; formError = null }
            )
        }

        item {
            LuxuryCard(highlightGold = editing) {
                if (!editing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(member.fullName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(member.email, style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                        }
                        IconButton(onClick = { editing = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = GoldPrimary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    ProfileInfoRow("Phone", member.phone)
                    ProfileInfoRow("Gender / Age", "${member.gender} • ${member.age} yrs")
                    ProfileInfoRow("Height / Weight", "${member.heightCm} cm • ${member.weightKg} kg")
                    ProfileInfoRow("Goal", member.fitnessGoal)
                    if (member.emergencyContact.isNotBlank()) {
                        ProfileInfoRow("Emergency Contact", member.emergencyContact)
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = SlateSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldBorderSubtle)
                    ) {
                        Text(
                            text = "Membership status, plan, expiry date, and INR fee balances are managed securely by gym administrators.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    if (formError != null) {
                        ErrorStateBanner(message = formError!!)
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = fullName, onValueChange = { fullName = it },
                        label = { Text("Full Name") }, singleLine = true,
                        colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = phone, onValueChange = { phone = it },
                        label = { Text("Phone Number") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GymCatalogDefaults.genders.forEach { g ->
                            FilterChip(
                                selected = gender == g, onClick = { gender = g },
                                label = { Text(g) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer, selectedLabelColor = GoldChampagne
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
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
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = goal, onValueChange = { goal = it },
                        label = { Text("Fitness Goal") }, singleLine = true,
                        colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = emergency, onValueChange = { emergency = it },
                        label = { Text("Emergency Contact") }, singleLine = true,
                        colors = ufhTextFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    GoldPrimaryButton(
                        text = "Save Profile",
                        icon = Icons.Rounded.Save,
                        loading = isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val err = GymUtils.validateMemberForm(
                                fullName, member.email, phone, ageText, heightText, weightText
                            )
                            if (err != null) formError = err
                            else {
                                formError = null
                                onUpdateProfile(
                                    fullName, phone, gender,
                                    ageText.toInt(), heightText.toDouble(), weightText.toDouble(),
                                    goal, emergency
                                ) { editing = false }
                            }
                        }
                    )
                }
            }
        }

        item { SupportFooterCard() }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = TextPrimary)
    }
}
