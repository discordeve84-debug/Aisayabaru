package com.example.data.local

import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

enum class StatsPeriodTab(val label: String) {
    HARIAN("Harian"),
    MINGGUAN("Mingguan"),
    BULANAN("Bulanan"),
}

data class StatsBucket(
    val label: String,
    val totalTokens: Long,
    val isHighest: Boolean = false,
)

data class PeriodRange(
    val startMs: Long,
    val endMs: Long,
    val subtitle: String,
)

data class TokenStatsSummary(
    val tab: StatsPeriodTab,
    val periodSubtitle: String,
    val totalTokens: Long,
    val averageTokens: Long,
    val highestTokens: Long,
    val highestLabel: String?,
    val averageCardTitle: String,
    val chartTitle: String,
    val buckets: List<StatsBucket>,
    val hasAnyUsage: Boolean,
)

object TokenStatsCalculator {

    private val indonesianDays = listOf(
        "Minggu",
        "Senin",
        "Selasa",
        "Rabu",
        "Kamis",
        "Jumat",
        "Sabtu",
    )

    private val indonesianMonths = listOf(
        "Januari",
        "Februari",
        "Maret",
        "April",
        "Mei",
        "Juni",
        "Juli",
        "Agustus",
        "September",
        "Oktober",
        "November",
        "Desember",
    )

    private val indonesianShortMonths = listOf(
        "Jan",
        "Feb",
        "Mar",
        "Apr",
        "Mei",
        "Jun",
        "Jul",
        "Agu",
        "Sep",
        "Okt",
        "Nov",
        "Des",
    )

    private val dailyBucketLabels = listOf(
        "00.00",
        "03.00",
        "06.00",
        "09.00",
        "12.00",
        "15.00",
        "18.00",
        "21.00",
    )

    private val weeklyBucketLabels = listOf(
        "Sen",
        "Sel",
        "Rab",
        "Kam",
        "Jum",
        "Sab",
        "Min",
    )

    fun formatIndonesianNumber(value: Long): String {
        val formatter = NumberFormat.getIntegerInstance(Locale("id", "ID"))
        return formatter.format(value)
    }

    fun formatCompactTokenCount(value: Long): String {
        return when {
            value >= 1_000_000L -> {
                val jt = value / 1_000_000.0
                if (jt >= 10.0 || value % 1_000_000L == 0L) {
                    "${jt.roundToLong()} jt"
                } else {
                    String.format(Locale("id", "ID"), "%.1f jt", jt)
                }
            }
            value >= 1_000L -> {
                val rb = (value / 1_000.0).roundToLong()
                "$rb rb"
            }
            else -> value.toString()
        }
    }

    fun todayBoundsMillis(
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Pair<Long, Long> {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val end = cal.timeInMillis
        return start to end
    }

    fun millisUntilNextMidnight(
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val (_, endOfToday) = todayBoundsMillis(nowMs, timeZone)
        return (endOfToday - nowMs).coerceAtLeast(1_000L)
    }

    fun computePeriodRange(
        tab: StatsPeriodTab,
        offset: Int,
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): PeriodRange {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return when (tab) {
            StatsPeriodTab.HARIAN -> {
                cal.add(Calendar.DAY_OF_MONTH, offset)
                val startMs = cal.timeInMillis
                val dayName = indonesianDays[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
                val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
                val monthName = indonesianMonths[cal.get(Calendar.MONTH).coerceIn(0, 11)]
                val year = cal.get(Calendar.YEAR)
                cal.add(Calendar.DAY_OF_MONTH, 1)
                val endMs = cal.timeInMillis
                PeriodRange(
                    startMs = startMs,
                    endMs = endMs,
                    subtitle = "$dayName, $dayOfMonth $monthName $year",
                )
            }

            StatsPeriodTab.MINGGUAN -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val diffFromMonday = when (dayOfWeek) {
                    Calendar.SUNDAY -> 6
                    else -> dayOfWeek - Calendar.MONDAY
                }
                cal.add(Calendar.DAY_OF_MONTH, -diffFromMonday + (offset * 7))
                val startMs = cal.timeInMillis
                val startDay = cal.get(Calendar.DAY_OF_MONTH)
                val startMonth = cal.get(Calendar.MONTH)
                val startYear = cal.get(Calendar.YEAR)

                val endInclusive = (cal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_MONTH, 6)
                }
                val endDay = endInclusive.get(Calendar.DAY_OF_MONTH)
                val endMonth = endInclusive.get(Calendar.MONTH)
                val endYear = endInclusive.get(Calendar.YEAR)

                cal.add(Calendar.DAY_OF_MONTH, 7)
                val endMs = cal.timeInMillis

                val subtitle = when {
                    startYear != endYear -> {
                        "$startDay ${indonesianShortMonths[startMonth]} $startYear – $endDay ${indonesianShortMonths[endMonth]} $endYear"
                    }
                    startMonth != endMonth -> {
                        "$startDay ${indonesianShortMonths[startMonth]} – $endDay ${indonesianShortMonths[endMonth]} $endYear"
                    }
                    else -> {
                        "$startDay – $endDay ${indonesianMonths[endMonth]} $endYear"
                    }
                }
                PeriodRange(startMs = startMs, endMs = endMs, subtitle = subtitle)
            }

            StatsPeriodTab.BULANAN -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.MONTH, offset)
                val startMs = cal.timeInMillis
                val monthName = indonesianMonths[cal.get(Calendar.MONTH).coerceIn(0, 11)]
                val year = cal.get(Calendar.YEAR)
                cal.add(Calendar.MONTH, 1)
                val endMs = cal.timeInMillis
                PeriodRange(
                    startMs = startMs,
                    endMs = endMs,
                    subtitle = "$monthName $year",
                )
            }
        }
    }

    fun calculateStats(
        tab: StatsPeriodTab,
        entries: List<TokenUsageEntity>,
        range: PeriodRange,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): TokenStatsSummary {
        val cal = Calendar.getInstance(timeZone)
        val filtered = entries.filter { it.timestamp in range.startMs until range.endMs }

        return when (tab) {
            StatsPeriodTab.HARIAN -> {
                val sums = LongArray(8)
                filtered.forEach { entry ->
                    cal.timeInMillis = entry.timestamp
                    val hour = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
                    val bucketIndex = (hour / 3).coerceIn(0, 7)
                    sums[bucketIndex] += entry.totalTokens.toLong().coerceAtLeast(0L)
                }
                buildSummary(
                    tab = tab,
                    subtitle = range.subtitle,
                    labels = dailyBucketLabels,
                    sums = sums,
                    averageCardTitle = "RATA-RATA / 3 JAM",
                    chartTitle = "Token per 3 jam",
                    highestPrefix = null,
                )
            }

            StatsPeriodTab.MINGGUAN -> {
                val sums = LongArray(7)
                filtered.forEach { entry ->
                    cal.timeInMillis = entry.timestamp
                    val bucketIndex = when (cal.get(Calendar.DAY_OF_WEEK)) {
                        Calendar.MONDAY -> 0
                        Calendar.TUESDAY -> 1
                        Calendar.WEDNESDAY -> 2
                        Calendar.THURSDAY -> 3
                        Calendar.FRIDAY -> 4
                        Calendar.SATURDAY -> 5
                        else -> 6
                    }
                    sums[bucketIndex] += entry.totalTokens.toLong().coerceAtLeast(0L)
                }
                buildSummary(
                    tab = tab,
                    subtitle = range.subtitle,
                    labels = weeklyBucketLabels,
                    sums = sums,
                    averageCardTitle = "RATA-RATA / HARI",
                    chartTitle = "Token per hari",
                    highestPrefix = null,
                )
            }

            StatsPeriodTab.BULANAN -> {
                cal.timeInMillis = range.startMs
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH).coerceIn(28, 31)
                val labels = (1..daysInMonth).map { it.toString() }
                val sums = LongArray(daysInMonth)
                filtered.forEach { entry ->
                    cal.timeInMillis = entry.timestamp
                    val dayIdx = (cal.get(Calendar.DAY_OF_MONTH) - 1).coerceIn(0, daysInMonth - 1)
                    sums[dayIdx] += entry.totalTokens.toLong().coerceAtLeast(0L)
                }
                buildSummary(
                    tab = tab,
                    subtitle = range.subtitle,
                    labels = labels,
                    sums = sums,
                    averageCardTitle = "RATA-RATA / HARI",
                    chartTitle = "Token per tanggal",
                    highestPrefix = "tgl ",
                )
            }
        }
    }

    private fun buildSummary(
        tab: StatsPeriodTab,
        subtitle: String,
        labels: List<String>,
        sums: LongArray,
        averageCardTitle: String,
        chartTitle: String,
        highestPrefix: String?,
    ): TokenStatsSummary {
        val total = sums.sum()
        val maxVal = sums.maxOrNull() ?: 0L
        val maxIndex = if (maxVal > 0L) sums.indexOfFirst { it == maxVal } else -1
        val avg = if (sums.isNotEmpty()) {
            (total.toDouble() / sums.size.toDouble()).roundToLong()
        } else {
            0L
        }
        val highestLabel = if (maxIndex >= 0) {
            if (highestPrefix != null) "$highestPrefix${labels[maxIndex]}" else labels[maxIndex]
        } else {
            null
        }
        val buckets = labels.mapIndexed { idx, label ->
            val value = sums[idx]
            StatsBucket(
                label = label,
                totalTokens = value,
                isHighest = maxVal > 0L && value == maxVal,
            )
        }
        return TokenStatsSummary(
            tab = tab,
            periodSubtitle = subtitle,
            totalTokens = total,
            averageTokens = avg,
            highestTokens = maxVal,
            highestLabel = highestLabel,
            averageCardTitle = averageCardTitle,
            chartTitle = chartTitle,
            buckets = buckets,
            hasAnyUsage = total > 0L,
        )
    }
}
