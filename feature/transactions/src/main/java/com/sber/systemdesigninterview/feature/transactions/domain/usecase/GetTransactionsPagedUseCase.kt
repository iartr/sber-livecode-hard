package com.sber.systemdesigninterview.feature.transactions.domain.usecase

import com.sber.systemdesigninterview.feature.transactions.domain.model.PagedList
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.StateFlow

class GetTransactionsPagedUseCase(
    private val repository: TransactionRepository,
) {
    val pagedTransactions: StateFlow<PagedList<Transaction>>
        get() = repository.pagedTransactions

    suspend fun loadNextPage() = repository.loadNextPage()

    suspend fun refresh() = repository.refresh()
}
