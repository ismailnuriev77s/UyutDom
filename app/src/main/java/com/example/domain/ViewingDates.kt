package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Helpers for the "dd.MM.yyyy" / "HH:mm" date and time format used by the viewing form.
 */
object ViewingDates {
    private const val DATE_PATTERN = "dd.MM.yyyy"
    private const val TIME_PATTERN = "H:mm"
    private val dateRegex = Regex("""^\d{2}\.\d{2}\.\d{4}$""")
    private val timeRegex = Regex("""^(\d{1,2}):(\d{2})$""")

    fun dateAfterDays(days: Int, now: Long = System.currentTimeMillis()): String {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, days)
        }
        return SimpleDateFormat(DATE_PATTERN, Locale.ROOT).format(calendar.time)
    }

    fun isValidDate(value: String): Boolean {
        val trimmed = value.trim()
        if (!dateRegex.matches(trimmed)) return false
        return parseDate(trimmed) != null
    }

    fun isValidTime(value: String): Boolean {
        val match = timeRegex.matchEntire(value.trim()) ?: return false
        val hours = match.groupValues[1].toIntOrNull() ?: return false
        val minutes = match.groupValues[2].toIntOrNull() ?: return false
        return hours in 0..23 && minutes in 0..59
    }

    fun parseDateTime(date: String, time: String): Long? {
        val trimmedDate = date.trim()
        val trimmedTime = time.trim()
        if (!isValidDate(trimmedDate) || !isValidTime(trimmedTime)) return null
        return runCatching {
            SimpleDateFormat("$DATE_PATTERN $TIME_PATTERN", Locale.ROOT)
                .apply { isLenient = false }
                .parse("$trimmedDate $trimmedTime")
                ?.time
        }.getOrNull()
    }

    private fun parseDate(value: String): Long? = runCatching {
        SimpleDateFormat(DATE_PATTERN, Locale.ROOT)
            .apply { isLenient = false }
            .parse(value)
            ?.time
    }.getOrNull()
}
