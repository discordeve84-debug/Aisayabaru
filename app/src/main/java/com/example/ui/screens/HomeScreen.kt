package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as ComposeSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.example.R
import com.example.data.home.CountdownCalculator
import com.example.data.settings.AppSettings
import com.example.data.settings.CountdownItemConfig
import com.example.data.settings.LastUsedMenu
import com.example.ui.RouterStatus
import com.example.ui.components.CountdownEditSheet
import com.example.ui.components.DmSansFontFamily
import com.example.ui.components.HomeIcons
import com.example.ui.components.LoveMenuButton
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
import java.time.LocalDateTime

object HomeImagePreloader {
    fun preload(context: Context) {
        val loader = context.imageLoader
        val targets = listOf(
            R.drawable.header_1 to Size(960, 540),
            R.drawable.header_2 to Size(960, 540),
            R.drawable.gambar_samping_1 to Size(420, 746),
            R.drawable.gambar_samping_2 to Size(420, 746),
            R.drawable.latar_pengaturan_tanpa_gelap to Size(540, 959),
            R.drawable.latar_pengaturan_succubus to Size(540, 959),
            R.drawable.latar_halaman to Size(540, 1200),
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

private val HomeBgFallback = Color(0xFF100713)
private val HomeBgLinearTop = Color(0x7A0A020E)
private val HomeBgLinearMid = Color(0x8F0C0311)
private val HomeBgLinearBottom = Color(0xE00A020E)
private val HomeBgRadialMid = Color(0x1F0C020F)
private val HomeBgRadialEdge = Color(0x9407010A)

private val HomePinkAccent = Color(0xFFFF5CAB)
private val HomePinkTitle = Color(0xFFFF8CC6)
private val HomeKafkaTitle = Color(0xFFFFD9EF)
private val HomeKafkaTitleShadow = Color(0xFFFF50BE).copy(alpha = 0.55f)
private val HomePinkIcon = Color(0xFFFF6FB5)
private val HomePinkGlow = Color(0x66FF2F92)
private val HomeCardBorder = Color(0x8CB43C8C)
private val HomePrevBorder = Color(0xFF6E2352)
private val HomePrevBg = Color(0xCC240D1E)

private val HomeMainText = Color(0xFFFBEAF3)
private val HomeCountdownNameText = Color(0xFFB89AAD)
private val HomeDayUnitText = Color(0xFFA88B9D)
private val HomeCountdownIconTint = Color(0xFFCBA1BF)
private val HomePrevTitleText = Color(0xFFA8869B)
private val HomePrevItemText = Color(0xFFE6CFDC)
private val HomeContinueText = Color(0xFFFFD6EA)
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
) {
    val recentMenus = remember(settings.recentMenus) {
        (settings.recentMenus + LastUsedMenu.DEFAULT_RECENT_MENUS).distinct().take(3)
    }

    var editingCardIndex by remember { mutableStateOf<Int?>(null) }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBgFallback)
            .then(modifier),
    ) {
        // Latar menu utama edge-to-edge (posisi center 28% + gradient & radial vignette)
        Image(
            painter = painterResource(id = R.drawable.latar_halaman),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(horizontalBias = 0f, verticalBias = -0.44f),
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.00f to HomeBgLinearTop,
                            0.42f to HomeBgLinearMid,
                            1.00f to HomeBgLinearBottom,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            0.00f to Color.Transparent,
                            0.48f to HomeBgRadialMid,
                            1.00f to HomeBgRadialEdge,
                            center = Offset(size.width * 0.50f, size.height * 0.24f),
                            radius = maxOf(size.width, size.height) * 0.78f,
                        ),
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
            val containerMinHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = containerMinHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 22.dp),
            ) {
                // 1. Bar atas (tinggi 64dp): menu, "KAFKA", pil 9Router
                val titleShadowBlurPx = with(LocalDensity.current) { 6.dp.toPx() }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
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
                            .padding(bottom = 10.dp),
                    ) {
                        Text(
                            text = "Izin Termux (RUN_COMMAND) ditolak",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusError,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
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
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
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
                            .padding(bottom = 10.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 2. Header geser 16:9 (sudut 18dp, garis 1.5dp #ff5cab)
                SwipeableHeaderCard(pauseBackgroundUpdates = pauseBackgroundUpdates)

                // 3. Label "Hitung mundur" (13sp bold)
                Text(
                    text = "Hitung mundur",
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = HomeMainText,
                    modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 14.dp, bottom = 7.dp),
                )

                // 4. 2 Kartu hitung mundur sejajar (82dp height, 15dp radius)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CountdownCard(
                        config = settings.countdown1,
                        icon = HomeIcons.Ultah,
                        cardTag = "countdown_card_1",
                        editTag = "countdown_edit_1",
                        pauseBackgroundUpdates = pauseBackgroundUpdates,
                        onEditClick = { editingCardIndex = 0 },
                        modifier = Modifier.weight(1f),
                    )
                    CountdownCard(
                        config = settings.countdown2,
                        icon = HomeIcons.TahunBaru,
                        cardTag = "countdown_card_2",
                        editTag = "countdown_edit_2",
                        pauseBackgroundUpdates = pauseBackgroundUpdates,
                        onEditClick = { editingCardIndex = 1 },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Baris bawah: kiri "Terakhir dibuka" (236dp), kanan slider (236dp, rasio 941:1672)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    RecentMenusCard(
                        recentMenus = recentMenus,
                        onOpenMenu = onOpenLastUsedMenu,
                        modifier = Modifier
                            .weight(1f)
                            .height(236.dp),
                    )
                    RightImageSliderCard(
                        modifier = Modifier
                            .height(236.dp)
                            .aspectRatio(941f / 1672f),
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(14.dp))

                // 6. Tombol "Mulai chat" paling bawah (46dp height, sudut 13dp, #f0519b -> #b8127a, #ff5cab)
                val mainBtnShape = RoundedCornerShape(13.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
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
                        .clickable(onClick = onStartChat)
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
    pauseBackgroundUpdates: Boolean,
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { 2 })
    val cardShape = RoundedCornerShape(18.dp)
    val headerRequest0 = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.header_1)
            .size(Size(960, 540))
            .dispatcher(Dispatchers.IO)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }
    val headerRequest1 = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.header_2)
            .size(Size(960, 540))
            .dispatcher(Dispatchers.IO)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = HomePinkGlow,
                spotColor = HomePinkGlow,
            )
            .clip(cardShape)
            .border(1.5.dp, HomePinkAccent, cardShape)
            .testTag("home_header_pager"),
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            AsyncImage(
                model = if (page == 0) headerRequest0 else headerRequest1,
                contentDescription = "Ilustrasi header ${page + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Bayangan lembut di pojok kanan atas agar teks sapaan terbaca tanpa kotak
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x6B0C020E), Color.Transparent),
                            center = Offset(size.width * 0.90f, size.height * 0.08f),
                            radius = maxOf(size.width, size.height) * 0.50f,
                        ),
                    )
                },
        )

        // Sapaan terisolasi di komposable kecil agar perubahan jam tidak merekomposisi seluruh Home
        GreetingBannerText(
            pauseBackgroundUpdates = pauseBackgroundUpdates,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 9.dp, end = 12.dp),
        )

        PagerDotIndicator(
            pageCount = 2,
            currentPage = pagerState.currentPage,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 7.dp),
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
    val textShadowBlurPx = with(LocalDensity.current) { 4.dp.toPx() }
    val textShadowOffsetY = with(LocalDensity.current) { 1.dp.toPx() }

    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier,
    ) {
        Text(
            text = greeting,
            style = TextStyle(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                lineHeight = 15.sp,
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
                fontWeight = FontWeight.SemiBold,
                fontSize = 8.5.sp,
                lineHeight = 11.sp,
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
    }
}

@Composable
private fun CountdownCard(
    config: CountdownItemConfig,
    icon: ImageVector,
    cardTag: String,
    editTag: String,
    pauseBackgroundUpdates: Boolean,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(15.dp)

    Box(
        modifier = modifier
            .height(82.dp)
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
                .padding(top = 10.dp, end = 11.dp)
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
                .padding(start = 13.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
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
                    modifier = Modifier.size(16.dp),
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
                pauseBackgroundUpdates = pauseBackgroundUpdates,
            )
        }
    }
}

@Composable
private fun CountdownRemainingText(
    config: CountdownItemConfig,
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
                    fontSize = 19.sp,
                    lineHeight = 26.sp,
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
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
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
                        fontSize = 31.sp,
                        lineHeight = 32.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = Color.White,
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(modifier = Modifier.width(5.dp))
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

@Composable
private fun RecentMenusCard(
    recentMenus: List<LastUsedMenu>,
    onOpenMenu: (LastUsedMenu) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val primaryMenu = recentMenus.firstOrNull() ?: LastUsedMenu.CHAT
    val previousMenus = recentMenus.drop(1).take(2)

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xD92F0D26), Color(0xEB1A0915)),
                ),
            )
            .border(1.dp, HomeCardBorder, cardShape)
            .padding(10.dp)
            .testTag("home_recent_card"),
    ) {
        Text(
            text = "Terakhir dibuka",
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            color = HomePinkTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 2.dp, end = 2.dp, bottom = 6.dp),
        )

        // Tombol besar menu paling terakhir dibuka
        val context = LocalContext.current
        val primaryShape = RoundedCornerShape(14.dp)
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val pressSpec = remember(context) { AppMotion.tweenSpec<Float>(context, 100) }
        val pressScale by animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = pressSpec,
            label = "recent_primary_scale",
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .shadow(
                    elevation = 14.dp,
                    shape = primaryShape,
                    ambientColor = Color(0x44FF2F92),
                    spotColor = Color(0x44FF2F92),
                )
                .clip(primaryShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xCCB8127A), Color(0xFF4A1038)),
                    ),
                )
                .border(1.5.dp, HomePinkAccent, primaryShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onOpenMenu(primaryMenu) },
                )
                .padding(start = 11.dp, end = 11.dp, top = 9.dp, bottom = 8.dp)
                .testTag("home_recent_primary_button"),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x1FFFFFFF)),
            ) {
                Icon(
                    imageVector = HomeIcons.forMenu(primaryMenu),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = primaryMenu.displayName,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                color = HomeMainText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Lanjutkan",
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 11.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = HomeContinueText,
                )
                Icon(
                    imageVector = HomeIcons.Panah,
                    contentDescription = null,
                    tint = HomeContinueText,
                    modifier = Modifier.size(12.dp),
                )
            }
        }

        Text(
            text = "Sebelumnya",
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontSize = 10.5.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            color = HomePrevTitleText,
            modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 7.dp, bottom = 5.dp),
        )

        previousMenus.forEachIndexed { index, menu ->
            val prevShape = RoundedCornerShape(11.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(33.dp)
                    .clip(prevShape)
                    .background(HomePrevBg)
                    .border(1.dp, HomePrevBorder, prevShape)
                    .clickable { onOpenMenu(menu) }
                    .padding(horizontal = 9.dp)
                    .testTag("home_recent_prev_$index"),
            ) {
                Icon(
                    imageVector = HomeIcons.forMenu(menu),
                    contentDescription = null,
                    tint = HomePinkIcon,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = menu.displayName,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 12.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    color = HomePrevItemText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (index == 0) {
                Spacer(modifier = Modifier.height(5.dp))
            }
        }
    }
}

@Composable
private fun RightImageSliderCard(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { 2 })
    val cardShape = RoundedCornerShape(16.dp)
    val sideRequest0 = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.gambar_samping_1)
            .size(Size(420, 746))
            .dispatcher(Dispatchers.IO)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }
    val sideRequest1 = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.gambar_samping_2)
            .size(Size(420, 746))
            .dispatcher(Dispatchers.IO)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = HomePinkGlow,
                spotColor = HomePinkGlow,
            )
            .clip(cardShape)
            .border(1.5.dp, HomePinkAccent, cardShape)
            .testTag("home_right_slider_pager"),
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            AsyncImage(
                model = if (page == 0) sideRequest0 else sideRequest1,
                contentDescription = "Slider kanan ${page + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        PagerDotIndicator(
            pageCount = 2,
            currentPage = pagerState.currentPage,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp),
        )
    }
}

@Composable
private fun PagerDotIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val animSpec = remember(context) { AppMotion.tweenSpec<Float>(context, 200) }
    val selectedFraction by animateFloatAsState(
        targetValue = currentPage.toFloat(),
        animationSpec = animSpec,
        label = "pager_dot_fraction",
    )

    // Gambar indikator di Canvas agar tidak memicu relayout saat HorizontalPager digeser
    val dotHeight = 6.dp
    val dotDiameter = 6.dp
    val pillLength = 18.dp
    val gap = 5.dp
    val totalWidth = pillLength + dotDiameter * (pageCount - 1) + gap * (pageCount - 1)

    Canvas(
        modifier = modifier
            .width(totalWidth)
            .height(dotHeight),
    ) {
        val diameterPx = dotDiameter.toPx()
        val pillPx = pillLength.toPx()
        val gapPx = gap.toPx()
        val radiusPx = diameterPx / 2f
        val inactiveColor = Color.White.copy(alpha = 0.50f)

        var x = 0f
        for (index in 0 until pageCount) {
            val weight = (1f - kotlin.math.abs(selectedFraction - index)).coerceIn(0f, 1f)
            val widthPx = diameterPx + (pillPx - diameterPx) * weight
            val dotColor = if (weight > 0.5f) HomePinkAccent else inactiveColor
            drawRoundRect(
                color = dotColor,
                topLeft = Offset(x, 0f),
                size = ComposeSize(widthPx, diameterPx),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            )
            x += widthPx + gapPx
        }
    }
}
