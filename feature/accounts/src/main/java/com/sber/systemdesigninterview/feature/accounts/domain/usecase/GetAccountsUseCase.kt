package com.sber.systemdesigninterview.feature.accounts.domain.usecase

import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAccountsUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    operator fun invoke(): Flow<List<Account>> = accountRepository.observeAccounts()
}
