package com.sber.systemdesigninterview.di

import android.content.Context
import com.sber.systemdesigninterview.core.database.DatabaseModule
import com.sber.systemdesigninterview.core.network.NetworkModule
import com.sber.systemdesigninterview.core.security.SecurityBindsModule
import com.sber.systemdesigninterview.core.security.SecurityProvidesModule
import com.sber.systemdesigninterview.core.security.SessionManager
import com.sber.systemdesigninterview.feature.accounts.data.AccountCoreModule
import com.sber.systemdesigninterview.feature.accounts.di.AccountsDependencies
import com.sber.systemdesigninterview.feature.auth.data.AuthCoreModule
import com.sber.systemdesigninterview.feature.auth.di.AuthDependencies
import com.sber.systemdesigninterview.feature.transactions.di.TransactionsDependencies
import com.sber.systemdesigninterview.feature.transfers.data.TransferCoreBindsModule
import com.sber.systemdesigninterview.feature.transfers.data.TransferCoreProvidesModule
import com.sber.systemdesigninterview.feature.transfers.di.TransfersDependencies
import com.sber.systemdesigninterview.navigation.NavViewModel
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        NetworkModule::class,
        DatabaseModule::class,
        SecurityProvidesModule::class,
        SecurityBindsModule::class,
        AccountCoreModule::class,
        AuthCoreModule::class,
        TransferCoreBindsModule::class,
        TransferCoreProvidesModule::class,
        WorkerBindingModule::class,
    ]
)
// TODO: [Interview — System Design] 2. AppComponent реализует 4 dependency-интерфейса.
//  При 20 фичах здесь будет 20 интерфейсов. Проблема?

interface AppComponent :
    AuthDependencies,
    AccountsDependencies,
    TransactionsDependencies,
    TransfersDependencies {

    fun sessionManager(): SessionManager
    fun navViewModelFactory(): NavViewModel.Factory
    fun workerFactory(): DaggerWorkerFactory

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): AppComponent
    }
}
