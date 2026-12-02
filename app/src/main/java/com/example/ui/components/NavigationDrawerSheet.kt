package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.Routes
import com.example.termux.TermuxLogger
import com.example.ui.RouterStatus

object DrawerBridgeMapper {
    const val DRAWER_ASSET_URL = "file:///android_asset/drawer/navigation_drawer_app.html"

    private val validKeys = setOf(
        "home",
        "chat",
        "persona",
        "statistik",
        "security",
        "file",
        "router",
        "opencode",
        "pengaturan",
    )

    private val validStatuses = setOf("on", "starting", "off")

    fun routeToActiveKey(route: String?): String = when (route) {
        Routes.HOME -> "home"
        Routes.CHAT -> "chat"
        Routes.PERSONALITY -> "persona"
        Routes.STATS -> "statistik"
        Routes.SECURITY -> "security"
        Routes.SETTINGS -> "pengaturan"
        else -> "home"
    }

    fun routerStatusToJsStatus(status: RouterStatus): String = when (status) {
        is RouterStatus.Connected -> "on"
        is RouterStatus.Starting, RouterStatus.Checking -> "starting"
        is RouterStatus.Disconnected -> "off"
    }

    fun isValidNavigationKey(key: String): Boolean = key in validKeys

    fun buildSyncScript(
        activeKey: String,
        statusKey: String,
        usedTokens: Long,
        dailyLimit: Long,
    ): String {
        val safeActive = if (activeKey in validKeys) activeKey else "home"
        val safeStatus = if (statusKey in validStatuses) statusKey else "off"
        val safeUsed = usedTokens.coerceAtLeast(0L)
        val safeLimit = dailyLimit.coerceAtLeast(0L)
        return buildString {
            append("if(window.Drawer){")
            append("Drawer.setActive('").append(safeActive).append("');")
            append("Drawer.setStatus('").append(safeStatus).append("');")
            append("Drawer.setToken(").append(safeUsed).append(',').append(safeLimit).append(");")
            append("}")
        }
    }
}

@Composable
fun HamburgerMenuButton(
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Image(
            painter = painterResource(id = R.drawable.drawer_menu),
            contentDescription = "Buka menu navigasi",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(26.dp),
        )
    }
}

private class DrawerBridge(
    private val mainHandler: Handler,
    private val onNavigate: (String) -> Unit,
    private val onClose: () -> Unit,
) {
    @JavascriptInterface
    fun navigate(key: String?) {
        val normalized = key?.trim().orEmpty()
        if (!DrawerBridgeMapper.isValidNavigationKey(normalized)) return
        mainHandler.post { onNavigate(normalized) }
    }

    @JavascriptInterface
    fun closeDrawer() {
        mainHandler.post { onClose() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NeonDrawerSheetContent(
    isOpen: Boolean,
    currentRoute: String?,
    routerStatus: RouterStatus,
    todayUsedTokens: Long,
    dailyTokenLimit: Long,
    onNavigateKey: (String) -> Unit,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val currentOnNavigate by rememberUpdatedState(onNavigateKey)
    val currentOnClose by rememberUpdatedState(onCloseDrawer)
    val currentActiveKey by rememberUpdatedState(DrawerBridgeMapper.routeToActiveKey(currentRoute))
    val currentStatusKey by rememberUpdatedState(DrawerBridgeMapper.routerStatusToJsStatus(routerStatus))
    val currentUsedTokens by rememberUpdatedState(todayUsedTokens.coerceAtLeast(0L))
    val currentTokenLimit by rememberUpdatedState(dailyTokenLimit.coerceAtLeast(0L))

    var isPageLoaded by remember { mutableStateOf(false) }

    val webView = remember(context) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            setBackgroundColor(Color.TRANSPARENT)
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            isHapticFeedbackEnabled = false
            isLongClickable = false
            setOnLongClickListener { true }

            settings.apply {
                javaScriptEnabled = true
                allowFileAccess = true
                allowContentAccess = false
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = false
                domStorageEnabled = true
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = false
                textZoom = 100
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }
            setInitialScale(0)

            addJavascriptInterface(
                DrawerBridge(
                    mainHandler = mainHandler,
                    onNavigate = { key -> currentOnNavigate(key) },
                    onClose = { currentOnClose() },
                ),
                "Android",
            )

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    val target = request?.url?.toString().orEmpty()
                    return !target.startsWith("file:///android_asset/drawer/")
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    isPageLoaded = true
                    if (view == null) return
                    val syncJs = DrawerBridgeMapper.buildSyncScript(
                        activeKey = currentActiveKey,
                        statusKey = currentStatusKey,
                        usedTokens = currentUsedTokens,
                        dailyLimit = currentTokenLimit,
                    )
                    view.evaluateJavascript(syncJs, null)
                    view.evaluateJavascript(
                        "innerWidth+'x'+innerHeight+' dpr='+devicePixelRatio",
                    ) { metrics ->
                        Log.d("NeonDrawerWebView", "onPageFinished viewport=$metrics")
                        TermuxLogger.info("Drawer", "WebView viewport=$metrics")
                    }
                }
            }

            loadUrl(DrawerBridgeMapper.DRAWER_ASSET_URL)
        }
    }

    LaunchedEffect(
        isOpen,
        isPageLoaded,
        currentActiveKey,
        currentStatusKey,
        currentUsedTokens,
        currentTokenLimit,
    ) {
        if (!isPageLoaded) return@LaunchedEffect
        val js = buildString {
            if (isOpen) {
                append("window.dispatchEvent(new Event('resize'));")
            }
            append(
                DrawerBridgeMapper.buildSyncScript(
                    activeKey = currentActiveKey,
                    statusKey = currentStatusKey,
                    usedTokens = currentUsedTokens,
                    dailyLimit = currentTokenLimit,
                ),
            )
        }
        webView.evaluateJavascript(js, null)
    }

    DisposableEffect(webView) {
        onDispose {
            webView.removeJavascriptInterface("Android")
            webView.stopLoading()
            webView.destroy()
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = ComposeColor.Transparent,
        drawerContentColor = ComposeColor.White,
        drawerTonalElevation = 0.dp,
        drawerShape = RectangleShape,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier
            .width(278.dp)
            .fillMaxHeight()
            .statusBarsPadding()
            .testTag("neon_drawer_sheet"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { webView },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("neon_webview_drawer"),
            )
        }
    }
}
