package com.example.model

import java.util.Calendar
import java.util.Locale

/**
 * Timezone-safe local calendar date representation (YYYY-MM-DD) compatible with Android API 24+.
 * Avoids java.time API-26 constraints and Daylight Saving Time hour-drift bugs.
 */
data class CalendarDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<CalendarDate> {

    init {
        require(year in 1900..2100) { "Year out of range: $year" }
        require(month in 1..12) { "Invalid month: $month" }
        val maxDay = daysInMonth(year, month)
        require(day in 1..maxDay) { "Invalid day $day for $year-$month (max $maxDay)" }
    }

    val isoString: String
        get() = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    val shortDisplay: String
        get() = "${monthShortName(month)} $day"

    val fullDisplay: String
        get() = "${monthShortName(month)} $day, $year"

    /**
     * Howard Hinnant's civil-to-days algorithm (days since 1970-01-01).
     * Pure integer math, completely immune to DST and timezone transitions.
     */
    fun toEpochDay(): Long {
        val y = if (month <= 2) year - 1L else year.toLong()
        val era = if (y >= 0) y / 400 else (y - 399) / 400
        val yoe = y - era * 400
        val m = month.toLong()
        val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun plusDays(days: Int): CalendarDate = fromEpochDay(toEpochDay() + days.toLong())

    fun minusDays(days: Int): CalendarDate = fromEpochDay(toEpochDay() - days.toLong())

    /**
     * 0 = Sunday, 1 = Monday, ..., 6 = Saturday
     */
    fun dayOfWeekIndex(): Int {
        // 1970-01-01 was a Thursday (index 4)
        val mod = ((toEpochDay() + 4) % 7).toInt()
        return if (mod < 0) mod + 7 else mod
    }

    fun dayOfWeekShort(): String = when (dayOfWeekIndex()) {
        0 -> "Sun"
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        else -> "Sat"
    }

    override fun compareTo(other: CalendarDate): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }

    companion object {
        fun today(): CalendarDate {
            val cal = Calendar.getInstance()
            return CalendarDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromEpochDay(epochDay: Long): CalendarDate {
            val z = epochDay + 719468
            val era = if (z >= 0) z / 146097 else (z - 146096) / 146097
            val doe = z - era * 146097
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val y = yoe + era * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = (doy - (153 * mp + 2) / 5 + 1).toInt()
            val m = (mp + if (mp < 10) 3 else -9).toInt()
            val finalYear = (y + if (m <= 2) 1 else 0).toInt()
            return CalendarDate(finalYear, m, d)
        }

        fun parseIsoOrNull(input: String): CalendarDate? {
            val trimmed = input.trim()
            val match = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").matchEntire(trimmed) ?: return null
            val y = match.groupValues[1].toIntOrNull() ?: return null
            val m = match.groupValues[2].toIntOrNull() ?: return null
            val d = match.groupValues[3].toIntOrNull() ?: return null
            return tryCreate(y, m, d)
        }

        fun tryCreate(year: Int, month: Int, day: Int): CalendarDate? {
            if (year !in 1900..2100 || month !in 1..12) return null
            val maxDay = daysInMonth(year, month)
            if (day !in 1..maxDay) return null
            return CalendarDate(year, month, day)
        }

        fun daysBetween(startInclusive: CalendarDate, endInclusive: CalendarDate): Long {
            return endInclusive.toEpochDay() - startInclusive.toEpochDay()
        }

        fun epochDayFromUtcMillis(utcTimeMillis: Long): Long {
            val dayMillis = 86_400_000L
            var q = utcTimeMillis / dayMillis
            if ((utcTimeMillis xor dayMillis) < 0 && q * dayMillis != utcTimeMillis) {
                q -= 1
            }
            return q
        }

        fun isLeapYear(year: Int): Boolean {
            return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        }

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 0
        }

        private fun monthShortName(month: Int): String = when (month) {
            1 -> "Jan"
            2 -> "Feb"
            3 -> "Mar"
            4 -> "Apr"
            5 -> "May"
            6 -> "Jun"
            7 -> "Jul"
            8 -> "Aug"
            9 -> "Sep"
            10 -> "Oct"
            11 -> "Nov"
            12 -> "Dec"
            else -> ""
        }
    }
}
