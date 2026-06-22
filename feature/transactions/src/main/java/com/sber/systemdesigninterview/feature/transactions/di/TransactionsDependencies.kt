package com.sber.systemdesigninterview.feature.transactions.di

import com.sber.systemdesigninterview.core.common.CacheInvalidator
import com.sber.systemdesigninterview.core.database.dao.TransactionDao
import com.sber.systemdesigninterview.core.network.api.TransactionApi

interface TransactionsDependencies {
    fun transactionApi(): TransactionApi
    fun transactionDao(): TransactionDao
    fun cacheInvalidator(): CacheInvalidator
}
