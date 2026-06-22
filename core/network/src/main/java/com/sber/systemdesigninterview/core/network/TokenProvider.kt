package com.sber.systemdesigninterview.core.network

// TODO: [Interview — ООП] 1. SecureTokenStorage реализует TokenProvider, который наследует TokenReader и TokenWriter.
//  Какие принципы ООП здесь применяются и зачем такая иерархия вместо одного интерфейса?

// TODO: [Interview — ООП] 2. Какой принцип ООП позволяет передать SecureTokenStorage туда, где ожидается TokenReader?
//  Чем отличалось бы поведение, если бы TokenReader был абстрактным классом, а не интерфейсом?

interface TokenReader {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun getUserId(): String?
}

interface TokenWriter {
    fun saveTokens(accessToken: String, refreshToken: String, userId: String? = null)
    fun clearTokens()
}

interface TokenProvider : TokenReader, TokenWriter

interface TokenRefresher {
    /**
     * Attempts to refresh the access token using the given refresh token.
     * Returns [Result.success] with new tokens on success.
     * Returns [Result.failure] with [TokenRefreshFailure] on failure.
     */
    suspend fun performTokenRefresh(refreshToken: String): Result<TokenRefreshResult>
}

sealed class TokenRefreshFailure(message: String) : Exception(message) {
    data object NetworkError : TokenRefreshFailure("Network error during token refresh")
    data object TokenRejected : TokenRefreshFailure("Refresh token rejected by server")
    data object Unknown : TokenRefreshFailure("Unknown token refresh error")
}

data class TokenRefreshResult(
    val accessToken: String,
    val refreshToken: String,
)
