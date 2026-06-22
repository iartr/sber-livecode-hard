package com.sber.systemdesigninterview.feature.accounts.domain.usecase

import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetBalanceUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    operator fun invoke(): Flow<Money> =
        accountRepository.observeAccounts().map { accounts ->
            accounts.fold(Money.ZERO) { acc, account -> acc + account.balance }
        }
}
