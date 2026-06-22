package com.sber.systemdesigninterview.feature.transfers.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.sber.systemdesigninterview.core.database.dao.PendingTransferDao
import com.sber.systemdesigninterview.core.network.api.TransferApi
import com.sber.systemdesigninterview.core.network.dto.MakeTransferRequest
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import java.io.IOException

// TODO: [Interview — Android SDK] 3. Почему WorkManager, а не корутина в viewModelScope?
//  Что произойдёт с корутиной при убийстве процесса? Какие гарантии даёт WorkManager?

class PendingTransferWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val transferApi: TransferApi,
    private val pendingTransferDao: PendingTransferDao,
) : CoroutineWorker(context, params) {

    // TODO: [Interview — Многопоточка] 5. PendingTransferWorker обрабатывает переводы в цикле.
    //  Что если Worker запустится повторно, пока предыдущий ещё работает?

    override suspend fun doWork(): Result {
        val pending = pendingTransferDao.getPending()
        if (pending.isEmpty()) return Result.success()

        var hasNetworkError = false

        for (transfer in pending) {
            try {
                transferApi.makeTransfer(
                    MakeTransferRequest(
                        fromAccountId = transfer.fromAccountId,
                        toAccountId = transfer.toAccountId,
                        amountCents = transfer.amountCents,
                        idempotencyKey = transfer.idempotencyKey,
                    )
                )
                pendingTransferDao.updateStatus(transfer.id, "SENT")
            } catch (_: IOException) {
                hasNetworkError = true
            } catch (_: Exception) {
                pendingTransferDao.updateStatus(transfer.id, "FAILED")
            }
        }

        return if (hasNetworkError) Result.retry() else Result.success()
    }

    @AssistedFactory
    interface Factory {
        fun create(context: Context, params: WorkerParameters): PendingTransferWorker
    }
}
