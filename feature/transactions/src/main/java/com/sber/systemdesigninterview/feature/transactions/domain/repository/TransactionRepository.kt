package com.sber.systemdesigninterview.feature.transactions.domain.repository

import com.sber.systemdesigninterview.feature.transactions.domain.model.PagedList
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import kotlinx.coroutines.flow.StateFlow

// TODO: [Interview — SOLID] 3. У TransactionRepository одна реализация. Зачем интерфейс?

interface TransactionRepository {
    val pagedTransactions: StateFlow<PagedList<Transaction>>
    suspend fun loadNextPage()
    suspend fun refresh()
}
