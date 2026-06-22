package com.sber.systemdesigninterview.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.sber.systemdesigninterview.core.database.entity.PendingTransferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingTransferDao {
    @Query("SELECT * FROM pending_transfers WHERE status = 'PENDING'")
    suspend fun getPending(): List<PendingTransferEntity>

    @Query("SELECT * FROM pending_transfers ORDER BY created_at DESC")
    fun observeAll(): Flow<List<PendingTransferEntity>>

    @Insert
    suspend fun insert(transfer: PendingTransferEntity)

    @Query("UPDATE pending_transfers SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
}
