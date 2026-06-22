package com.sber.systemdesigninterview.feature.accounts.data

import androidx.room.withTransaction
import com.sber.systemdesigninterview.core.database.AppDatabase
import com.sber.systemdesigninterview.core.database.dao.AccountDao
import com.sber.systemdesigninterview.core.database.dao.TransactionDao
import com.sber.systemdesigninterview.core.network.api.AccountApi
import com.sber.systemdesigninterview.core.network.api.TransactionApi
import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.feature.accounts.domain.model.RecentTransaction
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.SpendingTransaction
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val accountApi: AccountApi,
    private val transactionApi: TransactionApi,
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val database: AppDatabase,
) : AccountRepository {

    override fun observeAccounts(): Flow<List<Account>> =
        accountDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeRecentTransactions(): Flow<List<RecentTransaction>> =
        transactionDao.observeRecent().map { entities -> entities.map { it.toRecentTransaction() } }

    override fun observeSpendingTransactions(): Flow<List<SpendingTransaction>> =
        transactionDao.observeSpending().map { projections ->
            projections.map { SpendingTransaction(it.type, it.merchant, it.amountCents) }
        }

    override suspend fun refresh() {
        val (accounts, transactions) = coroutineScope {
            val a = async { accountApi.getAccounts() }
            val t = async { transactionApi.getRecentTransactions() }
            Pair(a.await(), t.await())
        }

        database.withTransaction {
            // Replace accounts (full refresh)
            accountDao.deleteAll()
            accountDao.insertAll(accounts.map { it.toEntity() })
            // Upsert recent transactions — don't delete paginated cache from RemoteMediator
            transactionDao.insertAll(transactions.map { it.toEntity() })
        }
    }
}
