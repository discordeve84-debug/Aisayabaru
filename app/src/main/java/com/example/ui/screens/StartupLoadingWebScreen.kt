package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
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
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.settings.LoadingMediaAssetResponder
import com.example.data.settings.LoadingRawAudioPlayer
import com.example.data.settings.LoadingStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object StartupLoadingGate {
    const val WATCHDOG_TIMEOUT_MS = 25_000L

    fun shouldCompleteSplash(
        isMenuReady: Boolean,
        isLoadingDone: Boolean,
        timedOut: Boolean,
    ): Boolean = timedOut || (isMenuReady && isLoadingDone)
}

class LoadingAndroidJsBridge(
    private val onLoadingDoneCallback: () -> Unit,
    private val onNeedAudioFallbackCallback: (String, Double) -> Unit = { _, _ -> },
    private val onVideoAudioEndedCallback: () -> Unit = {},
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onLoadingDone() {
        mainHandler.post { onLoadingDoneCallback() }
    }

    @JavascriptInterface
    fun onNeedAudioFallback(id: String?, positionSeconds: Double) {
        mainHandler.post { onNeedAudioFallbackCallback(id.orEmpty(), positionSeconds) }
    }

    @JavascriptInterface
    fun onVideoAudioEnded() {
        mainHandler.post { onVideoAudioEndedCallback() }
    }
}

private val LoadingSplashBackground = Color(0xFF0D0510)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun StartupLoadingWebScreen(
    isMenuReady: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnFinished by rememberUpdatedState(onFinished)

    var isPageLoaded by remember { mutableStateOf(false) }
    var isLoadingDone by remember { mutableStateOf(false) }
    var timedOut by remember { mutableStateOf(false) }
    var hasDispatchedReady by remember { mutableStateOf(false) }
    var hasCompleted by remember { mutableStateOf(false) }

    val audioFallbackPlayer = remember { LoadingRawAudioPlayer() }

    val posterBitmap = remember {
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            eraseColor(AndroidColor.parseColor("#0D0510"))
        }
    }

    val bridge = remember(context, audioFallbackPlayer) {
        LoadingAndroidJsBridge(
            onLoadingDoneCallback = {
                audioFallbackPlayer.stop()
                isLoadingDone = true
            },
            onNeedAudioFallbackCallback = { id, posSec ->
                if (!hasCompleted) {
                    audioFallbackPlayer.start(context, id, posSec)
                }
            },
            onVideoAudioEndedCallback = {
                audioFallbackPlayer.stop()
            },
        )
    }

    val loadingWebView = remember(context) {
        val appContext = context.applicationContext
        WebView(context).apply {
            setBackgroundColor(AndroidColor.parseColor("#0D0510"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER

            settings.apply {
                javaScriptEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false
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
                    val reqUrl = request?.url?.toString().orEmpty()
                    return reqUrl != "about:blank" &&
                        !reqUrl.startsWith(LoadingMediaAssetResponder.URL_BASE)
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    val safeUrl = url.orEmpty()
                    return safeUrl != "about:blank" &&
                        !safeUrl.startsWith(LoadingMediaAssetResponder.URL_BASE)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    isPageLoaded = true
                }
            }
        }
    }

    LaunchedEffect(loadingWebView) {
        val playableHtml = withContext(Dispatchers.IO) {
            val appContext = context.applicationContext
            val activeId = LoadingStorage.getLoadingId(appContext)
            val rawHtml = LoadingStorage.loadLoadingHtml(appContext)
            LoadingStorage.preparePlayableHtml(activeId, rawHtml)
        }
        loadingWebView.loadDataWithBaseURL(
            LoadingMediaAssetResponder.URL_BASE,
            playableHtml,
            "text/html",
            "UTF-8",
            null,
        )
    }

    LaunchedEffect(isPageLoaded, isMenuReady, hasDispatchedReady) {
        if (isPageLoaded && isMenuReady && !hasDispatchedReady) {
            hasDispatchedReady = true
            loadingWebView.evaluateJavascript(
                "window.AiSayaLoading&&AiSayaLoading.ready()",
                null,
            )
        }
    }

    LaunchedEffect(Unit) {
        delay(StartupLoadingGate.WATCHDOG_TIMEOUT_MS)
        if (!hasCompleted) {
            timedOut = true
        }
    }

    LaunchedEffect(isMenuReady, isLoadingDone, timedOut) {
        if (!hasCompleted && StartupLoadingGate.shouldCompleteSplash(
                isMenuReady = isMenuReady,
                isLoadingDone = isLoadingDone,
                timedOut = timedOut,
            )
        ) {
            hasCompleted = true
            audioFallbackPlayer.stop()
            latestOnFinished()
        }
    }

    DisposableEffect(lifecycleOwner, loadingWebView, audioFallbackPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    loadingWebView.onPause()
                    audioFallbackPlayer.pauseForLifecycle()
                }
                Lifecycle.Event.ON_RESUME -> {
                    loadingWebView.onResume()
                    audioFallbackPlayer.resumeFromLifecycle()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(loadingWebView, audioFallbackPlayer) {
        onDispose {
            audioFallbackPlayer.release()
            (loadingWebView.parent as? ViewGroup)?.removeView(loadingWebView)
            loadingWebView.removeJavascriptInterface("Android")
            loadingWebView.stopLoading()
            loadingWebView.onPause()
            loadingWebView.destroy()
            if (!posterBitmap.isRecycled) {
                posterBitmap.recycle()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LoadingSplashBackground)
            .testTag("startup_loading_webview_screen"),
    ) {
        AndroidView(
            factory = { _ ->
                loadingWebView.apply {
                    (parent as? ViewGroup)?.removeView(this)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("startup_loading_webview"),
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoadingPreviewWebOverlay(
    loadingId: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val normalizedId = LoadingStorage.normalizeIdOrNull(loadingId) ?: LoadingStorage.DEFAULT_ID
    val loadingName = LoadingStorage.defaultNameForId(normalizedId)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnClose by rememberUpdatedState(onClose)

    BackHandler(onBack = latestOnClose)

    var isPageLoaded by remember(normalizedId) { mutableStateOf(false) }
    var isDisposed by remember(normalizedId) { mutableStateOf(false) }

    val audioFallbackPlayer = remember(normalizedId) { LoadingRawAudioPlayer() }

    val posterBitmap = remember(normalizedId) {
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            eraseColor(AndroidColor.parseColor("#0D0510"))
        }
    }

    val bridge = remember(context, normalizedId, audioFallbackPlayer) {
        LoadingAndroidJsBridge(
            onLoadingDoneCallback = {
                audioFallbackPlayer.stop()
            },
            onNeedAudioFallbackCallback = { id, posSec ->
                if (!isDisposed) {
                    audioFallbackPlayer.start(context, id, posSec)
                }
            },
            onVideoAudioEndedCallback = {
                audioFallbackPlayer.stop()
            },
        )
    }

    val previewWebView = remember(context, normalizedId) {
        val appContext = context.applicationContext
        WebView(context).apply {
            setBackgroundColor(AndroidColor.parseColor("#0D0510"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER

            settings.apply {
                javaScriptEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false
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
                    val reqUrl = request?.url?.toString().orEmpty()
                    return reqUrl != "about:blank" &&
                        !reqUrl.startsWith(LoadingMediaAssetResponder.URL_BASE)
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    val safeUrl = url.orEmpty()
                    return safeUrl != "about:blank" &&
                        !safeUrl.startsWith(LoadingMediaAssetResponder.URL_BASE)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    isPageLoaded = true
                }
            }
        }
    }

    LaunchedEffect(previewWebView, normalizedId) {
        val playableHtml = withContext(Dispatchers.IO) {
            val appContext = context.applicationContext
            val assetPath = LoadingStorage.assetPathForId(normalizedId)
            val rawHtml = runCatching {
                appContext.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrElse {
                appContext.assets.open(LoadingStorage.ASSET_NORMAL)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            }
            LoadingStorage.preparePlayableHtml(normalizedId, rawHtml)
        }
        previewWebView.loadDataWithBaseURL(
            LoadingMediaAssetResponder.URL_BASE,
            playableHtml,
            "text/html",
            "UTF-8",
            null,
        )
    }

    LaunchedEffect(isPageLoaded, previewWebView) {
        if (isPageLoaded) {
            previewWebView.evaluateJavascript(
                "window.AiSayaLoading&&AiSayaLoading.ready()",
                null,
            )
        }
    }

    DisposableEffect(lifecycleOwner, previewWebView, audioFallbackPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    previewWebView.onPause()
                    audioFallbackPlayer.pauseForLifecycle()
                }
                Lifecycle.Event.ON_RESUME -> {
                    previewWebView.onResume()
                    audioFallbackPlayer.resumeFromLifecycle()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(previewWebView, audioFallbackPlayer) {
        onDispose {
            isDisposed = true
            audioFallbackPlayer.release()
            (previewWebView.parent as? ViewGroup)?.removeView(previewWebView)
            previewWebView.removeJavascriptInterface("Android")
            previewWebView.stopLoading()
            previewWebView.onPause()
            previewWebView.destroy()
            if (!posterBitmap.isRecycled) {
                posterBitmap.recycle()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF12060F))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("loading_preview_overlay"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF12060F))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Pratinjau: $loadingName",
                color = Color(0xFFFF8CC6),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            OutlinedButton(
                onClick = {
                    audioFallbackPlayer.stop()
                    latestOnClose()
                },
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFFF8CC6)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xB3280E24),
                    contentColor = Color(0xFFFFCFE6),
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("loading_preview_close_button"),
            ) {
                Text(
                    text = "Tutup",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        HorizontalDivider(color = Color(0xFF5A2D52), thickness = 1.dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(LoadingSplashBackground),
        ) {
            AndroidView(
                factory = { _ ->
                    previewWebView.apply {
                        (parent as? ViewGroup)?.removeView(this)
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("loading_preview_webview"),
            )
        }
    }
}
