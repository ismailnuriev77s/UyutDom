package com.example.domain

import com.example.data.local.ApartmentEntity

object ApartmentFilterEngine {

    fun filterAndSort(
        apartments: List<ApartmentEntity>,
        filter: ApartmentFilter
    ): List<ApartmentEntity> {
        val query = filter.searchQuery.trim().lowercase()

        val filtered = apartments.filter { apt ->
            val matchesQuery = query.isEmpty() ||
                apt.title.lowercase().contains(query) ||
                apt.city.lowercase().contains(query) ||
                apt.district.lowercase().contains(query) ||
                apt.address.lowercase().contains(query)

            val matchesCity = filter.selectedCity == null ||
                apt.city.equals(filter.selectedCity, ignoreCase = true)

            val matchesRooms = filter.selectedRooms.isEmpty() ||
                filter.selectedRooms.any { selected ->
                    if (selected >= 3) apt.rooms >= 3 else apt.rooms == selected
                }

            val matchesMinPrice = filter.minPriceRub == null || apt.pricePerMonthRub >= filter.minPriceRub
            val matchesMaxPrice = filter.maxPriceRub == null || apt.pricePerMonthRub <= filter.maxPriceRub

            val matchesWifi = !filter.requireWifi || apt.hasWifi
            val matchesPets = !filter.requirePetsAllowed || apt.petsAllowed
            val matchesParking = !filter.requireParking || apt.hasParking
            val matchesBalcony = !filter.requireBalcony || apt.hasBalcony
            val matchesAc = !filter.requireAc || apt.hasAc

            matchesQuery &&
                matchesCity &&
                matchesRooms &&
                matchesMinPrice &&
                matchesMaxPrice &&
                matchesWifi &&
                matchesPets &&
                matchesParking &&
                matchesBalcony &&
                matchesAc
        }

        return when (filter.sortOption) {
            SortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
            SortOption.PRICE_ASC -> filtered.sortedBy { it.pricePerMonthRub }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.pricePerMonthRub }
            SortOption.AREA_DESC -> filtered.sortedByDescending { it.areaSqm }
            SortOption.RATING_DESC -> filtered.sortedByDescending { it.rating }
        }
    }
}
