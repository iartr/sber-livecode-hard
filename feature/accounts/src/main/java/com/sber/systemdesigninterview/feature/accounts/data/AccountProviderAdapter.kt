package com.sber.systemdesigninterview.feature.accounts.data

import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.core.common.AccountProvider
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountProviderAdapter @Inject constructor(
    private val repository: AccountRepository,
) : AccountProvider {

    override fun observeSourceAccounts(): Flow<List<Account>> =
        repository.observeAccounts().map { accounts ->
            accounts.filter { it.balance.cents > 0 }
        }

    override fun observeAllAccounts(): Flow<List<Account>> =
        repository.observeAccounts()
}
