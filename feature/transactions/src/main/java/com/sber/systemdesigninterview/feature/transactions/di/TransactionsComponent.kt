package com.sber.systemdesigninterview.feature.transactions.di

import com.sber.systemdesigninterview.feature.transactions.presentation.TransactionDetailViewModel
import com.sber.systemdesigninterview.feature.transactions.presentation.TransactionsViewModel
import dagger.Component

/**
 * GetTransactionByIdUseCase и DisputeTransactionUseCase помечены @Inject; их зависимости
 * (TransactionDao, TransactionApi) уже экспонированы в TransactionsDependencies, поэтому
 * Dagger собирает граф без дополнительных provision-методов.
 */
@Component(dependencies = [TransactionsDependencies::class])
interface TransactionsComponent {
    fun transactionsViewModelFactory(): TransactionsViewModel.Factory
    fun transactionDetailViewModelFactory(): TransactionDetailViewModel.Factory

    @Component.Factory
    interface Factory {
        fun create(dependencies: TransactionsDependencies): TransactionsComponent
    }
}
