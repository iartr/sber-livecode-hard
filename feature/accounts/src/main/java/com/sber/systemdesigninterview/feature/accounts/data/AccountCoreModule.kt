package com.sber.systemdesigninterview.feature.accounts.data

import com.sber.systemdesigninterview.core.common.AccountProvider
import com.sber.systemdesigninterview.core.common.CacheInvalidator
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
abstract class AccountCoreModule {
    @Binds
    @Singleton
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    @Binds
    @Singleton
    abstract fun bindAccountProvider(impl: AccountProviderAdapter): AccountProvider

    @Binds
    @Singleton
    abstract fun bindCacheInvalidator(impl: AccountCacheInvalidator): CacheInvalidator
}
