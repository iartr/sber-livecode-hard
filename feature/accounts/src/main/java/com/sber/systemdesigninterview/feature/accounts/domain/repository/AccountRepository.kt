package com.sber.systemdesigninterview.feature.accounts.domain.repository

import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.feature.accounts.domain.model.RecentTransaction
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.SpendingTransaction
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAccounts(): Flow<List<Account>>
    fun observeRecentTransactions(): Flow<List<RecentTransaction>>
    fun observeSpendingTransactions(): Flow<List<SpendingTransaction>>
    suspend fun refresh()
}
