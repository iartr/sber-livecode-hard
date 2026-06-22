package com.sber.systemdesigninterview.feature.transactions.data

import com.sber.systemdesigninterview.core.common.AccountId
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.common.TransactionId
import com.sber.systemdesigninterview.core.database.entity.TransactionEntity
import com.sber.systemdesigninterview.core.network.dto.TransactionDto
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import java.time.Instant

fun TransactionDto.toEntity(): TransactionEntity = TransactionEntity(
    id = id, type = type, amountCents = amountCents,
    currency = currency, timestamp = timestamp,
    description = description, fromAccountId = fromAccountId,
    toAccountId = toAccountId, merchant = merchant, status = status,
)

fun TransactionEntity.toDomain(): Transaction {
    val txId = TransactionId(id)
    val txAmount = Money(amountCents)
    val txTimestamp = Instant.ofEpochMilli(timestamp)

    return when (type) {
        "transfer" -> {
            // Both accounts are required for a valid transfer
            val from = fromAccountId
            val to = toAccountId
            if (from != null && to != null) {
                Transaction.Transfer(
                    id = txId, amount = txAmount, timestamp = txTimestamp,
                    description = description,
                    from = AccountId(from),
                    to = AccountId(to),
                )
            } else {
                // Malformed transfer data — fall back to Deposit
                Transaction.Deposit(
                    id = txId, amount = txAmount, timestamp = txTimestamp,
                    description = description,
                )
            }
        }
        "payment" -> Transaction.Payment(
            id = txId, amount = txAmount, timestamp = txTimestamp,
            description = description,
            merchant = merchant ?: "Неизвестный",
        )
        else -> Transaction.Deposit(
            id = txId, amount = txAmount, timestamp = txTimestamp,
            description = description,
        )
    }
}
