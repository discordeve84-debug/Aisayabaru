package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.security.MenuWebViewConfig

class MenuAndroidJsBridge(
    private val onOpenDrawer: () -> Unit = {},
    private val onStartScan: () -> Unit = {},
    private val onScanDone: (String) -> Unit = {},
    private val onCopyText: (String) -> Unit = {},
    private val onRequestStats: (String, Int) -> Unit = { _, _ -> },
    private val onRequestRoleplayStats: (String, Int) -> Unit = { _, _ -> },
    private val onGetInstalledGithub: () -> String = { "[]" },
    private val onGetGithubInfo: () -> String = { "{}" },
    private val onOpenExternalUrl: (String) -> Unit = {},
    private val onUpdateAllGithub: () -> Unit = {},
    private val onCheckGithubUpdates: () -> Unit = {},
    private val onGoBack: () -> Unit = {},
    private val onNavigate: (String) -> Unit = {},
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun openDrawer() {
        mainHandler.post { onOpenDrawer() }
    }

    @JavascriptInterface
    fun startScan() {
        mainHandler.post { onStartScan() }
    }

    @JavascriptInterface
    fun scanDone(status: String) {
        mainHandler.post { onScanDone(status) }
    }

    @JavascriptInterface
    fun copyText(text: String) {
        mainHandler.post { onCopyText(text) }
    }

    @JavascriptInterface
    fun requestStats(tab: String, offset: Int) {
        mainHandler.post { onRequestStats(tab, offset) }
    }

    @JavascriptInterface
    fun requestRoleplayStats(tab: String, offset: Int) {
        mainHandler.post { onRequestRoleplayStats(tab, offset) }
    }

    @JavascriptInterface
    fun getInstalledGithub(): String = runCatching { onGetInstalledGithub() }.getOrDefault("[]")

    @JavascriptInterface
    fun getGithubInfo(): String = runCatching { onGetGithubInfo() }.getOrDefault("{}")

    @JavascriptInterface
    fun openExternalUrl(url: String) {
        mainHandler.post { onOpenExternalUrl(url) }
    }

    @JavascriptInterface
    fun updateAllGithub() {
        mainHandler.post { onUpdateAllGithub() }
    }

    @JavascriptInterface
    fun checkGithubUpdates() {
        mainHandler.post { onCheckGithubUpdates() }
    }

    @JavascriptInterface
    fun goBack() {
        mainHandler.post { onGoBack() }
    }

    @JavascriptInterface
    fun navigate(route: String) {
        mainHandler.post { onNavigate(route) }
    }
}

class MenuWebViewController {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var webView: WebView? = null
    private var attachedBridge: MenuAndroidJsBridge? = null
    private var loadedUrl: String? = null
    private var isPageReady: Boolean = false
    private var isDrawerBusy: Boolean = false
    private var onPageReadyCallback: (() -> Unit)? = null
    private val pendingScripts = mutableListOf<String>()

    var onOpenDrawerAction: () -> Unit = {}
    var onStartScanAction: () -> Unit = {}
    var onScanDoneAction: (String) -> Unit = {}
    var onCopyTextAction: (String) -> Unit = {}
    var onRequestStatsAction: (String, Int) -> Unit = { _, _ -> }
    var onRequestRoleplayStatsAction: (String, Int) -> Unit = { _, _ -> }
    var onGetInstalledGithubProvider: () -> String = { "[]" }
    var onGetGithubInfoProvider: () -> String = { "{}" }
    var onOpenExternalUrlAction: (String) -> Unit = {}
    var onUpdateAllGithubAction: () -> Unit = {}
    var onCheckGithubUpdatesAction: () -> Unit = {}
    var onGoBackAction: () -> Unit = {}
    var onNavigateAction: (String) -> Unit = {}

    fun setOnPageReadyListener(listener: (() -> Unit)?) {
        onPageReadyCallback = listener
        if (isPageReady) {
            listener?.invoke()
        }
    }

    fun setDrawerBusy(busy: Boolean) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { setDrawerBusy(busy) }
            return
        }
        isDrawerBusy = busy
        if (!busy) {
            flushPendingScripts()
        }
    }

    fun evaluateJs(script: String) {
        val runOnMain = Runnable {
            val wv = webView
            if (wv == null || !isPageReady || isDrawerBusy) {
                pendingScripts.add(script)
                return@Runnable
            }
            wv.post {
                if (isDrawerBusy || !isPageReady) {
                    pendingScripts.add(script)
                } else {
                    wv.evaluateJavascript(script, null)
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runOnMain.run()
        } else {
            mainHandler.post(runOnMain)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun obtainWebView(
        context: Context,
        targetUrl: String,
    ): WebView {
        require(MenuWebViewConfig.isAllowedBridgeUrl(targetUrl)) {
            "URL WebView menu tidak diizinkan: $targetUrl"
        }

        val existing = webView
        if (existing != null) {
            (existing.parent as? ViewGroup)?.removeView(existing)
            if (loadedUrl != targetUrl) {
                isPageReady = false
                loadedUrl = targetUrl
                existing.loadUrl(targetUrl)
            }
            return existing
        }

        val bridge = MenuAndroidJsBridge(
            onOpenDrawer = { onOpenDrawerAction() },
            onStartScan = { onStartScanAction() },
            onScanDone = { status -> onScanDoneAction(status) },
            onCopyText = { text -> onCopyTextAction(text) },
            onRequestStats = { tab, offset -> onRequestStatsAction(tab, offset) },
            onRequestRoleplayStats = { tab, offset -> onRequestRoleplayStatsAction(tab, offset) },
            onGetInstalledGithub = { onGetInstalledGithubProvider() },
            onGetGithubInfo = { onGetGithubInfoProvider() },
            onOpenExternalUrl = { url -> onOpenExternalUrlAction(url) },
            onUpdateAllGithub = { onUpdateAllGithubAction() },
            onCheckGithubUpdates = { onCheckGithubUpdatesAction() },
            onGoBack = { onGoBackAction() },
            onNavigate = { route -> onNavigateAction(route) },
        )
        attachedBridge = bridge

        val wv = WebView(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setInitialScale(MenuWebViewConfig.INITIAL_SCALE)

            settings.apply {
                javaScriptEnabled = MenuWebViewConfig.JAVA_SCRIPT_ENABLED
                allowFileAccess = MenuWebViewConfig.ALLOW_FILE_ACCESS
                domStorageEnabled = MenuWebViewConfig.DOM_STORAGE_ENABLED
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = MenuWebViewConfig.ALLOW_UNIVERSAL_ACCESS_FROM_FILE_URLS
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = MenuWebViewConfig.ALLOW_FILE_ACCESS_FROM_FILE_URLS
                setSupportZoom(MenuWebViewConfig.SUPPORT_ZOOM)
                builtInZoomControls = MenuWebViewConfig.BUILT_IN_ZOOM_CONTROLS
                displayZoomControls = false
                useWideViewPort = MenuWebViewConfig.USE_WIDE_VIEW_PORT
                loadWithOverviewMode = MenuWebViewConfig.LOAD_WITH_OVERVIEW_MODE
                textZoom = MenuWebViewConfig.TEXT_ZOOM
            }

            addJavascriptInterface(bridge, "Android")

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    val reqUrl = request?.url?.toString()
                    return !MenuWebViewConfig.isAllowedBridgeUrl(reqUrl)
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    return !MenuWebViewConfig.isAllowedBridgeUrl(url)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    if (MenuWebViewConfig.isAllowedBridgeUrl(url)) {
                        isPageReady = true
                        flushPendingScripts()
                        onPageReadyCallback?.invoke()
                    }
                }
            }
        }

        webView = wv
        loadedUrl = targetUrl
        isPageReady = false
        wv.loadUrl(targetUrl)
        return wv
    }

    private fun flushPendingScripts() {
        val wv = webView ?: return
        if (!isPageReady || isDrawerBusy || pendingScripts.isEmpty()) return
        val toRun = pendingScripts.toList()
        pendingScripts.clear()
        wv.post {
            if (isDrawerBusy || !isPageReady) {
                pendingScripts.addAll(0, toRun)
                return@post
            }
            toRun.forEach { script ->
                wv.evaluateJavascript(script, null)
            }
        }
    }

    fun destroy() {
        mainHandler.removeCallbacksAndMessages(null)
        pendingScripts.clear()
        isPageReady = false
        val wv = webView
        webView = null
        attachedBridge = null
        if (wv != null) {
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.removeJavascriptInterface("Android")
            wv.stopLoading()
            wv.destroy()
        }
    }
}
