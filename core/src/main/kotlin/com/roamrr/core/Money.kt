package com.roamrr.core

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Errors thrown by pure money operations.
 */
sealed class MoneyException(val code: String, message: String) : IllegalArgumentException(message) {
    class UnsupportedCurrency(code: String) :
        MoneyException("unsupported_currency", "Unsupported currency: $code")

    class InvalidRate(rate: BigDecimal) :
        MoneyException("invalid_rate", "Exchange rate must be positive: $rate")

    class InvalidInput(reason: String) :
        MoneyException("invalid_input", reason)
}

data class ExpenseRecord(
    val payer: String,
    val amountMinor: Long,
    val shares: Map<String, Long>,
    val isDeleted: Boolean = false
)

data class SettlementRecord(
    val from: String,
    val to: String,
    val amountMinor: Long,
    val isDeleted: Boolean = false
)

data class Payment(
    val from: String,
    val to: String,
    val amountMinor: Long
)

/**
 * Pure money rules operating strictly on integer minor units (`Long`) with exact
 * base-10 intermediates (`BigDecimal`). Never uses floating-point arithmetic.
 */
object Money {
    private val exponents: Map<String, Int> = mapOf(
        "PHP" to 2, "USD" to 2, "EUR" to 2, "JPY" to 0, "KRW" to 0, "SGD" to 2, "HKD" to 2,
        "THB" to 2, "VND" to 0, "IDR" to 2, "MYR" to 2, "TWD" to 2, "CNY" to 2, "AUD" to 2,
        "GBP" to 2, "CAD" to 2, "AED" to 2, "SAR" to 2, "CHF" to 2, "KWD" to 3
    )

    private val MIN_LONG = BigDecimal.valueOf(Long.MIN_VALUE)
    private val MAX_LONG = BigDecimal.valueOf(Long.MAX_VALUE)

    /** Decimal places for a currency code, or null if unsupported. */
    fun exponent(code: String): Int? = exponents[code.uppercase()]

    /** Rounds to the nearest integer; exact halves go to the even neighbour. */
    fun roundHalfEven(value: BigDecimal): BigDecimal =
        value.setScale(0, RoundingMode.HALF_EVEN)

    /**
     * Converts minor units of `from` into minor units of `to`.
     * `rate` is units of `to` per 1 unit of `from`. Rounds once, at the end.
     */
    fun convertMinor(amount: Long, from: String, to: String, rate: BigDecimal): Long {
        val fromCode = from.uppercase()
        val toCode = to.uppercase()
        val fromExp = exponents[fromCode] ?: throw MoneyException.UnsupportedCurrency(from)
        val toExp = exponents[toCode] ?: throw MoneyException.UnsupportedCurrency(to)

        if (fromCode == toCode) return amount
        if (rate <= BigDecimal.ZERO) throw MoneyException.InvalidRate(rate)

        val exact = BigDecimal.valueOf(amount)
            .multiply(rate)
            .movePointRight(toExp - fromExp)
        val rounded = roundHalfEven(exact)
        if (rounded < MIN_LONG || rounded > MAX_LONG) {
            throw MoneyException.InvalidInput("Converted amount overflows Long: $rounded")
        }
        return rounded.longValueExact()
    }

    /**
     * Splits `total` across `members` in proportion to `weights` (largest-remainder method).
     * Leftover minor units go to the largest remainders; ties go to the lower member id
     * (compared as lowercase text).
     */
    fun computeShares(
        total: Long,
        members: List<String>,
        weights: List<BigDecimal>
    ): Map<String, Long> {
        if (total <= 0L) throw MoneyException.InvalidInput("Total must be positive")
        if (members.isEmpty()) throw MoneyException.InvalidInput("Members must not be empty")
        if (members.size != weights.size) {
            throw MoneyException.InvalidInput("Weights count must match members count")
        }
        if (members.toSet().size != members.size) {
            throw MoneyException.InvalidInput("Members must be unique")
        }
        if (weights.any { it <= BigDecimal.ZERO }) {
            throw MoneyException.InvalidInput("All weights must be positive")
        }

        val weightSum = weights.fold(BigDecimal.ZERO) { acc, w -> acc.add(w) }
        val totalBd = BigDecimal.valueOf(total)

        data class Row(val member: String, val base: Long, val remainder: BigDecimal)

        val rows = members.zip(weights).map { (member, weight) ->
            val numerator = totalBd.multiply(weight)
            // Compute floor quotient exactly with integer division using high precision scale
            val quotient = numerator.divideToIntegralValue(weightSum)
            val remainder = numerator.subtract(quotient.multiply(weightSum))
            Row(member, quotient.longValueExact(), remainder)
        }

        val leftover = total - rows.sumOf { it.base }
        val ranked = rows.sortedWith { a, b ->
            val cmp = b.remainder.compareTo(a.remainder)
            if (cmp != 0) cmp else a.member.lowercase().compareTo(b.member.lowercase())
        }

        return buildMap {
            ranked.forEachIndexed { index, row ->
                put(row.member, row.base + if (index < leftover) 1L else 0L)
            }
        }
    }

    /**
     * Net balance per member in the trip currency: paid minus owed, plus settlements
     * sent, minus settlements received. Positive means the member is owed money.
     */
    fun netBalances(
        members: List<String>,
        expenses: List<ExpenseRecord>,
        settlements: List<SettlementRecord>
    ): Map<String, Long> {
        val nets = members.associateWith { 0L }.toMutableMap()
        for (expense in expenses) {
            if (expense.isDeleted) continue
            nets[expense.payer] = (nets[expense.payer] ?: 0L) + expense.amountMinor
            for ((member, share) in expense.shares) {
                nets[member] = (nets[member] ?: 0L) - share
            }
        }
        for (settlement in settlements) {
            if (settlement.isDeleted) continue
            nets[settlement.from] = (nets[settlement.from] ?: 0L) + settlement.amountMinor
            nets[settlement.to] = (nets[settlement.to] ?: 0L) - settlement.amountMinor
        }
        return nets
    }

    /**
     * Greedy simplification: each round pays the largest remaining debtor to the
     * largest remaining creditor (ties broken by lowercase member id ascending).
     * Yields at most `n - 1` payments.
     */
    fun simplify(balances: Map<String, Long>): List<Payment> {
        val debtors = balances.filter { it.value < 0L }.mapValues { -it.value }.toMutableMap()
        val creditors = balances.filter { it.value > 0L }.toMutableMap()
        val payments = mutableListOf<Payment>()

        while (true) {
            val debtor = largest(debtors) ?: break
            val creditor = largest(creditors) ?: break
            val amount = minOf(debtors.getValue(debtor), creditors.getValue(creditor))
            payments.add(Payment(from = debtor, to = creditor, amountMinor = amount))

            val remDebtor = debtors.getValue(debtor) - amount
            if (remDebtor == 0L) debtors.remove(debtor) else debtors[debtor] = remDebtor

            val remCreditor = creditors.getValue(creditor) - amount
            if (remCreditor == 0L) creditors.remove(creditor) else creditors[creditor] = remCreditor
        }
        return payments
    }

    private fun largest(amounts: Map<String, Long>): String? =
        amounts.entries.minWithOrNull { a, b ->
            val cmp = b.value.compareTo(a.value)
            if (cmp != 0) cmp else a.key.lowercase().compareTo(b.key.lowercase())
        }?.key
}
