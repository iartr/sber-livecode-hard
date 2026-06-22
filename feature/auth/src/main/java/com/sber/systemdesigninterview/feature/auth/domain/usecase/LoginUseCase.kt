package com.sber.systemdesigninterview.feature.auth.domain.usecase

import com.sber.systemdesigninterview.feature.auth.domain.model.AuthMethod
import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, method: AuthMethod): Result<String> {
        return when (method) {
            is AuthMethod.Credentials -> authRepository.loginWithCredentials(email, method.password)
            is AuthMethod.Biometric -> authRepository.loginWithBiometric()
        }
    }
}
