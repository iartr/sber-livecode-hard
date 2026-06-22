package com.sber.systemdesigninterview.feature.transfers.domain.usecase

import com.sber.systemdesigninterview.core.common.CacheInvalidator
import com.sber.systemdesigninterview.feature.transfers.domain.model.TransferResult
import com.sber.systemdesigninterview.feature.transfers.domain.repository.TransferRepository
import java.util.UUID
import javax.inject.Inject

class MakeTransferUseCase @Inject constructor(
    private val transferRepository: TransferRepository,
    private val cacheInvalidator: CacheInvalidator,
) {
    suspend operator fun invoke(
        fromAccountId: String,
        toAccountId: String,
        amountCents: Long,
    ): TransferResult {
        // TODO: [Interview — Clean Architecture] 1. require() и cacheInvalidator.invalidate() в UseCase, а не в Repository.
        //  Почему? Какая ответственность у UseCase vs Repository?

        require(fromAccountId != toAccountId) { "Cannot transfer to the same account" }
        require(amountCents > 0) { "Amount must be positive" }

        val idempotencyKey = UUID.randomUUID().toString()
        val result = transferRepository.makeTransfer(
            fromAccountId = fromAccountId,
            toAccountId = toAccountId,
            amountCents = amountCents,
            idempotencyKey = idempotencyKey,
        )

        // TODO: [Interview — System Design] 3. cacheInvalidator.invalidate() — точечный сигнал «обнови всё»,
        //  а не drop конкретной строки в Room. Какие альтернативные стратегии инвалидации и
        //  синхронизации кэша применимы для банковского оффлайн-first приложения?
        //  Что выбрать для accounts (источник правды — сервер) и для pending_transfers
        //  (источник правды — клиент)? Чем это связано с CAP-теоремой?

        if (result is TransferResult.Completed) {
            try {
                cacheInvalidator.invalidate()
            } catch (_: Exception) {
            }
        }

        return result
    }
}
