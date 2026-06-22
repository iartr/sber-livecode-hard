package com.sber.systemdesigninterview.feature.auth.di

import com.sber.systemdesigninterview.feature.auth.presentation.AuthViewModel
import com.sber.systemdesigninterview.feature.auth.presentation.RegisterViewModel
import dagger.Component

@Component(dependencies = [AuthDependencies::class])
interface AuthComponent {
    fun authViewModelFactory(): AuthViewModel.Factory
    fun registerViewModelFactory(): RegisterViewModel.Factory

    @Component.Factory
    interface Factory {
        fun create(dependencies: AuthDependencies): AuthComponent
    }
}
