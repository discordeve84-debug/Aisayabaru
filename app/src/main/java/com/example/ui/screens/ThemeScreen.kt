package com.example.ui.screens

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.security.MenuWebViewConfig
import com.example.data.settings.AppThemeMode
import com.example.data.settings.LoadingStorage
import com.example.ui.components.MenuWebViewController

@Composable
fun ThemeScreen(
    controller: MenuWebViewController,
    themeMode: AppThemeMode,
    onMenuClick: () -> Unit,
    onBackClick: () -> Unit,
    onThemeSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackClick)

    var pageReady by remember(controller) { mutableStateOf(false) }

    DisposableEffect(controller) {
        controller.onOpenDrawerAction = onMenuClick
        controller.onGoBackAction = onBackClick
        controller.onThemeSelectedAction = onThemeSelected
        controller.setOnPageReadyListener {
            pageReady = true
        }
        onDispose {
            controller.setOnPageReadyListener(null)
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(pageReady, themeMode) {
        if (pageReady) {
            controller.syncTheme(themeMode.id)
        }
    }

    LaunchedEffect(pageReady) {
        if (pageReady) {
            controller.syncLoadingPrefs(
                loadingId = LoadingStorage.getLoadingId(context),
                loadingName = LoadingStorage.getLoadingName(context),
            )
        }
    }
    val targetUrl = remember(context, themeMode) {
        MenuWebViewConfig.resolveThemeUrl(context, themeMode)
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
                    targetUrl = targetUrl,
                ).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            update = { _ ->
                controller.ensureUrl(targetUrl)
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("theme_webview"),
        )
    }
}
