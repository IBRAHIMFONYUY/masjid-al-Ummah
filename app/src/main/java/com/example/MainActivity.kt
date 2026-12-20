package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLanguage
import com.example.data.LocalAppLanguage
import com.example.data.LocalHostActivity
import com.example.data.LoginRolePortal
import com.example.data.MasjidRepository
import com.example.data.NotificationHelper
import com.example.data.PrayerTimesService
import com.example.data.configureAppCheck
import com.example.data.createLocalizedContext
import com.example.data.findActivity
import com.example.data.signOutUser
import com.example.ui.MasjidViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.GeminiAssistantSheet
import com.example.ui.screens.GiveScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ManageScreen
import com.example.ui.screens.PendingAdminScreen
import com.example.ui.screens.ProgramsScreen
import com.example.ui.theme.MasjidUmarTheme
import com.example.data.AppNotification
import com.example.data.AppNotificationType
import com.example.ui.screens.NotificationsSheet
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MasjidTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", R.string.nav_home, Icons.Rounded.Mosque, Icons.Outlined.Mosque, "nav_home_tab"),
    FEED("feed", R.string.nav_feed, Icons.Rounded.DynamicFeed, Icons.Outlined.DynamicFeed, "nav_feed_tab"),
    PROGRAMS("programs", R.string.nav_programs, Icons.Rounded.School, Icons.Outlined.School, "nav_programs_tab"),
    BAITUL_MAL("baitul_mal", R.string.nav_baitul_mal, Icons.Rounded.VolunteerActivism, Icons.Outlined.VolunteerActivism, "nav_baitul_mal_tab"),
    MANAGE("manage", R.string.nav_manage, Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_manage_tab")
}

class MainActivity : ComponentActivity() {
    private val notificationDeepLinkFlow =
        MutableStateFlow<NotificationHelper.NotificationDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check before Compose UI, ViewModels, or Firebase API calls.
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannels(this)
        NotificationHelper.parseDeepLink(intent)?.let {
            notificationDeepLinkFlow.value = it
            NotificationHelper.clearDeepLinkExtras(intent)
        }
        enableEdgeToEdge()
        setContent {
            MasjidUmarTheme {
                MasjidUmarApp(
                    deepLinkFlow = notificationDeepLinkFlow.asStateFlow(),
                    onDeepLinkConsumed = { notificationDeepLinkFlow.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
        NotificationHelper.parseDeepLink(intent)?.let {
            notificationDeepLinkFlow.value = it
            NotificationHelper.clearDeepLinkExtras(intent)
        }
    }
}

@Composable
fun MasjidUmarApp(
    deepLinkFlow: StateFlow<NotificationHelper.NotificationDeepLink?> = MutableStateFlow(null),
    onDeepLinkConsumed: () -> Unit = {}
) {
    val baseContext = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsService = remember(baseContext) { PrayerTimesService(baseContext.applicationContext) }
    var appLanguage by remember { mutableStateOf(AppLanguage.SYSTEM) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var requestedPortal by remember { mutableStateOf<LoginRolePortal?>(null) }
    val pendingDeepLink by deepLinkFlow.collectAsStateWithLifecycle()

    LaunchedEffect(prefsService) {
        appLanguage = prefsService.getAppLanguage()
    }

    val localizedContext = remember(baseContext, appLanguage) {
        baseContext.createLocalizedContext(appLanguage)
    }
    val effectiveLayoutDirection = remember(appLanguage, localizedContext) {
        if (appLanguage == AppLanguage.SYSTEM) {
            val isRtl = localizedContext.resources.configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
            if (isRtl) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr
        } else {
            appLanguage.layoutDirection
        }
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser == null) {
                requestedPortal = null
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val handleLanguageChange: (AppLanguage) -> Unit = { selected ->
        appLanguage = selected
        scope.launch { prefsService.setAppLanguage(selected) }
    }

    val effectiveLanguage = remember(appLanguage, localizedContext) {
        appLanguage.resolveEffective(localizedContext.resources.configuration.locales[0] ?: java.util.Locale.getDefault())
    }
    val hostActivity = remember(baseContext) { baseContext.findActivity() }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalLayoutDirection provides effectiveLayoutDirection,
        LocalAppLanguage provides effectiveLanguage,
        LocalHostActivity provides hostActivity
    ) {
        val activeUser = currentUser
        if (activeUser == null) {
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? Activity)?.window
                    if (window != null) {
                        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                    }
                }
            }
            AuthScreen(
                selectedLanguage = appLanguage,
                onSelectLanguage = handleLanguageChange,
                onAuthSuccess = { portal ->
                    requestedPortal = portal
                    currentUser = Firebase.auth.currentUser
                }
            )
        } else {
            val uid = activeUser.uid
            key(uid) {
                AuthenticatedMasjidShell(
                    currentUserId = uid,
                    requestedPortal = requestedPortal,
                    currentLanguage = appLanguage,
                    pendingDeepLink = pendingDeepLink,
                    onDeepLinkConsumed = onDeepLinkConsumed,
                    onLanguageChanged = handleLanguageChange,
                    onPortalNoticeConsumed = { requestedPortal = null },
                    onSignedOut = {
                        requestedPortal = null
                        currentUser = null
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedMasjidShell(
    currentUserId: String,
    requestedPortal: LoginRolePortal?,
    currentLanguage: AppLanguage,
    pendingDeepLink: NotificationHelper.NotificationDeepLink?,
    onDeepLinkConsumed: () -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
    onPortalNoticeConsumed: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val hostActivity = LocalHostActivity.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(hostActivity, context) { CredentialManager.create(hostActivity ?: context) }
    val repository = remember(context.applicationContext, currentUserId) { MasjidRepository(context.applicationContext) }
    val viewModel: MasjidViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer { MasjidViewModel(repository, context.applicationContext) }
        }
    )

    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val adminStatusChecked by viewModel.adminStatusChecked.collectAsStateWithLifecycle()
    val myAdminRequestState by viewModel.myAdminRequestState.collectAsStateWithLifecycle()
    var bypassAdminGate by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(MasjidTab.HOME) }
    var showGeminiSheet by remember { mutableStateOf(false) }
    var showDeepLinkNotificationsSheet by remember { mutableStateOf(false) }
    var pendingHomeDeepLinkSheet by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(pendingDeepLink?.eventId) {
        val link = pendingDeepLink ?: return@LaunchedEffect
        when (link.target) {
            NotificationHelper.NAV_TARGET_FEED -> {
                selectedTab = MasjidTab.FEED
                showDeepLinkNotificationsSheet = false
            }
            NotificationHelper.NAV_TARGET_PROGRAMS -> {
                selectedTab = MasjidTab.PROGRAMS
                showDeepLinkNotificationsSheet = false
            }
            NotificationHelper.NAV_TARGET_BAITUL_MAL -> {
                selectedTab = MasjidTab.BAITUL_MAL
                showDeepLinkNotificationsSheet = false
            }
            NotificationHelper.NAV_TARGET_MANAGE -> {
                selectedTab = MasjidTab.MANAGE
                showDeepLinkNotificationsSheet = false
            }
            NotificationHelper.NAV_TARGET_HOME -> {
                selectedTab = MasjidTab.HOME
                showDeepLinkNotificationsSheet = false
            }
            NotificationHelper.NAV_TARGET_IMAM_INBOX -> {
                selectedTab = MasjidTab.HOME
                showDeepLinkNotificationsSheet = false
                pendingHomeDeepLinkSheet = NotificationHelper.NAV_TARGET_IMAM_INBOX
            }
            NotificationHelper.NAV_TARGET_CALENDAR -> {
                selectedTab = MasjidTab.HOME
                showDeepLinkNotificationsSheet = false
                pendingHomeDeepLinkSheet = NotificationHelper.NAV_TARGET_CALENDAR
            }
            NotificationHelper.NAV_TARGET_NOTIFICATIONS -> {
                showDeepLinkNotificationsSheet = true
            }
        }
        onDeepLinkConsumed()
    }

    val view = LocalView.current
    val darkTheme = isSystemInDarkTheme()
    val useLightStatusBarIcons = selectedTab != MasjidTab.HOME && !darkTheme && isOnline
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                    useLightStatusBarIcons
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.feedback.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(requestedPortal, viewModel.adminAccess, adminStatusChecked) {
        if (requestedPortal == LoginRolePortal.ADMIN && adminStatusChecked && viewModel.adminAccess) {
            onPortalNoticeConsumed()
        } else if (requestedPortal == LoginRolePortal.MEMBER) {
            onPortalNoticeConsumed()
        }
    }

    val performSignOut: () -> Unit = {
        scope.launch {
            runCatching { viewModel.prepareForSignOut() }
            signOutUser(
                credentialManager = credentialManager,
                scope = scope,
                onSignOutComplete = onSignedOut
            )
        }
    }

    val showAdminApprovalGate = requestedPortal == LoginRolePortal.ADMIN &&
        !viewModel.adminAccess &&
        !bypassAdminGate

    if (showAdminApprovalGate) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { _ ->
            PendingAdminScreen(
                defaultName = viewModel.currentUserName,
                userEmail = viewModel.currentUserEmail,
                adminRequestState = myAdminRequestState,
                isAdminApproved = viewModel.adminAccess,
                onSubmitRequest = { name, role, note ->
                    viewModel.submitAdminAccessRequest(name, role, note)
                },
                onEnterApprovedAdmin = {
                    bypassAdminGate = true
                    onPortalNoticeConsumed()
                },
                onContinueAsMember = {
                    bypassAdminGate = true
                    onPortalNoticeConsumed()
                },
                onSignOut = performSignOut
            )
        }
        return
    }

    BackHandler(enabled = selectedTab != MasjidTab.HOME && !showGeminiSheet) {
        selectedTab = MasjidTab.HOME
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.navigationBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            MasjidTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        MasjidTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    if (!isOnline) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .testTag("offline_sync_banner"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.offline_banner_text),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .then(
                                if (selectedTab != MasjidTab.HOME && isOnline) {
                                    Modifier.statusBarsPadding()
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        Crossfade(targetState = selectedTab, label = "masjid_tab") { tab ->
                            when (tab) {
                                MasjidTab.HOME -> HomeScreen(
                                    viewModel = viewModel,
                                    pendingDeepLinkSheet = pendingHomeDeepLinkSheet,
                                    onDeepLinkSheetConsumed = { pendingHomeDeepLinkSheet = null },
                                    onOpenGemini = { showGeminiSheet = true },
                                    onOpenBaitulMal = { selectedTab = MasjidTab.BAITUL_MAL }
                                )
                                MasjidTab.FEED -> FeedScreen(
                                    viewModel = viewModel,
                                    onOpenGemini = { showGeminiSheet = true }
                                )
                                MasjidTab.PROGRAMS -> ProgramsScreen(viewModel = viewModel)
                                MasjidTab.BAITUL_MAL -> GiveScreen(viewModel = viewModel)
                                MasjidTab.MANAGE -> ManageScreen(
                                    viewModel = viewModel,
                                    currentLanguage = currentLanguage,
                                    onSelectLanguage = { selected ->
                                        viewModel.setAppLanguage(selected)
                                        onLanguageChanged(selected)
                                    },
                                    onSignOut = performSignOut,
                                    onOpenGemini = { showGeminiSheet = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeepLinkNotificationsSheet) {
        NotificationsSheet(
            viewModel = viewModel,
            onNavigateNotification = { item ->
                showDeepLinkNotificationsSheet = false
                when (AppNotificationType.safeValueOf(item.type)) {
                    AppNotificationType.POST_LIKE,
                    AppNotificationType.COMMENT_REPLY -> selectedTab = MasjidTab.FEED
                    AppNotificationType.DONATION_STATUS -> selectedTab = MasjidTab.BAITUL_MAL
                    AppNotificationType.IMAM_REPLY -> {
                        selectedTab = MasjidTab.HOME
                        pendingHomeDeepLinkSheet = NotificationHelper.NAV_TARGET_IMAM_INBOX
                    }
                    AppNotificationType.EVENT_REMINDER -> {
                        selectedTab = MasjidTab.HOME
                        pendingHomeDeepLinkSheet = NotificationHelper.NAV_TARGET_CALENDAR
                    }
                    AppNotificationType.ANNOUNCEMENT,
                    AppNotificationType.SYSTEM -> selectedTab = MasjidTab.HOME
                }
            },
            onDismiss = { showDeepLinkNotificationsSheet = false }
        )
    }

    if (showGeminiSheet) {
        GeminiAssistantSheet(
            viewModel = viewModel,
            onDismiss = { showGeminiSheet = false }
        )
    }
}
