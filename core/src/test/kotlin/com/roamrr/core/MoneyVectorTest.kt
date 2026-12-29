package com.roamrr.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.math.BigDecimal

class MoneyVectorTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun loadResource(name: String): String =
        requireNotNull(javaClass.classLoader?.getResourceAsStream("golden/$name")) {
            "Missing golden vector file: golden/$name"
        }.bufferedReader().use { it.readText() }

    @Test
    fun roundingVectors() {
        val suite = json.decodeFromString<RoundingSuite>(loadResource("rounding.json"))
        for (c in suite.cases) {
            val actual = Money.roundHalfEven(BigDecimal(c.value))
            assertEquals(c.name, 0, BigDecimal(c.expected).compareTo(actual))
        }
    }

    @Test
    fun convertVectors() {
        val suite = json.decodeFromString<ConvertSuite>(loadResource("convert.json"))
        for (c in suite.cases) {
            if (c.expectedError != null) {
                try {
                    Money.convertMinor(c.amountMinor, c.from, c.to, BigDecimal(c.rate))
                    fail("${c.name}: expected error ${c.expectedError}")
                } catch (e: MoneyException) {
                    assertEquals(c.name, c.expectedError, e.code)
                }
            } else {
                val actual = Money.convertMinor(c.amountMinor, c.from, c.to, BigDecimal(c.rate))
                assertEquals(c.name, c.expectedMinor, actual)
            }
        }
    }

    @Test
    fun sharesVectors() {
        val suite = json.decodeFromString<SharesSuite>(loadResource("shares.json"))
        for (c in suite.cases) {
            val weights = c.weights.map { BigDecimal(it) }
            if (c.expectedError != null) {
                try {
                    Money.computeShares(c.totalMinor, c.members, weights)
                    fail("${c.name}: expected error ${c.expectedError}")
                } catch (e: MoneyException) {
                    assertEquals(c.name, c.expectedError, e.code)
                }
            } else {
                val actual = Money.computeShares(c.totalMinor, c.members, weights)
                assertEquals(c.name, c.expected, actual)
                assertEquals("${c.name}: sum must equal total", c.totalMinor, actual.values.sum())
            }
        }
    }

    @Test
    fun balanceVectors() {
        val suite = json.decodeFromString<BalancesSuite>(loadResource("balances.json"))
        for (c in suite.cases) {
            val expenses = c.expenses.map {
                ExpenseRecord(it.payer, it.amountTripMinor, it.shares, it.deleted)
            }
            val settlements = c.settlements.map {
                SettlementRecord(it.from, it.to, it.amountMinor, it.deleted)
            }
            val actual = Money.netBalances(c.members, expenses, settlements)
            assertEquals(c.name, c.expected, actual)
            assertEquals("${c.name}: balances must sum to zero", 0L, actual.values.sum())
        }
    }

    @Test
    fun settlementVectors() {
        val suite = json.decodeFromString<SettlementsSuite>(loadResource("settlements.json"))
        for (c in suite.cases) {
            val actual = Money.simplify(c.balances)
            val expected = c.expected.map { Payment(it.from, it.to, it.amountMinor) }
            assertEquals(c.name, expected, actual)
            if (c.balances.size > 1) {
                assertTrue("${c.name}: at most n-1 payments", actual.size <= c.balances.size - 1)
            }
        }
    }

    @Serializable
    private data class RoundingSuite(val cases: List<RoundingCase>)

    @Serializable
    private data class RoundingCase(val name: String, val value: String, val expected: String)

    @Serializable
    private data class ConvertSuite(val cases: List<ConvertCase>)

    @Serializable
    private data class ConvertCase(
        val name: String,
        @SerialName("amount_minor") val amountMinor: Long,
        val from: String,
        val to: String,
        val rate: String,
        @SerialName("expected_minor") val expectedMinor: Long? = null,
        @SerialName("expected_error") val expectedError: String? = null
    )

    @Serializable
    private data class SharesSuite(val cases: List<SharesCase>)

    @Serializable
    private data class SharesCase(
        val name: String,
        @SerialName("total_minor") val totalMinor: Long,
        val members: List<String>,
        val weights: List<String>,
        val expected: Map<String, Long>? = null,
        @SerialName("expected_error") val expectedError: String? = null
    )

    @Serializable
    private data class BalancesSuite(val cases: List<BalancesCase>)

    @Serializable
    private data class BalancesCase(
        val name: String,
        val members: List<String>,
        val expenses: List<BalanceExpense>,
        val settlements: List<BalanceSettlement>,
        val expected: Map<String, Long>
    )

    @Serializable
    private data class BalanceExpense(
        val payer: String,
        @SerialName("amount_trip_minor") val amountTripMinor: Long,
        val shares: Map<String, Long>,
        val deleted: Boolean
    )

    @Serializable
    private data class BalanceSettlement(
        val from: String,
        val to: String,
        @SerialName("amount_minor") val amountMinor: Long,
        val deleted: Boolean
    )

    @Serializable
    private data class SettlementsSuite(val cases: List<SettlementsCase>)

    @Serializable
    private data class SettlementsCase(
        val name: String,
        val balances: Map<String, Long>,
        val expected: List<ExpectedPayment>
    )

    @Serializable
    private data class ExpectedPayment(
        val from: String,
        val to: String,
        @SerialName("amount_minor") val amountMinor: Long
    )
}
