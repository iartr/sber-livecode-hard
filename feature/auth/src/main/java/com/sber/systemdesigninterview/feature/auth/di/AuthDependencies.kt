package com.sber.systemdesigninterview.feature.auth.di

import com.sber.systemdesigninterview.core.network.TokenReader
import com.sber.systemdesigninterview.core.security.BiometricHelper
import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthRepository

interface AuthDependencies {
    fun authRepository(): AuthRepository
    fun tokenReader(): TokenReader
    fun biometricHelper(): BiometricHelper
}
