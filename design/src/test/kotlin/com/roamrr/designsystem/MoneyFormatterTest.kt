package com.roamrr.designsystem

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {
    @Test
    fun formatsPhpWithTwoDecimalsAndPesoSymbol() {
        assertEquals("₱1,000.00", MoneyFormatter.format(100_000L, "PHP"))
        assertEquals("+₱334.00", MoneyFormatter.format(33_400L, "PHP", showSign = true))
        assertEquals("−₱334.00", MoneyFormatter.format(-33_400L, "PHP", showSign = true))
    }

    @Test
    fun formatsZeroDecimalCurrencies() {
        assertEquals("¥1,500", MoneyFormatter.format(1_500L, "JPY"))
        assertEquals("KRW 12,000", MoneyFormatter.format(12_000L, "KRW"))
    }

    @Test
    fun formatsThreeDecimalCurrencies() {
        assertEquals("KWD 5.500", MoneyFormatter.format(5_500L, "KWD"))
    }

    @Test
    fun formatsZeroWithoutSign() {
        assertEquals("₱0.00", MoneyFormatter.format(0L, "PHP", showSign = true))
    }

    @Test
    fun computesMinorUnitScaleFromCurrencyExponent() {
        assertEquals(1L, MoneyFormatter.minorUnitScale("JPY"))
        assertEquals(1L, MoneyFormatter.minorUnitScale("KRW"))
        assertEquals(1L, MoneyFormatter.minorUnitScale("VND"))
        assertEquals(100L, MoneyFormatter.minorUnitScale("PHP"))
        assertEquals(1_000L, MoneyFormatter.minorUnitScale("KWD"))
    }
}
