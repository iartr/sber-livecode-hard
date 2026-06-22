package com.sber.systemdesigninterview.feature.accounts.di

import com.sber.systemdesigninterview.feature.accounts.presentation.DashboardViewModel
import dagger.Component

@Component(dependencies = [AccountsDependencies::class])
interface AccountsComponent {
    fun dashboardViewModelFactory(): DashboardViewModel.Factory

    @Component.Factory
    interface Factory {
        fun create(dependencies: AccountsDependencies): AccountsComponent
    }
}
