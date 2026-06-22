package com.sber.systemdesigninterview.feature.transfers.di

import com.sber.systemdesigninterview.core.common.AccountProvider
import com.sber.systemdesigninterview.core.common.CacheInvalidator
import com.sber.systemdesigninterview.feature.transfers.domain.repository.TransferRepository

interface TransfersDependencies {
    fun accountProvider(): AccountProvider
    fun transferRepository(): TransferRepository
    fun cacheInvalidator(): CacheInvalidator
}
