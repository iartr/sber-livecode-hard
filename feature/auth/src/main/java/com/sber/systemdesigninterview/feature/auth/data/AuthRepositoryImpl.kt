package com.sber.systemdesigninterview.feature.auth.data

import com.sber.systemdesigninterview.core.network.TokenReader
import com.sber.systemdesigninterview.core.network.TokenWriter
import com.sber.systemdesigninterview.core.network.api.AuthApi
import com.sber.systemdesigninterview.core.network.dto.LoginRequest
import com.sber.systemdesigninterview.core.network.dto.LogoutRequest
import com.sber.systemdesigninterview.core.network.dto.RefreshRequest
import com.sber.systemdesigninterview.core.network.dto.RegisterRequest
import com.sber.systemdesigninterview.core.security.SessionManager
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthError
import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthException
import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthRepository
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenReader: TokenReader,
    private val tokenWriter: TokenWriter,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun register(email: String, password: String): Result<String> {
        return try {
            val response = authApi.register(RegisterRequest(email = email, password = password))
            Result.success(response.userId)
        } catch (e: HttpException) {
            Result.failure(AuthException(e.toRegisterError(), e))
        } catch (e: IOException) {
            Result.failure(AuthException(AuthError.Network, e))
        } catch (e: Exception) {
            Result.failure(AuthException(AuthError.Unknown, e))
        }
    }

    override suspend fun loginWithCredentials(email: String, password: String): Result<String> {
        return try {
            val response = authApi.login(LoginRequest(email = email, password = password))
            tokenWriter.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                userId = response.userId,
            )
            sessionManager.onLoginSuccess()
            Result.success(response.userId)
        } catch (e: HttpException) {
            Result.failure(AuthException(e.toAuthError(), e))
        } catch (e: IOException) {
            Result.failure(AuthException(AuthError.Network, e))
        } catch (e: Exception) {
            Result.failure(AuthException(AuthError.Unknown, e))
        }
    }

    override suspend fun loginWithBiometric(): Result<String> {
        val refreshToken = tokenReader.getRefreshToken()
            ?: return Result.failure(AuthException(AuthError.NoSavedSession))
        val userId = tokenReader.getUserId()
            ?: return Result.failure(AuthException(AuthError.NoSavedSession))

        return try {
            val response = authApi.refresh(RefreshRequest(userId = userId, refreshToken = refreshToken))
            tokenWriter.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                userId = response.userId,
            )
            sessionManager.onLoginSuccess()
            Result.success(response.userId)
        } catch (e: HttpException) {
            sessionManager.logout()
            Result.failure(AuthException(AuthError.SessionExpired, e))
        } catch (e: IOException) {
            Result.failure(AuthException(AuthError.Network, e))
        } catch (e: Exception) {
            Result.failure(AuthException(AuthError.Unknown, e))
        }
    }

    override suspend fun logout() {
        try {
            val userId = tokenReader.getUserId()
            if (userId != null) {
                authApi.logout(LogoutRequest(userId))
            }
        } catch (_: Exception) {}
        sessionManager.logout()
    }

    override fun isLoggedIn(): Boolean = tokenReader.getUserId() != null

    private fun HttpException.toAuthError(): AuthError = when (code()) {
        400, 401, 422 -> AuthError.InvalidCredentials
        429 -> AuthError.TooManyRequests
        in 500..599 -> AuthError.ServerError
        else -> AuthError.Unknown
    }

    private fun HttpException.toRegisterError(): AuthError = when (code()) {
        409, 422 -> AuthError.EmailAlreadyExists
        429 -> AuthError.TooManyRequests
        in 500..599 -> AuthError.ServerError
        else -> AuthError.Unknown
    }
}
