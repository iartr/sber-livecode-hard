package com.sber.systemdesigninterview.core.database

import android.content.Context
import androidx.room.Room
import com.sber.systemdesigninterview.core.database.dao.AccountDao
import com.sber.systemdesigninterview.core.database.dao.TransactionDao
import com.sber.systemdesigninterview.core.database.dao.PendingTransferDao
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "bank.db")
            // NOTE: In production, use proper Migration objects to preserve pending_transfers.
            // fallbackToDestructiveMigration is used here only for the reference app.
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideAccountDao(db: AppDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun providePendingTransferDao(db: AppDatabase): PendingTransferDao = db.pendingTransferDao()
}
