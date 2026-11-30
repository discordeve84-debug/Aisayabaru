package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.KafkaModelSheet
import com.example.data.settings.AppSettings
import com.example.data.settings.HomeImageMode
import com.example.ui.RouterStatus
import com.example.ui.components.DarkOutlinedPillButton
import com.example.ui.components.GothicAtmosphereBackdrop
import com.example.ui.components.GothicStarEmblem
import com.example.ui.components.HamburgerMenuButton
import com.example.ui.components.LiveConnectionIndicator
import com.example.ui.components.MagentaPillButton
import com.example.ui.components.WingOrnamentMode
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaBannerBg
import com.example.ui.theme.MagentaBg
import com.example.ui.theme.MagentaBorder
import com.example.ui.theme.MagentaCard
import com.example.ui.theme.MagentaGlowBorder
import com.example.ui.theme.MagentaInputBg
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.MagentaPrimaryBright
import com.example.ui.theme.MagentaText
import com.example.ui.theme.MagentaTextMuted
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusGreen
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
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
    onOpenHermesFiles: () -> Unit,
    onSelectImagePreset: (HomeImageMode) -> Unit,
    onSelectKafkaExpression: (String) -> Unit,
    onPickCustomImageUri: (android.net.Uri) -> Unit,
    onBeforeSystemPicker: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showImageOptionsSheet by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickCustomImageUri(uri)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "character_float")
    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_y",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MagentaBg),
    ) {
        val viewportHeight = maxHeight

        GothicAtmosphereBackdrop(
            wingMode = WingOrnamentMode.BOTH,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = viewportHeight)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .heightIn(min = (viewportHeight - 24.dp).coerceAtLeast(0.dp)),
            ) {
                // Header with top-left hamburger + centered emblem and app title
                val appTitle = stringResource(id = R.string.app_name)
                Box(modifier = Modifier.fillMaxWidth()) {
                    HamburgerMenuButton(
                        onClick = onMenuClick,
                        testTag = "home_menu_button",
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            GothicStarEmblem(size = 38.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = appTitle,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 32.sp,
                                    color = Color(0xFFFFD8EC),
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Asisten pribadi di HP Anda",
                            style = MaterialTheme.typography.bodySmall,
                            color = MagentaTextMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Status Pill (clickable to re-check)
                LiveConnectionIndicator(
                    status = routerStatus,
                    compact = false,
                    onClick = onCheckStatus,
                    testTag = "home_status_pill",
                )

                AnimatedVisibility(visible = termuxPermissionDenied) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 8.dp),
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
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                AnimatedVisibility(
                    visible = !termuxPermissionDenied &&
                        termuxErrorMessage == null &&
                        routerStatus is RouterStatus.Disconnected,
                ) {
                    Text(
                        text = "Buka Termux, ketik ai, pilih 1 atau 2",
                        style = MaterialTheme.typography.labelMedium,
                        color = MagentaAccentText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Character Banner matching mockup (tapping opens model/gallery picker cleanly)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = true)
                        .heightIn(min = 240.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(MagentaBg, Color(0xFF281022), MagentaBannerBg),
                            ),
                        )
                        .border(1.dp, MagentaGlowBorder.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
                        .clickable { showImageOptionsSheet = true }
                        .testTag("home_character_card"),
                ) {
                    // Glowing gothic magic ring platform beneath feet matching mockup
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(110.dp),
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.72f
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    MagentaPrimaryBright.copy(alpha = 0.42f),
                                    MagentaBannerBg.copy(alpha = 0.25f),
                                    Color.Transparent,
                                ),
                                center = Offset(cx, cy),
                                radius = size.width * 0.46f,
                            ),
                            topLeft = Offset(cx - size.width * 0.42f, cy - 30f),
                            size = Size(size.width * 0.84f, 60f),
                        )
                        drawOval(
                            color = MagentaPrimaryBright.copy(alpha = 0.42f),
                            topLeft = Offset(cx - size.width * 0.34f, cy - 14f),
                            size = Size(size.width * 0.68f, 28f),
                            style = Stroke(width = 2.2f),
                        )
                    }

                    val imageModifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .offset(y = floatOffsetDp.dp)

                    val customFileExists = settings.homeImageMode == HomeImageMode.CUSTOM &&
                        !settings.customHomeImagePath.isNullOrBlank() &&
                        File(settings.customHomeImagePath).exists()

                    when {
                        customFileExists -> {
                            AsyncImage(
                                model = File(settings.customHomeImagePath.orEmpty()),
                                contentDescription = "Karakter $appTitle",
                                contentScale = ContentScale.Fit,
                                modifier = imageModifier,
                            )
                        }
                        settings.homeImageMode == HomeImageMode.CHIBI -> {
                            Image(
                                painter = painterResource(id = R.drawable.kafka_chibi),
                                contentDescription = "Karakter Chibi Kafka",
                                contentScale = ContentScale.Fit,
                                modifier = imageModifier,
                            )
                        }
                        settings.homeImageMode == HomeImageMode.SHEET -> {
                            Image(
                                painter = painterResource(id = R.drawable.model_sheet),
                                contentDescription = "Model sheet Kafka",
                                contentScale = ContentScale.Fit,
                                modifier = imageModifier,
                            )
                        }
                        else -> {
                            Image(
                                painter = painterResource(id = R.drawable.home_karakter),
                                contentDescription = "Karakter Kafka",
                                contentScale = ContentScale.Fit,
                                modifier = imageModifier,
                            )
                        }
                    }

                    // Soft top & bottom vignette fade so character artwork blends into frame
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(34.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(MagentaBg, Color.Transparent),
                                ),
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, MagentaBannerBg.copy(alpha = 0.85f)),
                                ),
                            ),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Action Buttons matching mockup
                MagentaPillButton(
                    text = "Mulai chat",
                    onClick = onStartChat,
                    icon = Icons.Rounded.ChatBubbleOutline,
                    testTag = "home_start_chat_button",
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(10.dp))

                DarkOutlinedPillButton(
                    text = "Buka file Hermes",
                    onClick = onOpenHermesFiles,
                    icon = Icons.Outlined.FolderOpen,
                    testTag = "home_open_hermes_button",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showImageOptionsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showImageOptionsSheet = false },
            sheetState = sheetState,
            containerColor = MagentaCard,
            contentColor = MagentaText,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "Model Sheet & Karakter (${KafkaModelSheet.CHARACTER_NAME})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${KafkaModelSheet.CHARACTER_ROLE} • ${KafkaModelSheet.CHARACTER_RACE} • ${KafkaModelSheet.CHARACTER_HEIGHT} • ${KafkaModelSheet.CHARACTER_THEME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MagentaAccentText,
                )
                Text(
                    text = KafkaModelSheet.CHARACTER_BIO,
                    style = MaterialTheme.typography.bodySmall,
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Ekspresi Avatar Chat",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(KafkaModelSheet.expressions, key = { it.id }) { expr ->
                        val isSelected = settings.kafkaExpressionId == expr.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) MagentaBannerBg.copy(alpha = 0.6f) else MagentaInputBg)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MagentaPrimaryBright else MagentaBorder,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { onSelectKafkaExpression(expr.id) }
                                .padding(8.dp),
                        ) {
                            Image(
                                painter = painterResource(id = expr.drawableRes),
                                contentDescription = expr.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = expr.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MagentaText else MagentaTextMuted,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tampilan Layar Home",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                )

                HomeImageOptionRow(
                    icon = Icons.Outlined.PhotoLibrary,
                    title = "Pilih gambar dari galeri",
                    subtitle = "Gunakan foto atau ilustrasi dari perangkat Anda",
                    selected = settings.homeImageMode == HomeImageMode.CUSTOM,
                    onClick = {
                        showImageOptionsSheet = false
                        onBeforeSystemPicker()
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )
                HomeImageOptionRow(
                    icon = Icons.Rounded.Person,
                    title = "Karakter utama (Kafka)",
                    subtitle = "Tampilan penuh karakter Kafka",
                    selected = settings.homeImageMode == HomeImageMode.DEFAULT,
                    onClick = {
                        onSelectImagePreset(HomeImageMode.DEFAULT)
                        showImageOptionsSheet = false
                    },
                )
                HomeImageOptionRow(
                    icon = Icons.Rounded.Face,
                    title = "Chibi turnaround",
                    subtitle = "Tampilan chibi Kafka dari model sheet",
                    selected = settings.homeImageMode == HomeImageMode.CHIBI,
                    onClick = {
                        onSelectImagePreset(HomeImageMode.CHIBI)
                        showImageOptionsSheet = false
                    },
                )
                HomeImageOptionRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Model sheet lengkap",
                    subtitle = "Lembar referensi lengkap Kafka",
                    selected = settings.homeImageMode == HomeImageMode.SHEET,
                    onClick = {
                        onSelectImagePreset(HomeImageMode.SHEET)
                        showImageOptionsSheet = false
                    },
                )
            }
        }
    }
}

@Composable
private fun HomeImageOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MagentaBannerBg.copy(alpha = 0.45f) else MagentaInputBg,
        border = BorderStroke(1.dp, if (selected) MagentaPrimary else MagentaBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MagentaAccentText,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
