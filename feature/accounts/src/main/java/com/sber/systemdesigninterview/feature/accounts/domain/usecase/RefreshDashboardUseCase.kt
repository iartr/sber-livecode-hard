package com.sber.systemdesigninterview.feature.accounts.domain.usecase

import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import javax.inject.Inject

class RefreshDashboardUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke() = accountRepository.refresh()
}
