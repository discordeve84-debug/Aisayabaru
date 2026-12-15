package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Outline
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as ComposeSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.example.R
import com.example.data.home.CountdownCalculator
import com.example.data.home.HoroscopeCalculator
import com.example.data.home.ZodiacSign
import com.example.data.security.MenuWebViewConfig
import com.example.data.settings.AppSettings
import com.example.data.settings.AppThemeMode
import com.example.data.settings.CountdownItemConfig
import com.example.data.settings.LastUsedMenu
import com.example.ui.RouterStatus
import com.example.ui.components.CountdownEditSheet
import com.example.ui.components.DmSansFontFamily
import com.example.ui.components.HomeIcons
import com.example.ui.components.LoveMenuButton
import com.example.ui.components.MenuWebViewController
import com.example.ui.components.SharedRouterStatusPill
import com.example.ui.theme.AppMotion
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaInputBg
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.StatusError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.LocalDate
import java.time.LocalDateTime

object HomeImagePreloader {
    fun preload(context: Context) {
        val loader = context.imageLoader
        val targets = listOf(
            R.drawable.drawer_bg to Size(540, 960),
            R.drawable.latar_pengaturan_tanpa_gelap to Size(540, 959),
            R.drawable.latar_halaman to Size(540, 1200),
            R.drawable.latar_bikini to Size(540, 960),
            R.drawable.latar_witch to Size(540, 960),
            R.drawable.latar_christmas to Size(540, 960),
            R.drawable.latar_dragon to Size(540, 960),
            R.drawable.latar_cow to Size(540, 960),
            R.drawable.latar_yukata to Size(540, 960),
            R.drawable.latar_wedding to Size(540, 960),
            R.drawable.latar_wedding_2 to Size(540, 960),
            R.drawable.latar_aphrodite to Size(540, 960),
            R.drawable.latar_manajer to Size(540, 960),
            R.drawable.latar_nun to Size(540, 960),
            R.drawable.latar_polisi to Size(540, 960),
            R.drawable.latar_qipao to Size(540, 960),
            R.drawable.latar_suster to Size(540, 960),
            R.drawable.latar_tomboy to Size(540, 960),
            R.drawable.latar_akademi to Size(540, 960),
        )
        targets.forEach { (resId, targetSize) ->
            loader.enqueue(
                ImageRequest.Builder(context)
                    .data(resId)
                    .size(targetSize)
                    .dispatcher(Dispatchers.IO)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build(),
            )
        }
    }
}

private val HomeBgFallback = Color(0xFF160613)
private val HomeBgLinearTop = Color(0x1A140312)
private val HomeBgLinearMid = Color(0x8C140312)
private val HomeBgLinearBottom = Color(0xD90E020D)

private val HomePinkAccent = Color(0xFFFF5FB8)
private val HomePinkTitle = Color(0xFFFF8CC6)
private val HomeKafkaTitle = Color(0xFFFFD9EF)
private val HomeKafkaTitleShadow = Color(0xFFFF50BE).copy(alpha = 0.55f)
private val HomePinkGlow = Color(0x66FF2F92)
private val HomeCardBorder = Color(0x8CB43C8C)

private val HomeMainText = Color(0xFFFBEAF3)
private val HomeCountdownNameText = Color(0xFFB89AAD)
private val HomeDayUnitText = Color(0xFFA88B9D)
private val HomeCountdownIconTint = Color(0xFFCBA1BF)
private val HomePrevItemText = Color(0xFFE6CFDC)
private val HomeEditIconTint = Color(0xFFD9BFD0)

@Composable
fun HomeScreen(
    settings: AppSettings,
    routerStatus: RouterStatus,
    termuxPermissionDenied: Boolean,
    termuxErrorMessage: String?,
    onMenuClick: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onCheckStatus: () -> Unit,
    onStartChat: () -> Unit,
    onOpenLastUsedMenu: (LastUsedMenu) -> Unit,
    onOpenHoroscopeSettings: () -> Unit = {},
    onSaveCountdown: (
        cardIndex: Int,
        name: String,
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        repeatYearly: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
    pauseBackgroundUpdates: Boolean = false,
    bannerSlideController: MenuWebViewController = remember { MenuWebViewController() },
    sideSlideController: MenuWebViewController = remember { MenuWebViewController() },
) {
    val recentMenus = remember(settings.recentMenus) {
        (settings.recentMenus + LastUsedMenu.DEFAULT_RECENT_MENUS).distinct().take(3)
    }

    var editingCardIndex by remember { mutableStateOf<Int?>(null) }

    val isThemedWallpaper = settings.themeMode != AppThemeMode.NORMAL

    val context = LocalContext.current

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBgFallback)
            .then(modifier),
    ) {
        // Latar menu utama background-kedua (cached via Coil IO + smooth Crossfade saat tema berubah)
        Crossfade(
            targetState = settings.themeMode,
            animationSpec = AppMotion.tweenSpec(context, AppMotion.CROSSFADE_DURATION_MS),
            label = "home_wallpaper_crossfade",
        ) { activeMode ->
            val bgRes = com.example.data.settings.ThemeStorage.wallpaperOrDefault(
                activeMode,
                R.drawable.drawer_bg,
            )
            val bgRequest = remember(context, bgRes) {
                ImageRequest.Builder(context)
                    .data(bgRes)
                    .size(Size(540, 960))
                    .dispatcher(Dispatchers.IO)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = bgRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = if (isThemedWallpaper) {
                            Brush.verticalGradient(
                                0.00f to Color(0x4D12060F),
                                1.00f to Color(0x8512060F),
                            )
                        } else {
                            Brush.verticalGradient(
                                0.00f to HomeBgLinearTop,
                                0.60f to HomeBgLinearMid,
                                1.00f to HomeBgLinearBottom,
                            )
                        },
                    )
                },
        )

        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val viewWidth = maxWidth
            val viewHeight = maxHeight
            val baseContentWidth = (viewWidth - 34.dp).coerceAtLeast(220.dp)
            val isCompactHeight = viewHeight < 660.dp
            val isUltraCompactHeight = viewHeight < 560.dp

            val topPad = if (isCompactHeight) 2.dp else 6.dp
            val topBarHeight = if (isCompactHeight) 44.dp else 48.dp
            val alertExtra = when {
                termuxPermissionDenied -> 64.dp
                termuxErrorMessage != null -> 28.dp
                else -> 0.dp
            }
            val gapAfterTop = if (isCompactHeight) 4.dp else 6.dp
            val gapBeforeLabel = if (isCompactHeight) 6.dp else 11.dp
            val labelHeight = if (isCompactHeight) 16.dp else 18.dp
            val gapAfterLabel = if (isCompactHeight) 4.dp else 6.dp
            val countdownHeight = when {
                isUltraCompactHeight -> 66.dp
                isCompactHeight -> 70.dp
                else -> 73.dp
            }
            val gapAfterCountdowns = if (isCompactHeight) 6.dp else 11.dp
            val minGapBeforeCta = if (isCompactHeight) 6.dp else 10.dp
            val ctaHeight = if (isCompactHeight) 42.dp else 44.dp
            val bottomPad = if (isCompactHeight) 8.dp else 14.dp

            val fixedHeight = topPad + topBarHeight + alertExtra + gapAfterTop +
                gapBeforeLabel + labelHeight + gapAfterLabel + countdownHeight +
                gapAfterCountdowns + minGapBeforeCta + ctaHeight + bottomPad

            val availableVisualHeight = (viewHeight - fixedHeight).coerceAtLeast(160.dp)
            val unscaledVisualHeight = baseContentWidth * (9f / 16f + 0.43f * (16f / 9f))
            val rawScale = availableVisualHeight / unscaledVisualHeight
            val visualScale = if (rawScale >= 0.82f) {
                rawScale.coerceAtMost(1f)
            } else {
                rawScale.coerceIn(0.60f, 0.82f)
            }

            val scaledWidth = baseContentWidth * visualScale
            val rightColWidth = scaledWidth * 0.43f
            val rightColHeight = rightColWidth * (16f / 9f)
            val colGap = (10.dp * visualScale).coerceAtLeast(8.dp)
            val leftColWidth = (scaledWidth - colGap - rightColWidth).coerceAtLeast(110.dp)
            val compactBottomCards = rightColHeight < 228.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 17.dp)
                    .padding(top = topPad, bottom = bottomPad),
            ) {
                // 1. Bar atas: menu, "KAFKA", pil 9Router
                val titleShadowBlurPx = with(LocalDensity.current) { 6.dp.toPx() }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topBarHeight),
                ) {
                    LoveMenuButton(
                        onClick = onMenuClick,
                        testTag = "home_menu_button",
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = stringResource(R.string.home_title),
                        style = TextStyle(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 20.sp,
                            letterSpacing = 2.sp,
                            shadow = Shadow(
                                color = HomeKafkaTitleShadow,
                                offset = Offset.Zero,
                                blurRadius = titleShadowBlurPx,
                            ),
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        color = HomeKafkaTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_title_text"),
                    )

                    SharedRouterStatusPill(
                        status = routerStatus,
                        showFullStatusText = false,
                        onClick = onCheckStatus,
                        testTag = "home_status_pill",
                    )
                }

                AnimatedVisibility(visible = termuxPermissionDenied) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                    ) {
                        Text(
                            text = "Izin Termux (RUN_COMMAND) ditolak",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusError,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = MagentaInputBg.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, MagentaPrimary),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onOpenAppInfo)
                                .testTag("home_app_info_button"),
                        ) {
                            Text(
                                text = "Buka Info Aplikasi",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = MagentaAccentText,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = !termuxPermissionDenied && termuxErrorMessage != null) {
                    Text(
                        text = termuxErrorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MagentaAccentText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(gapAfterTop))

                // 2. Banner slider 16:9 berbasis HTML tanpa crop, diskalakan proporsional bila layar pendek
                SwipeableHeaderCard(
                    controller = bannerSlideController,
                    themeMode = settings.themeMode,
                    pauseBackgroundUpdates = pauseBackgroundUpdates,
                    modifier = Modifier
                        .width(scaledWidth)
                        .align(Alignment.CenterHorizontally),
                )

                Spacer(modifier = Modifier.height(gapBeforeLabel))

                // 3. Label "Hitung mundur"
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(labelHeight)
                        .padding(horizontal = 2.dp),
                ) {
                    Text(
                        text = "Hitung mundur",
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = HomeMainText,
                        maxLines = 1,
                    )
                }

                Spacer(modifier = Modifier.height(gapAfterLabel))

                // 4. 2 Kartu hitung mundur sejajar (73dp default)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CountdownCard(
                        config = settings.countdown1,
                        icon = HomeIcons.Ultah,
                        cardHeight = countdownHeight,
                        compact = isUltraCompactHeight,
                        cardTag = "countdown_card_1",
                        editTag = "countdown_edit_1",
                        pauseBackgroundUpdates = pauseBackgroundUpdates,
                        onEditClick = { editingCardIndex = 0 },
                        modifier = Modifier.weight(1f),
                    )
                    CountdownCard(
                        config = settings.countdown2,
                        icon = HomeIcons.TahunBaru,
                        cardHeight = countdownHeight,
                        compact = isUltraCompactHeight,
                        cardTag = "countdown_card_2",
                        editTag = "countdown_edit_2",
                        pauseBackgroundUpdates = pauseBackgroundUpdates,
                        onEditClick = { editingCardIndex = 1 },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(gapAfterCountdowns))

                // 5. Baris bawah: kiri ("Terakhir dibuka" + "Horoskop"), kanan slider 9:16 persis (43% lebar)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(colGap),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .width(scaledWidth)
                        .height(rightColHeight)
                        .align(Alignment.CenterHorizontally),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(if (compactBottomCards) 5.dp else 7.dp),
                        modifier = Modifier
                            .width(leftColWidth)
                            .fillMaxHeight(),
                    ) {
                        RecentMenusCard(
                            recentMenus = recentMenus,
                            compact = compactBottomCards,
                            onOpenMenu = onOpenLastUsedMenu,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        HomeHoroscopeCard(
                            selectedZodiacId = settings.selectedZodiacId,
                            pauseBackgroundUpdates = pauseBackgroundUpdates,
                            compact = compactBottomCards,
                            onOpenHoroscopeSettings = onOpenHoroscopeSettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }
                    RightImageSliderCard(
                        controller = sideSlideController,
                        themeMode = settings.themeMode,
                        pauseBackgroundUpdates = pauseBackgroundUpdates,
                        modifier = Modifier
                            .width(rightColWidth)
                            .height(rightColHeight),
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(minGapBeforeCta))

                // 6. Tombol "Mulai chat" menempel di bawah
                val mainBtnShape = RoundedCornerShape(21.dp)
                val ctaInteraction = remember { MutableInteractionSource() }
                val ctaPressed by ctaInteraction.collectIsPressedAsState()
                val ctaScale by animateFloatAsState(
                    targetValue = if (ctaPressed) 0.975f else 1f,
                    animationSpec = AppMotion.tweenSpec(context, AppMotion.PRESS_DURATION_MS),
                    label = "home_cta_scale",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ctaHeight)
                        .graphicsLayer {
                            scaleX = ctaScale
                            scaleY = ctaScale
                        }
                        .shadow(
                            elevation = 16.dp,
                            shape = mainBtnShape,
                            ambientColor = HomePinkGlow,
                            spotColor = HomePinkGlow,
                        )
                        .clip(mainBtnShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFF0519B), Color(0xFFB8127A)),
                            ),
                        )
                        .border(1.5.dp, HomePinkAccent, mainBtnShape)
                        .clickable(
                            interactionSource = ctaInteraction,
                            indication = null,
                            onClick = onStartChat,
                        )
                        .testTag("home_start_chat_button"),
                ) {
                    Icon(
                        imageVector = HomeIcons.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text(
                        text = "Mulai chat",
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = Color.White,
                    )
                }
            }
        }
    }

    val activeCardIndex = editingCardIndex
    if (activeCardIndex != null) {
        val currentConfig = if (activeCardIndex == 0) settings.countdown1 else settings.countdown2
        CountdownEditSheet(
            initialConfig = currentConfig,
            onDismiss = { editingCardIndex = null },
            onSave = { name, year, month, day, hour, minute, repeatYearly ->
                onSaveCountdown(activeCardIndex, name, year, month, day, hour, minute, repeatYearly)
                editingCardIndex = null
            },
        )
    }
}

@Composable
private fun SwipeableHeaderCard(
    controller: MenuWebViewController,
    themeMode: AppThemeMode,
    pauseBackgroundUpdates: Boolean,
    modifier: Modifier = Modifier,
) {
    val cornerRadius = 18.dp
    val cardShape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = HomePinkGlow,
                spotColor = HomePinkGlow,
            )
            .clip(cardShape)
            .background(Color(0xFF1A0716))
            .testTag("home_header_pager"),
    ) {
        val bannerTargetUrl = MenuWebViewConfig.resolveHomeBannerSlideUrl(
            androidx.compose.ui.platform.LocalContext.current,
            themeMode,
        )
        HtmlSlideWebView(
            controller = controller,
            targetUrl = bannerTargetUrl,
            themeMode = themeMode,
            cornerRadius = cornerRadius,
            paused = pauseBackgroundUpdates,
            contentDesc = "Slider ilustrasi header",
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_header_webview"),
        )

        // Sapaan tanpa kotak latar, pasif (disembunyikan pada theme bikini)
        if (themeMode != AppThemeMode.BIKINI) {
            GreetingBannerText(
                pauseBackgroundUpdates = pauseBackgroundUpdates,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 11.dp),
            )
        }

        // Overlay border pink di atas WebView agar rasio 16:9 gambar tetap persis tanpa terpotong
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, HomePinkAccent, cardShape),
        )
    }
}

@Composable
private fun GreetingBannerText(
    pauseBackgroundUpdates: Boolean,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var currentHour by remember { mutableStateOf(LocalDateTime.now().hour) }

    LaunchedEffect(lifecycleOwner, pauseBackgroundUpdates) {
        if (pauseBackgroundUpdates) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                currentHour = LocalDateTime.now().hour
                delay(30_000L)
            }
        }
    }

    val greeting = remember(currentHour) {
        CountdownCalculator.greetingForHour(currentHour)
    }
    val textShadowBlurPx = with(LocalDensity.current) { 6.dp.toPx() }
    val textShadowOffsetY = with(LocalDensity.current) { 1.dp.toPx() }

    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier,
    ) {
        Text(
            text = greeting,
            style = TextStyle(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 17.sp,
                shadow = Shadow(
                    color = Color.Black,
                    offset = Offset(0f, textShadowOffsetY),
                    blurRadius = textShadowBlurPx,
                ),
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            color = Color.White,
            textAlign = TextAlign.End,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Mau mengerjakan apa?",
            style = TextStyle(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 9.5.sp,
                lineHeight = 12.sp,
                shadow = Shadow(
                    color = Color.Black,
                    offset = Offset(0f, textShadowOffsetY),
                    blurRadius = textShadowBlurPx,
                ),
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            color = Color(0xFFFFE3F3),
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun CountdownCard(
    config: CountdownItemConfig,
    icon: ImageVector,
    cardHeight: Dp,
    compact: Boolean,
    cardTag: String,
    editTag: String,
    pauseBackgroundUpdates: Boolean,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(15.dp)

    Box(
        modifier = modifier
            .height(cardHeight)
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xB3260822), Color(0xE6080208)),
                ),
            )
            .border(1.dp, HomeCardBorder, cardShape)
            .testTag(cardTag),
    ) {
        // Tombol edit pensil dengan area sentuh minimal 48dp untuk aksesibilitas
        Box(
            contentAlignment = Alignment.TopEnd,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .minimumInteractiveComponentSize()
                .clickable(onClick = onEditClick)
                .padding(top = 9.dp, end = 11.dp)
                .testTag(editTag),
        ) {
            Icon(
                imageVector = HomeIcons.Atur,
                contentDescription = "Ubah ${config.name}",
                tint = HomeEditIconTint,
                modifier = Modifier.size(13.dp),
            )
        }

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 12.dp,
                    end = 11.dp,
                    top = if (compact) 8.dp else 9.dp,
                    bottom = if (compact) 8.dp else 9.dp,
                ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 26.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = HomeCountdownIconTint,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = config.name,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = HomeCountdownNameText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Hanya teks hitungan mundur ini yang diperbarui tiap detik, bukan seluruh kartu/Home
            CountdownRemainingText(
                config = config,
                compact = compact,
                pauseBackgroundUpdates = pauseBackgroundUpdates,
            )
        }
    }
}

@Composable
private fun CountdownRemainingText(
    config: CountdownItemConfig,
    compact: Boolean,
    pauseBackgroundUpdates: Boolean,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var nowDateTime by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(lifecycleOwner, pauseBackgroundUpdates) {
        if (pauseBackgroundUpdates) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                nowDateTime = LocalDateTime.now()
                delay(1_000L)
            }
        }
    }

    val remaining = remember(config, nowDateTime) {
        CountdownCalculator.calculateRemaining(config, nowDateTime)
    }

    when {
        remaining.isReached && remaining.isPast -> {
            Text(
                text = "Sudah lewat",
                style = TextStyle(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = if (compact) 17.sp else 19.sp,
                    lineHeight = if (compact) 22.sp else 24.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        remaining.isReached -> {
            Text(
                text = "Hari ini",
                style = TextStyle(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = if (compact) 22.sp else 24.sp,
                    lineHeight = if (compact) 24.sp else 27.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        else -> {
            Row(
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = remaining.days.toString(),
                    style = TextStyle(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = if (compact) 25.sp else 27.sp,
                        lineHeight = if (compact) 26.sp else 28.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = Color.White,
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "hari",
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = HomeDayUnitText,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
    }
}

private fun LastUsedMenu.compactChipLabel(): String = when (this) {
    LastUsedMenu.CHAT -> "Chat"
    LastUsedMenu.PERSONALITY -> "Persona"
    LastUsedMenu.ROLEPLAY -> "Roleplay"
    LastUsedMenu.STATS -> "Statistik"
    LastUsedMenu.ROLEPLAY_STATS -> "Token RP"
    LastUsedMenu.SECURITY -> "Security"
    LastUsedMenu.THEME -> "Theme"
    LastUsedMenu.HERMES -> "Hermes"
    LastUsedMenu.DASHBOARD -> "Dashboard"
    LastUsedMenu.OPENCODE -> "OpenCode"
    LastUsedMenu.SETTINGS -> "Pengaturan"
}

@Composable
private fun RecentMenusCard(
    recentMenus: List<LastUsedMenu>,
    compact: Boolean,
    onOpenMenu: (LastUsedMenu) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(15.dp)
    val primaryMenu = recentMenus.firstOrNull() ?: LastUsedMenu.CHAT
    val previousMenus = recentMenus.drop(1).take(2)

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xC720091C), Color(0xD91A0716)),
                ),
            )
            .border(1.dp, HomeCardBorder, cardShape)
            .padding(
                start = 8.dp,
                end = 8.dp,
                top = if (compact) 5.dp else 7.dp,
                bottom = if (compact) 6.dp else 8.dp,
            )
            .testTag("home_recent_card"),
    ) {
        Text(
            text = "Terakhir dibuka",
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            color = HomePinkTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 1.dp, end = 1.dp, bottom = if (compact) 3.dp else 4.dp),
        )

        // Tombol utama menu terakhir dibuka (.cur) - tinggi 40 dp
        val context = LocalContext.current
        val primaryShape = RoundedCornerShape(11.dp)
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val pressSpec = remember(context) { AppMotion.tweenSpec<Float>(context, 100) }
        val pressScale by animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = pressSpec,
            label = "recent_primary_scale",
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 38.dp else 40.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(primaryShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF7A0F55), Color(0xFF5B0B45)),
                    ),
                )
                .border(1.5.dp, HomePinkAccent, primaryShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onOpenMenu(primaryMenu) },
                )
                .padding(start = 6.dp, end = 9.dp)
                .testTag("home_recent_primary_button"),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (compact) 26.dp else 28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x21FFFFFF)),
            ) {
                Icon(
                    imageVector = HomeIcons.forMenu(primaryMenu),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryMenu.displayName,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (compact) 12.sp else 13.sp,
                        lineHeight = 14.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = HomeMainText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = "Lanjutkan",
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = Color(0xFFFFD0EA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = HomeIcons.Panah,
                contentDescription = null,
                tint = Color(0xFFFFD0EA),
                modifier = Modifier.size(12.dp),
            )
        }

        Text(
            text = "Sebelumnya",
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontSize = 9.5.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            color = Color(0xFFCFA6C3),
            maxLines = 1,
            modifier = Modifier.padding(
                start = 1.dp,
                end = 1.dp,
                top = if (compact) 3.dp else 5.dp,
                bottom = 3.dp,
            ),
        )

        // Dua chip kecil sejajar satu baris (tinggi 23 dp)
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            previousMenus.forEachIndexed { index, menu ->
                val prevShape = RoundedCornerShape(9.dp)
                val chipInteraction = remember(menu) { MutableInteractionSource() }
                val chipPressed by chipInteraction.collectIsPressedAsState()
                val chipScale by animateFloatAsState(
                    targetValue = if (chipPressed) 0.96f else 1f,
                    animationSpec = AppMotion.tweenSpec(context, AppMotion.PRESS_DURATION_MS),
                    label = "recent_prev_scale",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(23.dp)
                        .graphicsLayer {
                            scaleX = chipScale
                            scaleY = chipScale
                        }
                        .clip(prevShape)
                        .background(Color(0xB3140613))
                        .border(1.dp, Color(0x66FF5FB8), prevShape)
                        .clickable(
                            interactionSource = chipInteraction,
                            indication = null,
                            onClick = { onOpenMenu(menu) },
                        )
                        .padding(horizontal = 5.dp)
                        .testTag("home_recent_prev_$index"),
                ) {
                    Icon(
                        imageVector = HomeIcons.forMenu(menu),
                        contentDescription = null,
                        tint = Color(0xFFFF7CC8),
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = menu.compactChipLabel(),
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontSize = if (compact) 9.sp else 9.5.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        color = HomePrevItemText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHoroscopeCard(
    selectedZodiacId: String?,
    pauseBackgroundUpdates: Boolean,
    compact: Boolean,
    onOpenHoroscopeSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Default ke Leo jika belum ada pilihan di Pengaturan
    val displaySign = remember(selectedZodiacId) {
        ZodiacSign.fromIdOrNull(selectedZodiacId) ?: ZodiacSign.LEO
    }
    val cardShape = RoundedCornerShape(15.dp)

    val lifecycleOwner = LocalLifecycleOwner.current
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(lifecycleOwner, pauseBackgroundUpdates) {
        if (pauseBackgroundUpdates) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                val nowDate = LocalDate.now()
                if (nowDate != today) {
                    today = nowDate
                }
                delay(30_000L)
            }
        }
    }

    val metrics = remember(displaySign, today) {
        HoroscopeCalculator.calculateDaily(displaySign, today)
    }

    Column(
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xE02C0B26), Color(0xD11E081C)),
                ),
            )
            .border(1.dp, Color(0x61FF5FB8), cardShape)
            .clickable(onClick = onOpenHoroscopeSettings)
            .padding(
                horizontal = if (compact) 8.dp else 9.dp,
                vertical = if (compact) 5.dp else 7.dp,
            )
            .testTag("home_horoscope_card"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (compact) 23.dp else 26.dp)
                    .clip(CircleShape)
                    .background(Color(0x2EFF5FB8))
                    .border(1.dp, Color(0x80FF5FB8), CircleShape),
            ) {
                Text(
                    text = displaySign.glyph,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = if (compact) 13.sp else 15.sp,
                        lineHeight = 15.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = Color(0xFFFFC4E6),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displaySign.displayName,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 13.sp,
                        lineHeight = 14.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_horoscope_sign_name"),
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = displaySign.dateRange,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = if (compact) 8.sp else 9.sp,
                        lineHeight = 10.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = Color(0xFFD2A9C6),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_horoscope_date_range"),
                )
            }

            Text(
                text = "Horoskop",
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                color = Color(0xFFFF9BD6),
                maxLines = 1,
                modifier = Modifier.testTag("home_horoscope_label"),
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            HoroscopeMetricItem(
                percent = metrics.lovePercent,
                compact = compact,
                contentDesc = "Cinta",
                pctTag = "home_horoscope_love_pct",
                modifier = Modifier.weight(1f),
                icon = { HoroscopeLoveIcon(modifier = Modifier.size(if (compact) 10.dp else 12.dp)) },
            )
            HoroscopeMetricItem(
                percent = metrics.careerPercent,
                compact = compact,
                contentDesc = "Karier",
                pctTag = "home_horoscope_career_pct",
                modifier = Modifier.weight(1f),
                icon = { HoroscopeCareerIcon(modifier = Modifier.size(if (compact) 10.dp else 12.dp)) },
            )
            HoroscopeMetricItem(
                percent = metrics.moneyPercent,
                compact = compact,
                contentDesc = "Uang",
                pctTag = "home_horoscope_money_pct",
                modifier = Modifier.weight(1f),
                icon = { HoroscopeMoneyIcon(modifier = Modifier.size(if (compact) 10.dp else 12.dp)) },
            )
        }
    }
}

@Composable
private fun HoroscopeMetricItem(
    percent: Int,
    compact: Boolean,
    contentDesc: String,
    pctTag: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.semantics { contentDescription = "$contentDesc $percent persen" },
        ) {
            icon()
            Text(
                text = "$percent%",
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 10.5.sp else 11.5.sp,
                    lineHeight = 12.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.testTag(pctTag),
            )
        }
        Spacer(modifier = Modifier.height(if (compact) 3.dp else 4.dp))
        val context = LocalContext.current
        val animatedFraction by animateFloatAsState(
            targetValue = percent.coerceIn(0, 100) / 100f,
            animationSpec = AppMotion.tweenSpec(context, AppMotion.STANDARD_DURATION_MS),
            label = "horoscope_metric_bar",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0x26FFFFFF)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFB0328F), Color(0xFFFF63BD)),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun HoroscopeLoveIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val path = Path().apply {
            moveTo(12f * sx, 21f * sy)
            cubicTo(7f * sx, 17.6f * sy, 4f * sx, 13.5f * sy, 4f * sx, 10f * sy)
            cubicTo(4f * sx, 7.2f * sy, 6.2f * sx, 5f * sy, 9f * sx, 5f * sy)
            cubicTo(10.5f * sx, 5f * sy, 11.5f * sx, 6f * sy, 12f * sx, 7.2f * sy)
            cubicTo(12.5f * sx, 6f * sy, 13.5f * sx, 5f * sy, 15f * sx, 5f * sy)
            cubicTo(17.8f * sx, 5f * sy, 20f * sx, 7.2f * sy, 20f * sx, 10f * sy)
            cubicTo(20f * sx, 13.5f * sy, 17f * sx, 17.6f * sy, 12f * sx, 21f * sy)
            close()
        }
        drawPath(path = path, color = Color(0xFFFF5FB8))
    }
}

@Composable
private fun HoroscopeCareerIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val tint = Color(0xFFFF9BD6)
        val stroke = Stroke(width = 2.2f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = tint,
            topLeft = Offset(3f * sx, 8f * sy),
            size = ComposeSize(18f * sx, 12f * sy),
            cornerRadius = CornerRadius(2f * sx, 2f * sy),
            style = stroke,
        )
        val handle = Path().apply {
            moveTo(9f * sx, 8f * sy)
            lineTo(9f * sx, 5f * sy)
            lineTo(15f * sx, 5f * sy)
            lineTo(15f * sx, 8f * sy)
        }
        drawPath(path = handle, color = tint, style = stroke)
    }
}

@Composable
private fun HoroscopeMoneyIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val tint = Color(0xFFFFD36B)
        val stroke = Stroke(width = 2.2f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = tint,
            radius = 8.5f * sx,
            center = Offset(12f * sx, 12f * sy),
            style = stroke,
        )
        drawLine(tint, Offset(12f * sx, 7.5f * sy), Offset(12f * sx, 16.5f * sy), 2.0f * sx, StrokeCap.Round)
        val sPath = Path().apply {
            moveTo(14.5f * sx, 10f * sy)
            cubicTo(14.5f * sx, 9f * sy, 13.5f * sx, 8.4f * sy, 12f * sx, 8.4f * sy)
            cubicTo(10.5f * sx, 8.4f * sy, 9.5f * sx, 9f * sy, 9.5f * sx, 10f * sy)
            cubicTo(9.5f * sx, 11f * sy, 10.5f * sx, 11.4f * sy, 12f * sx, 11.6f * sy)
            cubicTo(13.5f * sx, 11.8f * sy, 14.5f * sx, 12.2f * sy, 14.5f * sx, 13.2f * sy)
            cubicTo(14.5f * sx, 14.2f * sy, 13.5f * sx, 14.8f * sy, 12f * sx, 14.8f * sy)
            cubicTo(10.5f * sx, 14.8f * sy, 9.5f * sx, 14.2f * sy, 9.5f * sx, 13.2f * sy)
        }
        drawPath(path = sPath, color = tint, style = stroke)
    }
}

@Composable
private fun RightImageSliderCard(
    controller: MenuWebViewController,
    themeMode: AppThemeMode,
    pauseBackgroundUpdates: Boolean,
    modifier: Modifier = Modifier,
) {
    val cornerRadius = 18.dp
    val cardShape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = HomePinkGlow,
                spotColor = HomePinkGlow,
            )
            .clip(cardShape)
            .background(Color(0xFF1A0716))
            .testTag("home_right_slider_pager"),
    ) {
        val sideTargetUrl = MenuWebViewConfig.resolveHomeSideSlideUrl(
            androidx.compose.ui.platform.LocalContext.current,
            themeMode,
        )
        HtmlSlideWebView(
            controller = controller,
            targetUrl = sideTargetUrl,
            themeMode = themeMode,
            cornerRadius = cornerRadius,
            paused = pauseBackgroundUpdates,
            contentDesc = "Slider ilustrasi kanan",
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_right_slider_webview"),
        )

        // Overlay border pink di atas WebView agar rasio 9:16 gambar tetap persis tanpa terpotong
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, HomePinkAccent, cardShape),
        )
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun HtmlSlideWebView(
    controller: MenuWebViewController,
    targetUrl: String,
    themeMode: AppThemeMode,
    cornerRadius: Dp,
    paused: Boolean,
    contentDesc: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cornerRadiusPx = with(LocalDensity.current) { cornerRadius.toPx() }
    var pageReady by remember(controller) { mutableStateOf(false) }
    var isStarted by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }

    DisposableEffect(controller) {
        controller.setOnPageReadyListener {
            pageReady = true
        }
        onDispose {
            controller.setOnPageReadyListener(null)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isStarted = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val effectivePaused = paused || !isStarted || AppMotion.isReduceMotionEnabled(context)

    LaunchedEffect(controller, pageReady, themeMode) {
        if (pageReady) {
            controller.syncTheme(themeMode.id)
        }
    }

    LaunchedEffect(controller, pageReady, effectivePaused) {
        if (pageReady) {
            controller.evaluateJs(
                "if(window.SlideControl&&window.SlideControl.setPaused){window.SlideControl.setPaused($effectivePaused);}",
            )
        }
    }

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
                contentDescription = contentDesc
                clipToOutline = true
                outlineProvider = object : ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: Outline) {
                        outline.setRoundRect(0, 0, view.width, view.height, cornerRadiusPx)
                    }
                }
                setOnTouchListener { v, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                    }
                    false
                }
            }
        },
        update = { wv ->
            wv.contentDescription = contentDesc
            wv.clipToOutline = true
            wv.invalidateOutline()
            controller.ensureUrl(targetUrl)
        },
        modifier = modifier,
    )
}
