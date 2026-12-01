package com.example.data.home

import com.example.data.settings.CountdownItemConfig
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import java.time.Year
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

data class CountdownRemaining(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val targetYear: Int,
    val targetMonth: Int,
    val targetDay: Int,
)

object CountdownCalculator {
    private val indonesianLocale = Locale("id", "ID")
    private val targetDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy", indonesianLocale)

    private val monthNamesId = listOf(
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

    fun monthNames(): List<String> = monthNamesId

    fun monthName(month1Based: Int): String =
        monthNamesId.getOrElse(month1Based - 1) { monthNamesId.first() }

    fun maxDaysInMonth(month1Based: Int, includeLeapDay: Boolean = true): Int = when (month1Based) {
        2 -> if (includeLeapDay) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    fun formatMonthDay(month1Based: Int, day: Int): String {
        val safeMonth = month1Based.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, maxDaysInMonth(safeMonth))
        return "$safeDay ${monthName(safeMonth)}"
    }

    fun formatHourMinute(hour: Int, minute: Int): String {
        return "%02d.%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun formatRemainingHms(remaining: CountdownRemaining): String {
        return "%02d : %02d : %02d".format(
            remaining.hours,
            remaining.minutes,
            remaining.seconds,
        )
    }

    fun formatTargetDate(
        remaining: CountdownRemaining,
        showExamplePrefix: Boolean = false,
    ): String {
        val date = LocalDate.of(
            remaining.targetYear,
            remaining.targetMonth.coerceIn(1, 12),
            remaining.targetDay.coerceIn(1, 31),
        )
        val formatted = date.format(targetDateFormatter)
        return if (showExamplePrefix) "Contoh: $formatted" else formatted
    }

    fun greetingForHour(hourOfDay: Int): String = when {
        hourOfDay < 11 -> "Selamat pagi"
        hourOfDay < 15 -> "Selamat siang"
        hourOfDay < 18 -> "Selamat sore"
        else -> "Selamat malam"
    }

    fun calculateRemaining(
        config: CountdownItemConfig,
        now: LocalDateTime,
    ): CountdownRemaining {
        val cleanMonth = config.month.coerceIn(1, 12)
        val cleanHour = config.hour.coerceIn(0, 23)
        val cleanMinute = config.minute.coerceIn(0, 59)
        val nowSeconds = now.truncatedTo(ChronoUnit.SECONDS)

        fun buildTargetForYear(year: Int): LocalDateTime {
            val leap = Year.isLeap(year.toLong())
            val maxMonthDays = Month.of(cleanMonth).length(leap)
            val resolvedDay = if (cleanMonth == 2 && config.day == 29 && !leap) {
                28
            } else {
                config.day.coerceIn(1, maxMonthDays)
            }
            return LocalDateTime.of(year, cleanMonth, resolvedDay, cleanHour, cleanMinute, 0)
        }

        val thisYearTarget = buildTargetForYear(nowSeconds.year)
        val target = if (!thisYearTarget.isAfter(nowSeconds)) {
            buildTargetForYear(nowSeconds.year + 1)
        } else {
            thisYearTarget
        }

        val totalSeconds = Duration.between(nowSeconds, target).seconds.coerceAtLeast(0L)
        val days = totalSeconds / 86_400L
        val remainder = totalSeconds % 86_400L
        val hours = remainder / 3_600L
        val minutes = (remainder % 3_600L) / 60L
        val seconds = remainder % 60L

        return CountdownRemaining(
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            targetYear = target.year,
            targetMonth = target.monthValue,
            targetDay = target.dayOfMonth,
        )
    }

    fun calculateRemaining(
        config: CountdownItemConfig,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): CountdownRemaining {
        val nowDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zoneId)
        return calculateRemaining(config = config, now = nowDateTime)
    }
}
