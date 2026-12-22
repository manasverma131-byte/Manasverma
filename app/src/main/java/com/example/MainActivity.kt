package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GymRepository
import com.example.data.PortalRole
import com.example.data.UiState
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.ui.admin.AdminScaffold
import com.example.ui.admin.AdminViewModel
import com.example.ui.auth.AdminAccessDeniedScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.LoadingStateView
import com.example.ui.member.MemberRegistrationScreen
import com.example.ui.member.MemberScaffold
import com.example.ui.member.MemberViewModel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.UltimateFitnessTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UltimateFitnessTheme {
                UltimateFitnessApp()
            }
        }
    }
}

@Composable
private fun UltimateFitnessApp() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var selectedPortal by remember { mutableStateOf(PortalRole.MEMBER) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            selectedPortal = selectedPortal,
            onPortalSelected = { selectedPortal = it },
            onAuthSuccess = { }
        )
    } else {
        key(user.uid, selectedPortal) {
            AuthenticatedSessionHost(
                uid = user.uid,
                email = user.email ?: "member@ultimatefitness.in",
                displayName = user.displayName ?: "",
                emailVerified = user.isEmailVerified,
                selectedPortal = selectedPortal,
                onSwitchToMemberPortal = { selectedPortal = PortalRole.MEMBER }
            )
        }
    }
}

@Composable
private fun AuthenticatedSessionHost(
    uid: String,
    email: String,
    displayName: String,
    emailVerified: Boolean,
    selectedPortal: PortalRole,
    onSwitchToMemberPortal: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val repository = remember(context) {
        val db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
        GymRepository(db)
    }

    var isResolvingRole by remember { mutableStateOf(true) }
    var isAuthorizedAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(uid, email, emailVerified) {
        isResolvingRole = true
        val admin = repository.checkIsAdmin(uid, email, emailVerified)
        isAuthorizedAdmin = admin
        repository.ensureUserAccount(isAdmin = admin)
        isResolvingRole = false
    }

    val performSignOut: () -> Unit = {
        signOutUser(credentialManager = credentialManager, scope = scope)
    }

    if (isResolvingRole) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            LoadingStateView("Verifying secure Ultimate Fitness House session...")
        }
        return
    }

    if (selectedPortal == PortalRole.ADMIN) {
        if (!isAuthorizedAdmin) {
            AdminAccessDeniedScreen(
                signedInEmail = email,
                onSwitchToMember = onSwitchToMemberPortal,
                onSignOut = performSignOut
            )
        } else {
            val adminViewModel: AdminViewModel = viewModel(
                key = "admin_$uid",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        AdminViewModel(GymRepository(db))
                    }
                }
            )
            AdminScaffold(
                viewModel = adminViewModel,
                adminEmail = email,
                onSignOut = performSignOut
            )
        }
    } else {
        val memberViewModel: MemberViewModel = viewModel(
            key = "member_$uid",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                    MemberViewModel(GymRepository(db))
                }
            }
        )
        val profileState by memberViewModel.profileState.collectAsStateWithLifecycle()
        val plansState by memberViewModel.plansState.collectAsStateWithLifecycle()
        val isBusy by memberViewModel.isBusy.collectAsStateWithLifecycle()
        val feedback by memberViewModel.feedback.collectAsStateWithLifecycle()

        when (val state = profileState) {
            is UiState.Loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                LoadingStateView("Loading your Ultimate Fitness House profile...")
            }
            is UiState.Error -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                ErrorStateBanner(message = state.message)
            }
            is UiState.Success -> {
                val member = state.data
                if (member == null) {
                    val plans = (plansState as? UiState.Success)?.data ?: emptyList()
                    MemberRegistrationScreen(
                        initialName = displayName,
                        email = email,
                        plans = plans,
                        isBusy = isBusy,
                        errorBanner = feedback?.takeIf { it.isError }?.message,
                        onRegister = { fullName, em, phone, gender, age, height, weight, goal, emergency, plan ->
                            memberViewModel.registerMember(
                                fullName, em, phone, gender, age, height, weight, goal, emergency, plan
                            )
                        },
                        onSignOut = performSignOut
                    )
                } else {
                    MemberScaffold(
                        viewModel = memberViewModel,
                        member = member,
                        onSignOut = performSignOut
                    )
                }
            }
        }
    }
}
