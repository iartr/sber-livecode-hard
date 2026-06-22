package com.sber.systemdesigninterview.feature.auth.domain.usecase

import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<String> {
        return authRepository.register(email, password)
    }
}
