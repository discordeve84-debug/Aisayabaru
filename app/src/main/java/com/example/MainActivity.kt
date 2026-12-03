package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.settings.AppSettings
import com.example.data.settings.LastUsedMenu
import com.example.termux.TermuxController
import com.example.ui.AiSayaViewModel
import com.example.ui.components.HermesFilePickerSheet
import com.example.ui.components.HermesFolderSelectorSheet
import com.example.ui.components.NeonDrawerSheetContent
import com.example.ui.components.rememberPreloadedDrawerWebView
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DebugScreen
import com.example.ui.screens.HomeImagePreloader
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PersonalityScreen
import com.example.ui.screens.SecurityScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StartupVideoSplashScreen
import com.example.ui.screens.TokenStatsScreen
import com.example.ui.theme.AiSayaTheme
import com.example.ui.theme.AppMotion
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaBg
import com.example.ui.theme.MagentaCard
import com.example.ui.theme.MagentaText
import com.example.util.BrowserLauncher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val SECURITY = "security"
    const val SETTINGS = "settings"
    const val DEBUG = "debug"
    const val STATS = "stats"
    const val PERSONALITY = "personality"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            AiSayaTheme {
                AiSayaApp()
            }
        }
    }
}

@Composable
fun AiSayaApp(viewModel: AiSayaViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val routerStatus by viewModel.routerStatus.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val pendingAttachments by viewModel.pendingAttachments.collectAsStateWithLifecycle()
    val isSending by viewModel.isSending.collectAsStateWithLifecycle()
    val sendingStatusText by viewModel.sendingStatusText.collectAsStateWithLifecycle()
    val isWebSearchEnabled by viewModel.isWebSearchEnabled.collectAsStateWithLifecycle()
    val agentList by viewModel.agentList.collectAsStateWithLifecycle()
    val agentLoading by viewModel.agentLoading.collectAsStateWithLifecycle()
    val agentError by viewModel.agentError.collectAsStateWithLifecycle()
    val agentEmptyReason by viewModel.agentEmptyReason.collectAsStateWithLifecycle()
    val agentSkippedTooLarge by viewModel.agentSkippedTooLarge.collectAsStateWithLifecycle()
    val agentSearchQuery by viewModel.agentSearchQuery.collectAsStateWithLifecycle()
    val isPreparingFile by viewModel.isPreparingFile.collectAsStateWithLifecycle()
    val securityUiState by viewModel.securityUiState.collectAsStateWithLifecycle()
    val locationUiState by viewModel.locationUiState.collectAsStateWithLifecycle()
    val hermesFiles by viewModel.hermesFiles.collectAsStateWithLifecycle()
    val hermesLoading by viewModel.hermesLoading.collectAsStateWithLifecycle()
    val hermesError by viewModel.hermesError.collectAsStateWithLifecycle()
    val hermesSearch by viewModel.hermesSearch.collectAsStateWithLifecycle()
    val folderStack by viewModel.folderStack.collectAsStateWithLifecycle()
    val settingsDraft by viewModel.settingsDraft.collectAsStateWithLifecycle()
    val todayUsedTokens by viewModel.todayUsedTokens.collectAsStateWithLifecycle()
    val statsTab by viewModel.statsTab.collectAsStateWithLifecycle()
    val statsPeriodOffset by viewModel.statsPeriodOffset.collectAsStateWithLifecycle()
    val statsSummary by viewModel.statsSummary.collectAsStateWithLifecycle()
    val termuxPermissionDenied by viewModel.termuxPermissionDenied.collectAsStateWithLifecycle()
    val termuxErrorMessage by viewModel.termuxErrorMessage.collectAsStateWithLifecycle()
    val termuxLogs by viewModel.termuxLogs.collectAsStateWithLifecycle()
    val isServiceRunning by viewModel.isServiceRunning.collectAsStateWithLifecycle()
    val isWatchdogActive by viewModel.isWatchdogActive.collectAsStateWithLifecycle()

    val folderBrowserStack by viewModel.folderBrowserStack.collectAsStateWithLifecycle()
    val folderBrowserDirs by viewModel.folderBrowserDirs.collectAsStateWithLifecycle()
    val folderBrowserLoading by viewModel.folderBrowserLoading.collectAsStateWithLifecycle()
    val folderBrowserError by viewModel.folderBrowserError.collectAsStateWithLifecycle()

    var showIntroSplash by rememberSaveable { mutableStateOf(true) }
    var keepSplashMounted by remember { mutableStateOf(showIntroSplash) }
    var allowDeferredStartup by rememberSaveable { mutableStateOf(!showIntroSplash) }
    var pendingForegroundStart by remember { mutableStateOf(false) }

    var showHermesSheet by remember { mutableStateOf(false) }
    var showFolderSelectorSheet by remember { mutableStateOf(false) }
    var navigateToChatAfterAttach by remember { mutableStateOf(false) }
    var hasRequestedPermissions by rememberSaveable { mutableStateOf(false) }
    var skipNextStartForConfigChange by rememberSaveable { mutableStateOf(false) }
    var suppressNextBackgroundAutoStop by rememberSaveable { mutableStateOf(false) }

    val drawerState = remember { DrawerState(initialValue = DrawerValue.Closed) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Hold TextureView on its last frame while Home fades in (250 ms); release ExoPlayer only after transition ends.
    LaunchedEffect(showIntroSplash) {
        if (!showIntroSplash) {
            HomeImagePreloader.preload(context)
            if (keepSplashMounted) {
                delay(AppMotion.durationMs(context).toLong() + 40L)
                keepSplashMounted = false
            }
        }
    }

    // Defer WebView, 9Router/Termux, and Hermes indexing until video finishes and transition settles.
    LaunchedEffect(showIntroSplash, keepSplashMounted) {
        if (!showIntroSplash && !keepSplashMounted && !allowDeferredStartup) {
            Looper.myQueue().addIdleHandler {
                allowDeferredStartup = true
                false
            }
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    LaunchedEffect(drawerState) {
        snapshotFlow { Triple(drawerState.currentValue, drawerState.targetValue, drawerState.isAnimationRunning) }
            .distinctUntilChanged()
            .collect { (current, target, animating) ->
                if (target == DrawerValue.Open) {
                    Log.d("Drawer", "open dari: ${Throwable().stackTrace.getOrNull(1)} (current=$current, animating=$animating)")
                } else {
                    Log.d("Drawer", "state current=$current target=$target animating=$animating")
                }
                if (!animating && current == DrawerValue.Open) {
                    viewModel.refreshDailyWindow()
                }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val runtimePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        when {
            !TermuxController.isTermuxInstalled(context) -> {
                viewModel.onTermuxNotInstalled()
            }
            TermuxController.hasRunCommandPermission(context) -> {
                viewModel.onAppForegrounded()
            }
            else -> {
                viewModel.onRunCommandPermissionDenied()
            }
        }
    }

    val runForegroundStartupChecks: () -> Unit = {
        if (!TermuxController.isTermuxInstalled(context)) {
            viewModel.onTermuxNotInstalled()
        } else if (TermuxController.hasRunCommandPermission(context)) {
            viewModel.onAppForegrounded()
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED &&
                !hasRequestedPermissions
            ) {
                hasRequestedPermissions = true
                runtimePermissionLauncher.launch(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                )
            }
        } else if (!hasRequestedPermissions) {
            hasRequestedPermissions = true
            val toRequest = buildList {
                add(TermuxController.PERMISSION_RUN_COMMAND)
                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            runtimePermissionLauncher.launch(toRequest.toTypedArray())
        } else {
            viewModel.onRunCommandPermissionDenied()
        }
    }

    LaunchedEffect(allowDeferredStartup, pendingForegroundStart) {
        if (allowDeferredStartup) {
            HomeImagePreloader.preload(context)
            viewModel.triggerDeferredStartupWork()
            if (pendingForegroundStart) {
                pendingForegroundStart = false
                runForegroundStartupChecks()
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    suppressNextBackgroundAutoStop = false
                    if (skipNextStartForConfigChange) {
                        skipNextStartForConfigChange = false
                        return@LifecycleEventObserver
                    }
                    if (!allowDeferredStartup) {
                        pendingForegroundStart = true
                    } else {
                        runForegroundStartupChecks()
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    pendingForegroundStart = false
                    if ((context as? Activity)?.isChangingConfigurations == true) {
                        skipNextStartForConfigChange = true
                    } else {
                        viewModel.onAppBackgrounded(suppressAutoStop = suppressNextBackgroundAutoStop)
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val hermesTreeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: Throwable) {
                // Best effort; some providers don't support persistable grants
            }
            viewModel.onHermesFolderSelected(uri)
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        when (route) {
            Routes.CHAT -> viewModel.recordLastUsedMenu(LastUsedMenu.CHAT)
            Routes.PERSONALITY -> viewModel.recordLastUsedMenu(LastUsedMenu.PERSONALITY)
            Routes.STATS -> {
                viewModel.refreshDailyWindow()
                viewModel.recordLastUsedMenu(LastUsedMenu.STATS)
            }
            Routes.SECURITY -> viewModel.recordLastUsedMenu(LastUsedMenu.SECURITY)
            Routes.SETTINGS -> {
                viewModel.syncSettingsDraftFromStored()
                viewModel.recordLastUsedMenu(LastUsedMenu.SETTINGS)
            }
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openDrawer: () -> Unit = {
        Log.d("Drawer", "open dari: " + Throwable().stackTrace.getOrNull(1))
        scope.launch { drawerState.open() }
    }

    val openBrowserUrl: (String, String) -> Unit = { url, fallbackError ->
        suppressNextBackgroundAutoStop = true
        BrowserLauncher.openUrl(context, url).onFailure { err ->
            suppressNextBackgroundAutoStop = false
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(err.message ?: fallbackError)
            }
        }
    }

    val launchHermesSystemPicker: (Uri?) -> Unit = { initialUri ->
        suppressNextBackgroundAutoStop = true
        try {
            hermesTreeLauncher.launch(initialUri)
        } catch (_: Throwable) {
            // Fallback without initial URI if provider rejects hint
            hermesTreeLauncher.launch(null)
        }
    }

    val openHermesFolderSelector: () -> Unit = {
        viewModel.openHermesFolderSelector()
        showFolderSelectorSheet = true
    }

    val openHermesSheet: (Boolean) -> Unit = { goToChatOnPick ->
        viewModel.recordLastUsedMenu(LastUsedMenu.HERMES)
        navigateToChatAfterAttach = goToChatOnPick
        viewModel.openHermesFolderListing()
        showHermesSheet = true
    }

    val openDashboard: () -> Unit = {
        viewModel.recordLastUsedMenu(LastUsedMenu.DASHBOARD)
        openBrowserUrl(AppSettings.DASHBOARD_URL, "Tidak dapat membuka Dashboard 9Router")
    }

    val openOpenCodeWeb: () -> Unit = {
        viewModel.recordLastUsedMenu(LastUsedMenu.OPENCODE)
        openBrowserUrl(AppSettings.OPENCODE_URL, "Tidak dapat membuka OpenCode Web")
    }

    val openLastUsedMenu: (LastUsedMenu) -> Unit = { menu ->
        when (menu) {
            LastUsedMenu.CHAT -> navigateToTab(Routes.CHAT)
            LastUsedMenu.PERSONALITY -> navigateToTab(Routes.PERSONALITY)
            LastUsedMenu.STATS -> navigateToTab(Routes.STATS)
            LastUsedMenu.SECURITY -> navigateToTab(Routes.SECURITY)
            LastUsedMenu.HERMES -> openHermesSheet(true)
            LastUsedMenu.DASHBOARD -> openDashboard()
            LastUsedMenu.OPENCODE -> openOpenCodeWeb()
            LastUsedMenu.SETTINGS -> navigateToTab(Routes.SETTINGS)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !showIntroSplash && allowDeferredStartup && currentRoute != Routes.DEBUG && !showHermesSheet && !showFolderSelectorSheet,
        scrimColor = ComposeColor.Black.copy(alpha = 0.58f),
        drawerContent = {
            if (allowDeferredStartup) {
                val drawerWebViewHolder = rememberPreloadedDrawerWebView(
                    currentRoute = currentRoute,
                    routerStatus = routerStatus,
                    todayUsedTokens = todayUsedTokens,
                    dailyTokenLimit = settings.dailyTokenLimit,
                    onNavigateKey = { key ->
                        when (key) {
                            "home" -> navigateToTab(Routes.HOME)
                            "chat" -> navigateToTab(Routes.CHAT)
                            "persona" -> navigateToTab(Routes.PERSONALITY)
                            "statistik" -> navigateToTab(Routes.STATS)
                            "security" -> navigateToTab(Routes.SECURITY)
                            "file" -> openHermesSheet(true)
                            "router" -> openDashboard()
                            "opencode" -> openOpenCodeWeb()
                            "pengaturan" -> navigateToTab(Routes.SETTINGS)
                        }
                        scope.launch { drawerState.close() }
                    },
                    onCloseDrawer = {
                        scope.launch { drawerState.close() }
                    },
                )
                NeonDrawerSheetContent(
                    drawerHolder = drawerWebViewHolder,
                    drawerState = drawerState,
                    currentRoute = currentRoute,
                    routerStatus = routerStatus,
                    todayUsedTokens = todayUsedTokens,
                    dailyTokenLimit = settings.dailyTokenLimit,
                )
            } else {
                // Reserve the exact 278.dp drawer sheet width from frame 0 so Closed anchor stays -278.dp without WebView cost.
                ModalDrawerSheet(
                    drawerContainerColor = ComposeColor.Transparent,
                    drawerContentColor = ComposeColor.White,
                    drawerTonalElevation = 0.dp,
                    drawerShape = RectangleShape,
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    modifier = Modifier
                        .width(278.dp)
                        .fillMaxHeight()
                        .statusBarsPadding(),
                ) {}
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        Scaffold(
            containerColor = MagentaBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MagentaCard,
                        contentColor = MagentaText,
                        actionColor = MagentaAccentText,
                        shape = RoundedCornerShape(16.dp),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MagentaBg)
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            ) {
                if (keepSplashMounted) {
                    StartupVideoSplashScreen(
                        routerStatus = routerStatus,
                        onCheckStatus = { viewModel.checkRouterStatus() },
                        onFinished = { showIntroSplash = false },
                    )
                }

                AnimatedVisibility(
                    visible = !showIntroSplash,
                    enter = fadeIn(animationSpec = AppMotion.fadeInSpec(context)),
                    exit = ExitTransition.None,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        enterTransition = { AppMotion.menuEnterTransition(context) },
                        exitTransition = { AppMotion.menuExitTransition(context) },
                        popEnterTransition = { AppMotion.menuPopEnterTransition(context) },
                        popExitTransition = { AppMotion.menuPopExitTransition(context) },
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                settings = settings,
                                routerStatus = routerStatus,
                                termuxPermissionDenied = termuxPermissionDenied,
                                termuxErrorMessage = termuxErrorMessage,
                                onMenuClick = openDrawer,
                                onOpenAppInfo = {
                                    suppressNextBackgroundAutoStop = true
                                    if (!TermuxController.openAppInfoSettings(context)) {
                                        suppressNextBackgroundAutoStop = false
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar("Tidak dapat membuka Info Aplikasi")
                                        }
                                    }
                                },
                                onCheckStatus = { viewModel.checkRouterStatus() },
                                onStartChat = { navigateToTab(Routes.CHAT) },
                                onOpenLastUsedMenu = openLastUsedMenu,
                                onSaveCountdown = { cardIndex, name, year, month, day, hour, minute, repeatYearly ->
                                    viewModel.saveCountdown(cardIndex, name, year, month, day, hour, minute, repeatYearly)
                                },
                                modifier = Modifier.statusBarsPadding(),
                                pauseBackgroundUpdates = drawerState.isAnimationRunning || drawerState.currentValue == DrawerValue.Open,
                            )
                        }

                    composable(Routes.CHAT) {
                        ChatScreen(
                            modelName = settings.modelName,
                            kafkaExpressionId = settings.kafkaExpressionId,
                            personalityTrait = settings.personalityTrait,
                            speechStyle = settings.personalitySpeechStyle,
                            routerStatus = routerStatus,
                            messages = messages,
                            sessions = sessions,
                            activeSessionId = activeSessionId,
                            inputText = chatInput,
                            pendingAttachments = pendingAttachments,
                            isSending = isSending,
                            sendingStatusText = sendingStatusText,
                            isWebSearchEnabled = isWebSearchEnabled,
                            activeAgentDocumentId = settings.activeAgentDocumentId,
                            activeAgentName = settings.activeAgentName.takeIf { !settings.activeAgentDocumentId.isNullOrBlank() },
                            agents = agentList,
                            agentsLoading = agentLoading,
                            agentsError = agentError,
                            agentsEmptyReason = agentEmptyReason,
                            agentsSkippedTooLarge = agentSkippedTooLarge,
                            agentSearchQuery = agentSearchQuery,
                            hasHermesFolderConfigured = !settings.hermesTreeUri.isNullOrBlank(),
                            isPreparingFile = isPreparingFile,
                            isDailyLimitExhausted = todayUsedTokens >= settings.dailyTokenLimit,
                            onCheckStatus = { viewModel.checkRouterStatus() },
                            onMenuClick = openDrawer,
                            onOpenPersonality = { navigateToTab(Routes.PERSONALITY) },
                            onNewChat = { viewModel.startNewChat() },
                            onSelectSession = { viewModel.selectSession(it) },
                            onDeleteSession = { viewModel.deleteSession(it) },
                            onInputChange = { viewModel.updateChatInput(it) },
                            onToggleWebSearch = { viewModel.toggleWebSearch() },
                            onOpenAgentPicker = { viewModel.openAgentPicker() },
                            onAgentSearchChange = { viewModel.updateAgentSearch(it) },
                            onReloadAgents = {
                                viewModel.reloadAgents(notifyOnSkipped = true, validateActiveAgent = true)
                            },
                            onSelectAgent = { viewModel.selectAgent(it) },
                            onPickHermesFolder = openHermesFolderSelector,
                            onOpenFilePicker = { openHermesSheet(false) },
                            onRemoveAttachment = { viewModel.removePendingAttachment(it) },
                            onSend = { viewModel.sendMessage() },
                            onCancelSend = { viewModel.cancelSending() },
                            onOpenSourceUrl = { url ->
                                openBrowserUrl(url, "Tidak dapat membuka tautan sumber")
                            },
                            onShowMessage = { msg ->
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(msg)
                                }
                            },
                            modifier = Modifier.statusBarsPadding(),
                        )
                    }

                    composable(Routes.SECURITY) {
                        SecurityScreen(
                            uiState = securityUiState,
                            kafkaExpressionId = settings.kafkaExpressionId,
                            locationMode = settings.locationMode,
                            onMenuClick = openDrawer,
                            onStartScan = { viewModel.startSecurityScan() },
                            onCancelScan = { viewModel.cancelSecurityScan() },
                            onShowMessage = { msg ->
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(msg)
                                }
                            },
                            modifier = Modifier.statusBarsPadding(),
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            draft = settingsDraft,
                            todayUsedTokens = todayUsedTokens,
                            selectedStatsTab = statsTab,
                            statsSummary = statsSummary,
                            locationUiState = locationUiState,
                            isLocationPermissionGranted = { mode ->
                                viewModel.isLocationPermissionGrantedFor(mode)
                            },
                            onLocationSettingsVisible = { viewModel.onSettingsLocationScreenOpened() },
                            onSelectOffLocation = { viewModel.selectOffLocationMode() },
                            onSelectGrantedLocationMode = { mode ->
                                viewModel.selectLocationModeWithExistingPermission(mode)
                            },
                            onLocationPermissionResult = { requestedMode, grants, permanentlyDenied ->
                                viewModel.onLocationPermissionResult(requestedMode, grants, permanentlyDenied)
                            },
                            onRefreshLocationOnce = { viewModel.refreshLocationOnce() },
                            onOpenAppSettingsForLocation = {
                                suppressNextBackgroundAutoStop = true
                                if (!TermuxController.openAppInfoSettings(context)) {
                                    suppressNextBackgroundAutoStop = false
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar("Tidak dapat membuka Info Aplikasi")
                                    }
                                }
                            },
                            onSelectStatsTab = { viewModel.selectStatsTab(it) },
                            onMenuClick = openDrawer,
                            onDailyTokenLimitChange = { viewModel.updateDraftDailyTokenLimit(it) },
                            onServerUrlChange = { viewModel.updateDraftServerUrl(it) },
                            onApiKeyChange = { viewModel.updateDraftApiKey(it) },
                            onModelNameChange = { viewModel.updateDraftModelName(it) },
                            onFetchModels = { viewModel.fetchModelsForSettings() },
                            onSelectModel = { viewModel.selectModelFromSheet(it) },
                            onDismissModelsSheet = { viewModel.dismissModelsSheet() },
                            onPickHermesFolder = openHermesFolderSelector,
                            onAutoStopOnCloseChange = { viewModel.setAutoStopOnClose(it) },
                            onSaveAndTestConnection = { viewModel.saveAndTestSettings() },
                            onOpenDashboard = openDashboard,
                            onOpenOpenCodeWeb = openOpenCodeWeb,
                            onOpenDebugLogs = { navController.navigate(Routes.DEBUG) },
                        )
                    }

                    composable(Routes.STATS) {
                        TokenStatsScreen(
                            selectedTab = statsTab,
                            periodOffset = statsPeriodOffset,
                            summary = statsSummary,
                            onSelectTab = { viewModel.selectStatsTab(it) },
                            onPreviousPeriod = { viewModel.previousStatsPeriod() },
                            onNextPeriod = { viewModel.nextStatsPeriod() },
                            onMenuClick = openDrawer,
                            modifier = Modifier.statusBarsPadding(),
                        )
                    }

                    composable(Routes.DEBUG) {
                        DebugScreen(
                            routerStatus = routerStatus,
                            logs = termuxLogs,
                            isTermuxInstalled = TermuxController.isTermuxInstalled(context),
                            hasRunCommandPermission = TermuxController.hasRunCommandPermission(context),
                            isServiceRunning = isServiceRunning,
                            isWatchdogActive = isWatchdogActive,
                            onBackClick = { navController.popBackStack() },
                            onRestartTermux = { viewModel.triggerManualRestart() },
                            onCheckStatus = { viewModel.checkRouterStatus() },
                            onClearLogs = { viewModel.clearTermuxLogs() },
                            onOpenAppInfo = {
                                if (!TermuxController.openAppInfoSettings(context)) {
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar("Tidak dapat membuka Info Aplikasi")
                                    }
                                }
                            },
                            onShowMessage = { msg ->
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(msg)
                                }
                            },
                        )
                    }

                    composable(Routes.PERSONALITY) {
                        PersonalityScreen(
                            activeTrait = settings.personalityTrait,
                            activeSpeechStyle = settings.personalitySpeechStyle,
                            kafkaExpressionId = settings.kafkaExpressionId,
                            onApplyPersonality = { trait, style ->
                                viewModel.applyPersonality(trait, style)
                            },
                            onResetToNeutral = { viewModel.resetPersonalityToNeutral() },
                            onMenuClick = openDrawer,
                            modifier = Modifier.statusBarsPadding(),
                        )
                    }
                }
            }
        }
    }
    }

    if (showHermesSheet) {
        HermesFilePickerSheet(
            files = hermesFiles,
            breadcrumbs = folderStack,
            searchQuery = hermesSearch,
            isLoading = hermesLoading,
            errorMessage = hermesError,
            hasFolderConfigured = !settings.hermesTreeUri.isNullOrBlank(),
            onSearchChange = { viewModel.updateHermesSearch(it) },
            onRefresh = { viewModel.reloadCurrentHermesDirectory() },
            onBreadcrumbClick = { viewModel.navigateBreadcrumb(it) },
            onFileClick = { item ->
                if (item.isDirectory) {
                    viewModel.enterSubfolder(item)
                } else {
                    viewModel.attachHermesFile(item) {
                        showHermesSheet = false
                        if (navigateToChatAfterAttach) {
                            navigateToTab(Routes.CHAT)
                        }
                    }
                }
            },
            onPickFolderClick = openHermesFolderSelector,
            onDismiss = { showHermesSheet = false },
        )
    }

    if (showFolderSelectorSheet) {
        HermesFolderSelectorSheet(
            currentTreeUri = settings.hermesTreeUri,
            currentFolderLabel = settings.hermesFolderLabel,
            browserStack = folderBrowserStack,
            browserDirs = folderBrowserDirs,
            browserLoading = folderBrowserLoading,
            browserError = folderBrowserError,
            onLaunchSystemPicker = launchHermesSystemPicker,
            onEnterBrowserDir = { viewModel.enterBrowserSubdirectory(it) },
            onBrowserBreadcrumbClick = { viewModel.navigateBrowserBreadcrumb(it) },
            onRefreshBrowser = { viewModel.reloadFolderBrowser() },
            onConfirmBrowserFolder = {
                viewModel.confirmBrowserFolderAsHermes {
                    showFolderSelectorSheet = false
                }
            },
            onDismiss = { showFolderSelectorSheet = false },
        )
    }
}
