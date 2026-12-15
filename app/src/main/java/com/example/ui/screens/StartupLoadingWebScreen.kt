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
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.settings.LoadingStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object StartupLoadingGate {
    const val WATCHDOG_TIMEOUT_MS = 15_000L

    fun shouldCompleteSplash(
        isMenuReady: Boolean,
        isLoadingDone: Boolean,
        timedOut: Boolean,
    ): Boolean = timedOut || (isMenuReady && isLoadingDone)
}

class LoadingAndroidJsBridge(
    private val onLoadingDoneCallback: () -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onLoadingDone() {
        mainHandler.post { onLoadingDoneCallback() }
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
    val latestOnFinished by rememberUpdatedState(onFinished)

    var isPageLoaded by remember { mutableStateOf(false) }
    var isLoadingDone by remember { mutableStateOf(false) }
    var timedOut by remember { mutableStateOf(false) }
    var hasDispatchedReady by remember { mutableStateOf(false) }
    var hasCompleted by remember { mutableStateOf(false) }

    val posterBitmap = remember {
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            eraseColor(AndroidColor.parseColor("#0D0510"))
        }
    }

    val bridge = remember {
        LoadingAndroidJsBridge(
            onLoadingDoneCallback = {
                isLoadingDone = true
            },
        )
    }

    val loadingWebView = remember(context) {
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
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): Boolean {
                    val reqUrl = request?.url?.toString()
                    return reqUrl != "about:blank"
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    return url != "about:blank"
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    isPageLoaded = true
                }
            }
        }
    }

    LaunchedEffect(loadingWebView) {
        val html = withContext(Dispatchers.IO) {
            LoadingStorage.loadLoadingHtml(context.applicationContext)
        }
        loadingWebView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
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
            latestOnFinished()
        }
    }

    DisposableEffect(loadingWebView) {
        onDispose {
            (loadingWebView.parent as? ViewGroup)?.removeView(loadingWebView)
            loadingWebView.removeJavascriptInterface("Android")
            loadingWebView.stopLoading()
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
            factory = { ctx ->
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
