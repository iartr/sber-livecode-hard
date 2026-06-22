package com.sber.systemdesigninterview.feature.transactions.di

import com.sber.systemdesigninterview.feature.transactions.presentation.TransactionDetailViewModel
import com.sber.systemdesigninterview.feature.transactions.presentation.TransactionsViewModel
import dagger.Component

/**
 * TODO: [Interview — Практика] TransactionDetailViewModel.Factory уже добавлена ниже.
 *  Убедитесь, что Dagger может предоставить все зависимости для GetTransactionByIdUseCase.
 *  Если чего-то не хватает в TransactionsDependencies — добавьте provision method.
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
