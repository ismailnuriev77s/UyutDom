package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ApartmentEntity
import com.example.data.local.ViewingRequestEntity
import com.example.data.repository.ApartmentRepository
import com.example.domain.ApartmentFilter
import com.example.domain.ApartmentFilterEngine
import com.example.domain.ApartmentFormInput
import com.example.domain.CurrencyCode
import com.example.domain.CurrencyRates
import com.example.domain.ListingValidationResult
import com.example.domain.ListingValidator
import com.example.domain.ThemeMode
import com.example.domain.ViewingDates
import com.example.domain.ViewingFormInput
import com.example.domain.ViewingValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RentUiState(
    val isLoading: Boolean = true,
    val allApartments: List<ApartmentEntity> = emptyList(),
    val filteredApartments: List<ApartmentEntity> = emptyList(),
    val favoriteApartments: List<ApartmentEntity> = emptyList(),
    val userListings: List<ApartmentEntity> = emptyList(),
    val viewingRequests: List<ViewingRequestEntity> = emptyList(),
    val availableCities: List<String> = emptyList(),
    val filter: ApartmentFilter = ApartmentFilter(),
    val selectedCurrency: CurrencyCode = CurrencyCode.RUB,
    val currencyRates: CurrencyRates = CurrencyRates(),
    val isRefreshingRates: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

class ApartmentViewModel(
    private val repository: ApartmentRepository
) : ViewModel() {

    private val filterFlow = MutableStateFlow(ApartmentFilter())
    private val isRefreshingRatesFlow = MutableStateFlow(false)
    private val isSeededFlow = MutableStateFlow(false)

    private val _listingForm = MutableStateFlow(ApartmentFormInput())
    val listingForm: StateFlow<ApartmentFormInput> = _listingForm.asStateFlow()

    private val _listingValidation = MutableStateFlow(ListingValidationResult())
    val listingValidation: StateFlow<ListingValidationResult> = _listingValidation.asStateFlow()

    private val _viewingForm = MutableStateFlow(ViewingFormInput())
    val viewingForm: StateFlow<ViewingFormInput> = _viewingForm.asStateFlow()

    private val _viewingValidation = MutableStateFlow(ViewingValidationResult())
    val viewingValidation: StateFlow<ViewingValidationResult> = _viewingValidation.asStateFlow()

    private val baseDataFlow = combine(
        repository.allApartments,
        repository.favoriteApartments,
        repository.userListings,
        repository.viewingRequests,
        isSeededFlow
    ) { all, favs, mine, viewings, seeded ->
        BaseDataBundle(all, favs, mine, viewings, seeded)
    }

    private val prefsFlow = combine(
        repository.selectedCurrency,
        repository.currencyRates,
        repository.themeMode,
        isRefreshingRatesFlow
    ) { currency, rates, theme, refreshing ->
        PrefsBundle(currency, rates, theme, refreshing)
    }

    val uiState: StateFlow<RentUiState> = combine(
        baseDataFlow,
        prefsFlow,
        filterFlow
    ) { data, prefs, filter ->
        val filtered = ApartmentFilterEngine.filterAndSort(data.all, filter)
        val cities = data.all.map { it.city }.distinct().sorted()
        RentUiState(
            isLoading = !data.seeded && data.all.isEmpty(),
            allApartments = data.all,
            filteredApartments = filtered,
            favoriteApartments = data.favorites,
            userListings = data.userListings,
            viewingRequests = data.viewings,
            availableCities = cities,
            filter = filter,
            selectedCurrency = prefs.currency,
            currencyRates = prefs.rates,
            isRefreshingRates = prefs.refreshing,
            themeMode = prefs.theme
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RentUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeededFlow.value = true
        }
        refreshRates()
    }

    fun refreshRates() {
        viewModelScope.launch {
            isRefreshingRatesFlow.value = true
            repository.refreshCurrencyRates()
            isRefreshingRatesFlow.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        filterFlow.update { it.copy(searchQuery = query) }
    }

    fun toggleQuickRoomFilter(roomCount: Int?) {
        filterFlow.update { current ->
            if (roomCount == null) {
                current.copy(selectedRooms = emptySet())
            } else {
                val updated = if (roomCount in current.selectedRooms) {
                    current.selectedRooms - roomCount
                } else {
                    current.selectedRooms + roomCount
                }
                current.copy(selectedRooms = updated)
            }
        }
    }

    fun applyFilter(newFilter: ApartmentFilter) {
        filterFlow.value = newFilter
    }

    fun resetFilter() {
        filterFlow.value = ApartmentFilter()
    }

    fun toggleFavorite(apartment: ApartmentEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(apartment.id)
        }
    }

    fun selectCurrency(currency: CurrencyCode) {
        viewModelScope.launch {
            repository.setCurrency(currency)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun deleteApartment(apartmentId: Long) {
        viewModelScope.launch {
            repository.deleteApartment(apartmentId)
        }
    }

    fun startNewListingForm() {
        _listingForm.value = ApartmentFormInput()
        _listingValidation.value = ListingValidationResult()
    }

    fun loadListingForEdit(apartment: ApartmentEntity) {
        _listingForm.value = ApartmentFormInput(
            editingId = apartment.id,
            title = apartment.title,
            city = apartment.city,
            district = apartment.district,
            address = apartment.address,
            priceRubText = apartment.pricePerMonthRub.toString(),
            depositRubText = apartment.depositRub.toString(),
            rooms = apartment.rooms,
            areaText = apartment.areaSqm.toString(),
            floorText = apartment.floor.toString(),
            totalFloorsText = apartment.totalFloors.toString(),
            description = apartment.description,
            ownerName = apartment.ownerName,
            ownerPhone = apartment.ownerPhone,
            imageKey = apartment.imageKey,
            hasWifi = apartment.hasWifi,
            petsAllowed = apartment.petsAllowed,
            hasParking = apartment.hasParking,
            hasBalcony = apartment.hasBalcony,
            hasAc = apartment.hasAc
        )
        _listingValidation.value = ListingValidationResult()
    }

    fun updateListingForm(transform: (ApartmentFormInput) -> ApartmentFormInput) {
        _listingForm.update(transform)
    }

    fun submitListing(onSuccess: (Long) -> Unit) {
        val current = _listingForm.value
        val result = ListingValidator.validateListing(current)
        _listingValidation.value = result
        if (!result.isValid) return

        viewModelScope.launch {
            val existing = current.editingId?.let { repository.getApartmentById(it) }
            val price = current.priceRubText.trim().toInt()
            val deposit = current.depositRubText.trim().toIntOrNull() ?: price
            val area = current.areaText.trim().replace(',', '.').toDouble()
            val floor = current.floorText.trim().toInt()
            val totalFloors = current.totalFloorsText.trim().toInt()

            val entity = ApartmentEntity(
                id = current.editingId ?: 0L,
                title = current.title.trim(),
                city = current.city.trim(),
                district = current.district.trim(),
                address = current.address.trim(),
                pricePerMonthRub = price,
                depositRub = deposit,
                rooms = current.rooms,
                areaSqm = area,
                floor = floor,
                totalFloors = totalFloors,
                description = current.description.trim(),
                ownerName = current.ownerName.trim(),
                ownerPhone = current.ownerPhone.trim(),
                imageKey = current.imageKey,
                hasWifi = current.hasWifi,
                petsAllowed = current.petsAllowed,
                hasParking = current.hasParking,
                hasBalcony = current.hasBalcony,
                hasAc = current.hasAc,
                isFavorite = existing?.isFavorite ?: false,
                isUserListing = true,
                rating = existing?.rating ?: 5.0,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            val savedId = repository.saveApartment(entity)
            _listingForm.value = ApartmentFormInput()
            _listingValidation.value = ListingValidationResult()
            onSuccess(savedId)
        }
    }

    fun resetViewingForm() {
        _viewingForm.value = ViewingFormInput(
            preferredDate = ViewingDates.dateAfterDays(1),
            preferredTime = "18:00"
        )
        _viewingValidation.value = ViewingValidationResult()
    }

    fun updateViewingForm(transform: (ViewingFormInput) -> ViewingFormInput) {
        _viewingForm.update(transform)
    }

    fun submitViewing(
        apartment: ApartmentEntity,
        onSaved: (ViewingRequestEntity) -> Unit
    ) {
        val current = _viewingForm.value
        val result = ListingValidator.validateViewing(current)
        _viewingValidation.value = result
        if (!result.isValid) return

        viewModelScope.launch {
            val entity = ViewingRequestEntity(
                apartmentId = apartment.id,
                apartmentTitle = apartment.title,
                apartmentAddress = "${apartment.city}, ${apartment.address}",
                visitorName = current.visitorName.trim(),
                visitorPhone = current.visitorPhone.trim(),
                preferredDate = current.preferredDate.trim(),
                preferredTime = current.preferredTime.trim(),
                comment = current.comment.trim(),
                reminderEnabled = current.reminderEnabled
            )
            val id = repository.bookViewing(entity)
            onSaved(entity.copy(id = id))
        }
    }

    fun toggleViewingReminder(requestId: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleViewingReminder(requestId, enabled)
        }
    }

    fun deleteViewing(requestId: Long) {
        viewModelScope.launch {
            repository.deleteViewing(requestId)
        }
    }

    private data class BaseDataBundle(
        val all: List<ApartmentEntity>,
        val favorites: List<ApartmentEntity>,
        val userListings: List<ApartmentEntity>,
        val viewings: List<ViewingRequestEntity>,
        val seeded: Boolean
    )

    private data class PrefsBundle(
        val currency: CurrencyCode,
        val rates: CurrencyRates,
        val theme: ThemeMode,
        val refreshing: Boolean
    )

    class Factory(private val repository: ApartmentRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ApartmentViewModel(repository) as T
        }
    }
}
