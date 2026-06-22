package com.sber.systemdesigninterview.feature.accounts.domain.usecase

import com.sber.systemdesigninterview.feature.accounts.domain.model.RecentTransaction
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecentTransactionsUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    operator fun invoke(): Flow<List<RecentTransaction>> =
        accountRepository.observeRecentTransactions()
}
