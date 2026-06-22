package com.sber.systemdesigninterview.feature.accounts.di

import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import com.sber.systemdesigninterview.feature.accounts.domain.model.MerchantCategoryResolver

interface AccountsDependencies {
    fun accountRepository(): AccountRepository
    fun merchantCategoryResolver(): MerchantCategoryResolver
}
