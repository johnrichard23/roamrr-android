package com.roamrr.designsystem

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Formats integer minor-unit amounts into display strings without floating-point arithmetic.
 */
object MoneyFormatter {
    private val defaultExponents: Map<String, Int> = mapOf(
        "PHP" to 2, "USD" to 2, "EUR" to 2, "JPY" to 0, "KRW" to 0, "SGD" to 2, "HKD" to 2,
        "THB" to 2, "VND" to 0, "IDR" to 2, "MYR" to 2, "TWD" to 2, "CNY" to 2, "AUD" to 2,
        "GBP" to 2, "CAD" to 2, "AED" to 2, "SAR" to 2, "CHF" to 2, "KWD" to 3
    )

    private val symbols: Map<String, String> = mapOf(
        "PHP" to "₱",
        "USD" to "$",
        "EUR" to "€",
        "JPY" to "¥",
        "GBP" to "£"
    )

    /** Returns the minor-unit decimal exponent for [currencyCode] (e.g. 0 for JPY/KRW, 2 for PHP/USD). */
    fun exponentFor(currencyCode: String): Int = defaultExponents[currencyCode.uppercase()] ?: 2

    /** Returns the minor-unit multiplier for 1 major unit of [currencyCode] (e.g. 1 for KRW, 100 for PHP). */
    fun minorUnitScale(currencyCode: String): Long {
        var scale = 1L
        repeat(exponentFor(currencyCode)) { scale *= 10L }
        return scale
    }

    /**
     * Formats [amountMinor] in [currencyCode]. When [showSign] is true, positive amounts
     * include `+` and negative amounts use the typographic minus sign `−`.
     */
    fun format(
        amountMinor: Long,
        currencyCode: String,
        showSign: Boolean = false
    ): String {
        val code = currencyCode.uppercase()
        val exponent = defaultExponents[code] ?: 2
        val absMajor = BigDecimal.valueOf(amountMinor)
            .abs()
            .movePointLeft(exponent)

        val pattern = if (exponent == 0) {
            "#,##0"
        } else {
            "#,##0.${"0".repeat(exponent)}"
        }
        val formatter = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        val numberPart = formatter.format(absMajor)
        val prefix = symbols[code] ?: "$code "

        val sign = when {
            amountMinor < 0L -> "−"
            amountMinor > 0L && showSign -> "+"
            else -> ""
        }
        return "$sign$prefix$numberPart"
    }
}
