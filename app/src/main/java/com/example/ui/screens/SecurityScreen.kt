package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.example.R
import com.example.data.security.LastSecurityScanMeta
import com.example.data.security.MenuWebViewConfig
import com.example.data.security.SecurityHistoryRepository
import com.example.ui.components.CrimsonTextFontFamily
import com.example.ui.components.LoveMenuButton
import com.example.ui.components.MenuWebViewController
import org.json.JSONObject

@Composable
fun SecurityScreen(
    controller: MenuWebViewController,
    lastScanMeta: LastSecurityScanMeta?,
    isScanInterrupted: Boolean,
    onMenuClick: () -> Unit,
    onStartScan: () -> Unit,
    onScanDone: (String) -> Unit,
    onLeaveScreen: () -> Unit,
    onClearInterrupted: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pageReady by remember { mutableStateOf(false) }

    DisposableEffect(controller) {
        controller.onOpenDrawerAction = onMenuClick
        controller.onStartScanAction = onStartScan
        controller.onScanDoneAction = onScanDone
        controller.onCopyTextAction = { text ->
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("Laporan Security", text))
            onShowMessage("Laporan keamanan disalin")
        }
        controller.setOnPageReadyListener {
            pageReady = true
        }
        onDispose {
            controller.setOnPageReadyListener(null)
            onLeaveScreen()
        }
    }

    LaunchedEffect(pageReady, isScanInterrupted) {
        if (pageReady && isScanInterrupted) {
            controller.evaluateJs("if(window.Security&&Security.reset){Security.reset();}")
            onClearInterrupted()
        }
    }

    LaunchedEffect(pageReady, lastScanMeta, isScanInterrupted) {
        if (pageReady && lastScanMeta != null && !isScanInterrupted) {
            val formatted = SecurityHistoryRepository.formatIndonesianTimestamp(lastScanMeta.timestampMs)
            controller.evaluateJs(
                "if(window.Security&&Security.setLast){Security.setLast(${JSONObject.quote(formatted)});}",
            )
        }
    }

    val bgRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.latar_halaman)
            .size(Size(540, 1200))
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsPalette.BgDark),
    ) {
        AsyncImage(
            model = bgRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(horizontalBias = 0.16f, verticalBias = -1f),
            modifier = Modifier
                .fillMaxSize()
                .testTag("security_background_image"),
        )

        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SettingsPalette.BgDark)
                    .statusBarsPadding(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                ) {
                    LoveMenuButton(
                        onClick = onMenuClick,
                        testTag = "security_menu_button",
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Security",
                        fontFamily = CrimsonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = SettingsPalette.TitlePink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = SettingsPalette.CardBorder,
                )
            }

            AndroidView(
                factory = { ctx ->
                    controller.obtainWebView(
                        context = ctx,
                        targetUrl = MenuWebViewConfig.SECURITY_URL,
                    ).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    }
                },
                update = { wv ->
                    if (wv.url != MenuWebViewConfig.SECURITY_URL) {
                        wv.loadUrl(MenuWebViewConfig.SECURITY_URL)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .navigationBarsPadding()
                    .testTag("security_webview"),
            )
        }
    }
}
