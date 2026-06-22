package com.sber.systemdesigninterview.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.sber.systemdesigninterview.core.database.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    abstract fun observeRecent(limit: Int = 10): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, id DESC LIMIT :limit")
    abstract suspend fun getFirstPage(limit: Int): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE timestamp < :cursorTimestamp OR (timestamp = :cursorTimestamp AND id < :cursorId) ORDER BY timestamp DESC, id DESC LIMIT :limit")
    abstract suspend fun getPageAfterCursor(cursorTimestamp: Long, cursorId: String, limit: Int): List<TransactionEntity>

    // Sender sees debits (amount <= 0), receiver sees credits (amount >= 0) — prevents duplicate display of the same transfer
    @Query("SELECT * FROM transactions WHERE (from_account_id = :accountId AND amount_cents <= 0) OR (to_account_id = :accountId AND amount_cents >= 0) ORDER BY timestamp DESC, id DESC LIMIT :limit")
    abstract suspend fun getFirstPageByAccount(accountId: String, limit: Int): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE ((from_account_id = :accountId AND amount_cents <= 0) OR (to_account_id = :accountId AND amount_cents >= 0)) AND (timestamp < :cursorTimestamp OR (timestamp = :cursorTimestamp AND id < :cursorId)) ORDER BY timestamp DESC, id DESC LIMIT :limit")
    abstract suspend fun getPageByAccountAfterCursor(accountId: String, cursorTimestamp: Long, cursorId: String, limit: Int): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(transactions: List<TransactionEntity>)

    @Query("DELETE FROM transactions")
    abstract suspend fun deleteAll()

    @Query("DELETE FROM transactions WHERE (from_account_id = :accountId AND amount_cents <= 0) OR (to_account_id = :accountId AND amount_cents >= 0)")
    abstract suspend fun deleteByAccount(accountId: String)

    @Transaction
    open suspend fun replaceAll(transactions: List<TransactionEntity>) {
        deleteAll()
        insertAll(transactions)
    }

    @Transaction
    open suspend fun replaceByAccount(accountId: String, transactions: List<TransactionEntity>) {
        deleteByAccount(accountId)
        insertAll(transactions)
    }

    @Query("SELECT * FROM transactions WHERE id = :id")
    abstract suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE description LIKE '%' || :query || '%' OR merchant LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT 200")
    abstract fun search(query: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE ((from_account_id = :accountId AND amount_cents <= 0) OR (to_account_id = :accountId AND amount_cents >= 0)) AND (description LIKE '%' || :query || '%' OR merchant LIKE '%' || :query || '%') ORDER BY timestamp DESC LIMIT 200")
    abstract fun searchByAccount(accountId: String, query: String): Flow<List<TransactionEntity>>

    @Query("SELECT type, merchant, amount_cents AS amountCents FROM transactions WHERE type IN ('payment', 'transfer') AND amount_cents > 0 ORDER BY timestamp DESC LIMIT :limit")
    abstract fun observeSpending(limit: Int = 100): Flow<List<SpendingProjection>>
}

data class SpendingProjection(
    val type: String,
    val merchant: String?,
    val amountCents: Long,
)
