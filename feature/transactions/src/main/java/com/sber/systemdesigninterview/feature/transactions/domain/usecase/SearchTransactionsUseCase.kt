package com.sber.systemdesigninterview.feature.transactions.domain.usecase

import com.sber.systemdesigninterview.core.database.dao.TransactionDao
import com.sber.systemdesigninterview.feature.transactions.data.toDomain
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SearchTransactionsUseCase @Inject constructor(
    private val transactionDao: TransactionDao,
) {
    operator fun invoke(query: String, accountId: String? = null): Flow<List<Transaction>> =
        if (accountId != null) transactionDao.searchByAccount(accountId, query)
            .map { entities -> entities.map { it.toDomain() } }
        else transactionDao.search(query)
            .map { entities -> entities.map { it.toDomain() } }
}
