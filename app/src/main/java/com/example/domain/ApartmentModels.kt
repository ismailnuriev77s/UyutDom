package com.example.domain

enum class CurrencyCode(val symbol: String, val label: String) {
    RUB("₽", "RUB (₽)"),
    USD("$", "USD ($)"),
    EUR("€", "EUR (€)")
}

data class CurrencyRates(
    val usdPerUnitRub: Double = DEFAULT_USD,
    val eurPerUnitRub: Double = DEFAULT_EUR,
    val sourceLabel: String = "Базовый курс"
) {
    companion object {
        const val DEFAULT_USD = 95.0
        const val DEFAULT_EUR = 102.0
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

enum class SortOption(val label: String) {
    NEWEST("Сначала новые"),
    PRICE_ASC("Сначала дешевле"),
    PRICE_DESC("Сначала дороже"),
    AREA_DESC("По площади (больше)"),
    RATING_DESC("По рейтингу")
}

data class ApartmentFilter(
    val searchQuery: String = "",
    val selectedCity: String? = null,
    val selectedRooms: Set<Int> = emptySet(), // 0 = studio, 1, 2, 3 (3+)
    val minPriceRub: Int? = null,
    val maxPriceRub: Int? = null,
    val requireWifi: Boolean = false,
    val requirePetsAllowed: Boolean = false,
    val requireParking: Boolean = false,
    val requireBalcony: Boolean = false,
    val requireAc: Boolean = false,
    val sortOption: SortOption = SortOption.NEWEST
) {
    val activeFilterCount: Int
        get() = listOfNotNull(
            selectedCity,
            minPriceRub,
            maxPriceRub
        ).size +
            (if (selectedRooms.isNotEmpty()) 1 else 0) +
            listOf(requireWifi, requirePetsAllowed, requireParking, requireBalcony, requireAc).count { it } +
            (if (sortOption != SortOption.NEWEST) 1 else 0)
}

data class ApartmentFormInput(
    val editingId: Long? = null,
    val title: String = "",
    val city: String = "Москва",
    val district: String = "",
    val address: String = "",
    val priceRubText: String = "",
    val depositRubText: String = "",
    val rooms: Int = 1,
    val areaText: String = "",
    val floorText: String = "",
    val totalFloorsText: String = "",
    val description: String = "",
    val ownerName: String = "",
    val ownerPhone: String = "",
    val imageKey: String = "loft",
    val hasWifi: Boolean = true,
    val petsAllowed: Boolean = false,
    val hasParking: Boolean = false,
    val hasBalcony: Boolean = true,
    val hasAc: Boolean = false
)

data class ViewingFormInput(
    val visitorName: String = "",
    val visitorPhone: String = "",
    val preferredDate: String = "",
    val preferredTime: String = "",
    val comment: String = "",
    val reminderEnabled: Boolean = false
)
