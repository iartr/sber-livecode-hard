package com.sber.systemdesigninterview.feature.transfers.data

import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.sber.systemdesigninterview.core.common.BackgroundTaskScheduler
import javax.inject.Inject
import javax.inject.Singleton

// Implementation of BackgroundTaskScheduler using WorkManager
@Singleton
class WorkManagerTaskScheduler @Inject constructor(
    private val workManager: WorkManager,
) : BackgroundTaskScheduler {

    override fun schedulePendingTransferSync() {
        val workRequest = OneTimeWorkRequestBuilder<PendingTransferWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        workManager.enqueue(workRequest)
    }
}
