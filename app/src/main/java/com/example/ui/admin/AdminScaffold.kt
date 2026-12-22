package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AttendanceRecord
import com.example.data.DietPlan
import com.example.data.ExpirySeverity
import com.example.data.GymUtils
import com.example.data.MemberProfile
import com.example.data.MembershipPlan
import com.example.data.PaymentRecord
import com.example.data.ProgressLog
import com.example.data.UiState
import com.example.data.WorkoutPlan
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KpiTile
import com.example.ui.components.LoadingStateView
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ReminderBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedGoldTabs
import com.example.ui.components.StatusBadge
import com.example.ui.components.SupportFooterCard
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

private enum class AdminTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    MEMBERS("Members", Icons.Rounded.Groups, Icons.Outlined.Groups),
    FINANCE("Finance", Icons.Rounded.Payments, Icons.Outlined.Payments),
    ATTENDANCE("Attend", Icons.Rounded.VerifiedUser, Icons.Outlined.VerifiedUser),
    PROGRAMS("Plans", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    viewModel: AdminViewModel,
    adminEmail: String,
    onSignOut: () -> Unit
) {
    val membersState by viewModel.membersState.collectAsStateWithLifecycle()
    val plansState by viewModel.plansState.collectAsStateWithLifecycle()
    val paymentsState by viewModel.paymentsState.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()
    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val dietsState by viewModel.dietsState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressLogsState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val members = (membersState as? UiState.Success)?.data ?: emptyList()
    val plans = (plansState as? UiState.Success)?.data ?: emptyList()
    val payments = (paymentsState as? UiState.Success)?.data ?: emptyList()
    val attendance = (attendanceState as? UiState.Success)?.data ?: emptyList()
    val workouts = (workoutsState as? UiState.Success)?.data ?: emptyList()
    val diets = (dietsState as? UiState.Success)?.data ?: emptyList()
    val progressLogs = (progressState as? UiState.Success)?.data ?: emptyList()

    var currentTab by remember { mutableStateOf(AdminTab.DASHBOARD) }
    var financeSubTab by remember { mutableIntStateOf(0) } // 0=Payments, 1=Plans
    var programSubTab by remember { mutableIntStateOf(0) } // 0=Workouts, 1=Diets, 2=Progress

    // Dialog states
    var showMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<MemberProfile?>(null) }
    var showPlanDialog by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var paymentTargetMember by remember { mutableStateOf<MemberProfile?>(null) }
    var showWorkoutDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<WorkoutPlan?>(null) }
    var showDietDialog by remember { mutableStateOf(false) }
    var editingDiet by remember { mutableStateOf<DietPlan?>(null) }
    var showProgressDialog by remember { mutableStateOf(false) }
    var progressTargetMember by remember { mutableStateOf<MemberProfile?>(null) }
    var confirmDelete by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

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
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 8.dp)
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianBlack)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_ufh_logo),
                                contentDescription = "Ultimate Fitness House",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                ) {
                    AdminTab.entries.forEach { tab ->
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
                                            AdminTab.DASHBOARD -> "Admin Command"
                                            AdminTab.MEMBERS -> "Members"
                                            AdminTab.FINANCE -> "Plans & INR Fees"
                                            AdminTab.ATTENDANCE -> "Attendance"
                                            AdminTab.PROGRAMS -> "Workouts & Diets"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = adminEmail,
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
                                modifier = Modifier.testTag("admin_sign_out_button")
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
                            AdminTab.entries.forEach { tab ->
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
                                    modifier = Modifier.testTag("admin_nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    when (currentTab) {
                        AdminTab.MEMBERS -> FloatingActionButton(
                            onClick = { editingMember = null; showMemberDialog = true },
                            containerColor = GoldPrimary,
                            contentColor = Color(0xFF141108),
                            modifier = Modifier.testTag("admin_add_member_fab")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = "Add member")
                        }
                        AdminTab.FINANCE -> FloatingActionButton(
                            onClick = {
                                if (financeSubTab == 0) {
                                    paymentTargetMember = null; showPaymentDialog = true
                                } else {
                                    editingPlan = null; showPlanDialog = true
                                }
                            },
                            containerColor = GoldPrimary,
                            contentColor = Color(0xFF141108),
                            modifier = Modifier.testTag("admin_finance_fab")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add")
                        }
                        AdminTab.PROGRAMS -> FloatingActionButton(
                            onClick = {
                                when (programSubTab) {
                                    0 -> { editingWorkout = null; showWorkoutDialog = true }
                                    1 -> { editingDiet = null; showDietDialog = true }
                                    else -> { progressTargetMember = null; showProgressDialog = true }
                                }
                            },
                            containerColor = GoldPrimary,
                            contentColor = Color(0xFF141108),
                            modifier = Modifier.testTag("admin_program_fab")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Create program")
                        }
                        else -> Unit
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
                        .widthIn(max = 880.dp)

                    when (currentTab) {
                        AdminTab.DASHBOARD -> AdminDashboardTab(
                            modifier = contentModifier,
                            members = members,
                            payments = payments,
                            attendance = attendance,
                            plans = plans,
                            membersState = membersState,
                            onAddMember = { editingMember = null; showMemberDialog = true },
                            onRecordPayment = { member ->
                                paymentTargetMember = member
                                showPaymentDialog = true
                            },
                            onOpenAttendance = { currentTab = AdminTab.ATTENDANCE },
                            onOpenPlans = { financeSubTab = 1; currentTab = AdminTab.FINANCE },
                            onSeedPlans = { viewModel.seedStandardPlans() }
                        )

                        AdminTab.MEMBERS -> AdminMembersTab(
                            modifier = contentModifier,
                            membersState = membersState,
                            onEdit = { editingMember = it; showMemberDialog = true },
                            onPay = { paymentTargetMember = it; showPaymentDialog = true },
                            onLogProgress = { progressTargetMember = it; showProgressDialog = true },
                            onDelete = { m ->
                                confirmDelete = "Remove member ${m.fullName}?" to {
                                    viewModel.deleteMember(m.id)
                                }
                            },
                            onAdd = { editingMember = null; showMemberDialog = true }
                        )

                        AdminTab.FINANCE -> AdminFinanceTab(
                            modifier = contentModifier,
                            subTab = financeSubTab,
                            onSubTabChange = { financeSubTab = it },
                            paymentsState = paymentsState,
                            plansState = plansState,
                            onAddPayment = { paymentTargetMember = null; showPaymentDialog = true },
                            onDeletePayment = { p ->
                                confirmDelete = "Delete payment of ${GymUtils.formatInr(p.amountInr)} for ${p.memberName}?" to {
                                    viewModel.deletePayment(p.id)
                                }
                            },
                            onSeedPlans = { viewModel.seedStandardPlans() },
                            onEditPlan = { editingPlan = it; showPlanDialog = true },
                            onDeletePlan = { p ->
                                confirmDelete = "Delete plan ${p.name}?" to {
                                    viewModel.deletePlan(p.id)
                                }
                            },
                            onAddPlan = { editingPlan = null; showPlanDialog = true }
                        )

                        AdminTab.ATTENDANCE -> AdminAttendanceTab(
                            modifier = contentModifier,
                            membersState = membersState,
                            attendanceState = attendanceState,
                            onMarkAttendance = { member, dateKey, status ->
                                viewModel.markAttendance(member, dateKey, status)
                            }
                        )

                        AdminTab.PROGRAMS -> AdminProgramsTab(
                            modifier = contentModifier,
                            subTab = programSubTab,
                            onSubTabChange = { programSubTab = it },
                            workoutsState = workoutsState,
                            dietsState = dietsState,
                            progressState = progressState,
                            onEditWorkout = { editingWorkout = it; showWorkoutDialog = true },
                            onDeleteWorkout = { w ->
                                confirmDelete = "Delete workout '${w.title}'?" to {
                                    viewModel.deleteWorkout(w.id)
                                }
                            },
                            onAddWorkout = { editingWorkout = null; showWorkoutDialog = true },
                            onEditDiet = { editingDiet = it; showDietDialog = true },
                            onDeleteDiet = { d ->
                                confirmDelete = "Delete diet plan '${d.title}'?" to {
                                    viewModel.deleteDiet(d.id)
                                }
                            },
                            onAddDiet = { editingDiet = null; showDietDialog = true },
                            onAddProgress = { progressTargetMember = null; showProgressDialog = true },
                            onDeleteProgress = { log ->
                                confirmDelete = "Delete progress entry for ${log.memberName}?" to {
                                    viewModel.deleteProgressLog(log.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // ---- Modal Dialogs ----
    if (showMemberDialog) {
        MemberEditorDialog(
            existing = editingMember,
            plans = plans,
            isBusy = isBusy,
            onDismiss = { showMemberDialog = false },
            onSave = { name, email, phone, gender, age, height, weight, goal, emergency, plan, status, pending ->
                viewModel.upsertMember(
                    existingMember = editingMember,
                    fullName = name, email = email, phone = phone, gender = gender,
                    age = age, heightCm = height, weightKg = weight, fitnessGoal = goal,
                    emergencyContact = emergency, plan = plan, membershipStatus = status,
                    startDateEpochMs = editingMember?.startDateEpochMs ?: System.currentTimeMillis(),
                    pendingFeeInr = pending,
                    onDone = { showMemberDialog = false }
                )
            }
        )
    }

    if (showPlanDialog) {
        PlanEditorDialog(
            existing = editingPlan,
            isBusy = isBusy,
            onDismiss = { showPlanDialog = false },
            onSave = { name, months, price, features, badge, active ->
                viewModel.savePlan(
                    existingId = editingPlan?.id,
                    name = name, durationMonths = months, priceInr = price,
                    features = features, badge = badge, active = active,
                    onDone = { showPlanDialog = false }
                )
            }
        )
    }

    if (showPaymentDialog) {
        RecordPaymentDialog(
            members = members,
            plans = plans,
            preselectedMember = paymentTargetMember,
            isBusy = isBusy,
            onDismiss = { showPaymentDialog = false },
            onSave = { member, plan, amount, method, status, ref, notes, activate ->
                viewModel.recordPayment(
                    member = member, plan = plan, amountInr = amount,
                    paymentMethod = method, status = status, referenceNo = ref,
                    notes = notes, activateMembership = activate,
                    onDone = { showPaymentDialog = false }
                )
            }
        )
    }

    if (showWorkoutDialog) {
        WorkoutEditorDialog(
            existing = editingWorkout,
            members = members,
            isBusy = isBusy,
            onDismiss = { showWorkoutDialog = false },
            onSave = { target, title, focus, diff, days, ex, notes ->
                viewModel.saveWorkout(
                    existingId = editingWorkout?.id,
                    targetMember = target, title = title, focusArea = focus,
                    difficulty = diff, scheduleDays = days, exercises = ex, notes = notes,
                    onDone = { showWorkoutDialog = false }
                )
            }
        )
    }

    if (showDietDialog) {
        DietEditorDialog(
            existing = editingDiet,
            members = members,
            isBusy = isBusy,
            onDismiss = { showDietDialog = false },
            onSave = { target, title, goal, cal, p, c, f, meals, notes ->
                viewModel.saveDiet(
                    existingId = editingDiet?.id,
                    targetMember = target, title = title, goal = goal,
                    caloriesTarget = cal, proteinGrams = p, carbsGrams = c, fatGrams = f,
                    meals = meals, notes = notes,
                    onDone = { showDietDialog = false }
                )
            }
        )
    }

    if (showProgressDialog) {
        ProgressEntryDialog(
            members = members,
            preselectedMember = progressTargetMember,
            isBusy = isBusy,
            onDismiss = { showProgressDialog = false },
            onSave = { member, dateKey, wt, bf, chest, waist, bicep, notes ->
                viewModel.addProgressLog(
                    member = member, dateKey = dateKey, weightKg = wt,
                    bodyFatPct = bf, chestCm = chest, waistCm = waist, bicepCm = bicep,
                    notes = notes,
                    onDone = { showProgressDialog = false }
                )
            }
        )
    }

    confirmDelete?.let { (message, action) ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            containerColor = CharcoalSurface,
            title = { Text("Confirm Delete", color = GoldChampagne) },
            text = { Text(message, color = TextPrimary) },
            confirmButton = {
                TextButton(onClick = { action(); confirmDelete = null }) {
                    Text("Delete", color = ErrorCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminDashboardTab(
    modifier: Modifier,
    members: List<MemberProfile>,
    payments: List<PaymentRecord>,
    attendance: List<AttendanceRecord>,
    plans: List<MembershipPlan>,
    membersState: UiState<List<MemberProfile>>,
    onAddMember: () -> Unit,
    onRecordPayment: (MemberProfile?) -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenPlans: () -> Unit,
    onSeedPlans: () -> Unit
) {
    val todayKey = remember { GymUtils.formatDateKey() }
    val activeCount = members.count { GymUtils.effectiveMembershipStatus(it) == "ACTIVE" }
    val totalRevenue = payments.filter { it.status == "PAID" || it.status == "PARTIAL" }.sumOf { it.amountInr }
    val pendingTotal = members.sumOf { it.pendingFeeInr }
    val todayCheckIns = attendance.count { it.dateKey == todayKey && (it.status == "PRESENT" || it.status == "LATE") }
    val reminders = members.map { it to GymUtils.computeExpiryInfo(it) }
        .filter { it.second.severity != ExpirySeverity.NONE }
        .sortedBy { it.second.daysRemaining }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Branded Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gym_hero),
                    contentDescription = "Ultimate Fitness House floor",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.92f),
                                    ObsidianBlack.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusBadge(text = "ADMIN")
                    Column {
                        Text(
                            text = "Ultimate Fitness House",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Live Cloud Operations • ${members.size} Registered • ${plans.size} Active Plans",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldChampagne
                        )
                    }
                }
            }
        }

        if (membersState is UiState.Error) {
            item { ErrorStateBanner(message = membersState.message) }
        }

        // KPI 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiTile(
                        label = "Active Members",
                        value = activeCount.toString(),
                        icon = Icons.Rounded.Groups,
                        accent = SuccessEmerald,
                        subtitle = "${members.size} total enrolled",
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Revenue (INR)",
                        value = GymUtils.formatInr(totalRevenue),
                        icon = Icons.Rounded.CurrencyRupee,
                        accent = GoldPrimary,
                        subtitle = "${GymUtils.formatInr(pendingTotal)} pending",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiTile(
                        label = "Today Check-ins",
                        value = todayCheckIns.toString(),
                        icon = Icons.Rounded.CheckCircle,
                        accent = GoldChampagne,
                        subtitle = todayKey,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Expiry Alerts",
                        value = reminders.size.toString(),
                        icon = Icons.Rounded.WarningAmber,
                        accent = if (reminders.isNotEmpty()) WarningAmber else SuccessEmerald,
                        subtitle = "Due / Pending / Expired",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions
        item {
            SectionHeader(title = "Quick Actions")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldPrimaryButton(
                    text = "Add Member",
                    icon = Icons.Rounded.PersonAdd,
                    onClick = onAddMember,
                    modifier = Modifier.weight(1f),
                    testTag = "dash_add_member_btn"
                )
                GoldOutlinedButton(
                    text = "Record Fee",
                    icon = Icons.Rounded.Payments,
                    onClick = { onRecordPayment(null) },
                    modifier = Modifier.weight(1f),
                    testTag = "dash_record_fee_btn"
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldOutlinedButton(
                    text = "Mark Attendance",
                    icon = Icons.Rounded.VerifiedUser,
                    onClick = onOpenAttendance,
                    modifier = Modifier.weight(1f)
                )
                GoldOutlinedButton(
                    text = if (plans.isEmpty()) "Setup Plans" else "Manage Plans",
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = if (plans.isEmpty()) onSeedPlans else onOpenPlans,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Expiry Reminders
        item {
            SectionHeader(title = "Membership Expiry Reminders")
        }
        if (reminders.isEmpty()) {
            item {
                EmptyStateView(
                    title = "All memberships are healthy",
                    subtitle = "No expiring, expired, or pending activation alerts right now.",
                    icon = Icons.Rounded.CheckCircle
                )
            }
        } else {
            items(reminders.take(8), key = { it.first.id }) { (member, info) ->
                ReminderBanner(
                    title = member.fullName,
                    message = "${member.planName.ifBlank { "No Plan" }} • ${info.label}",
                    isCritical = info.severity == ExpirySeverity.EXPIRED,
                    actionText = "Renew",
                    onAction = { onRecordPayment(member) }
                )
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            SupportFooterCard()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AdminMembersTab(
    modifier: Modifier,
    membersState: UiState<List<MemberProfile>>,
    onEdit: (MemberProfile) -> Unit,
    onPay: (MemberProfile) -> Unit,
    onLogProgress: (MemberProfile) -> Unit,
    onDelete: (MemberProfile) -> Unit,
    onAdd: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = GoldPrimary) },
            placeholder = { Text("Search name, phone or email", color = TextMuted) },
            singleLine = true,
            colors = ufhTextFieldColors(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("admin_member_search")
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("ALL", "ACTIVE", "PENDING", "EXPIRING", "EXPIRED")) { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = Color(0xFF141108)
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        when (membersState) {
            is UiState.Loading -> LoadingStateView("Loading members...")
            is UiState.Error -> ErrorStateBanner(membersState.message)
            is UiState.Success -> {
                val filtered = remember(membersState.data, query, filter) {
                    membersState.data.filter { m ->
                        val matchesQuery = query.isBlank() ||
                            m.fullName.contains(query, ignoreCase = true) ||
                            m.phone.contains(query, ignoreCase = true) ||
                            m.email.contains(query, ignoreCase = true)
                        val eff = GymUtils.effectiveMembershipStatus(m)
                        val exp = GymUtils.computeExpiryInfo(m)
                        val matchesFilter = when (filter) {
                            "ACTIVE" -> eff == "ACTIVE"
                            "PENDING" -> eff == "PENDING"
                            "EXPIRED" -> eff == "EXPIRED"
                            "EXPIRING" -> exp.severity == ExpirySeverity.EXPIRING_SOON
                            else -> true
                        }
                        matchesQuery && matchesFilter
                    }
                }
                if (filtered.isEmpty()) {
                    EmptyStateView(
                        title = "No matching members",
                        subtitle = "Add your first member or adjust search filters.",
                        icon = Icons.Rounded.Groups,
                        actionText = "Add Member",
                        onAction = onAdd
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(filtered, key = { it.id }) { m ->
                            val effStatus = GymUtils.effectiveMembershipStatus(m)
                            val exp = GymUtils.computeExpiryInfo(m)
                            LuxuryCard(highlightGold = exp.severity == ExpirySeverity.EXPIRING_SOON) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${m.phone} • ${m.email}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    StatusBadge(text = effStatus)
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = GoldBorderSubtle.copy(alpha = 0.5f))
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Plan", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        Text(m.planName.ifBlank { "Unassigned" }, style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                                        Text(exp.label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Paid / Pending", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        Text(
                                            "${GymUtils.formatInr(m.totalFeesPaidInr)} / ${GymUtils.formatInr(m.pendingFeeInr)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (m.pendingFeeInr > 0) WarningAmber else SuccessEmerald
                                        )
                                        Text(
                                            "BMI ${GymUtils.computeBmi(m.weightKg, m.heightCm)} • ${m.fitnessGoal}",
                                            style = MaterialTheme.typography.labelSmall, color = TextSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { onPay(m) }) {
                                        Text("Pay ₹", color = GoldChampagne)
                                    }
                                    TextButton(onClick = { onLogProgress(m) }) {
                                        Text("Log Wt", color = TextSecondary)
                                    }
                                    IconButton(onClick = { onEdit(m) }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit ${m.fullName}", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { onDelete(m) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${m.fullName}", tint = ErrorCrimson)
                                    }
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
private fun AdminFinanceTab(
    modifier: Modifier,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    paymentsState: UiState<List<PaymentRecord>>,
    plansState: UiState<List<MembershipPlan>>,
    onAddPayment: () -> Unit,
    onDeletePayment: (PaymentRecord) -> Unit,
    onSeedPlans: () -> Unit,
    onEditPlan: (MembershipPlan) -> Unit,
    onDeletePlan: (MembershipPlan) -> Unit,
    onAddPlan: () -> Unit
) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        SegmentedGoldTabs(
            options = listOf("Payments (INR)", "Plans (1-12m)"),
            selectedIndex = subTab,
            onSelect = onSubTabChange
        )
        Spacer(Modifier.height(12.dp))

        if (subTab == 0) {
            when (paymentsState) {
                is UiState.Loading -> LoadingStateView("Loading INR payments...")
                is UiState.Error -> ErrorStateBanner(paymentsState.message)
                is UiState.Success -> {
                    val paidSum = paymentsState.data.filter { it.status == "PAID" || it.status == "PARTIAL" }.sumOf { it.amountInr }
                    if (paymentsState.data.isEmpty()) {
                        EmptyStateView(
                            title = "No payment records yet",
                            subtitle = "Record member fees in INR via UPI, Cash, Card, or Bank Transfer.",
                            icon = Icons.Rounded.CurrencyRupee,
                            actionText = "Record First Payment",
                            onAction = onAddPayment
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 96.dp)
                        ) {
                            item {
                                LuxuryCard(highlightGold = true) {
                                    Text("Total Collected", style = MaterialTheme.typography.labelMedium, color = GoldChampagne)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        GymUtils.formatInr(paidSum),
                                        fontFamily = OswaldFontFamily,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        "${paymentsState.data.size} recorded transactions",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            items(paymentsState.data, key = { it.id }) { p ->
                                LuxuryCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(p.memberName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            Text(
                                                "${p.planName} • ${p.paymentMethod} • ${GymUtils.formatDisplayDate(p.paidDateEpochMs)}",
                                                style = MaterialTheme.typography.bodySmall, color = TextSecondary
                                            )
                                            if (p.referenceNo.isNotBlank()) {
                                                Text("Ref: ${p.referenceNo}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                GymUtils.formatInr(p.amountInr),
                                                fontFamily = OswaldFontFamily,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldChampagne
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            StatusBadge(text = p.status)
                                        }
                                        IconButton(onClick = { onDeletePayment(p) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete payment", tint = ErrorCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            when (plansState) {
                is UiState.Loading -> LoadingStateView("Loading membership plans...")
                is UiState.Error -> ErrorStateBanner(plansState.message)
                is UiState.Success -> {
                    if (plansState.data.isEmpty()) {
                        EmptyStateView(
                            title = "No membership plans configured",
                            subtitle = "Create custom plans or initialize standard 1, 3, 6 & 12 month INR plans in one tap.",
                            icon = Icons.Rounded.CalendarMonth,
                            actionText = "Create 1/3/6/12m Plans",
                            onAction = onSeedPlans
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 96.dp)
                        ) {
                            items(plansState.data, key = { it.id }) { plan ->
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
                                            Text(
                                                "${plan.durationMonths} Month${if (plan.durationMonths > 1) "s" else ""} • ${if (plan.active) "Active" else "Hidden"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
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
                                        Spacer(Modifier.height(10.dp))
                                        plan.features.forEach { feat ->
                                            Text("• $feat", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = { onEditPlan(plan) }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit ${plan.name}", tint = GoldPrimary)
                                        }
                                        IconButton(onClick = { onDeletePlan(plan) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${plan.name}", tint = ErrorCrimson)
                                        }
                                    }
                                }
                            }
                            item {
                                GoldOutlinedButton(
                                    text = "Add Another Plan",
                                    icon = Icons.Rounded.Add,
                                    onClick = onAddPlan,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAttendanceTab(
    modifier: Modifier,
    membersState: UiState<List<MemberProfile>>,
    attendanceState: UiState<List<AttendanceRecord>>,
    onMarkAttendance: (MemberProfile, String, String) -> Unit
) {
    var selectedDate by remember { mutableStateOf(GymUtils.formatDateKey()) }
    val records = (attendanceState as? UiState.Success)?.data ?: emptyList()
    val byMember = remember(records, selectedDate) {
        records.filter { it.dateKey == selectedDate }.associateBy { it.memberId }
    }

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        LuxuryCard(highlightGold = true, padding = 10.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedDate = GymUtils.shiftDateKey(selectedDate, -1) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous day", tint = GoldChampagne)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Attendance Date", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                    Text(selectedDate, fontFamily = OswaldFontFamily, fontSize = 20.sp, color = TextPrimary)
                }
                IconButton(onClick = { selectedDate = GymUtils.shiftDateKey(selectedDate, 1) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next day", tint = GoldChampagne)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val present = byMember.values.count { it.status == "PRESENT" }
            val late = byMember.values.count { it.status == "LATE" }
            val absent = byMember.values.count { it.status == "ABSENT" }
            KpiTile("Present", present.toString(), Icons.Rounded.CheckCircle, accent = SuccessEmerald, modifier = Modifier.weight(1f))
            KpiTile("Late", late.toString(), Icons.Rounded.WarningAmber, accent = WarningAmber, modifier = Modifier.weight(1f))
            KpiTile("Absent", absent.toString(), Icons.Rounded.DeleteOutline, accent = ErrorCrimson, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))

        when (membersState) {
            is UiState.Loading -> LoadingStateView("Loading attendance roster...")
            is UiState.Error -> ErrorStateBanner(membersState.message)
            is UiState.Success -> {
                if (membersState.data.isEmpty()) {
                    EmptyStateView(
                        title = "No members enrolled",
                        subtitle = "Once members are added or registered, mark their daily attendance here.",
                        icon = Icons.Rounded.VerifiedUser
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 28.dp)
                    ) {
                        items(membersState.data, key = { it.id }) { m ->
                            val currentStatus = byMember[m.id]?.status
                            LuxuryCard(padding = 14.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(m.planName.ifBlank { m.membershipStatus }, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    if (currentStatus != null) StatusBadge(text = currentStatus)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("PRESENT", "LATE", "ABSENT").forEach { st ->
                                        val selected = currentStatus == st
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onMarkAttendance(m, selectedDate, st) },
                                            color = if (selected) GoldPrimary else SlateSurface,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, if (selected) GoldPrimary else GoldBorderSubtle)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = st,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                                    color = if (selected) Color(0xFF141108) else TextSecondary
                                                )
                                            }
                                        }
                                    }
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
private fun AdminProgramsTab(
    modifier: Modifier,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    workoutsState: UiState<List<WorkoutPlan>>,
    dietsState: UiState<List<DietPlan>>,
    progressState: UiState<List<ProgressLog>>,
    onEditWorkout: (WorkoutPlan) -> Unit,
    onDeleteWorkout: (WorkoutPlan) -> Unit,
    onAddWorkout: () -> Unit,
    onEditDiet: (DietPlan) -> Unit,
    onDeleteDiet: (DietPlan) -> Unit,
    onAddDiet: () -> Unit,
    onAddProgress: () -> Unit,
    onDeleteProgress: (ProgressLog) -> Unit
) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        SegmentedGoldTabs(
            options = listOf("Workouts", "Diets", "Progress"),
            selectedIndex = subTab,
            onSelect = onSubTabChange
        )
        Spacer(Modifier.height(12.dp))

        when (subTab) {
            0 -> when (workoutsState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> ErrorStateBanner(workoutsState.message)
                is UiState.Success -> if (workoutsState.data.isEmpty()) {
                    EmptyStateView(
                        title = "No workout plans yet",
                        subtitle = "Assign tailored strength or fat-loss routines to individual members or all members.",
                        icon = Icons.Rounded.FitnessCenter,
                        actionText = "Create Workout",
                        onAction = onAddWorkout
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(workoutsState.data, key = { it.id }) { wk ->
                            LuxuryCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(wk.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${wk.focusArea} • ${wk.scheduleDays}", style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                                    }
                                    StatusBadge(text = if (wk.ownerUid == "ALL") "ALL" else wk.difficulty)
                                }
                                if (wk.memberName.isNotBlank()) {
                                    Text("Assigned to: ${wk.memberName}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Spacer(Modifier.height(8.dp))
                                wk.exercises.forEach { ex ->
                                    Text("• $ex", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { onEditWorkout(wk) }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit workout", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { onDeleteWorkout(wk) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete workout", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> when (dietsState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> ErrorStateBanner(dietsState.message)
                is UiState.Success -> if (dietsState.data.isEmpty()) {
                    EmptyStateView(
                        title = "No diet plans yet",
                        subtitle = "Create macro-balanced nutrition blueprints for fat loss or muscle gain.",
                        icon = Icons.Rounded.Restaurant,
                        actionText = "Create Diet Plan",
                        onAction = onAddDiet
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(dietsState.data, key = { it.id }) { dt ->
                            LuxuryCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dt.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${dt.goal} • ${dt.caloriesTarget} kcal/day", style = MaterialTheme.typography.bodySmall, color = GoldChampagne)
                                    }
                                    StatusBadge(text = if (dt.ownerUid == "ALL") "ALL" else "CUSTOM")
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Protein ${dt.proteinGrams}g • Carbs ${dt.carbsGrams}g • Fat ${dt.fatGrams}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessEmerald
                                )
                                if (dt.memberName.isNotBlank()) {
                                    Text("Assigned to: ${dt.memberName}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Spacer(Modifier.height(8.dp))
                                dt.meals.forEach { meal ->
                                    Text("• $meal", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { onEditDiet(dt) }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit diet", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { onDeleteDiet(dt) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete diet", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> when (progressState) {
                is UiState.Loading -> LoadingStateView()
                is UiState.Error -> ErrorStateBanner(progressState.message)
                is UiState.Success -> if (progressState.data.isEmpty()) {
                    EmptyStateView(
                        title = "No progress logs yet",
                        subtitle = "Record weigh-ins and body measurements to monitor member transformations.",
                        icon = Icons.Rounded.ShowChart,
                        actionText = "Log Progress",
                        onAction = onAddProgress
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(progressState.data, key = { it.id }) { log ->
                            LuxuryCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(log.memberName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(log.dateKey, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                    Text(
                                        "${log.weightKg} kg",
                                        fontFamily = OswaldFontFamily,
                                        fontSize = 22.sp,
                                        color = GoldChampagne,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { onDeleteProgress(log) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete log", tint = ErrorCrimson)
                                    }
                                }
                                val metrics = listOfNotNull(
                                    log.bodyFatPct?.let { "BF $it%" },
                                    log.chestCm?.let { "Chest ${it}cm" },
                                    log.waistCm?.let { "Waist ${it}cm" },
                                    log.bicepCm?.let { "Bicep ${it}cm" }
                                )
                                if (metrics.isNotEmpty()) {
                                    Text(metrics.joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                if (log.notes.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(log.notes, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
