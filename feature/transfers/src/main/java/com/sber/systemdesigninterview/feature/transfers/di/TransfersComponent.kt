package com.sber.systemdesigninterview.feature.transfers.di

import com.sber.systemdesigninterview.feature.transfers.presentation.TransferViewModel
import dagger.Component

@Component(dependencies = [TransfersDependencies::class])
interface TransfersComponent {
    fun transferViewModelFactory(): TransferViewModel.Factory

    @Component.Factory
    interface Factory {
        fun create(dependencies: TransfersDependencies): TransfersComponent
    }
}
