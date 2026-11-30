package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import com.example.termux.TermuxController
import com.example.ui.AiSayaViewModel
import com.example.ui.components.HermesFilePickerSheet
import com.example.ui.components.HermesFolderSelectorSheet
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DebugScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PersonalityScreen
import com.example.ui.screens.SecurityScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TokenStatsScreen
import com.example.ui.theme.AiSayaTheme
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaBannerBg
import com.example.ui.theme.MagentaBg
import com.example.ui.theme.MagentaBorder
import com.example.ui.theme.MagentaCard
import com.example.ui.theme.MagentaNavBarBg
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.MagentaPrimaryBright
import com.example.ui.theme.MagentaText
import com.example.ui.theme.MagentaTextMuted
import com.example.util.BrowserLauncher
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

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null,
    @DrawableRes val selectedDrawableRes: Int? = null,
    @DrawableRes val unselectedDrawableRes: Int? = null,
    val testTag: String,
)

private val HeartFaceOutlineIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "HeartFaceOutline",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        // Heart outline
        path(
            stroke = SolidColor(androidx.compose.ui.graphics.Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 20.5f)
            lineTo(10.6f, 19.2f)
            curveTo(5.4f, 14.5f, 2f, 11.4f, 2f, 7.6f)
            curveTo(2f, 4.6f, 4.4f, 2.3f, 7.4f, 2.3f)
            curveTo(9.2f, 2.3f, 10.9f, 3.1f, 12f, 4.5f)
            curveTo(13.1f, 3.1f, 14.8f, 2.3f, 16.6f, 2.3f)
            curveTo(19.6f, 2.3f, 22f, 4.6f, 22f, 7.6f)
            curveTo(22f, 11.4f, 18.6f, 14.5f, 13.4f, 19.2f)
            close()
        }
        // Left eye
        path(fill = SolidColor(androidx.compose.ui.graphics.Color.Black)) {
            moveTo(8.5f, 9.2f)
            arcTo(1.1f, 1.1f, 0f, true, true, 10.7f, 9.2f)
            arcTo(1.1f, 1.1f, 0f, true, true, 8.5f, 9.2f)
            close()
        }
        // Right eye
        path(fill = SolidColor(androidx.compose.ui.graphics.Color.Black)) {
            moveTo(13.3f, 9.2f)
            arcTo(1.1f, 1.1f, 0f, true, true, 15.5f, 9.2f)
            arcTo(1.1f, 1.1f, 0f, true, true, 13.3f, 9.2f)
            close()
        }
        // Smile curve
        path(
            stroke = SolidColor(androidx.compose.ui.graphics.Color.Black),
            strokeLineWidth = 1.7f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(9.2f, 12.6f)
            quadTo(12f, 15.1f, 14.8f, 12.6f)
        }
    }.build()
}

private val HeartFaceFilledIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "HeartFaceFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        // Filled heart with smile & eye cutouts via EvenOdd fill
        path(
            fill = SolidColor(androidx.compose.ui.graphics.Color.Black),
            pathFillType = PathFillType.EvenOdd,
        ) {
            moveTo(12f, 20.8f)
            lineTo(10.55f, 19.48f)
            curveTo(5.4f, 14.8f, 2f, 11.7f, 2f, 7.8f)
            curveTo(2f, 4.7f, 4.4f, 2.3f, 7.5f, 2.3f)
            curveTo(9.25f, 2.3f, 10.95f, 3.12f, 12f, 4.42f)
            curveTo(13.05f, 3.12f, 14.75f, 2.3f, 16.5f, 2.3f)
            curveTo(19.6f, 2.3f, 22f, 4.7f, 22f, 7.8f)
            curveTo(22f, 11.7f, 18.6f, 14.8f, 13.45f, 19.48f)
            close()
            // Left eye cutout
            moveTo(8.3f, 9.3f)
            arcTo(1.2f, 1.2f, 0f, true, false, 10.7f, 9.3f)
            arcTo(1.2f, 1.2f, 0f, true, false, 8.3f, 9.3f)
            close()
            // Right eye cutout
            moveTo(13.3f, 9.3f)
            arcTo(1.2f, 1.2f, 0f, true, false, 15.7f, 9.3f)
            arcTo(1.2f, 1.2f, 0f, true, false, 13.3f, 9.3f)
            close()
            // Smile cutout pill arc
            moveTo(8.7f, 12.2f)
            curveTo(9.6f, 13.7f, 14.4f, 13.7f, 15.3f, 12.2f)
            curveTo(15.6f, 12.6f, 15.2f, 13.5f, 14.6f, 14.0f)
            curveTo(13.1f, 15.1f, 10.9f, 15.1f, 9.4f, 14.0f)
            curveTo(8.8f, 13.5f, 8.4f, 12.6f, 8.7f, 12.2f)
            close()
        }
    }.build()
}

private val TopLevelTabs = listOf(
    BottomNavTab(
        route = Routes.HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    BottomNavTab(
        route = Routes.CHAT,
        label = "Chat",
        selectedIcon = Icons.Rounded.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        testTag = "nav_chat",
    ),
    BottomNavTab(
        route = Routes.PERSONALITY,
        label = "Personality",
        selectedIcon = HeartFaceFilledIcon,
        unselectedIcon = HeartFaceOutlineIcon,
        testTag = "nav_personality",
    ),
    BottomNavTab(
        route = Routes.SECURITY,
        label = "Security",
        selectedDrawableRes = R.drawable.nav_security_aktif,
        unselectedDrawableRes = R.drawable.nav_security_normal,
        testTag = "nav_security",
    ),
    BottomNavTab(
        route = Routes.SETTINGS,
        label = "Pengaturan",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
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
    val isPreparingFile by viewModel.isPreparingFile.collectAsStateWithLifecycle()
    val securityUiState by viewModel.securityUiState.collectAsStateWithLifecycle()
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

    var showHermesSheet by remember { mutableStateOf(false) }
    var showFolderSelectorSheet by remember { mutableStateOf(false) }
    var navigateToChatAfterAttach by remember { mutableStateOf(false) }
    var hasRequestedPermissions by rememberSaveable { mutableStateOf(false) }
    var skipNextStartForConfigChange by rememberSaveable { mutableStateOf(false) }
    var suppressNextBackgroundAutoStop by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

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

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    suppressNextBackgroundAutoStop = false
                    if (skipNextStartForConfigChange) {
                        skipNextStartForConfigChange = false
                        return@LifecycleEventObserver
                    }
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
                Lifecycle.Event.ON_STOP -> {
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
        if (route == Routes.HOME) {
            viewModel.checkRouterStatus()
        } else if (route == Routes.SETTINGS) {
            viewModel.syncSettingsDraftFromStored()
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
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
        navigateToChatAfterAttach = goToChatOnPick
        viewModel.openHermesFolderListing()
        showHermesSheet = true
    }

    val showTopLevelNav = currentRoute in setOf(
        Routes.HOME,
        Routes.CHAT,
        Routes.PERSONALITY,
        Routes.SECURITY,
        Routes.SETTINGS,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MagentaBg),
    ) {
        val useNavRail = maxWidth >= 600.dp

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
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    AiSayaBottomBar(
                        currentRoute = currentRoute,
                        onTabClick = navigateToTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(
                        containerColor = MagentaNavBarBg,
                        contentColor = MagentaText,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                    ) {
                        TopLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    BottomTabIcon(tab = tab, selected = selected)
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MagentaPrimaryBright,
                                    selectedTextColor = MagentaAccentText,
                                    indicatorColor = MagentaBannerBg.copy(alpha = 0.7f),
                                    unselectedIconColor = MagentaTextMuted,
                                    unselectedTextColor = MagentaTextMuted,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                    VerticalDivider(thickness = 1.dp, color = MagentaBorder.copy(alpha = 0.7f))
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                settings = settings,
                                routerStatus = routerStatus,
                                termuxPermissionDenied = termuxPermissionDenied,
                                termuxErrorMessage = termuxErrorMessage,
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
                                onOpenHermesFiles = { openHermesSheet(true) },
                                onSelectImagePreset = { viewModel.setHomeImagePreset(it) },
                                onSelectKafkaExpression = { viewModel.setKafkaExpression(it) },
                                onPickCustomImageUri = { viewModel.setCustomHomeImage(it) },
                                onBeforeSystemPicker = { suppressNextBackgroundAutoStop = true },
                                modifier = Modifier.statusBarsPadding(),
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
                                isPreparingFile = isPreparingFile,
                                isDailyLimitExhausted = todayUsedTokens >= settings.dailyTokenLimit,
                                onCheckStatus = { viewModel.checkRouterStatus() },
                                onBackClick = { navigateToTab(Routes.HOME) },
                                onOpenPersonality = { navigateToTab(Routes.PERSONALITY) },
                                onNewChat = { viewModel.startNewChat() },
                                onSelectSession = { viewModel.selectSession(it) },
                                onDeleteSession = { viewModel.deleteSession(it) },
                                onInputChange = { viewModel.updateChatInput(it) },
                                onToggleWebSearch = { viewModel.toggleWebSearch() },
                                onOpenFilePicker = { openHermesSheet(false) },
                                onRemoveAttachment = { viewModel.removePendingAttachment(it) },
                                onSend = { viewModel.sendMessage() },
                                onCancelSend = { viewModel.cancelSending() },
                                onOpenSourceUrl = { url ->
                                    suppressNextBackgroundAutoStop = true
                                    BrowserLauncher.openUrl(context, url).onFailure { err ->
                                        suppressNextBackgroundAutoStop = false
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                err.message ?: "Tidak dapat membuka tautan sumber",
                                            )
                                        }
                                    }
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
                                onBackClick = { navigateToTab(Routes.HOME) },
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
                                routerStatus = routerStatus,
                                onCheckStatus = { viewModel.checkRouterStatus() },
                                onBackClick = { navigateToTab(Routes.HOME) },
                                onDailyTokenLimitChange = { viewModel.updateDraftDailyTokenLimit(it) },
                                onOpenTokenStats = {
                                    viewModel.refreshDailyWindow()
                                    navController.navigate(Routes.STATS)
                                },
                                onServerUrlChange = { viewModel.updateDraftServerUrl(it) },
                                onApiKeyChange = { viewModel.updateDraftApiKey(it) },
                                onModelNameChange = { viewModel.updateDraftModelName(it) },
                                onFetchModels = { viewModel.fetchModelsForSettings() },
                                onSelectModel = { viewModel.selectModelFromSheet(it) },
                                onDismissModelsSheet = { viewModel.dismissModelsSheet() },
                                onPickHermesFolder = openHermesFolderSelector,
                                onAutoStopOnCloseChange = { viewModel.setAutoStopOnClose(it) },
                                onSaveAndTest = { viewModel.saveAndTestSettings() },
                                onOpenDashboard = {
                                    suppressNextBackgroundAutoStop = true
                                    BrowserLauncher.openUrl(context, AppSettings.DASHBOARD_URL).onFailure { err ->
                                        suppressNextBackgroundAutoStop = false
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                err.message ?: "Tidak dapat membuka Dashboard 9Router",
                                            )
                                        }
                                    }
                                },
                                onOpenOpenCodeWeb = {
                                    suppressNextBackgroundAutoStop = true
                                    BrowserLauncher.openUrl(context, AppSettings.OPENCODE_URL).onFailure { err ->
                                        suppressNextBackgroundAutoStop = false
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                err.message ?: "Tidak dapat membuka OpenCode Web",
                                            )
                                        }
                                    }
                                },
                                onOpenDebugLogs = { navController.navigate(Routes.DEBUG) },
                                onOpenPersonality = { navigateToTab(Routes.PERSONALITY) },
                                modifier = Modifier.statusBarsPadding(),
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
                                onBackClick = { navController.popBackStack() },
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
                                onBackClick = { navigateToTab(Routes.HOME) },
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

@Composable
private fun AiSayaBottomBar(
    currentRoute: String?,
    onTabClick: (String) -> Unit,
) {
    Surface(
        color = MagentaNavBarBg,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(thickness = 1.dp, color = MagentaBorder.copy(alpha = 0.75f))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val labelSize = if (maxWidth < 380.dp) 9.5.sp else 10.5.sp
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .padding(horizontal = 4.dp),
                ) {
                    TopLevelTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onTabClick(tab.route) }
                                .padding(horizontal = 1.dp, vertical = 6.dp)
                                .testTag(tab.testTag),
                        ) {
                            BottomTabIcon(tab = tab, selected = selected)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = labelSize,
                                    letterSpacing = (-0.2).sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                                softWrap = false,
                                color = if (selected) MagentaAccentText else MagentaTextMuted,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(2.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) {
                                            Brush.horizontalGradient(
                                                listOf(MagentaPrimary, MagentaPrimaryBright, MagentaAccentText),
                                            )
                                        } else {
                                            Brush.horizontalGradient(
                                                listOf(
                                                    androidx.compose.ui.graphics.Color.Transparent,
                                                    androidx.compose.ui.graphics.Color.Transparent,
                                                ),
                                            )
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomTabIcon(
    tab: BottomNavTab,
    selected: Boolean,
) {
    val drawableRes = if (selected) tab.selectedDrawableRes else tab.unselectedDrawableRes
    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = tab.label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(22.dp),
        )
    } else {
        val vector = if (selected) tab.selectedIcon else tab.unselectedIcon
        if (vector != null) {
            Icon(
                imageVector = vector,
                contentDescription = tab.label,
                tint = if (selected) MagentaPrimaryBright else MagentaTextMuted,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
