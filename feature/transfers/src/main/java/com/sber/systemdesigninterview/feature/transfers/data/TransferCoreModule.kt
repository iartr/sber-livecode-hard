package com.sber.systemdesigninterview.feature.transfers.data

import android.content.Context
import androidx.work.WorkManager
import com.sber.systemdesigninterview.core.common.BackgroundTaskScheduler
import com.sber.systemdesigninterview.feature.transfers.domain.repository.TransferRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
abstract class TransferCoreBindsModule {
    @Binds
    @Singleton
    abstract fun bindTransferRepository(impl: TransferRepositoryImpl): TransferRepository

    @Binds
    @Singleton
    abstract fun bindBackgroundTaskScheduler(impl: WorkManagerTaskScheduler): BackgroundTaskScheduler
}

@Module
object TransferCoreProvidesModule {
    @Provides
    @Singleton
    fun provideWorkManager(context: Context): WorkManager =
        WorkManager.getInstance(context)
}
