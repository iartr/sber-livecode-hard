package com.sber.systemdesigninterview.feature.auth.data

import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module

@Module
abstract class AuthCoreModule {
    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
