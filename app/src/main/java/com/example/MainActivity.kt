package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutWithCleanup
import com.example.data.JccConstants
import com.example.data.JccRepository
import com.example.ui.AppDestination
import com.example.ui.AppEvent
import com.example.ui.BackendTab
import com.example.ui.JccViewModel
import com.example.ui.screens.BackendDirectoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.VisitorRegistrationScreen
import com.example.ui.screens.YouthRegistrationScreen
import com.example.ui.theme.JccYouthTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavItem(
    val destination: AppDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_ITEMS = listOf(
    NavItem(AppDestination.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItem(AppDestination.YOUTH_REG, R.string.nav_youth, Icons.Rounded.HowToReg, Icons.Outlined.HowToReg, "nav_youth"),
    NavItem(AppDestination.VISITOR_REG, R.string.nav_visitor, Icons.Rounded.PersonAdd, Icons.Outlined.PersonAdd, "nav_visitor"),
    NavItem(AppDestination.BACKEND, R.string.nav_backend, Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_backend"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JccYouthTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        val isAdmin = user.isEmailVerified &&
            user.email?.equals(JccConstants.ADMIN_EMAIL, ignoreCase = true) == true
        val displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Friend"
        val email = user.email.orEmpty()

        key(uid) {
            val viewModel: JccViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        JccViewModel(
                            repository = JccRepository(db),
                            currentUserId = uid,
                            isAdmin = isAdmin,
                            userDisplayName = displayName,
                            userEmail = email,
                        )
                    }
                },
            )
            JccYouthAppShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun JccYouthAppShell(viewModel: JccViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    var lastMessageIsError by remember { mutableStateOf(false) }

    val youthState by viewModel.youthMembersState.collectAsStateWithLifecycle()
    val visitorsState by viewModel.visitorsState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val backendTab by viewModel.backendTab.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            if (event is AppEvent.ShowMessage) {
                lastMessageIsError = event.isError
                snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    val performSignOut: () -> Unit = {
        signOutWithCleanup(credentialManager = credentialManager, scope = scope)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (lastMessageIsError) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primary,
                        contentColor = if (lastMessageIsError) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onPrimary,
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NAV_ITEMS.forEach { item ->
                            val selected = destination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { destination = item.destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = destination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { destination = item.destination },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = destination,
                    label = "screen_transition",
                    modifier = Modifier.weight(1f),
                ) { current ->
                    when (current) {
                        AppDestination.HOME -> HomeScreen(
                            userDisplayName = viewModel.userDisplayName,
                            isAdmin = viewModel.isAdmin,
                            youthState = youthState,
                            visitorsState = visitorsState,
                            onNavigate = { destination = it },
                            onOpenBackendTab = { tab ->
                                viewModel.setBackendTab(tab)
                                destination = AppDestination.BACKEND
                            },
                            onSignOut = performSignOut,
                        )
                        AppDestination.YOUTH_REG -> YouthRegistrationScreen(
                            isSubmitting = isSubmitting,
                            events = viewModel.events,
                            onSubmit = { name, email, phone, age, ministry, notes ->
                                viewModel.registerYouth(name, email, phone, age, ministry, notes)
                            },
                            onViewInBackend = {
                                viewModel.setBackendTab(BackendTab.YOUTH)
                                destination = AppDestination.BACKEND
                            },
                            onBackHome = { destination = AppDestination.HOME },
                        )
                        AppDestination.VISITOR_REG -> VisitorRegistrationScreen(
                            isSubmitting = isSubmitting,
                            events = viewModel.events,
                            onSubmit = { name, email, phone, invitedBy, note, firstTime ->
                                viewModel.registerVisitor(name, email, phone, invitedBy, note, firstTime)
                            },
                            onViewInBackend = {
                                viewModel.setBackendTab(BackendTab.VISITORS)
                                destination = AppDestination.BACKEND
                            },
                            onBackHome = { destination = AppDestination.HOME },
                        )
                        AppDestination.BACKEND -> BackendDirectoryScreen(
                            isAdmin = viewModel.isAdmin,
                            isSubmitting = isSubmitting,
                            activeTab = backendTab,
                            onTabChange = { viewModel.setBackendTab(it) },
                            youthState = youthState,
                            visitorsState = visitorsState,
                            onUpdateYouth = { id, name, email, phone, age, ministry, notes, status, onDone ->
                                viewModel.updateYouthMember(id, name, email, phone, age, ministry, notes, status, onDone)
                            },
                            onDeleteYouth = { id, onDone ->
                                viewModel.deleteYouthMember(id, onDone)
                            },
                            onUpdateVisitor = { id, name, email, phone, invitedBy, note, firstTime, status, onDone ->
                                viewModel.updateVisitor(id, name, email, phone, invitedBy, note, firstTime, status, onDone)
                            },
                            onDeleteVisitor = { id, onDone ->
                                viewModel.deleteVisitor(id, onDone)
                            },
                            onNavigateYouthReg = { destination = AppDestination.YOUTH_REG },
                            onNavigateVisitorReg = { destination = AppDestination.VISITOR_REG },
                            onSignOut = performSignOut,
                            onBackHome = { destination = AppDestination.HOME },
                        )
                    }
                }
            }
        }
    }
}
