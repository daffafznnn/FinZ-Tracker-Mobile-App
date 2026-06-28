package com.example.finztracker.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Format nominal Rupiah konsisten: "Rp 1.500.000" (tanpa desimal, pemisah ribuan titik).
 */
object CurrencyFormatter {

    private val localeId: Locale = Locale.forLanguageTag("id-ID")
    private val symbols = DecimalFormatSymbols(localeId).apply {
        groupingSeparator = '.'
    }
    private val formatter = DecimalFormat("#,##0", symbols)

    fun format(amount: Double): String {
        val rounded = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return "${sign}Rp ${formatter.format(rounded)}"
    }
}
