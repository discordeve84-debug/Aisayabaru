package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.security.MenuWebViewConfig
import com.example.data.settings.AppExitHelper
import com.example.data.settings.LoadingMediaAssetResponder
import com.example.data.settings.LoadingRawAudioPlayer
import com.example.data.settings.LoadingStorage
import com.example.data.settings.ThemeStorage
import com.example.data.settings.findActivity
import java.lang.ref.WeakReference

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
    private val onOpenDashboard: (String) -> Unit = {},
    private val onThemeSelected: (String) -> Unit = {},
    private val onGetTheme: () -> String = { ThemeStorage.MODE_NORMAL },
    private val onSetThemeAndExit: (String) -> Unit = {},
    private val onSaveLoadingHtml: (String, String, String) -> Boolean = { _, _, _ -> false },
    private val onLoadingSelectedCallback: (String, String) -> Boolean = { _, _ -> false },
    private val onGetLoadingIdCallback: () -> String = { LoadingStorage.DEFAULT_ID },
    private val onExitAppCallback: () -> Unit = {},
    private val onStartLoadingPreviewAudioCallback: (String, Double) -> Unit = { _, _ -> },
    private val onStopLoadingPreviewAudioCallback: () -> Unit = {},
    private val onOpenLoadingPreviewCallback: (String) -> Unit = {},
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

    @JavascriptInterface
    fun openDashboard(endpoint: String?) {
        mainHandler.post { onOpenDashboard(endpoint.orEmpty()) }
    }

    @JavascriptInterface
    fun onThemeSelected(mode: String?) {
        mainHandler.post { onThemeSelected(mode.orEmpty()) }
    }

    @JavascriptInterface
    fun getTheme(): String = runCatching { onGetTheme() }.getOrDefault(ThemeStorage.MODE_NORMAL)

    @JavascriptInterface
    fun setThemeAndExit(mode: String?) {
        onSetThemeAndExit(mode.orEmpty())
    }

    @JavascriptInterface
    fun saveLoadingHtml(id: String?, nama: String?, html: String?): Boolean =
        runCatching { onSaveLoadingHtml(id.orEmpty(), nama.orEmpty(), html.orEmpty()) }.getOrDefault(false)

    @JavascriptInterface
    fun onLoadingSelected(id: String?, nama: String?): Boolean =
        runCatching { onLoadingSelectedCallback(id.orEmpty(), nama.orEmpty()) }.getOrDefault(false)

    @JavascriptInterface
    fun getLoadingId(): String =
        runCatching { onGetLoadingIdCallback() }.getOrDefault(LoadingStorage.DEFAULT_ID)

    @JavascriptInterface
    fun exitApp() {
        mainHandler.post { onExitAppCallback() }
    }

    @JavascriptInterface
    fun startLoadingPreviewAudio(id: String?, positionSeconds: Double) {
        mainHandler.post { onStartLoadingPreviewAudioCallback(id.orEmpty(), positionSeconds) }
    }

    @JavascriptInterface
    fun stopLoadingPreviewAudio() {
        mainHandler.post { onStopLoadingPreviewAudioCallback() }
    }

    @JavascriptInterface
    fun openLoadingPreview(id: String?) {
        mainHandler.post { onOpenLoadingPreviewCallback(id.orEmpty()) }
    }
}

class MenuWebViewController {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val previewAudioPlayer = LoadingRawAudioPlayer()
    private var videoPosterBitmap: Bitmap? = null
    private var webView: WebView? = null
    private var attachedBridge: MenuAndroidJsBridge? = null
    private var loadedUrl: String? = null
    private var isPageReady: Boolean = false
    private var isDrawerBusy: Boolean = false
    private var onPageReadyCallback: (() -> Unit)? = null
    private val pendingScripts = mutableListOf<String>()
    private var desiredThemeId: String? = null
    private var hostActivityRef: WeakReference<android.app.Activity>? = null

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
    var onOpenDashboardAction: (String) -> Unit = {}
    var onThemeSelectedAction: (String) -> Unit = {}
    var onOpenLoadingPreviewAction: (String) -> Unit = {}

    private fun buildSyncThemeScript(modeId: String): String {
        val quoted = org.json.JSONObject.quote(modeId)
        return "if(window.Theme&&Theme.get&&Theme.set){if(Theme.get()!==$quoted)Theme.set($quoted);}else if(window.setTheme){window.setTheme($quoted);}"
    }

    private fun buildSyncLoadingScript(loadingId: String, loadingName: String): String {
        val idQuoted = org.json.JSONObject.quote(loadingId)
        val nameQuoted = org.json.JSONObject.quote(loadingName)
        return "try{localStorage.setItem('aisaya_loading',$idQuoted);localStorage.setItem('aisaya_loading_nama',$nameQuoted);if(window.Theme&&Theme.loading&&Theme.loading.sync){Theme.loading.sync($idQuoted);}}catch(e){}"
    }

    fun syncLoadingPrefs(loadingId: String, loadingName: String) {
        evaluateJs(buildSyncLoadingScript(loadingId, loadingName))
    }

    fun stopLoadingPreview() {
        previewAudioPlayer.stop()
        val closePreviewScript =
            "try{var p=document.getElementById('pv'),x=document.getElementById('pv-x');if(p&&!p.hidden&&x){x.click();}}catch(e){}"
        if (Looper.myLooper() == Looper.getMainLooper()) {
            val wv = webView
            if (wv != null && isPageReady) {
                wv.evaluateJavascript(closePreviewScript, null)
            }
        } else {
            mainHandler.post {
                val wv = webView
                if (wv != null && isPageReady) {
                    wv.evaluateJavascript(closePreviewScript, null)
                }
            }
        }
    }

    fun syncTheme(modeId: String) {
        val applyOnMain = Runnable {
            desiredThemeId = modeId
            val wv = webView ?: return@Runnable
            if (!isPageReady || isDrawerBusy) return@Runnable
            wv.evaluateJavascript(buildSyncThemeScript(modeId), null)
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            applyOnMain.run()
        } else {
            mainHandler.post(applyOnMain)
        }
    }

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

    fun ensureUrl(targetUrl: String) {
        require(MenuWebViewConfig.isAllowedBridgeUrl(targetUrl)) {
            "URL WebView menu tidak diizinkan: $targetUrl"
        }
        val wv = webView ?: return
        if (loadedUrl != targetUrl) {
            if (MenuWebViewConfig.isSameDocumentIgnoringThemeQuery(loadedUrl, targetUrl)) {
                loadedUrl = targetUrl
                MenuWebViewConfig.extractThemeParam(targetUrl)?.let(::syncTheme)
                return
            }
            isPageReady = false
            loadedUrl = targetUrl
            wv.loadUrl(targetUrl)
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

        context.findActivity()?.let { hostActivityRef = WeakReference(it) }

        val existing = webView
        if (existing != null) {
            (existing.parent as? ViewGroup)?.removeView(existing)
            if (loadedUrl != targetUrl) {
                if (MenuWebViewConfig.isSameDocumentIgnoringThemeQuery(loadedUrl, targetUrl)) {
                    loadedUrl = targetUrl
                    MenuWebViewConfig.extractThemeParam(targetUrl)?.let(::syncTheme)
                } else {
                    isPageReady = false
                    loadedUrl = targetUrl
                    existing.loadUrl(targetUrl)
                }
            }
            return existing
        }

        val appContext = context.applicationContext
        val closeAppCleanly: () -> Unit = {
            AppExitHelper.closeAppCleanly(
                context = appContext,
                activity = hostActivityRef?.get() ?: context.findActivity(),
                onBeforeExit = { previewAudioPlayer.stop() },
            )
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
            onOpenDashboard = { endpoint -> onOpenDashboardAction(endpoint) },
            onThemeSelected = { mode -> onThemeSelectedAction(mode) },
            onGetTheme = { ThemeStorage.getTheme(appContext) },
            onSetThemeAndExit = { rawMode ->
                synchronized(LoadingStorage.writeLock) {
                    ThemeStorage.setThemeCommit(appContext, rawMode)
                }
                closeAppCleanly()
            },
            onSaveLoadingHtml = { id, nama, html ->
                LoadingStorage.saveLoadingHtml(appContext, id, nama, html)
            },
            onLoadingSelectedCallback = { id, nama ->
                LoadingStorage.saveLoadingSelection(appContext, id, nama)
            },
            onGetLoadingIdCallback = { LoadingStorage.getLoadingId(appContext) },
            onExitAppCallback = {
                closeAppCleanly()
            },
            onStartLoadingPreviewAudioCallback = { id, positionSeconds ->
                previewAudioPlayer.start(appContext, id, positionSeconds)
            },
            onStopLoadingPreviewAudioCallback = {
                previewAudioPlayer.stop()
            },
            onOpenLoadingPreviewCallback = { id ->
                previewAudioPlayer.stop()
                onOpenLoadingPreviewAction(id)
            },
        )
        attachedBridge = bridge

        val posterBitmap = videoPosterBitmap ?: Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.parseColor("#12060F"))
        }.also { videoPosterBitmap = it }

        val wv = WebView(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setInitialScale(MenuWebViewConfig.INITIAL_SCALE)

            settings.apply {
                javaScriptEnabled = MenuWebViewConfig.JAVA_SCRIPT_ENABLED
                mediaPlaybackRequiresUserGesture = false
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

            webChromeClient = object : WebChromeClient() {
                override fun getDefaultVideoPoster(): Bitmap = posterBitmap
            }

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): WebResourceResponse? {
                    return LoadingMediaAssetResponder.tryIntercept(appContext, request)
                        ?: super.shouldInterceptRequest(view, request)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    val reqUri = request?.url
                    val reqUrl = reqUri?.toString()
                    if (LoadingMediaAssetResponder.isMediaStreamUrl(reqUri)) {
                        return false
                    }
                    if (request?.isForMainFrame == false && reqUrl == "about:srcdoc") {
                        return false
                    }
                    return !MenuWebViewConfig.isAllowedBridgeUrl(reqUrl)
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    val parsed = url?.let { runCatching { Uri.parse(it) }.getOrNull() }
                    if (LoadingMediaAssetResponder.isMediaStreamUrl(parsed)) {
                        return false
                    }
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
        val themeToApply = desiredThemeId
        if (!isPageReady || isDrawerBusy || (pendingScripts.isEmpty() && themeToApply == null)) return
        val toRun = pendingScripts.toList()
        pendingScripts.clear()
        mainHandler.post {
            val currentWv = webView ?: return@post
            if (currentWv !== wv || isDrawerBusy || !isPageReady) {
                pendingScripts.addAll(0, toRun)
                return@post
            }
            val latestTheme = desiredThemeId
            if (latestTheme != null) {
                currentWv.evaluateJavascript(buildSyncThemeScript(latestTheme), null)
            }
            toRun.forEach { script ->
                currentWv.evaluateJavascript(script, null)
            }
        }
    }

    fun destroy() {
        previewAudioPlayer.release()
        mainHandler.removeCallbacksAndMessages(null)
        pendingScripts.clear()
        desiredThemeId = null
        onPageReadyCallback = null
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
        videoPosterBitmap?.let { bmp ->
            if (!bmp.isRecycled) bmp.recycle()
        }
        videoPosterBitmap = null
    }
}
