package com.example.data.repository

import com.example.data.local.ApartmentDao
import com.example.data.local.ApartmentEntity
import com.example.data.local.DatabaseSeed
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.ViewingDao
import com.example.data.local.ViewingRequestEntity
import com.example.data.remote.CurrencyApiService
import com.example.domain.CurrencyCode
import com.example.domain.CurrencyRates
import com.example.domain.ThemeMode
import kotlinx.coroutines.flow.Flow

class ApartmentRepository(
    private val apartmentDao: ApartmentDao,
    private val viewingDao: ViewingDao,
    private val currencyApi: CurrencyApiService,
    private val preferences: UserPreferencesDataStore
) {
    val allApartments: Flow<List<ApartmentEntity>> = apartmentDao.observeAll()
    val favoriteApartments: Flow<List<ApartmentEntity>> = apartmentDao.observeFavorites()
    val userListings: Flow<List<ApartmentEntity>> = apartmentDao.observeUserListings()
    val viewingRequests: Flow<List<ViewingRequestEntity>> = viewingDao.observeAll()

    val selectedCurrency: Flow<CurrencyCode> = preferences.selectedCurrency
    val themeMode: Flow<ThemeMode> = preferences.themeMode
    val currencyRates: Flow<CurrencyRates> = preferences.currencyRates

    fun observeApartmentById(id: Long): Flow<ApartmentEntity?> = apartmentDao.observeById(id)

    suspend fun getApartmentById(id: Long): ApartmentEntity? = apartmentDao.getById(id)

    suspend fun ensureSeeded() {
        if (apartmentDao.getCount() == 0) {
            apartmentDao.insertAll(DatabaseSeed.initialApartments())
        }
    }

    suspend fun toggleFavorite(apartmentId: Long) {
        apartmentDao.toggleFavorite(apartmentId)
    }

    suspend fun saveApartment(apartment: ApartmentEntity): Long {
        return if (apartment.id == 0L) {
            apartmentDao.insert(apartment)
        } else {
            apartmentDao.update(apartment)
            apartment.id
        }
    }

    suspend fun deleteApartment(apartmentId: Long) {
        viewingDao.deleteByApartmentId(apartmentId)
        apartmentDao.deleteById(apartmentId)
    }

    suspend fun bookViewing(request: ViewingRequestEntity): Long {
        return viewingDao.insert(request)
    }

    suspend fun toggleViewingReminder(requestId: Long, enabled: Boolean) {
        viewingDao.updateReminder(requestId, enabled)
    }

    suspend fun deleteViewing(requestId: Long) {
        viewingDao.deleteById(requestId)
    }

    suspend fun setCurrency(currency: CurrencyCode) {
        preferences.setCurrency(currency)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        preferences.setThemeMode(mode)
    }

    suspend fun refreshCurrencyRates(): Result<CurrencyRates> {
        return try {
            val response = currencyApi.getDailyRates()
            val usdItem = response.valute?.get("USD")
            val eurItem = response.valute?.get("EUR")
            val usd = if (usdItem != null && usdItem.value > 0.0) {
                usdItem.value / usdItem.nominal.coerceAtLeast(1)
            } else {
                CurrencyRates.DEFAULT_USD
            }
            val eur = if (eurItem != null && eurItem.value > 0.0) {
                eurItem.value / eurItem.nominal.coerceAtLeast(1)
            } else {
                CurrencyRates.DEFAULT_EUR
            }
            val rates = CurrencyRates(
                usdPerUnitRub = usd,
                eurPerUnitRub = eur,
                sourceLabel = "Курс ЦБ РФ актуален"
            )
            preferences.saveRates(usd, eur, rates.sourceLabel)
            Result.success(rates)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
