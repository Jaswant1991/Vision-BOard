package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthLandingScreen
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.core.FormatUtils
import com.example.core.configureAppCheck
import com.example.data.AiCoachRepository
import com.example.data.VisionRepository
import com.example.model.UiState
import com.example.ui.components.YearPickerDialog
import com.example.ui.screens.*
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.Vision2027Theme
import com.example.viewmodel.VisionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

private data class NavEntry(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val icon: ImageVector
)

private val ALL_MODULES = listOf(
    NavEntry("dashboard", "Dashboard", "डैशबोर्ड", Icons.Default.Dashboard),
    NavEntry("vision_board", "My Vision Board", "विज़न बोर्ड", Icons.Default.AutoAwesomeMosaic),
    NavEntry("manifesto", "Personal Manifesto", "मेनिफेस्टो", Icons.Default.Description),
    NavEntry("goals", "My SMART Goals", "SMART लक्ष्य", Icons.Default.Flag),
    NavEntry("actions", "Action Planner", "एक्शन प्लानर", Icons.Default.Checklist),
    NavEntry("habits", "Habit Tracker", "आदत ट्रैकर", Icons.Default.LocalFireDepartment),
    NavEntry("routine", "Daily Routine", "दैनिक रूटीन", Icons.Default.WbSunny),
    NavEntry("finance", "Financial Freedom", "फाइनेंस (₹)", Icons.Default.AccountBalanceWallet),
    NavEntry("affirmations", "Affirmations", "Affirmations", Icons.Default.Spa),
    NavEntry("journal", "Gratitude Journal", "आभार डायरी", Icons.Default.Favorite),
    NavEntry("wheel", "Wheel of Life", "व्हील ऑफ लाइफ", Icons.Default.DonutLarge),
    NavEntry("reviews", "Monthly Review", "मासिक समीक्षा", Icons.Default.Assessment),
    NavEntry("learning", "Learning Center", "लर्निंग सेंटर", Icons.Default.MenuBook),
    NavEntry("templates", "Printable A4", "प्रिंटेबल PDF", Icons.Default.PictureAsPdf),
    NavEntry("ai_coach", "AI Life Coach", "AI कोच", Icons.Default.SmartToy),
    NavEntry("settings", "Settings", "सेटिंग्स", Icons.Default.Settings)
)

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth -> trySend(auth.currentUser) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE any UI, ViewModel, or Firebase call
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val systemDark = isSystemInDarkTheme()
    var unauthDarkOverride by remember { mutableStateOf<Boolean?>(null) }
    var preAuthYear by remember { mutableIntStateOf(FormatUtils.currentYear()) }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        Vision2027Theme(darkTheme = unauthDarkOverride ?: systemDark) {
            AuthLandingScreen(
                selectedYear = preAuthYear,
                onYearChange = { yr -> preAuthYear = yr.coerceIn(2020, 2050) },
                isDarkTheme = unauthDarkOverride ?: systemDark,
                onToggleTheme = {
                    unauthDarkOverride = !(unauthDarkOverride ?: systemDark)
                },
                onAuthSuccess = {}
            )
        }
    } else {
        key(user.uid) {
            val viewModel: VisionViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        VisionViewModel(
                            repository = VisionRepository(db, auth),
                            aiRepository = AiCoachRepository(),
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "Dreamer",
                            initialYear = preAuthYear
                        )
                    }
                }
            )
            val userDarkPref by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            Vision2027Theme(darkTheme = userDarkPref ?: systemDark) {
                VisionAppShell(
                    user = user,
                    viewModel = viewModel,
                    systemDark = systemDark,
                    onSignOut = {
                        signOut(credentialManager, scope)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VisionAppShell(
    user: FirebaseUser,
    viewModel: VisionViewModel,
    systemDark: Boolean,
    onSignOut: () -> Unit
) {
    var currentRoute by remember { mutableStateOf("dashboard") }
    var showYearDialog by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val activeYear by viewModel.activeYear.collectAsStateWithLifecycle()
    val isHindi by viewModel.isHindi.collectAsStateWithLifecycle()
    val kpis by viewModel.kpis.collectAsStateWithLifecycle()
    val dreams by viewModel.dreams.collectAsStateWithLifecycle()
    val manifesto by viewModel.manifesto.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val actions by viewModel.actions.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val financeProfile by viewModel.financeProfile.collectAsStateWithLifecycle()
    val financeTransactions by viewModel.financeTransactions.collectAsStateWithLifecycle()
    val affirmations by viewModel.affirmations.collectAsStateWithLifecycle()
    val journals by viewModel.journals.collectAsStateWithLifecycle()
    val wheelSnapshots by viewModel.wheelSnapshots.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val coachStreamingText by viewModel.coachStreamingText.collectAsStateWithLifecycle()
    val coachLoading by viewModel.coachLoading.collectAsStateWithLifecycle()
    val coachError by viewModel.coachError.collectAsStateWithLifecycle()
    val aiManifestoLoading by viewModel.aiManifestoLoading.collectAsStateWithLifecycle()
    val aiGoalLoading by viewModel.aiGoalLoading.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.fullName?.ifBlank { null }
        ?: user.displayName?.ifBlank { null }
        ?: user.email?.substringBefore("@")
        ?: "Dreamer"

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (currentRoute != "dashboard") {
        BackHandler { currentRoute = "dashboard" }
    }

    val bottomRoutes = listOf("dashboard", "vision_board", "goals", "habits", "finance")
    val activeEntry = ALL_MODULES.firstOrNull { it.route == currentRoute } ?: ALL_MODULES.first()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.widthIn(max = 300.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        "VISION BOARD $activeYear",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    Text(
                        displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                    AssistChip(
                        onClick = {
                            scope.launch { drawerState.close() }
                            showYearDialog = true
                        },
                        label = {
                            Text(if (isHindi) "वर्ष बदलें: $activeYear ✎" else "Active Year: $activeYear ✎")
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    ALL_MODULES.forEach { item ->
                        NavigationDrawerItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(if (isHindi) item.labelHi else item.labelEn) },
                            selected = currentRoute == item.route,
                            onClick = {
                                currentRoute = item.route
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.testTag("drawer_${item.route}")
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    NavigationDrawerItem(
                        icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                        label = { Text(if (isHindi) "लॉगआउट" else "Logout") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onSignOut()
                        },
                        modifier = Modifier.testTag("drawer_logout")
                    )
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 700.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                    ) {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open menu")
                        }
                        bottomRoutes.forEach { route ->
                            val item = ALL_MODULES.first { it.route == route }
                            NavigationRailItem(
                                selected = currentRoute == route,
                                onClick = { currentRoute = route },
                                icon = { Icon(item.icon, contentDescription = item.labelEn) },
                                label = { Text(if (isHindi) item.labelHi else item.labelEn, maxLines = 1) }
                            )
                        }
                        NavigationRailItem(
                            selected = currentRoute == "ai_coach",
                            onClick = { currentRoute = "ai_coach" },
                            icon = { Icon(Icons.Default.SmartToy, contentDescription = "AI Coach") },
                            label = { Text("AI Coach") }
                        )
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    if (isHindi) activeEntry.labelHi else activeEntry.labelEn,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("nav_drawer_button")
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "Open navigation menu")
                                }
                            },
                            actions = {
                                AssistChip(
                                    onClick = { showYearDialog = true },
                                    label = { Text("$activeYear ✎") },
                                    modifier = Modifier.testTag("topbar_year_button")
                                )
                                Spacer(Modifier.width(4.dp))
                                FilterChip(
                                    selected = isHindi,
                                    onClick = { viewModel.toggleLanguage() },
                                    label = { Text(if (isHindi) "हिं" else "EN") },
                                    modifier = Modifier.testTag("topbar_lang_toggle")
                                )
                                IconButton(
                                    onClick = { viewModel.toggleDarkMode(systemDark) },
                                    modifier = Modifier.testTag("topbar_theme_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (profile?.darkTheme ?: systemDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle theme"
                                    )
                                }
                            }
                        )
                    },
                    floatingActionButton = {
                        if (currentRoute != "ai_coach") {
                            FloatingActionButton(
                                onClick = { currentRoute = "ai_coach" },
                                containerColor = LuxuryGold,
                                contentColor = DeepNavy,
                                modifier = Modifier.testTag("fab_ai_coach")
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = "Open My Dream Life AI Coach")
                            }
                        }
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            NavigationBar {
                                bottomRoutes.forEach { route ->
                                    val item = ALL_MODULES.first { it.route == route }
                                    NavigationBarItem(
                                        selected = currentRoute == route,
                                        onClick = { currentRoute = route },
                                        icon = { Icon(item.icon, contentDescription = item.labelEn) },
                                        label = {
                                            Text(
                                                text = when (route) {
                                                    "vision_board" -> "Board"
                                                    "finance" -> "Finance"
                                                    "habits" -> "Habits"
                                                    "goals" -> "Goals"
                                                    else -> "Home"
                                                },
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("bottom_nav_$route")
                                    )
                                }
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
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        ) {
                            when (currentRoute) {
                                "dashboard" -> DashboardScreen(
                                    userName = displayName,
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    kpis = kpis,
                                    dreams = dreams,
                                    goals = goals,
                                    habits = habits,
                                    reviews = reviews,
                                    onNavigateRoute = { currentRoute = it },
                                    onOpenAiCoach = { currentRoute = "ai_coach" },
                                    onEditYear = { showYearDialog = true }
                                )
                                "vision_board" -> VisionBoardScreen(
                                    userName = displayName,
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    dreams = dreams,
                                    onSaveDream = viewModel::saveDream,
                                    onSetCenterDream = viewModel::setCenterDream,
                                    onMoveOrder = viewModel::moveDreamOrder,
                                    onDeleteDream = viewModel::deleteDream,
                                    onEditYear = { showYearDialog = true },
                                    onShowMessage = viewModel::showToast
                                )
                                "manifesto" -> ManifestoScreen(
                                    userName = displayName,
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    manifesto = manifesto,
                                    aiLoading = aiManifestoLoading,
                                    onSaveManifesto = viewModel::saveManifesto,
                                    onGenerateAiManifesto = viewModel::generateAiManifesto,
                                    onShowMessage = viewModel::showToast
                                )
                                "goals", "actions" -> GoalsAndActionsScreen(
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    initialTab = if (currentRoute == "actions") 1 else 0,
                                    dreams = dreams,
                                    goals = goals,
                                    actions = actions,
                                    aiGoalLoading = aiGoalLoading,
                                    onSaveGoal = viewModel::saveGoal,
                                    onDeleteGoal = viewModel::deleteGoal,
                                    onGenerateAiGoal = viewModel::generateAiSmartGoal,
                                    onSaveAction = viewModel::saveAction,
                                    onToggleAction = viewModel::toggleAction,
                                    onDeleteAction = viewModel::deleteAction
                                )
                                "habits", "routine" -> RoutineAndHabitsScreen(
                                    isHindi = isHindi,
                                    initialTab = if (currentRoute == "routine") 1 else 0,
                                    routines = routines,
                                    habits = habits,
                                    onSaveRoutine = viewModel::saveRoutine,
                                    onToggleHabitDate = viewModel::toggleHabitDate,
                                    onSaveHabit = viewModel::saveHabit,
                                    onDeleteHabit = viewModel::deleteHabit
                                )
                                "finance" -> FinancePlannerScreen(
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    financeProfile = financeProfile,
                                    transactions = financeTransactions,
                                    onSaveFinanceProfile = viewModel::saveFinanceProfile,
                                    onAddTransaction = viewModel::addFinanceTx,
                                    onDeleteTransaction = viewModel::deleteFinanceTx
                                )
                                "affirmations", "journal" -> AffirmationsAndJournalScreen(
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    initialTab = if (currentRoute == "journal") 1 else 0,
                                    affirmations = affirmations,
                                    journals = journals,
                                    onSaveAffirmation = viewModel::saveAffirmation,
                                    onDeleteAffirmation = viewModel::deleteAffirmation,
                                    onSaveJournal = viewModel::saveJournal,
                                    onShowMessage = viewModel::showToast
                                )
                                "wheel", "reviews" -> WheelAndReviewScreen(
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    initialTab = if (currentRoute == "reviews") 1 else 0,
                                    wheelSnapshots = wheelSnapshots,
                                    reviews = reviews,
                                    onSaveWheel = viewModel::saveWheel,
                                    onSaveReview = viewModel::saveReview
                                )
                                "learning" -> LearningCenterScreen(isHindi = isHindi)
                                "templates" -> PrintableTemplatesScreen(
                                    userName = displayName,
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    dreams = dreams,
                                    manifesto = manifesto,
                                    goals = goals,
                                    actions = actions,
                                    habits = habits,
                                    finance = financeProfile,
                                    journals = journals,
                                    wheelSnapshots = wheelSnapshots,
                                    reviews = reviews,
                                    kpis = kpis,
                                    onShowMessage = viewModel::showToast
                                )
                                "ai_coach" -> AiCoachScreen(
                                    isHindi = isHindi,
                                    activeYear = activeYear,
                                    messages = chatMessages,
                                    streamingText = coachStreamingText,
                                    isLoading = coachLoading,
                                    errorMessage = coachError,
                                    onSendMessage = viewModel::sendCoachMessage
                                )
                                "settings" -> SettingsScreen(
                                    userEmail = user.email ?: "",
                                    profile = profile,
                                    activeYear = activeYear,
                                    effectiveDarkTheme = profile?.darkTheme ?: systemDark,
                                    onSavePreferences = viewModel::updatePreferences,
                                    onSignOut = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showYearDialog) {
        YearPickerDialog(
            currentYear = activeYear,
            isHindi = isHindi,
            onDismiss = { showYearDialog = false },
            onSave = { newYear ->
                viewModel.updateActiveYear(newYear)
                showYearDialog = false
            }
        )
    }
}
