package com.sber.systemdesigninterview.feature.transactions.data

import android.util.Log
import com.sber.systemdesigninterview.core.database.dao.TransactionDao
import com.sber.systemdesigninterview.core.network.api.TransactionApi
import com.sber.systemdesigninterview.feature.transactions.domain.model.PagedList
import com.sber.systemdesigninterview.feature.transactions.domain.model.PagingError
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.repository.TransactionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class ManualPagingTransactionRepository @AssistedInject constructor(
    private val transactionApi: TransactionApi,
    private val transactionDao: TransactionDao,
    @Assisted private val accountId: String?,
) : TransactionRepository {

    private val mutex = Mutex()
    private var cursorTimestamp: Long? = null
    private var cursorId: String? = null
    private var hasMore = true

    private val _pagedTransactions = MutableStateFlow(PagedList<Transaction>(emptyList()))
    override val pagedTransactions: StateFlow<PagedList<Transaction>> = _pagedTransactions.asStateFlow()

    // TODO: [Interview — Алгоритмы] 4. Здесь keyset-пагинация. Почему не проще через offset? Что бы пошло не так?
    //  Почему курсор составной (timestamp, id), а не просто timestamp?

    // TODO: [Interview — Алгоритмы] 5. Какой индекс нужен в Room, чтобы keyset WHERE работал эффективно?
    //  Что будет, если индекса нет — как БД выполнит WHERE (timestamp < X OR (timestamp = X AND id < Y))?

    /**
     * Builds a combined PostgREST "and" filter merging account filter + keyset cursor.
     * PostgREST: ?and=(or(account),or(cursor)) — both conditions joined by AND.
     * Returns null when no filters are needed (first page, no account filter).
     */
    private fun buildCombinedFilter(includeCursor: Boolean = true): String? {
        val parts = mutableListOf<String>()

        // Sender sees debits, receiver sees credits — matches Room's account filter
        accountId?.let { id ->
            parts += "or(and(from_account_id.eq.$id,amount_cents.lte.0),and(to_account_id.eq.$id,amount_cents.gte.0))"
        }

        if (includeCursor) {
            val ts = cursorTimestamp
            val cId = cursorId
            if (ts != null && cId != null) {
                parts += "or(timestamp.lt.$ts,and(timestamp.eq.$ts,id.lt.$cId))"
            }
        }

        return if (parts.isEmpty()) null else "(${parts.joinToString(",")})"
    }

    // TODO: [Interview — Многопоточка] 4. loadNextPage() использует tryLock(), а refresh() — withLock.
    //  Почему разный подход? Что произойдёт, если оба вызвать одновременно?

    override suspend fun loadNextPage() {
        if (!mutex.tryLock()) return
        try {
            if (!hasMore || _pagedTransactions.value.isAppending) return

            _pagedTransactions.update { it.copy(isAppending = true, error = null) }

            try {
                val items = transactionApi.getTransactions(
                    limit = PAGE_SIZE,
                    combinedFilter = buildCombinedFilter(),
                )

                val entities = items.map { it.toEntity() }
                transactionDao.insertAll(entities)

                hasMore = items.size == PAGE_SIZE
                if (items.isNotEmpty()) {
                    val lastItem = entities.last()
                    cursorTimestamp = lastItem.timestamp
                    cursorId = lastItem.id
                }
                val allItems = readFromRoom(
                    limit = _pagedTransactions.value.items.size + items.size,
                )

                _pagedTransactions.value = PagedList(
                    items = allItems,
                    isAppending = false,
                    hasMore = hasMore,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "loadNextPage failed", e)
                _pagedTransactions.update {
                    it.copy(isAppending = false, error = e.toPagingError())
                }
            }
        } finally {
            mutex.unlock()
        }
    }

    override suspend fun refresh() {
        mutex.withLock {
            val hasExistingData = _pagedTransactions.value.items.isNotEmpty()

            if (hasExistingData) {
                // Pull-to-refresh: keep current data visible, no loader
                _pagedTransactions.update { it.copy(error = null) }
            } else {
                // First load: show loader
                _pagedTransactions.update { it.copy(isLoading = true, error = null) }
            }

            try {
                val items = transactionApi.getTransactions(
                    limit = PAGE_SIZE,
                    combinedFilter = buildCombinedFilter(includeCursor = false),
                )

                val entities = items.map { it.toEntity() }
                val id = accountId
                if (id != null) {
                    transactionDao.replaceByAccount(id, entities)
                } else {
                    transactionDao.replaceAll(entities)
                }

                // Reset cursor after successful API call
                hasMore = items.size == PAGE_SIZE
                if (items.isNotEmpty()) {
                    val lastItem = entities.last()
                    cursorTimestamp = lastItem.timestamp
                    cursorId = lastItem.id
                } else {
                    cursorTimestamp = null
                    cursorId = null
                }
                _pagedTransactions.value = PagedList(
                    items = readFromRoom(limit = items.size),
                    isLoading = false,
                    hasMore = hasMore,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "refresh failed", e)
                _pagedTransactions.update {
                    it.copy(
                        isLoading = false,
                        error = if (it.items.isEmpty()) e.toPagingError() else null,
                    )
                }
            }
        }
    }

    private suspend fun readFromRoom(limit: Int): List<Transaction> {
        val id = accountId
        val entities = if (id != null) {
            transactionDao.getFirstPageByAccount(id, limit = limit)
        } else {
            transactionDao.getFirstPage(limit = limit)
        }
        return entities.map { it.toDomain() }
    }

    @AssistedFactory
    interface Factory {
        fun create(accountId: String?): ManualPagingTransactionRepository
    }

    companion object {
        private const val TAG = "ManualPaging"
        private const val PAGE_SIZE = 20

        private fun Exception.toPagingError(): PagingError = when (this) {
            is IOException -> PagingError.Network
            else -> PagingError.Server
        }
    }
}
