package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CctvRepository
import com.example.data.UiState
import com.example.data.attemptAutoSignIn
import com.example.data.configureAppCheck
import com.example.presentation.navigation.AppRoutes
import com.example.presentation.navigation.FloatingCapsuleBar
import com.example.presentation.navigation.MainTab
import com.example.presentation.screens.AccountScreen
import com.example.presentation.screens.AiAssistantScreen
import com.example.presentation.screens.CatalogScreen
import com.example.presentation.screens.DashboardScreen
import com.example.presentation.screens.FloorPlanScreen
import com.example.presentation.screens.NewProjectBottomSheet
import com.example.presentation.screens.NotificationsScreen
import com.example.presentation.screens.OnboardingAuthScreen
import com.example.presentation.screens.ProjectDetailScreen
import com.example.presentation.screens.ProjectsScreen
import com.example.presentation.screens.RabResultScreen
import com.example.presentation.screens.ReportsScreen
import com.example.presentation.screens.SettingsScreen
import com.example.presentation.screens.SmartCalculatorScreen
import com.example.presentation.screens.SplashScreen
import com.example.presentation.screens.TechniciansScreen
import com.example.presentation.viewmodel.AiViewModel
import com.example.presentation.viewmodel.MainViewModel
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.RabCctvSmartTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge display
        enableEdgeToEdge()

        // STEP 3: Render Compose UI
        setContent {
            RabCctvSmartTheme {
                RabCctvRootApp()
            }
        }
    }
}

@Composable
private fun RabCctvRootApp() {
    val context = LocalContext.current
    val credentialManager = remember { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = this
        )
        delay(1300L)
        showSplash = false
    }

    when {
        showSplash -> SplashScreen()
        currentUser == null -> OnboardingAuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
        else -> {
            val uid = currentUser!!.uid
            key(uid) {
                AuthenticatedAppShell(currentUserId = uid)
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(currentUserId: String) {
    val context = LocalContext.current
    val mainViewModel: MainViewModel = viewModel(
        key = "main_$currentUserId",
        factory = viewModelFactory {
            initializer { MainViewModel(CctvRepository(context)) }
        }
    )
    val aiViewModel: AiViewModel = viewModel(key = "ai_$currentUserId")

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val projectsState by mainViewModel.projectsState.collectAsStateWithLifecycle()
    val catalogState by mainViewModel.catalogState.collectAsStateWithLifecycle()
    val techniciansState by mainViewModel.techniciansState.collectAsStateWithLifecycle()
    val notificationsState by mainViewModel.notificationsState.collectAsStateWithLifecycle()
    val selectedProjectId by mainViewModel.selectedProjectId.collectAsStateWithLifecycle()
    val toastMessage by mainViewModel.toastMessage.collectAsStateWithLifecycle()

    var showNewProjectSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearToast()
        }
    }

    val mainTabRoutes = remember { MainTab.entries.map { it.route }.toSet() }
    val showFloatingBar = currentRoute in mainTabRoutes

    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val activeProject = projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()

    Scaffold(
        containerColor = BackgroundIce,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = if (showFloatingBar) 88.dp else 12.dp)
            )
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = AppRoutes.HOME,
                enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(240)) { it / 10 } },
                exitTransition = { fadeOut(tween(180)) },
                popEnterTransition = { fadeIn(tween(200)) },
                popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 10 } },
                modifier = Modifier.fillMaxSize()
            ) {
                composable(AppRoutes.HOME) {
                    DashboardScreen(
                        profileState = profileState,
                        projectsState = projectsState,
                        notificationsState = notificationsState,
                        onOpenNewProject = { showNewProjectSheet = true },
                        onOpenCalculator = { navController.navigate(AppRoutes.CALCULATE) { launchSingleTop = true } },
                        onOpenFloorPlan = { navController.navigate(AppRoutes.FLOOR_PLAN) },
                        onOpenCatalog = { navController.navigate(AppRoutes.CATALOG) },
                        onOpenRab = { navController.navigate(AppRoutes.RAB) { launchSingleTop = true } },
                        onOpenTechnicians = { navController.navigate(AppRoutes.TECHNICIANS) },
                        onOpenReports = { navController.navigate(AppRoutes.REPORTS) },
                        onOpenAiAssistant = { navController.navigate(AppRoutes.AI_ASSISTANT) },
                        onOpenNotifications = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                        onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                        onSelectProject = { id ->
                            mainViewModel.selectProject(id)
                            navController.navigate(AppRoutes.projectDetail(id))
                        }
                    )
                }

                composable(AppRoutes.PROJECTS) {
                    ProjectsScreen(
                        projectsState = projectsState,
                        onOpenNewProject = { showNewProjectSheet = true },
                        onSelectProject = { id ->
                            mainViewModel.selectProject(id)
                            navController.navigate(AppRoutes.projectDetail(id))
                        }
                    )
                }

                composable(AppRoutes.CALCULATE) {
                    SmartCalculatorScreen(
                        onOpenAiAssistant = { navController.navigate(AppRoutes.AI_ASSISTANT) },
                        onCreateProjectFromCalc = { showNewProjectSheet = true }
                    )
                }

                composable(AppRoutes.RAB) {
                    RabResultScreen(
                        projectsState = projectsState,
                        selectedProjectId = selectedProjectId,
                        profileState = profileState,
                        onSelectProject = { mainViewModel.selectProject(it) },
                        onOpenNewProject = { showNewProjectSheet = true },
                        onNotify = { mainViewModel.showMessage(it) }
                    )
                }

                composable(AppRoutes.ACCOUNT) {
                    AccountScreen(
                        profileState = profileState,
                        onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                        onOpenCatalog = { navController.navigate(AppRoutes.CATALOG) },
                        onOpenTechnicians = { navController.navigate(AppRoutes.TECHNICIANS) },
                        onOpenReports = { navController.navigate(AppRoutes.REPORTS) },
                        onSignedOut = { /* AuthStateListener resets root screen cleanly */ }
                    )
                }

                composable(
                    route = AppRoutes.PROJECT_DETAIL,
                    arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                ) { entry ->
                    val projectId = entry.arguments?.getString("projectId")
                    val proj = projects.firstOrNull { it.id == projectId }
                    ProjectDetailScreen(
                        project = proj,
                        onBack = { navController.popBackStack() },
                        onOpenFloorPlan = {
                            if (proj != null) mainViewModel.selectProject(proj.id)
                            navController.navigate(AppRoutes.FLOOR_PLAN)
                        },
                        onOpenRab = {
                            if (proj != null) mainViewModel.selectProject(proj.id)
                            navController.navigate(AppRoutes.RAB)
                        },
                        onOpenAi = { navController.navigate(AppRoutes.AI_ASSISTANT) },
                        onChangeStatus = { st -> if (proj != null) mainViewModel.updateProjectStatus(proj, st) },
                        onDelete = {
                            if (proj != null) mainViewModel.deleteProject(proj.id)
                            navController.popBackStack()
                        }
                    )
                }

                composable(AppRoutes.FLOOR_PLAN) {
                    FloorPlanScreen(
                        project = activeProject,
                        aiViewModel = aiViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                        onSaveFloorPlan = { markers, coverage ->
                            if (activeProject != null) {
                                mainViewModel.updateProjectFloorPlan(activeProject, markers, coverage)
                            } else {
                                showNewProjectSheet = true
                            }
                        }
                    )
                }

                composable(AppRoutes.CATALOG) {
                    CatalogScreen(
                        customCatalogState = catalogState,
                        onBack = { navController.popBackStack() },
                        onAddItem = { n, b, c, s, u, p -> mainViewModel.addCatalogItem(n, b, c, s, u, p) },
                        onDeleteItem = { mainViewModel.deleteCatalogItem(it) }
                    )
                }

                composable(AppRoutes.AI_ASSISTANT) {
                    AiAssistantScreen(
                        aiViewModel = aiViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.TECHNICIANS) {
                    TechniciansScreen(
                        techniciansState = techniciansState,
                        onBack = { navController.popBackStack() },
                        onAddTechnician = { n, r, p, pt, wm, st ->
                            mainViewModel.addTechnician(n, r, p, pt, wm, st)
                        },
                        onDeleteTechnician = { mainViewModel.deleteTechnician(it) }
                    )
                }

                composable(AppRoutes.REPORTS) {
                    ReportsScreen(
                        projectsState = projectsState,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notificationsState = notificationsState,
                        onBack = { navController.popBackStack() },
                        onMarkRead = { mainViewModel.markNotificationRead(it) }
                    )
                }

                composable(AppRoutes.SETTINGS) {
                    SettingsScreen(
                        profileState = profileState,
                        onBack = { navController.popBackStack() },
                        onSaveProfile = { d, c, p, e, a, m ->
                            mainViewModel.saveProfile(d, c, p, e, a, m)
                        }
                    )
                }
            }

            // Signature Floating Capsule Navigation overlaid on top of scrollable content
            if (showFloatingBar) {
                FloatingCapsuleBar(
                    currentRoute = currentRoute,
                    onSelectTab = { tab ->
                        if (currentRoute != tab.route) {
                            navController.navigate(tab.route) {
                                popUpTo(AppRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    if (showNewProjectSheet) {
        NewProjectBottomSheet(
            onDismiss = { showNewProjectSheet = false },
            onCreate = { title, client, phone, loc, type, brand, cams, cable, hdd, notes ->
                showNewProjectSheet = false
                mainViewModel.createProject(
                    title = title,
                    clientName = client,
                    clientPhone = phone,
                    location = loc,
                    buildingType = type,
                    brand = brand,
                    cameraCount = cams,
                    cableMeters = cable,
                    hddTb = hdd,
                    notes = notes
                ) { newId ->
                    navController.navigate(AppRoutes.projectDetail(newId))
                }
            }
        )
    }
}
