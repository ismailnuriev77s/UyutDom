package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt

object PriceFormatter {

    private val symbols = DecimalFormatSymbols(Locale("ru", "RU")).apply {
        groupingSeparator = ' '
    }
    private val intFormatter = DecimalFormat("#,###", symbols)

    fun convertFromRub(rubAmount: Int, currency: CurrencyCode, rates: CurrencyRates): Int {
        return when (currency) {
            CurrencyCode.RUB -> rubAmount
            CurrencyCode.USD -> (rubAmount / rates.usdPerUnitRub.coerceAtLeast(1.0)).roundToInt()
            CurrencyCode.EUR -> (rubAmount / rates.eurPerUnitRub.coerceAtLeast(1.0)).roundToInt()
        }
    }

    fun formatMonthlyPrice(rubAmount: Int, currency: CurrencyCode, rates: CurrencyRates): String {
        val converted = convertFromRub(rubAmount, currency, rates)
        val formattedNumber = intFormatter.format(converted)
        return when (currency) {
            CurrencyCode.RUB -> "$formattedNumber ₽/мес"
            CurrencyCode.USD -> "$$formattedNumber/мес"
            CurrencyCode.EUR -> "€$formattedNumber/мес"
        }
    }

    fun formatAmount(rubAmount: Int, currency: CurrencyCode, rates: CurrencyRates): String {
        val converted = convertFromRub(rubAmount, currency, rates)
        val formattedNumber = intFormatter.format(converted)
        return when (currency) {
            CurrencyCode.RUB -> "$formattedNumber ₽"
            CurrencyCode.USD -> "$$formattedNumber"
            CurrencyCode.EUR -> "€$formattedNumber"
        }
    }

    fun formatRooms(rooms: Int): String = when {
        rooms <= 0 -> "Студия"
        rooms == 1 -> "1-комн."
        rooms == 2 -> "2-комн."
        rooms == 3 -> "3-комн."
        else -> "$rooms-комн."
    }

    fun formatArea(areaSqm: Double): String {
        return if (areaSqm % 1.0 == 0.0) {
            "${areaSqm.toInt()} м²"
        } else {
            String.format(Locale.US, "%.1f м²", areaSqm)
        }
    }
}
