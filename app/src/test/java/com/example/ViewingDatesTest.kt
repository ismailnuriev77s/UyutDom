package com.example

import com.example.domain.ViewingDates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class ViewingDatesTest {

    @Test
    fun `valid date and time are accepted`() {
        assertTrue(ViewingDates.isValidDate("15.12.2026"))
        assertTrue(ViewingDates.isValidTime("18:00"))
        assertTrue(ViewingDates.isValidTime("9:05"))
    }

    @Test
    fun `impossible date is rejected`() {
        assertFalse(ViewingDates.isValidDate("31.02.2026"))
        assertFalse(ViewingDates.isValidDate("not a date"))
        assertNull(ViewingDates.parseDateTime("31.02.2026", "18:00"))
    }

    @Test
    fun `out of range time is rejected`() {
        assertFalse(ViewingDates.isValidTime("24:00"))
        assertFalse(ViewingDates.isValidTime("18:60"))
        assertFalse(ViewingDates.isValidTime("abcd"))
    }

    @Test
    fun `date after days is computed relative to provided day`() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 30, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals("31.12.2026", ViewingDates.dateAfterDays(1, now))
        assertEquals("06.01.2027", ViewingDates.dateAfterDays(7, now))
        assertNotNull(ViewingDates.parseDateTime("15.12.2026", "18:00"))
    }

    @Test
    fun `parse uses the same timezone as the system formatter`() {
        val millis = ViewingDates.parseDateTime("15.12.2026", "18:00")
        assertNotNull(millis)
        val formatted = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.ROOT).format(millis!!)
        assertEquals("15.12.2026 18:00", formatted)
    }
}
