package com.sber.systemdesigninterview.feature.transfers.data

import com.sber.systemdesigninterview.core.common.BackgroundTaskScheduler
import com.sber.systemdesigninterview.core.database.dao.PendingTransferDao
import com.sber.systemdesigninterview.core.database.entity.PendingTransferEntity
import com.sber.systemdesigninterview.core.network.api.TransferApi
import com.sber.systemdesigninterview.core.network.dto.MakeTransferRequest
import com.sber.systemdesigninterview.feature.transfers.domain.model.TransferResult
import com.sber.systemdesigninterview.feature.transfers.domain.repository.TransferRepository
import java.io.IOException
import java.util.UUID
import javax.inject.Inject

class TransferRepositoryImpl @Inject constructor(
    private val transferApi: TransferApi,
    private val pendingTransferDao: PendingTransferDao,
    private val backgroundTaskScheduler: BackgroundTaskScheduler,
) : TransferRepository {

    override suspend fun makeTransfer(
        fromAccountId: String,
        toAccountId: String,
        amountCents: Long,
        idempotencyKey: String,
    ): TransferResult {
        return try {
            val response = transferApi.makeTransfer(
                MakeTransferRequest(
                    fromAccountId = fromAccountId,
                    toAccountId = toAccountId,
                    amountCents = amountCents,
                    idempotencyKey = idempotencyKey,
                )
            )
            TransferResult.Completed(response.id)
        } catch (e: IOException) {
            val pendingId = UUID.randomUUID().toString()
            pendingTransferDao.insert(
                PendingTransferEntity(
                    id = pendingId,
                    fromAccountId = fromAccountId,
                    toAccountId = toAccountId,
                    amountCents = amountCents,
                    idempotencyKey = idempotencyKey,
                    status = "PENDING",
                )
            )
            backgroundTaskScheduler.schedulePendingTransferSync()
            TransferResult.Pending(pendingId)
        } catch (e: Exception) {
            TransferResult.Failed(e.message ?: "Transfer failed")
        }
    }
}
