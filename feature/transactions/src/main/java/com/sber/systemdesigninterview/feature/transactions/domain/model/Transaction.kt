package com.sber.systemdesigninterview.feature.transactions.domain.model

import com.sber.systemdesigninterview.core.common.AccountId
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.common.TransactionId
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

sealed interface Transaction {
    val id: TransactionId
    val amount: Money
    val timestamp: Instant
    val description: String

    data class Transfer(
        override val id: TransactionId,
        override val amount: Money,
        override val timestamp: Instant,
        override val description: String,
        val from: AccountId,
        val to: AccountId,
    ) : Transaction

    data class Payment(
        override val id: TransactionId,
        override val amount: Money,
        override val timestamp: Instant,
        override val description: String,
        val merchant: String,
    ) : Transaction

    data class Deposit(
        override val id: TransactionId,
        override val amount: Money,
        override val timestamp: Instant,
        override val description: String,
    ) : Transaction
}

enum class TransactionTypeFilter {
    All, Transfer, Payment, Deposit;

    fun matches(transaction: Transaction): Boolean = when (this) {
        All -> true
        Transfer -> transaction is Transaction.Transfer
        Payment -> transaction is Transaction.Payment
        Deposit -> transaction is Transaction.Deposit
    }
}

fun List<Transaction>.groupByDate(): Map<LocalDate, List<Transaction>> =
    groupBy { it.timestamp.atZone(ZoneId.systemDefault()).toLocalDate() }
