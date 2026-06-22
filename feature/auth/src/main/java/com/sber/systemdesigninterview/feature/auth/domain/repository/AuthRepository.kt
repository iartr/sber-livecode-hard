package com.sber.systemdesigninterview.feature.auth.domain.repository

import com.sber.systemdesigninterview.feature.auth.domain.model.AuthError

// TODO: [Interview — Clean Architecture] 2. AuthRepository возвращает Result<String>, а не LoginResponse напрямую.
//  Лишний маппинг?

interface AuthRepository {
    suspend fun register(email: String, password: String): Result<String>
    suspend fun loginWithCredentials(email: String, password: String): Result<String>
    suspend fun loginWithBiometric(): Result<String>
    suspend fun logout()
    fun isLoggedIn(): Boolean
}

class AuthException(
    val error: AuthError,
    cause: Throwable? = null,
) : Exception(error.toString(), cause)
