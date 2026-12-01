package com.example.data.home

import com.example.data.settings.CountdownItemConfig
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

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
        val safeDay = day.coerceIn(1, maxDaysInMonth(month1Based))
        return "$safeDay ${monthName(month1Based)}"
    }

    fun formatHourMinute(hour: Int, minute: Int): String {
        return "%02d.%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun greetingForHour(hourOfDay: Int): String = when {
        hourOfDay < 11 -> "Selamat pagi"
        hourOfDay < 15 -> "Selamat siang"
        hourOfDay < 18 -> "Selamat sore"
        else -> "Selamat malam"
    }

    fun calculateRemaining(
        config: CountdownItemConfig,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): CountdownRemaining {
        val nowCal = GregorianCalendar(timeZone).apply {
            timeInMillis = nowMillis
        }
        val startYear = nowCal.get(Calendar.YEAR)
        val cleanMonth = config.month.coerceIn(1, 12)
        val cleanHour = config.hour.coerceIn(0, 23)
        val cleanMinute = config.minute.coerceIn(0, 59)

        var chosenCal: GregorianCalendar? = null
        var resolvedDay = config.day.coerceIn(1, maxDaysInMonth(cleanMonth))

        for (offset in 0..8) {
            val candidateYear = startYear + offset
            if (cleanMonth == 2 && config.day == 29 && !nowCal.isLeapYear(candidateYear)) {
                continue
            }
            val candidate = GregorianCalendar(timeZone).apply {
                clear()
                set(Calendar.YEAR, candidateYear)
                set(Calendar.MONTH, cleanMonth - 1)
                val maxDayInYear = getActualMaximum(Calendar.DAY_OF_MONTH)
                resolvedDay = config.day.coerceIn(1, maxDayInYear)
                set(Calendar.DAY_OF_MONTH, resolvedDay)
                set(Calendar.HOUR_OF_DAY, cleanHour)
                set(Calendar.MINUTE, cleanMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (candidate.timeInMillis > nowMillis) {
                chosenCal = candidate
                break
            }
        }

        val targetCal = chosenCal ?: GregorianCalendar(timeZone).apply {
            clear()
            set(Calendar.YEAR, startYear + 1)
            set(Calendar.MONTH, cleanMonth - 1)
            val maxDayInYear = getActualMaximum(Calendar.DAY_OF_MONTH)
            resolvedDay = config.day.coerceIn(1, maxDayInYear)
            set(Calendar.DAY_OF_MONTH, resolvedDay)
            set(Calendar.HOUR_OF_DAY, cleanHour)
            set(Calendar.MINUTE, cleanMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val diffMillis = (targetCal.timeInMillis - nowMillis).coerceAtLeast(0L)
        val totalSeconds = diffMillis / 1000L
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
            targetYear = targetCal.get(Calendar.YEAR),
            targetMonth = cleanMonth,
            targetDay = resolvedDay,
        )
    }
}
