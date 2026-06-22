package com.sber.systemdesigninterview.feature.transfers.domain.repository

import com.sber.systemdesigninterview.feature.transfers.domain.model.TransferResult

interface TransferRepository {
    suspend fun makeTransfer(
        fromAccountId: String,
        toAccountId: String,
        amountCents: Long,
        idempotencyKey: String,
    ): TransferResult
}
