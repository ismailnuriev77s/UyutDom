package com.example

import com.example.data.local.DatabaseSeed
import com.example.domain.ApartmentFilter
import com.example.domain.ApartmentFilterEngine
import com.example.domain.SortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApartmentFilterEngineTest {

    private val sampleApartments = DatabaseSeed.initialApartments(now = 1_000_000L)

    @Test
    fun `search query filters by city or title case-insensitively`() {
        val result = ApartmentFilterEngine.filterAndSort(
            apartments = sampleApartments,
            filter = ApartmentFilter(searchQuery = "петроград")
        )
        assertEquals(1, result.size)
        assertEquals("Санкт-Петербург", result.first().city)
    }

    @Test
    fun `filter by rooms and max price returns matching apartments`() {
        val result = ApartmentFilterEngine.filterAndSort(
            apartments = sampleApartments,
            filter = ApartmentFilter(
                selectedRooms = setOf(0, 1),
                maxPriceRub = 55_000
            )
        )
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.rooms in setOf(0, 1) && it.pricePerMonthRub <= 55_000 })
    }

    @Test
    fun `filter by pets allowed and parking narrows results accurately`() {
        val result = ApartmentFilterEngine.filterAndSort(
            apartments = sampleApartments,
            filter = ApartmentFilter(
                requirePetsAllowed = true,
                requireParking = true
            )
        )
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.petsAllowed && it.hasParking })
    }

    @Test
    fun `sort by price ascending orders cheapest first`() {
        val result = ApartmentFilterEngine.filterAndSort(
            apartments = sampleApartments,
            filter = ApartmentFilter(sortOption = SortOption.PRICE_ASC)
        )
        val prices = result.map { it.pricePerMonthRub }
        assertEquals(prices.sorted(), prices)
    }

    @Test
    fun `sort by area descending orders largest first`() {
        val result = ApartmentFilterEngine.filterAndSort(
            apartments = sampleApartments,
            filter = ApartmentFilter(sortOption = SortOption.AREA_DESC)
        )
        val areas = result.map { it.areaSqm }
        assertEquals(areas.sortedDescending(), areas)
    }
}
