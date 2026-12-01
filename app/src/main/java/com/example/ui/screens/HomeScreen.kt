package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.home.CountdownCalculator
import com.example.data.home.CountdownRemaining
import com.example.data.settings.AppSettings
import com.example.data.settings.CountdownItemConfig
import com.example.ui.RouterStatus
import com.example.ui.components.CountdownEditSheet
import com.example.ui.components.HamburgerMenuButton
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaInputBg
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.MagentaText
import com.example.ui.theme.StatusError
import kotlinx.coroutines.delay
import java.util.Calendar

private val HomeScreenBg = Color(0xFF180815)
private val HomePinkAccent = Color(0xFFFF5CAB)
private val HomeTitlePink = Color(0xFFFF7DB8)
private val HomeCardPink = Color(0xFFFF76B8)
private val HomeMainText = Color(0xFFFFF1F7)
private val HomeActiveGreen = Color(0xFF4ADE9A)

private class HomeAtlasSlices(
    val pose1: ImageBitmap,
    val pose2: ImageBitmap,
    val tombolChat: ImageBitmap,
    val tombolPersonality: ImageBitmap,
    val tombolStatistik: ImageBitmap,
    val tombolSecurity: ImageBitmap,
    val tombolFolder: ImageBitmap,
    val tombolDashboard: ImageBitmap,
    val tombolKode: ImageBitmap,
    val tombolPengaturan: ImageBitmap,
    val ikonUltah: ImageBitmap,
    val ikonTahunBaru: ImageBitmap,
    val ikonAtur: ImageBitmap,
)

private fun loadHomeAtlasSlices(context: Context): HomeAtlasSlices {
    val options = BitmapFactory.Options().apply { inScaled = false }
    val atlas = BitmapFactory.decodeResource(context.resources, R.drawable.home_aset, options)
        ?: Bitmap.createBitmap(2160, 776, Bitmap.Config.ARGB_8888)

    fun slice(x: Int, y: Int, w: Int, h: Int): ImageBitmap {
        val safeW = w.coerceAtMost((atlas.width - x).coerceAtLeast(1))
        val safeH = h.coerceAtMost((atlas.height - y).coerceAtLeast(1))
        val safeX = x.coerceIn(0, (atlas.width - safeW).coerceAtLeast(0))
        val safeY = y.coerceIn(0, (atlas.height - safeH).coerceAtLeast(0))
        return Bitmap.createBitmap(atlas, safeX, safeY, safeW, safeH).asImageBitmap()
    }

    return HomeAtlasSlices(
        pose1 = slice(0, 0, 1080, 608),
        pose2 = slice(1080, 0, 1080, 608),
        tombolChat = slice(0, 608, 177, 168),
        tombolPersonality = slice(177, 608, 177, 168),
        tombolStatistik = slice(354, 608, 177, 168),
        tombolSecurity = slice(531, 608, 177, 168),
        tombolFolder = slice(708, 608, 177, 168),
        tombolDashboard = slice(885, 608, 177, 168),
        tombolKode = slice(1062, 608, 177, 168),
        tombolPengaturan = slice(1239, 608, 177, 168),
        ikonUltah = slice(1416, 608, 96, 96),
        ikonTahunBaru = slice(1512, 608, 96, 96),
        ikonAtur = slice(1608, 608, 96, 96),
    )
}

private data class QuickAccessItem(
    val label: String,
    val icon: ImageBitmap,
    val testTag: String,
    val onClick: () -> Unit,
)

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
    onOpenPersonality: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenHermesFiles: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenOpenCode: () -> Unit,
    onOpenSettings: () -> Unit,
    onSaveCountdown: (cardIndex: Int, name: String, month: Int, day: Int, hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val slices = remember(context) { loadHomeAtlasSlices(context) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val millisUntilNextSecond = 1000L - (nowMillis % 1000L)
            delay(millisUntilNextSecond.coerceAtLeast(250L))
        }
    }

    val currentHour = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
    }
    val greeting = remember(currentHour) { CountdownCalculator.greetingForHour(currentHour) }

    val remaining1 = remember(settings.countdown1, nowMillis) {
        CountdownCalculator.calculateRemaining(settings.countdown1, nowMillis)
    }
    val remaining2 = remember(settings.countdown2, nowMillis) {
        CountdownCalculator.calculateRemaining(settings.countdown2, nowMillis)
    }

    var editingCardIndex by remember { mutableStateOf<Int?>(null) }

    val quickAccessItems = remember(
        slices,
        onStartChat,
        onOpenPersonality,
        onOpenStats,
        onOpenSecurity,
        onOpenHermesFiles,
        onOpenDashboard,
        onOpenOpenCode,
        onOpenSettings,
    ) {
        listOf(
            QuickAccessItem("Chat", slices.tombolChat, "quick_access_chat", onStartChat),
            QuickAccessItem("Persona", slices.tombolPersonality, "quick_access_persona", onOpenPersonality),
            QuickAccessItem("Statistik", slices.tombolStatistik, "quick_access_stats", onOpenStats),
            QuickAccessItem("Security", slices.tombolSecurity, "quick_access_security", onOpenSecurity),
            QuickAccessItem("File Hermes", slices.tombolFolder, "quick_access_hermes", onOpenHermesFiles),
            QuickAccessItem("9Router", slices.tombolDashboard, "quick_access_9router", onOpenDashboard),
            QuickAccessItem("OpenCode", slices.tombolKode, "quick_access_opencode", onOpenOpenCode),
            QuickAccessItem("Pengaturan", slices.tombolPengaturan, "quick_access_settings", onOpenSettings),
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(HomeScreenBg),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
        ) {
            // 1. Top Bar: hamburger + "AI Saya" + 9Router status pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp),
            ) {
                HamburgerMenuButton(
                    onClick = onMenuClick,
                    testTag = "home_menu_button",
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AI Saya",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = HomeTitlePink,
                    modifier = Modifier.weight(1f),
                )
                HomeRouterStatusPill(
                    status = routerStatus,
                    onClick = onCheckStatus,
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

            // 2. Swipeable Header
            SwipeableHeaderCard(
                pose1 = slices.pose1,
                pose2 = slices.pose2,
                greeting = greeting,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Countdown section
            Text(
                text = "Hitung mundur",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = HomeMainText,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                CountdownCard(
                    config = settings.countdown1,
                    remaining = remaining1,
                    iconBitmap = slices.ikonUltah,
                    editIconBitmap = slices.ikonAtur,
                    showExamplePrefix = !settings.countdown1.isCustomEdited,
                    cardTag = "countdown_card_1",
                    editTag = "countdown_edit_1",
                    onEditClick = { editingCardIndex = 0 },
                    modifier = Modifier.weight(1f),
                )
                CountdownCard(
                    config = settings.countdown2,
                    remaining = remaining2,
                    iconBitmap = slices.ikonTahunBaru,
                    editIconBitmap = slices.ikonAtur,
                    showExamplePrefix = false,
                    cardTag = "countdown_card_2",
                    editTag = "countdown_edit_2",
                    onEditClick = { editingCardIndex = 1 },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4. Quick Access section (4 columns x 2 rows)
            Text(
                text = "Akses cepat",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = HomeMainText,
            )

            Spacer(modifier = Modifier.height(12.dp))

            quickAccessItems.chunked(4).forEachIndexed { rowIdx, rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    rowItems.forEach { item ->
                        QuickAccessTile(
                            item = item,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (rowIdx == 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // 5. Pinned "Mulai chat" button at the bottom
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(HomeScreenBg)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            val buttonShape = RoundedCornerShape(16.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = buttonShape,
                        ambientColor = HomePinkAccent,
                        spotColor = HomePinkAccent,
                    )
                    .clip(buttonShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFF0509A), Color(0xFFB7157D)),
                        ),
                    )
                    .border(1.2.dp, Color(0xFFFF8BC5), buttonShape)
                    .clickable(onClick = onStartChat)
                    .testTag("home_start_chat_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Sms,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mulai chat",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White,
                )
            }
        }
    }

    val activeCardIndex = editingCardIndex
    if (activeCardIndex != null) {
        val currentConfig = if (activeCardIndex == 0) settings.countdown1 else settings.countdown2
        CountdownEditSheet(
            initialConfig = currentConfig,
            onDismiss = { editingCardIndex = null },
            onSave = { name, month, day, hour, minute ->
                onSaveCountdown(activeCardIndex, name, month, day, hour, minute)
                editingCardIndex = null
            },
        )
    }
}

@Composable
private fun HomeRouterStatusPill(
    status: RouterStatus,
    onClick: () -> Unit,
) {
    val dotColor = when (status) {
        is RouterStatus.Connected -> HomeActiveGreen
        is RouterStatus.Starting -> Color(0xFFFFB74D)
        RouterStatus.Checking -> HomePinkAccent
        is RouterStatus.Disconnected -> Color(0xFF8C7784)
    }

    Surface(
        shape = CircleShape,
        color = Color(0xFF210B1C),
        border = BorderStroke(1.dp, HomePinkAccent.copy(alpha = 0.45f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("home_status_pill"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "9Router",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFE5C8D7),
            )
        }
    }
}

@Composable
private fun SwipeableHeaderCard(
    pose1: ImageBitmap,
    pose2: ImageBitmap,
    greeting: String,
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = HomePinkAccent,
                spotColor = HomePinkAccent,
            )
            .clip(cardShape)
            .border(1.5.dp, HomePinkAccent, cardShape)
            .testTag("home_header_pager"),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val bitmap = if (page == 0) pose1 else pose2
            Image(
                bitmap = bitmap,
                contentDescription = "Ilustrasi header ${page + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Fixed greeting box in top-right corner
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xB81A0615))
                .padding(horizontal = 9.dp, vertical = 5.dp),
        ) {
            Text(
                text = greeting,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = HomeMainText,
                textAlign = TextAlign.End,
            )
            Text(
                text = "Mau mengerjakan apa?",
                fontSize = 9.sp,
                color = Color(0xFFECD5E1),
                textAlign = TextAlign.End,
            )
        }

        // Fixed dot indicator in bottom-center
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
        ) {
            repeat(2) { index ->
                val isSelected = pagerState.currentPage == index
                val pillWidth by animateDpAsState(
                    targetValue = if (isSelected) 20.dp else 7.dp,
                    animationSpec = tween(durationMillis = 200),
                    label = "header_dot_width_$index",
                )
                Box(
                    modifier = Modifier
                        .height(7.dp)
                        .width(pillWidth)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) HomePinkAccent else Color.White.copy(alpha = 0.5f),
                        ),
                )
            }
        }
    }
}

@Composable
private fun CountdownCard(
    config: CountdownItemConfig,
    remaining: CountdownRemaining,
    iconBitmap: ImageBitmap,
    editIconBitmap: ImageBitmap,
    showExamplePrefix: Boolean,
    cardTag: String,
    editTag: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(18.dp)
    val dateLine = buildString {
        if (showExamplePrefix) append("Contoh: ")
        append(remaining.targetDay)
        append(' ')
        append(CountdownCalculator.monthName(remaining.targetMonth))
        append(' ')
        append(remaining.targetYear)
    }

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2D0B24), Color(0xFF1B0716)),
                ),
            )
            .border(1.dp, HomePinkAccent.copy(alpha = 0.42f), cardShape)
            .testTag(cardTag),
    ) {
        IconButton(
            onClick = onEditClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .minimumInteractiveComponentSize()
                .testTag(editTag),
        ) {
            Image(
                bitmap = editIconBitmap,
                contentDescription = "Atur ${config.name}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(16.dp),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 30.dp),
            ) {
                Image(
                    bitmap = iconBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = config.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = HomeCardPink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = remaining.days.toString(),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                color = HomeMainText,
            )

            Text(
                text = "hari lagi",
                fontSize = 12.sp,
                color = Color(0xFFCBB1BF),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "%02d : %02d : %02d".format(
                    remaining.hours,
                    remaining.minutes,
                    remaining.seconds,
                ),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFFFD8EC),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = dateLine,
                fontSize = 10.5.sp,
                color = Color(0xFF9F8192),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickAccessTile(
    item: QuickAccessItem,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "quick_access_scale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = item.onClick,
            )
            .padding(vertical = 4.dp)
            .testTag(item.testTag),
    ) {
        Image(
            bitmap = item.icon,
            contentDescription = item.label,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(56.dp)
                .aspectRatio(177f / 168f),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.label,
            fontSize = 13.sp,
            color = HomeMainText,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
