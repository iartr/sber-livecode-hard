package com.sber.systemdesigninterview.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sber.systemdesigninterview.core.database.dao.AccountDao
import com.sber.systemdesigninterview.core.database.dao.TransactionDao
import com.sber.systemdesigninterview.core.database.dao.PendingTransferDao
import com.sber.systemdesigninterview.core.database.entity.AccountEntity
import com.sber.systemdesigninterview.core.database.entity.TransactionEntity
import com.sber.systemdesigninterview.core.database.entity.PendingTransferEntity

@Database(
    entities = [
        AccountEntity::class,
        TransactionEntity::class,
        PendingTransferEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun pendingTransferDao(): PendingTransferDao
}
