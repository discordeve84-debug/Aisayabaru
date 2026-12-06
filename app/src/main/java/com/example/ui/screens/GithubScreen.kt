package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.github.GithubRepository
import com.example.data.security.MenuWebViewConfig
import com.example.ui.components.MenuWebViewController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@Composable
fun GithubScreen(
    controller: MenuWebViewController,
    onBackClick: () -> Unit,
    onFetchInstalledGithubJson: suspend () -> String,
    onFetchGithubInfoJson: suspend () -> String,
    onUpdateAllGithub: () -> Unit,
    onCheckGithubUpdates: () -> Unit,
    onOpenExternalGithubUrl: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackClick)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pageReady by remember { mutableStateOf(false) }

    DisposableEffect(controller) {
        controller.onGetInstalledGithubProvider = {
            runBlocking(Dispatchers.IO) { onFetchInstalledGithubJson() }
        }
        controller.onGetGithubInfoProvider = {
            runBlocking(Dispatchers.IO) { onFetchGithubInfoJson() }
        }
        controller.onOpenExternalUrlAction = { rawUrl ->
            if (GithubRepository.isStrictGithubUrl(rawUrl)) {
                onOpenExternalGithubUrl(rawUrl.trim())
            } else {
                onShowMessage("Tautan ditolak: hanya URL https://github.com/ yang diizinkan")
            }
        }
        controller.onUpdateAllGithubAction = onUpdateAllGithub
        controller.onCheckGithubUpdatesAction = onCheckGithubUpdates
        controller.onGoBackAction = onBackClick
        controller.onNavigateAction = { rawRoute ->
            when (rawRoute.trim().lowercase()) {
                "pengaturan", "settings", "back" -> onBackClick()
            }
        }
        controller.onCopyTextAction = { text ->
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("Daftar Repo GitHub", text))
            onShowMessage("Daftar GitHub disalin")
        }
        controller.setOnPageReadyListener {
            pageReady = true
        }
        onDispose {
            controller.setOnPageReadyListener(null)
        }
    }

    LaunchedEffect(pageReady) {
        if (pageReady) {
            scope.launch {
                val reposJson = onFetchInstalledGithubJson()
                val infoJson = onFetchGithubInfoJson()
                controller.evaluateJs(
                    "if(window.GitHubList&&GitHubList.set){GitHubList.set($reposJson,$infoJson);}",
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF12060F))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AndroidView(
            factory = { ctx ->
                controller.obtainWebView(
                    context = ctx,
                    targetUrl = MenuWebViewConfig.GITHUB_URL,
                ).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            update = { wv ->
                if (wv.url != MenuWebViewConfig.GITHUB_URL) {
                    wv.loadUrl(MenuWebViewConfig.GITHUB_URL)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("github_webview"),
        )
    }
}
