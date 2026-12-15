package com.example

import com.example.domain.CurrencyCode
import com.example.domain.CurrencyRates
import com.example.domain.PriceFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceFormatterTest {

    private val rates = CurrencyRates(usdPerUnitRub = 100.0, eurPerUnitRub = 110.0)

    @Test
    fun `converts rub to usd and eur correctly`() {
        assertEquals(1000, PriceFormatter.convertFromRub(100_000, CurrencyCode.USD, rates))
        assertEquals(1000, PriceFormatter.convertFromRub(110_000, CurrencyCode.EUR, rates))
        assertEquals(75_000, PriceFormatter.convertFromRub(75_000, CurrencyCode.RUB, rates))
    }

    @Test
    fun `formats room count labels in Russian`() {
        assertEquals("Студия", PriceFormatter.formatRooms(0))
        assertEquals("1-комн.", PriceFormatter.formatRooms(1))
        assertEquals("2-комн.", PriceFormatter.formatRooms(2))
        assertEquals("3-комн.", PriceFormatter.formatRooms(3))
    }

    @Test
    fun `formats area with integer or decimal precision`() {
        assertEquals("42 м²", PriceFormatter.formatArea(42.0))
        assertEquals("42.5 м²", PriceFormatter.formatArea(42.5))
    }
}
