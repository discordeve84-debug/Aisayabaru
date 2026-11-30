package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StatsBucket
import com.example.data.local.StatsPeriodTab
import com.example.data.local.TokenStatsCalculator
import com.example.data.local.TokenStatsSummary
import kotlin.math.ceil

private val StatsBackground = Color(0xFF170A14)
private val StatsCardColor = Color(0xFF261022)
private val StatsBarColor = Color(0xFFD6246E)
private val StatsBarHighestColor = Color(0xFFFF8BC4)
private val StatsTextColor = Color(0xFFFFF1F7)
private val StatsLabelColor = Color(0xFFCDB0C1)
private val StatsCardCorner = CutCornerShape(14.dp)
private val StatsCardBorderBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFF3A7CE),
        Color(0xFF8E2B61),
        Color(0xFF5D1C42),
    ),
)

@Composable
fun TokenStatsScreen(
    selectedTab: StatsPeriodTab,
    periodOffset: Int,
    summary: TokenStatsSummary,
    onSelectTab: (StatsPeriodTab) -> Unit,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        onBackClick()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StatsBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Top Header with back button + winged star emblem + title matching template_*.png
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("stats_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali ke Pengaturan",
                        tint = StatsTextColor,
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp),
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Statistik ${selectedTab.label}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = StatsTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = summary.periodSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = StatsLabelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Tabs: Harian, Mingguan, Bulanan
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                StatsPeriodTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Surface(
                        shape = StatsCardCorner,
                        color = if (isSelected) StatsBarColor else StatsCardColor,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) StatsBarHighestColor else Color(0xFF6B244C),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(StatsCardCorner)
                            .clickable { onSelectTab(tab) }
                            .testTag("stats_tab_${tab.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = StatsTextColor,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Previous / Next period selector
            Surface(
                shape = StatsCardCorner,
                color = StatsCardColor,
                border = BorderStroke(1.dp, Color(0xFF6B244C)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    IconButton(
                        onClick = onPreviousPeriod,
                        modifier = Modifier.testTag("stats_prev_period_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Periode sebelumnya",
                            tint = StatsTextColor,
                        )
                    }

                    Text(
                        text = summary.periodSubtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = StatsTextColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )

                    val canGoNext = periodOffset < 0
                    IconButton(
                        onClick = onNextPeriod,
                        enabled = canGoNext,
                        modifier = Modifier.testTag("stats_next_period_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Periode berikutnya",
                            tint = if (canGoNext) StatsTextColor else StatsLabelColor.copy(alpha = 0.35f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Total Token Cut-Corner Card
            StatsCutCornerCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stats_total_card"),
            ) {
                Text(
                    text = "TOTAL TOKEN",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        letterSpacing = 0.6.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = StatsLabelColor,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = TokenStatsCalculator.formatIndonesianNumber(summary.totalTokens),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = StatsTextColor,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Average & Highest Cut-Corner Cards Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                StatsCutCornerCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("stats_average_card"),
                ) {
                    Text(
                        text = summary.averageCardTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = StatsLabelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = TokenStatsCalculator.formatIndonesianNumber(summary.averageTokens),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = StatsTextColor,
                    )
                }

                StatsCutCornerCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("stats_highest_card"),
                ) {
                    val highestTitle = if (summary.highestLabel != null) {
                        "TERTINGGI · ${summary.highestLabel}"
                    } else {
                        "TERTINGGI"
                    }
                    Text(
                        text = highestTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = StatsLabelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = TokenStatsCalculator.formatIndonesianNumber(summary.highestTokens),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = StatsTextColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bar Chart Cut-Corner Card
            StatsCutCornerCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stats_chart_card"),
            ) {
                Text(
                    text = summary.chartTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = StatsTextColor,
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (!summary.hasAnyUsage) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .testTag("stats_empty_state"),
                    ) {
                        Text(
                            text = "Belum ada pemakaian",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = StatsLabelColor,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    TokenUsageBarChart(
                        tab = selectedTab,
                        buckets = summary.buckets,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Hanya menghitung chat di aplikasi ini",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = StatsLabelColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun StatsCutCornerCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(StatsCardCorner)
            .background(StatsCardColor)
            .border(width = 1.2.dp, brush = StatsCardBorderBrush, shape = StatsCardCorner)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        content()
    }
}

@Composable
private fun TokenUsageBarChart(
    tab: StatsPeriodTab,
    buckets: List<StatsBucket>,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val rawMax = buckets.maxOfOrNull { it.totalTokens } ?: 0L
    val chartMax = computeNiceChartMax(rawMax)
    val isDenseMonthly = tab == StatsPeriodTab.BULANAN && buckets.size > 15

    Canvas(modifier = modifier) {
        val leftMargin = 48.dp.toPx()
        val rightMargin = 8.dp.toPx()
        val topMargin = 22.dp.toPx()
        val bottomMargin = 26.dp.toPx()

        val chartWidth = (size.width - leftMargin - rightMargin).coerceAtLeast(1f)
        val chartHeight = (size.height - topMargin - bottomMargin).coerceAtLeast(1f)
        val baselineY = topMargin + chartHeight

        val gridColor = Color(0xFF47253C)
        val axisTextStyle = TextStyle(
            color = StatsLabelColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
        )
        val valueTextStyle = TextStyle(
            color = StatsTextColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
        )

        // 5 gridlines: 0%, 25%, 50%, 75%, 100%
        val steps = 4
        for (i in 0..steps) {
            val fraction = i.toFloat() / steps.toFloat()
            val y = baselineY - (chartHeight * fraction)
            drawLine(
                color = gridColor,
                start = Offset(leftMargin, y),
                end = Offset(leftMargin + chartWidth, y),
                strokeWidth = 1.dp.toPx(),
            )
            val tickVal = (chartMax * fraction).toLong()
            val tickLabel = if (tickVal == 0L) "0" else TokenStatsCalculator.formatCompactTokenCount(tickVal)
            val measured = textMeasurer.measure(tickLabel, style = axisTextStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = (leftMargin - measured.size.width - 8.dp.toPx()).coerceAtLeast(0f),
                    y = y - measured.size.height / 2f,
                ),
            )
        }

        if (buckets.isEmpty()) return@Canvas

        val slotWidth = chartWidth / buckets.size.toFloat()
        val barWidthRatio = if (isDenseMonthly) 0.68f else 0.50f
        val barWidth = (slotWidth * barWidthRatio).coerceAtLeast(3.dp.toPx())
        val cornerRadiusPx = if (isDenseMonthly) 2.5.dp.toPx() else 5.dp.toPx()

        buckets.forEachIndexed { index, bucket ->
            val centerX = leftMargin + slotWidth * index + (slotWidth / 2f)
            val barLeft = centerX - (barWidth / 2f)

            if (bucket.totalTokens > 0L) {
                val heightFraction = (bucket.totalTokens.toFloat() / chartMax.toFloat()).coerceIn(0f, 1f)
                val barHeight = (chartHeight * heightFraction).coerceAtLeast(3.dp.toPx())
                val barTop = baselineY - barHeight
                val barColor = if (bucket.isHighest) StatsBarHighestColor else StatsBarColor

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(barLeft, barTop),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                )

                val showValueLabel = if (isDenseMonthly) bucket.isHighest else true
                if (showValueLabel) {
                    val valueLabel = TokenStatsCalculator.formatCompactTokenCount(bucket.totalTokens)
                    val valMeasured = textMeasurer.measure(valueLabel, style = valueTextStyle)
                    val labelX = (centerX - valMeasured.size.width / 2f)
                        .coerceIn(leftMargin - 4f, size.width - valMeasured.size.width - 2f)
                    val labelY = (barTop - valMeasured.size.height - 4.dp.toPx()).coerceAtLeast(0f)
                    drawText(
                        textLayoutResult = valMeasured,
                        topLeft = Offset(labelX, labelY),
                    )
                }
            }

            // X-axis label
            val shouldShowXLabel = if (isDenseMonthly) {
                index == 0 || index == buckets.lastIndex || (index % 5 == 0 && buckets.lastIndex - index >= 3)
            } else {
                true
            }
            if (shouldShowXLabel) {
                val xMeasured = textMeasurer.measure(bucket.label, style = axisTextStyle)
                val xLabelPos = (centerX - xMeasured.size.width / 2f)
                    .coerceIn(leftMargin - 6f, size.width - xMeasured.size.width - 2f)
                drawText(
                    textLayoutResult = xMeasured,
                    topLeft = Offset(xLabelPos, baselineY + 6.dp.toPx()),
                )
            }
        }
    }
}

private fun computeNiceChartMax(rawMax: Long): Long {
    if (rawMax <= 0L) return 100L
    if (rawMax <= 40L) return ceil(rawMax / 4.0).toLong().coerceAtLeast(1L) * 4L

    val magnitude = Math.pow(10.0, Math.floor(Math.log10(rawMax.toDouble()))).toLong().coerceAtLeast(1L)
    val normalized = rawMax.toDouble() / magnitude.toDouble()
    val niceMultiplier = when {
        normalized <= 1.0 -> 1.0
        normalized <= 1.2 -> 1.2
        normalized <= 1.6 -> 1.6
        normalized <= 2.0 -> 2.0
        normalized <= 2.4 -> 2.4
        normalized <= 3.0 -> 3.0
        normalized <= 4.0 -> 4.0
        normalized <= 5.0 -> 5.0
        normalized <= 6.0 -> 6.0
        normalized <= 8.0 -> 8.0
        else -> 10.0
    }
    return ceil(niceMultiplier * magnitude.toDouble()).toLong().coerceAtLeast(rawMax)
}
