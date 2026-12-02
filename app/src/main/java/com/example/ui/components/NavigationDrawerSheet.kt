package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.Routes
import com.example.ui.RouterStatus

object DrawerBridgeMapper {
    const val DRAWER_ASSET_URL = "file:///android_asset/drawer/navigation_drawer_neon_9x16.html"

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

    fun buildAppUrl(statusBarTopDp: Int, startClosed: Boolean = true): String {
        val safeTop = statusBarTopDp.coerceAtLeast(0)
        return if (startClosed) {
            "$DRAWER_ASSET_URL?app&top=$safeTop&tutup=1"
        } else {
            "$DRAWER_ASSET_URL?app&top=$safeTop"
        }
    }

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

private class NeonDrawerJsBridge(
    private val mainHandler: Handler,
    private val onNavigate: (String) -> Unit,
    private val onCloseDrawer: () -> Unit,
) {
    @JavascriptInterface
    fun navigate(key: String?) {
        val normalized = key?.trim().orEmpty()
        if (!DrawerBridgeMapper.isValidNavigationKey(normalized)) return
        mainHandler.post { onNavigate(normalized) }
    }

    @JavascriptInterface
    fun closeDrawer() {
        mainHandler.post { onCloseDrawer() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NeonWebViewDrawerOverlay(
    isOpen: Boolean,
    statusBarTopDp: Int,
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
    val currentIsOpen by rememberUpdatedState(isOpen)
    val currentActiveKey by rememberUpdatedState(DrawerBridgeMapper.routeToActiveKey(currentRoute))
    val currentStatusKey by rememberUpdatedState(DrawerBridgeMapper.routerStatusToJsStatus(routerStatus))
    val currentUsedTokens by rememberUpdatedState(todayUsedTokens.coerceAtLeast(0L))
    val currentTokenLimit by rememberUpdatedState(dailyTokenLimit.coerceAtLeast(0L))

    var isPageLoaded by remember { mutableStateOf(false) }
    var loadedTopDp by remember { mutableStateOf(statusBarTopDp.coerceAtLeast(0)) }

    val hideRunnableRef = remember { arrayOfNulls<Runnable>(1) }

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
            visibility = View.GONE

            settings.apply {
                javaScriptEnabled = true
                allowFileAccess = true
                allowContentAccess = false
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = false
                domStorageEnabled = false
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
            }

            addJavascriptInterface(
                NeonDrawerJsBridge(
                    mainHandler = mainHandler,
                    onNavigate = { key -> currentOnNavigate(key) },
                    onCloseDrawer = { currentOnClose() },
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
                    val syncScript = buildString {
                        append("if(window.Drawer){")
                        append("Drawer.setActive('${currentActiveKey}');")
                        append("Drawer.setStatus('${currentStatusKey}');")
                        append("Drawer.setToken(${currentUsedTokens},${currentTokenLimit});")
                        if (currentIsOpen) {
                            append("window.dispatchEvent(new Event('resize'));")
                            append("requestAnimationFrame(function(){requestAnimationFrame(function(){if(window.Drawer)Drawer.open();});});")
                        }
                        append("}")
                    }
                    view.evaluateJavascript(syncScript, null)
                }
            }

            loadUrl(DrawerBridgeMapper.buildAppUrl(loadedTopDp, startClosed = true))
        }
    }

    LaunchedEffect(statusBarTopDp, isOpen) {
        val safeTop = statusBarTopDp.coerceAtLeast(0)
        if (!isOpen && safeTop != loadedTopDp) {
            loadedTopDp = safeTop
            isPageLoaded = false
            webView.loadUrl(DrawerBridgeMapper.buildAppUrl(safeTop, startClosed = true))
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
        hideRunnableRef[0]?.let { mainHandler.removeCallbacks(it) }
        hideRunnableRef[0] = null

        if (isOpen) {
            webView.visibility = View.VISIBLE
            if (isPageLoaded) {
                val js = buildString {
                    append("window.dispatchEvent(new Event('resize'));")
                    append("if(window.Drawer){")
                    append("Drawer.setActive('${currentActiveKey}');")
                    append("Drawer.setStatus('${currentStatusKey}');")
                    append("Drawer.setToken(${currentUsedTokens},${currentTokenLimit});")
                    append("requestAnimationFrame(function(){requestAnimationFrame(function(){if(window.Drawer)Drawer.open();});});")
                    append("}")
                }
                webView.evaluateJavascript(js, null)
            }
        } else {
            if (webView.visibility == View.VISIBLE) {
                if (isPageLoaded) {
                    webView.evaluateJavascript(
                        "var s=document.getElementById('stage');if(s)s.classList.add('closed');",
                        null,
                    )
                }
                val hideTask = Runnable {
                    if (!currentIsOpen) {
                        webView.visibility = View.GONE
                    }
                }
                hideRunnableRef[0] = hideTask
                mainHandler.postDelayed(hideTask, 340L)
            }
        }
    }

    DisposableEffect(webView) {
        onDispose {
            hideRunnableRef[0]?.let { mainHandler.removeCallbacks(it) }
            hideRunnableRef[0] = null
            webView.removeJavascriptInterface("Android")
            webView.stopLoading()
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier.testTag("neon_webview_drawer"),
    )
}
