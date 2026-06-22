package com.sber.systemdesigninterview.core.common

import java.text.NumberFormat
import java.util.Locale

// TODO: [Interview — Kotlin] 1. Money — @JvmInline value class. Чем отличается от data class на уровне JVM?
// TODO: [Interview — Kotlin] 2. Money хранится внутри data class (Account, CategorySpending) и в Flow/List.
//  Есть ли тогда смысл в value class?

// TODO: [Interview — Kotlin] 6. Money переопределяет operator fun plus/minus и реализует Comparable<Money>.
//  Во что эти operator fun компилируются на JVM? Можно ли вызвать `a + b` из Java?
//  Что произойдёт, если убрать слово `operator`? Что произойдёт с боксингом при вызове compareTo
//  через интерфейс Comparable<Money>?

@JvmInline
value class Money(val cents: Long) : Comparable<Money> {
    val rubles: Double get() = cents / 100.0

    operator fun plus(other: Money) = Money(cents + other.cents)
    operator fun minus(other: Money) = Money(cents - other.cents)
    override operator fun compareTo(other: Money) = cents.compareTo(other.cents)

    fun format(currencySymbol: String = "₽"): String {
        return "${FORMATTER.format(rubles)} $currencySymbol"
    }

    companion object {
        fun fromRubles(rubles: Double) = Money(Math.round(rubles * 100))
        val ZERO = Money(0)

        private val FORMATTER: NumberFormat = NumberFormat.getNumberInstance(Locale("ru", "RU")).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }
}

@JvmInline
value class AccountId(val value: String)

@JvmInline
value class TransactionId(val value: String)

@JvmInline
value class UserId(val value: String)
