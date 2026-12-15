package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CurrencyCode
import com.example.domain.CurrencyRates
import com.example.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "uyutdom_prefs")

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val CURRENCY = stringPreferencesKey("selected_currency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USD_RATE = doublePreferencesKey("usd_rate")
        val EUR_RATE = doublePreferencesKey("eur_rate")
        val RATES_SOURCE = stringPreferencesKey("rates_source")
    }

    val selectedCurrency: Flow<CurrencyCode> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CURRENCY] ?: CurrencyCode.RUB.name
        runCatching { CurrencyCode.valueOf(raw) }.getOrDefault(CurrencyCode.RUB)
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val currencyRates: Flow<CurrencyRates> = context.dataStore.data.map { prefs ->
        CurrencyRates(
            usdPerUnitRub = prefs[Keys.USD_RATE] ?: CurrencyRates.DEFAULT_USD,
            eurPerUnitRub = prefs[Keys.EUR_RATE] ?: CurrencyRates.DEFAULT_EUR,
            sourceLabel = prefs[Keys.RATES_SOURCE] ?: "Базовый курс"
        )
    }

    suspend fun setCurrency(currency: CurrencyCode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY] = currency.name
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun saveRates(usdRub: Double, eurRub: Double, sourceLabel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USD_RATE] = usdRub
            prefs[Keys.EUR_RATE] = eurRub
            prefs[Keys.RATES_SOURCE] = sourceLabel
        }
    }
}
