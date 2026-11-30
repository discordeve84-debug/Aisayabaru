package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.KafkaModelSheet
import com.example.data.security.ScanCardStatus
import com.example.data.security.SecurityCheckId
import com.example.data.security.SecurityCheckResult
import com.example.data.security.SecurityScanRecord
import com.example.data.security.SecurityScreenPhase
import com.example.data.security.SecuritySeverity
import com.example.data.security.SecurityUiState
import com.example.ui.components.GothicAtmosphereBackdrop
import com.example.ui.components.WingOrnamentMode
import com.example.ui.theme.MagentaAccentText
import com.example.ui.theme.MagentaBg
import com.example.ui.theme.MagentaCard
import com.example.ui.theme.MagentaInputBg
import com.example.ui.theme.MagentaOutlineButtonBorder
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.MagentaPrimaryBright
import com.example.ui.theme.MagentaPrimaryDeep
import com.example.ui.theme.MagentaSecurityBorder
import com.example.ui.theme.MagentaText
import com.example.ui.theme.MagentaTextMuted
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusSecurityDanger
import com.example.ui.theme.StatusSecurityWarning

@Composable
fun SecurityScreen(
    uiState: SecurityUiState,
    kafkaExpressionId: String,
    onBackClick: () -> Unit,
    onStartScan: () -> Unit,
    onCancelScan: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val avatarRes = KafkaModelSheet.expressionDrawable(kafkaExpressionId)
    val scrollState = rememberScrollState()

    var activeDetailCheck by remember { mutableStateOf<SecurityCheckId?>(null) }
    var showAdviceSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var activeReportRecord by remember { mutableStateOf<SecurityScanRecord?>(null) }
    var showReportSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MagentaBg),
    ) {
        GothicAtmosphereBackdrop(
            wingMode = WingOrnamentMode.TOP_RIGHT_ONLY,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Header: Back, Kafka avatar, "Security" title, "Laporan" pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("security_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali ke Home",
                        tint = MagentaText,
                    )
                }

                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = "Avatar Kafka",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, MagentaPrimaryBright, CircleShape),
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Security",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MagentaText,
                    )
                    Text(
                        text = "Kafka • kafka",
                        style = MaterialTheme.typography.bodySmall,
                        color = MagentaTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MagentaInputBg.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MagentaSecurityBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            activeReportRecord = uiState.latestResult ?: uiState.history.firstOrNull()
                            showReportSheet = true
                        }
                        .testTag("security_report_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.sec_laporan),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(MagentaText),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Laporan",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MagentaText,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Center Hero Emblem / Status
            SecurityHeroSection(uiState = uiState)

            Spacer(modifier = Modifier.height(14.dp))

            // 5 Security Check Cards
            val resultsById = remember(uiState.latestResult) {
                uiState.latestResult?.items?.associateBy { it.checkId }.orEmpty()
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SecurityCheckId.entries.forEach { checkId ->
                    val checkResult = resultsById[checkId]
                    val cardStatus = uiState.cardStates[checkId] ?: ScanCardStatus.WAITING
                    SecurityCheckCard(
                        checkId = checkId,
                        phase = uiState.phase,
                        scanCardStatus = cardStatus,
                        result = checkResult,
                        onClick = { activeDetailCheck = checkId },
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Action Buttons per state
            when (uiState.phase) {
                SecurityScreenPhase.READY -> {
                    SecurityPrimaryButton(
                        text = "Mulai pindai",
                        drawableRes = R.drawable.sec_pindai,
                        onClick = onStartScan,
                        testTag = "security_start_scan_button",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SecuritySecondaryButton(
                        text = "Riwayat pindai",
                        drawableRes = R.drawable.sec_laporan,
                        onClick = { showHistorySheet = true },
                        testTag = "security_history_button",
                    )
                }

                SecurityScreenPhase.SCANNING -> {
                    SecurityPrimaryButton(
                        text = "Batalkan pindai",
                        drawableRes = null,
                        onClick = onCancelScan,
                        testTag = "security_cancel_scan_button",
                    )
                }

                SecurityScreenPhase.RESULT -> {
                    SecurityPrimaryButton(
                        text = "Lihat saran perbaikan",
                        drawableRes = R.drawable.sec_laporan,
                        onClick = { showAdviceSheet = true },
                        testTag = "security_advice_button",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SecuritySecondaryButton(
                        text = "Pindai ulang",
                        drawableRes = R.drawable.sec_pindai,
                        onClick = onStartScan,
                        testTag = "security_rescan_button",
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    activeDetailCheck?.let { checkId ->
        val itemResult = uiState.latestResult?.items?.firstOrNull { it.checkId == checkId }
        SecurityCheckDetailDialog(
            checkId = checkId,
            result = itemResult,
            onDismiss = { activeDetailCheck = null },
        )
    }

    if (showAdviceSheet) {
        val latest = uiState.latestResult ?: uiState.history.firstOrNull()
        if (latest != null) {
            SecurityAdviceSheet(
                record = latest,
                onDismiss = { showAdviceSheet = false },
            )
        } else {
            showAdviceSheet = false
        }
    }

    if (showHistorySheet) {
        SecurityHistorySheet(
            history = uiState.history,
            onSelectRecord = { record ->
                showHistorySheet = false
                activeReportRecord = record
                showReportSheet = true
            },
            onDismiss = { showHistorySheet = false },
        )
    }

    if (showReportSheet) {
        SecurityReportSheet(
            record = activeReportRecord,
            onCopied = { msg -> onShowMessage(msg) },
            onDismiss = { showReportSheet = false },
        )
    }
}

@Composable
private fun SecurityHeroSection(uiState: SecurityUiState) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        when (uiState.phase) {
            SecurityScreenPhase.READY -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(164.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.loading_ring),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Image(
                        painter = painterResource(id = R.drawable.loading_tengah),
                        contentDescription = "Siap memindai",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(92.dp),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Siap memindai",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                    ),
                    color = MagentaAccentText,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Periksa kemungkinan celah di aplikasi Anda",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MagentaTextMuted,
                    textAlign = TextAlign.Center,
                )
            }

            SecurityScreenPhase.SCANNING -> {
                val infiniteTransition = rememberInfiniteTransition(label = "security_scan_ring")
                val rotation by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1800, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                    label = "ring_rotation",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(164.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.loading_ring),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationZ = rotation },
                    )
                    Image(
                        painter = painterResource(id = R.drawable.loading_tengah),
                        contentDescription = "Sedang memindai",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(92.dp),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Memindai... ${uiState.progressPercent}%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                    ),
                    color = MagentaAccentText,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.currentStepLabel.ifBlank { "Memeriksa keamanan…" },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MagentaTextMuted,
                    textAlign = TextAlign.Center,
                )
            }

            SecurityScreenPhase.RESULT -> {
                val record = uiState.latestResult
                val overallSeverity = record?.overallSeverity ?: SecuritySeverity.TIDAK_BISA_DIPERIKSA
                val statusDrawable = when (overallSeverity) {
                    SecuritySeverity.AMAN -> R.drawable.status_aman
                    SecuritySeverity.BAHAYA -> R.drawable.status_bahaya
                    SecuritySeverity.WASPADA, SecuritySeverity.TIDAK_BISA_DIPERIKSA -> R.drawable.status_waspada
                }
                val titleColor = when (overallSeverity) {
                    SecuritySeverity.AMAN -> StatusGreen
                    SecuritySeverity.BAHAYA -> StatusSecurityDanger
                    SecuritySeverity.WASPADA, SecuritySeverity.TIDAK_BISA_DIPERIKSA -> StatusSecurityWarning
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(152.dp),
                ) {
                    Image(
                        painter = painterResource(id = statusDrawable),
                        contentDescription = record?.overallTitle ?: "Hasil pindai",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = record?.overallTitle ?: "Pemeriksaan selesai",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                    ),
                    color = titleColor,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = record?.summaryLine.orEmpty(),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MagentaTextMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SecurityCheckCard(
    checkId: SecurityCheckId,
    phase: SecurityScreenPhase,
    scanCardStatus: ScanCardStatus,
    result: SecurityCheckResult?,
    onClick: () -> Unit,
) {
    val iconRes = when (checkId) {
        SecurityCheckId.ROUTER -> R.drawable.sec_jaringan
        SecurityCheckId.API_KEY -> R.drawable.sec_apikey
        SecurityCheckId.PERMISSIONS -> R.drawable.sec_izin
        SecurityCheckId.HERMES_FOLDER -> R.drawable.sec_folder
        SecurityCheckId.APP_CODE -> R.drawable.sec_kode
    }

    val subtitle = when (phase) {
        SecurityScreenPhase.RESULT -> result?.cardSubtitle ?: checkId.defaultSubtitle
        else -> checkId.defaultSubtitle
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MagentaCard.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MagentaSecurityBorder),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("security_card_${checkId.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = checkId.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MagentaText,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MagentaTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

            when (phase) {
                SecurityScreenPhase.READY -> {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Lihat detail ${checkId.title}",
                        tint = MagentaAccentText,
                        modifier = Modifier.size(20.dp),
                    )
                }

                SecurityScreenPhase.SCANNING -> {
                    val statusColor = when (scanCardStatus) {
                        ScanCardStatus.WAITING -> MagentaTextMuted
                        ScanCardStatus.CHECKING -> MagentaAccentText
                        ScanCardStatus.DONE -> StatusGreen
                    }
                    Text(
                        text = scanCardStatus.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = statusColor,
                    )
                }

                SecurityScreenPhase.RESULT -> {
                    val sev = result?.severity ?: SecuritySeverity.TIDAK_BISA_DIPERIKSA
                    val badgeText = when (sev) {
                        SecuritySeverity.AMAN -> "✓ Aman"
                        SecuritySeverity.WASPADA -> "! Waspada"
                        SecuritySeverity.BAHAYA -> "✕ Bahaya"
                        SecuritySeverity.TIDAK_BISA_DIPERIKSA -> "! Tidak bisa diperiksa"
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = severityColor(sev),
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun SecurityPrimaryButton(
    text: String,
    @DrawableRes drawableRes: Int?,
    onClick: () -> Unit,
    testTag: String,
) {
    val gradient = Brush.verticalGradient(
        colors = listOf(MagentaPrimaryBright, MagentaPrimary, MagentaPrimaryDeep),
    )
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MagentaText,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .border(
                width = 1.2.dp,
                color = MagentaPrimaryBright.copy(alpha = 0.78f),
                shape = RoundedCornerShape(16.dp),
            )
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            if (drawableRes != null) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MagentaText),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun SecuritySecondaryButton(
    text: String,
    @DrawableRes drawableRes: Int,
    onClick: () -> Unit,
    testTag: String,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MagentaOutlineButtonBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MagentaInputBg.copy(alpha = 0.92f),
            contentColor = MagentaText,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag(testTag),
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MagentaText),
            modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MagentaText,
        )
    }
}
