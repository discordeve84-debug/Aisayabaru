package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StatsPeriodTab
import com.example.data.local.TokenStatsSummary
import com.example.ui.components.CrimsonTextFontFamily
import com.example.ui.components.DmSansFontFamily
import kotlin.math.roundToInt

internal object SettingsPalette {
    val BgDark = Color(0xFF12060F)
    val CardBg = Color(0xD11F0E1C) // rgba(31, 14, 28, 0.82)
    val CardBorder = Color(0xFF5A2D52)
    val SegBorder = Color(0xFF6E2352)
    val InputBg = Color(0xE0160914) // rgba(22, 9, 20, 0.88)
    val InputFocusBorder = Color(0xFFFF5CAB)
    val PillBg = Color(0xB8140812) // rgba(20, 8, 18, 0.72)
    val PillBorder = Color(0xFFA0386F)
    val PrimaryPink = Color(0xFFFF4FA8)
    val PrimaryPinkDeep = Color(0xFFC2185B)
    val PrimaryBorder = Color(0xFFFF6FB5)
    val SegGradStart = Color(0xFFF0519B)
    val SegGradEnd = Color(0xFFB8127A)
    val SwitchActiveTrack = Color(0xFFB8127A)
    val SwitchInactiveTrack = Color(0xFF1B0B19)
    val TitlePink = Color(0xFFFF8CC6)
    val IconPink = Color(0xFFFF6FB5)
    val BadgeBg = Color(0xFF5B1A45)
    val BadgeText = Color(0xFFFFD0E6)
    val TextPrimary = Color(0xFFFBEAF3)
    val TextLabel = Color(0xFFE6CFDC)
    val TextSub = Color(0xFFC9A8BB)
    val TextSubtitle = Color(0xFFC4A5B8)
    val TextMuted = Color(0xFFB895AA)
    val TextAxis = Color(0xFFA8869B)
    val SegInactive = Color(0xFFC3A6B8)
    val BarNormal = Color(0xFFD6246F)
    val BarPeak = Color(0xFFFF8CC6)
    val LocationActive = Color(0xFF4EE6A8)
}

object SettingsTokenBarMath {
    const val VIEWBOX_WIDTH = 1200f
    const val FILL_START_X = 250f
    const val FILL_SPAN_X = 820f
    const val EMPTY_THRESHOLD = 0.004f
    const val MAX_LIMIT_DIGITS = 12

    fun computeRemainingTokens(usedTokens: Long, dailyLimit: Long): Long {
        if (dailyLimit <= 0L) return 0L
        return (dailyLimit - usedTokens.coerceAtLeast(0L)).coerceAtLeast(0L)
    }

    fun computeRemainingRatio(usedTokens: Long, dailyLimit: Long): Float {
        if (dailyLimit <= 0L) return 0f
        val remaining = computeRemainingTokens(usedTokens, dailyLimit)
        return (remaining.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f)
    }

    fun isEmptyBar(remainingRatio: Float): Boolean =
        remainingRatio.coerceIn(0f, 1f) <= EMPTY_THRESHOLD

    fun computeVisibleRightRatio(remainingRatio: Float): Float {
        val clamped = remainingRatio.coerceIn(0f, 1f)
        return (FILL_START_X + FILL_SPAN_X * clamped) / VIEWBOX_WIDTH
    }

    fun computeRemainingPercent(remainingRatio: Float): Int =
        (remainingRatio.coerceIn(0f, 1f) * 100f).roundToInt().coerceIn(0, 100)

    fun filterLimitDigits(raw: String): String =
        raw.filter { it.isDigit() }.take(MAX_LIMIT_DIGITS)

    fun formatWithDotThousands(value: Long): String {
        val digits = value.coerceAtLeast(0L).toString()
        return insertDotSeparators(digits)
    }

    fun insertDotSeparators(digits: String): String {
        if (digits.length <= 3) return digits
        val sb = StringBuilder(digits.length + digits.length / 3)
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                sb.append('.')
            }
            sb.append(digits[i])
            count++
        }
        return sb.reverse().toString()
    }
}

class IndonesianThousandsVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        if (digits.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }
        val formatted = SettingsTokenBarMath.insertDotSeparators(digits)
        val origToTrans = IntArray(digits.length + 1)
        val transToOrig = IntArray(formatted.length + 1)

        var origIdx = 0
        for (transIdx in formatted.indices) {
            transToOrig[transIdx] = origIdx
            if (formatted[transIdx] != '.') {
                origToTrans[origIdx] = transIdx
                origIdx++
            }
        }
        origToTrans[digits.length] = formatted.length
        transToOrig[formatted.length] = digits.length

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                origToTrans[offset.coerceIn(0, digits.length)]

            override fun transformedToOriginal(offset: Int): Int =
                transToOrig[offset.coerceIn(0, formatted.length)]
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

@Composable
internal fun SettingsGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SettingsPalette.CardBg,
        border = BorderStroke(1.dp, SettingsPalette.CardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            content()
        }
    }
}

@Composable
internal fun SettingsLimitTokenCard(
    usedTokens: Long,
    limitInput: String,
    onLimitInputChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val liveLimit = limitInput.toLongOrNull() ?: 0L
    val remainingTokens = SettingsTokenBarMath.computeRemainingTokens(usedTokens, liveLimit)
    val remainingRatio = SettingsTokenBarMath.computeRemainingRatio(usedTokens, liveLimit)
    val isEmpty = SettingsTokenBarMath.isEmptyBar(remainingRatio)
    val remainingPercent = SettingsTokenBarMath.computeRemainingPercent(remainingRatio)
    val visibleRightRatio = SettingsTokenBarMath.computeVisibleRightRatio(remainingRatio)

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val thousandsTransformation = remember { IndonesianThousandsVisualTransformation() }

    SettingsGlassCard(modifier = modifier.testTag("settings_limit_card")) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
        ) {
            DashboardBarsIcon(
                tint = SettingsPalette.IconPink,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(9.dp))
            Text(
                text = "Limit token hari ini",
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = SettingsPalette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SettingsPalette.BadgeBg)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
                    .testTag("settings_token_percent_badge"),
            ) {
                Text(
                    text = "$remainingPercent%",
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = SettingsPalette.BadgeText,
                )
            }
        }

        // Bar limit (rasio 4:1, potong lurus tegak dari kiri)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f)
                .testTag("settings_token_limit_bar"),
        ) {
            if (!isEmpty) {
                Image(
                    painter = painterResource(id = R.drawable.bar_loading_latar),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
                Image(
                    painter = painterResource(id = R.drawable.bar_loading_isi_penuh),
                    contentDescription = "Sisa token harian $remainingPercent persen",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            val clipRight = (size.width * visibleRightRatio).coerceIn(0f, size.width)
                            clipRect(
                                left = 0f,
                                top = 0f,
                                right = clipRight,
                                bottom = size.height,
                            ) {
                                this@drawWithContent.drawContent()
                            }
                        },
                )
                Image(
                    painter = painterResource(id = R.drawable.bar_loading_bingkai),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.bar_loading_kosong),
                    contentDescription = "Sisa token harian habis",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = SettingsTokenBarMath.formatWithDotThousands(remainingTokens),
                fontFamily = CrimsonTextFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 29.sp,
                color = SettingsPalette.TextPrimary,
                modifier = Modifier
                    .alignByBaseline()
                    .testTag("settings_token_remaining_text"),
            )
            Text(
                text = "sisa dari ${SettingsTokenBarMath.formatWithDotThousands(liveLimit)} token",
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = SettingsPalette.TextSub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alignByBaseline(),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Limit token per hari",
            fontFamily = DmSansFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            color = SettingsPalette.TextLabel,
            modifier = Modifier.padding(start = 2.dp, bottom = 6.dp),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SettingsPalette.InputBg)
                .border(
                    width = 1.dp,
                    color = if (isFocused) SettingsPalette.InputFocusBorder else SettingsPalette.CardBorder,
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(horizontal = 14.dp),
        ) {
            BasicTextField(
                value = limitInput,
                onValueChange = { incoming ->
                    onLimitInputChange(SettingsTokenBarMath.filterLimitDigits(incoming))
                },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontSize = 15.sp,
                    color = Color.White,
                ),
                cursorBrush = SolidColor(SettingsPalette.InputFocusBorder),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = thousandsTransformation,
                interactionSource = interactionSource,
                decorationBox = { innerTextField ->
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (limitInput.isEmpty()) {
                            Text(
                                text = "0",
                                fontFamily = DmSansFontFamily,
                                fontSize = 15.sp,
                                color = SettingsPalette.TextAxis,
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_daily_limit_input"),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "token",
                fontFamily = DmSansFontFamily,
                fontSize = 12.sp,
                color = SettingsPalette.TextMuted,
            )
        }
    }
}

@Composable
internal fun SettingsUsageStatsCard(
    selectedTab: StatsPeriodTab,
    summary: TokenStatsSummary,
    onSelectTab: (StatsPeriodTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val averageLabel = if (selectedTab == StatsPeriodTab.HARIAN) {
        "Rata-rata / 3 jam"
    } else {
        "Rata-rata / hari"
    }
    val rawMax = summary.buckets.maxOfOrNull { it.totalTokens } ?: 0L

    SettingsGlassCard(modifier = modifier.testTag("settings_usage_stats_card")) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
        ) {
            StatsBarsIcon(
                tint = SettingsPalette.IconPink,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(9.dp))
            Text(
                text = "Statistik pemakaian",
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = SettingsPalette.TextPrimary,
            )
        }

        // Segmented selector: Harian | Mingguan | Bulanan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .border(1.dp, SettingsPalette.SegBorder, RoundedCornerShape(13.dp))
                .padding(3.dp),
        ) {
            StatsPeriodTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val segModifier = if (isSelected) {
                    Modifier.background(
                        brush = Brush.horizontalGradient(
                            listOf(SettingsPalette.SegGradStart, SettingsPalette.SegGradEnd),
                        ),
                        shape = RoundedCornerShape(10.dp),
                    )
                } else {
                    Modifier
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .then(segModifier)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelectTab(tab) },
                        )
                        .testTag("settings_stats_tab_${tab.name.lowercase()}"),
                ) {
                    Text(
                        text = tab.label,
                        fontFamily = DmSansFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.5.sp,
                        color = if (isSelected) Color.White else SettingsPalette.SegInactive,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(11.dp))

        // 3 KPI numbers: Total, Rata-rata, Tertinggi
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            StatsKpiColumn(
                label = "Total",
                value = SettingsTokenBarMath.formatWithDotThousands(summary.totalTokens),
                testTag = "settings_stats_total_text",
                modifier = Modifier.weight(1f),
            )
            StatsKpiColumn(
                label = averageLabel,
                value = SettingsTokenBarMath.formatWithDotThousands(summary.averageTokens),
                testTag = "settings_stats_avg_text",
                modifier = Modifier.weight(1f),
            )
            StatsKpiColumn(
                label = "Tertinggi",
                value = SettingsTokenBarMath.formatWithDotThousands(summary.highestTokens),
                testTag = "settings_stats_peak_text",
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bar chart (height 104.dp + bottom hairline)
        val buckets = summary.buckets
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = buckets.size
                    if (count > 0) {
                        val gapPx = 3.dp.toPx()
                        val totalGaps = gapPx * (count - 1).coerceAtLeast(0)
                        val barWidth = ((size.width - totalGaps) / count.toFloat()).coerceAtLeast(1f)
                        val minBarPx = 2.dp.toPx()
                        val radiusPx = 4.dp.toPx().coerceAtMost(barWidth / 2f)

                        clipRect(left = 0f, top = 0f, right = size.width, bottom = size.height) {
                            buckets.forEachIndexed { index, bucket ->
                                val x = index * (barWidth + gapPx)
                                val fraction = if (rawMax > 0L) {
                                    (bucket.totalTokens.toFloat() / rawMax.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                                val barHeight = (size.height * fraction).coerceAtLeast(minBarPx)
                                val y = size.height - barHeight
                                val color = if (bucket.isHighest && rawMax > 0L) {
                                    SettingsPalette.BarPeak
                                } else {
                                    SettingsPalette.BarNormal
                                }

                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, barHeight + radiusPx),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                )
                            }
                        }
                    }
                    // Bottom hairline
                    drawLine(
                        color = SettingsPalette.CardBorder,
                        start = Offset(0f, size.height - 0.5.dp.toPx()),
                        end = Offset(size.width, size.height - 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Axis labels
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val lastIndex = buckets.lastIndex
                buckets.forEachIndexed { index, bucket ->
                    val axisLabel = when (selectedTab) {
                        StatsPeriodTab.HARIAN -> bucket.label.take(2)
                        StatsPeriodTab.MINGGUAN -> bucket.label
                        StatsPeriodTab.BULANAN -> {
                            val show = index == lastIndex ||
                                (index % 5 == 0 && (lastIndex - index) >= 2)
                            if (show) bucket.label else ""
                        }
                    }
                    Text(
                        text = axisLabel,
                        fontFamily = DmSansFontFamily,
                        fontSize = 9.5.sp,
                        color = SettingsPalette.TextAxis,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsKpiColumn(
    label: String,
    value: String,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontFamily = DmSansFontFamily,
            fontSize = 10.5.sp,
            color = SettingsPalette.TextAxis,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            fontFamily = DmSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = SettingsPalette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
internal fun SettingsMenuIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.9f * sx
        drawLine(tint, Offset(3f * sx, 6f * sy), Offset(21f * sx, 6f * sy), strokeWidth, StrokeCap.Round)
        drawLine(tint, Offset(3f * sx, 12f * sy), Offset(21f * sx, 12f * sy), strokeWidth, StrokeCap.Round)
        drawLine(tint, Offset(3f * sx, 18f * sy), Offset(15f * sx, 18f * sy), strokeWidth, StrokeCap.Round)
    }
}

@Composable
internal fun DashboardBarsIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 3.8f * sx
        drawLine(tint, Offset(5f * sx, 20f * sy), Offset(5f * sx, 12f * sy), strokeWidth, StrokeCap.Round)
        drawLine(tint, Offset(12f * sx, 20f * sy), Offset(12f * sx, 4f * sy), strokeWidth, StrokeCap.Round)
        drawLine(tint, Offset(19f * sx, 20f * sy), Offset(19f * sx, 9f * sy), strokeWidth, StrokeCap.Round)
    }
}

@Composable
internal fun StatsBarsIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(width = 1.9f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRect(tint, topLeft = Offset(4f * sx, 12f * sy), size = Size(3.5f * sx, 9f * sy), style = stroke)
        drawRect(tint, topLeft = Offset(10.3f * sx, 4f * sy), size = Size(3.4f * sx, 17f * sy), style = stroke)
        drawRect(tint, topLeft = Offset(16.5f * sx, 9f * sy), size = Size(3.5f * sx, 12f * sy), style = stroke)
    }
}

@Composable
internal fun PowerGlyphIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.9f * sx
        drawLine(tint, Offset(12f * sx, 3f * sy), Offset(12f * sx, 11f * sy), strokeWidth, StrokeCap.Round)
        drawArc(
            color = tint,
            startAngle = -52f,
            sweepAngle = 284f,
            useCenter = false,
            topLeft = Offset(4f * sx, 5f * sy),
            size = Size(16f * sx, 16f * sy),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

@Composable
internal fun LocationPinIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val stroke = Stroke(width = 1.9f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(12f * sx, 21f * sy)
            cubicTo(16f * sx, 17.5f * sy, 19f * sx, 13.5f * sy, 19f * sx, 9.5f * sy)
            cubicTo(19f * sx, 5.6f * sy, 15.9f * sx, 2.5f * sy, 12f * sx, 2.5f * sy)
            cubicTo(8.1f * sx, 2.5f * sy, 5f * sx, 5.6f * sy, 5f * sx, 9.5f * sy)
            cubicTo(5f * sx, 13.5f * sy, 8f * sx, 17.5f * sy, 12f * sx, 21f * sy)
            close()
        }
        drawPath(path, color = tint, style = stroke)
        drawCircle(
            color = tint,
            radius = 2.5f * sx,
            center = Offset(12f * sx, 9.5f * sy),
            style = stroke,
        )
    }
}

@Composable
internal fun CodeSlashesIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.9f * sx
        val left = Path().apply {
            moveTo(8f * sx, 7f * sy)
            lineTo(3f * sx, 12f * sy)
            lineTo(8f * sx, 17f * sy)
        }
        val right = Path().apply {
            moveTo(16f * sx, 7f * sy)
            lineTo(21f * sx, 12f * sy)
            lineTo(16f * sx, 17f * sy)
        }
        drawPath(left, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(right, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(14f * sx, 4f * sy), Offset(10f * sx, 20f * sy), strokeWidth, StrokeCap.Round)
    }
}

@Composable
internal fun TerminalGlyphIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val strokeWidth = 1.9f * sx
        drawRoundRect(
            color = tint,
            topLeft = Offset(3f * sx, 4.5f * sy),
            size = Size(18f * sx, 15f * sy),
            cornerRadius = CornerRadius(3f * sx, 3f * sy),
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
        )
        val chevron = Path().apply {
            moveTo(7.5f * sx, 10f * sy)
            lineTo(10.5f * sx, 12.5f * sy)
            lineTo(7.5f * sx, 15f * sy)
        }
        drawPath(chevron, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(13f * sx, 15f * sy), Offset(17f * sx, 15f * sy), strokeWidth, StrokeCap.Round)
    }
}
