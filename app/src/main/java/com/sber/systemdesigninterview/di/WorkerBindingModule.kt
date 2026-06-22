package com.sber.systemdesigninterview.di

import androidx.work.ListenableWorker
import com.sber.systemdesigninterview.feature.transfers.data.PendingTransferWorker
import dagger.Module
import dagger.Provides
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap

@Module
object WorkerBindingModule {
    @Provides
    @IntoMap
    @ClassKey(PendingTransferWorker::class)
    fun bindPendingTransferWorker(
        factory: PendingTransferWorker.Factory,
    ): WorkerCreator = WorkerCreator { context, params ->
        factory.create(context, params)
    }
}
