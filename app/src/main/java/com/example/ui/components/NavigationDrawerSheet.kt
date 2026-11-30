package com.example.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.Routes
import com.example.data.model.KafkaModelSheet
import com.example.ui.RouterStatus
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
import com.example.ui.theme.StatusWarning
import kotlin.math.roundToInt

private data class DrawerMenuSpec(
    val route: String?,
    val label: String,
    @DrawableRes val normalIconRes: Int,
    @DrawableRes val activeIconRes: Int,
    val testTag: String,
)

private val DrawerPrimaryItems = listOf(
    DrawerMenuSpec(
        route = Routes.HOME,
        label = "Home",
        normalIconRes = R.drawable.drawer_home_normal,
        activeIconRes = R.drawable.drawer_home_aktif,
        testTag = "drawer_item_home",
    ),
    DrawerMenuSpec(
        route = Routes.CHAT,
        label = "Chat",
        normalIconRes = R.drawable.drawer_chat_normal,
        activeIconRes = R.drawable.drawer_chat_aktif,
        testTag = "drawer_item_chat",
    ),
    DrawerMenuSpec(
        route = Routes.PERSONALITY,
        label = "Persona",
        normalIconRes = R.drawable.drawer_personality_normal,
        activeIconRes = R.drawable.drawer_personality_aktif,
        testTag = "drawer_item_persona",
    ),
    DrawerMenuSpec(
        route = Routes.STATS,
        label = "Statistik token",
        normalIconRes = R.drawable.drawer_statistik_normal,
        activeIconRes = R.drawable.drawer_statistik_aktif,
        testTag = "drawer_item_stats",
    ),
    DrawerMenuSpec(
        route = Routes.SECURITY,
        label = "Security",
        normalIconRes = R.drawable.drawer_security_normal,
        activeIconRes = R.drawable.drawer_security_aktif,
        testTag = "drawer_item_security",
    ),
)

@Composable
fun HamburgerMenuButton(
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Image(
            painter = painterResource(id = R.drawable.drawer_menu),
            contentDescription = "Buka menu navigasi",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(26.dp),
        )
    }
}

@Composable
fun AiSayaNavigationDrawerContent(
    currentRoute: String?,
    kafkaExpressionId: String,
    routerStatus: RouterStatus,
    todayUsedTokens: Long,
    dailyTokenLimit: Long,
    onSelectRoute: (String) -> Unit,
    onOpenHermesFiles: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenOpenCodeWeb: () -> Unit,
    onCheckStatus: () -> Unit,
    onCloseDrawer: () -> Unit,
) {
    val drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
    val avatarRes = KafkaModelSheet.expressionDrawable(kafkaExpressionId)
    val remainingPercent = (TokenBarMath.computeRemainingRatio(todayUsedTokens, dailyTokenLimit) * 100f)
        .roundToInt()
        .coerceIn(0, 100)

    ModalDrawerSheet(
        drawerContainerColor = Color.Transparent,
        drawerContentColor = MagentaText,
        drawerShape = drawerShape,
        modifier = Modifier
            .width(304.dp)
            .fillMaxHeight(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(drawerShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF280D21),
                            Color(0xFF1A0B17),
                            MagentaBg,
                        ),
                    ),
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MagentaPrimaryBright.copy(alpha = 0.78f),
                            MagentaGlowBorder.copy(alpha = 0.68f),
                            MagentaPrimaryBright.copy(alpha = 0.55f),
                        ),
                    ),
                    shape = drawerShape,
                ),
        ) {
            // Subtle bat-wing ornament in top-right corner matching drawer mockup
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(width = 148.dp, height = 100.dp),
            ) {
                val wing = Path().apply {
                    moveTo(size.width, 0f)
                    lineTo(size.width * 0.24f, size.height * 0.14f)
                    quadraticTo(size.width * 0.38f, size.height * 0.36f, size.width * 0.30f, size.height * 0.62f)
                    quadraticTo(size.width * 0.52f, size.height * 0.48f, size.width * 0.56f, size.height * 0.76f)
                    quadraticTo(size.width * 0.72f, size.height * 0.60f, size.width * 0.78f, size.height * 0.90f)
                    quadraticTo(size.width * 0.90f, size.height * 0.74f, size.width, size.height * 0.96f)
                    close()
                }
                drawPath(wing, color = MagentaBannerBg.copy(alpha = 0.45f))
                drawPath(wing, color = MagentaPrimaryBright.copy(alpha = 0.24f), style = Stroke(width = 1.3f))
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                val minSheetHeight = maxHeight

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minSheetHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 14.dp),
                ) {
                    // Drawer Header: Kafka avatar + AI Saya + REAL 9Router status + Close button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 14.dp),
                    ) {
                        Image(
                            painter = painterResource(id = avatarRes),
                            contentDescription = "Avatar Kafka",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = CircleShape,
                                    ambientColor = MagentaPrimaryBright,
                                    spotColor = MagentaPrimaryBright,
                                )
                                .clip(CircleShape)
                                .border(2.dp, MagentaPrimaryBright, CircleShape),
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Saya",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                ),
                                color = Color(0xFFFFBBE0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            DrawerLiveStatusRow(
                                status = routerStatus,
                                onClick = onCheckStatus,
                            )
                        }

                        IconButton(
                            onClick = onCloseDrawer,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("drawer_close_button"),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.drawer_tutup),
                                contentDescription = "Tutup menu",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MagentaGlowBorder.copy(alpha = 0.45f),
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    DrawerSectionLabel("MENU")
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        DrawerPrimaryItems.forEach { item ->
                            val selected = currentRoute == item.route
                            DrawerMenuRow(
                                label = item.label,
                                iconRes = if (selected) item.activeIconRes else item.normalIconRes,
                                selected = selected,
                                testTag = item.testTag,
                                onClick = {
                                    item.route?.let(onSelectRoute)
                                    onCloseDrawer()
                                },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    DrawerSectionLabel("ALAT")
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        DrawerMenuRow(
                            label = "File Hermes",
                            iconRes = R.drawable.drawer_folder_normal,
                            selected = false,
                            testTag = "drawer_tool_hermes",
                            onClick = {
                                onCloseDrawer()
                                onOpenHermesFiles()
                            },
                        )
                        DrawerMenuRow(
                            label = "Dashboard 9Router",
                            iconRes = R.drawable.drawer_dashboard_normal,
                            selected = false,
                            testTag = "drawer_tool_dashboard",
                            onClick = {
                                onCloseDrawer()
                                onOpenDashboard()
                            },
                        )
                        DrawerMenuRow(
                            label = "OpenCode Web",
                            iconRes = R.drawable.drawer_kode_normal,
                            selected = false,
                            testTag = "drawer_tool_opencode",
                            onClick = {
                                onCloseDrawer()
                                onOpenOpenCodeWeb()
                            },
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f, fill = true))
                    Spacer(modifier = Modifier.height(18.dp))

                    // Bottom Token Limit Card with REAL usage data + Pengaturan item
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MagentaCard.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MagentaGlowBorder.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectRoute(Routes.STATS)
                                onCloseDrawer()
                            }
                            .testTag("drawer_token_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Sisa token",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MagentaText,
                                )
                                Text(
                                    text = "$remainingPercent%",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MagentaText,
                                    modifier = Modifier.testTag("drawer_token_percent_text"),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            TokenLimitBar(
                                usedTokens = todayUsedTokens,
                                dailyLimit = dailyTokenLimit,
                                showSummaryText = false,
                                showWarningBanner = false,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        val settingsSelected = currentRoute == Routes.SETTINGS
                        DrawerMenuRow(
                            label = "Pengaturan",
                            iconRes = if (settingsSelected) {
                                R.drawable.drawer_pengaturan_aktif
                            } else {
                                R.drawable.drawer_pengaturan_normal
                            },
                            selected = settingsSelected,
                            testTag = "drawer_item_settings",
                            onClick = {
                                onSelectRoute(Routes.SETTINGS)
                                onCloseDrawer()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerLiveStatusRow(
    status: RouterStatus,
    onClick: () -> Unit,
) {
    val dotColor = when (status) {
        is RouterStatus.Connected -> StatusGreen
        is RouterStatus.Starting -> StatusWarning
        RouterStatus.Checking -> MagentaPrimaryBright
        is RouterStatus.Disconnected -> StatusError
    }
    val statusText = when (status) {
        is RouterStatus.Connected -> "9Router terhubung"
        is RouterStatus.Starting -> "Menyalakan 9Router…"
        RouterStatus.Checking -> "Memeriksa 9Router…"
        is RouterStatus.Disconnected -> "9Router terputus"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag("drawer_status_row"),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = MagentaTextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.5.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Medium,
        ),
        color = MagentaTextMuted,
        modifier = Modifier.padding(horizontal = 20.dp),
    )
}

@Composable
private fun DrawerMenuRow(
    label: String,
    @DrawableRes iconRes: Int,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val rowModifier = if (selected) {
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = MagentaPrimaryBright,
                spotColor = MagentaPrimaryBright,
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        MagentaPrimary.copy(alpha = 0.85f),
                        MagentaBannerBg.copy(alpha = 0.90f),
                        Color(0xFF3E1032),
                    ),
                ),
            )
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFF9BD4),
                        MagentaPrimaryBright,
                        MagentaGlowBorder,
                    ),
                ),
                shape = shape,
            )
    } else {
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = rowModifier
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag(testTag),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(21.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 15.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            ),
            color = MagentaText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
