package com.sber.systemdesigninterview.core.security

import com.sber.systemdesigninterview.core.network.TokenReader
import com.sber.systemdesigninterview.core.network.TokenRefreshFailure
import com.sber.systemdesigninterview.core.network.TokenRefreshResult
import com.sber.systemdesigninterview.core.network.TokenRefresher
import com.sber.systemdesigninterview.core.network.api.AuthApi
import com.sber.systemdesigninterview.core.network.dto.RefreshRequest
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenRefreshService @Inject constructor(
    private val authApi: AuthApi,
    private val tokenReader: TokenReader,
) : TokenRefresher {

    override suspend fun performTokenRefresh(refreshToken: String): Result<TokenRefreshResult> {
        val userId = tokenReader.getUserId()
            ?: return Result.failure(TokenRefreshFailure.TokenRejected)

        return try {
            val response = authApi.refresh(RefreshRequest(userId = userId, refreshToken = refreshToken))
            Result.success(
                TokenRefreshResult(
                    accessToken = response.accessToken,
                    refreshToken = response.refreshToken,
                )
            )
        } catch (_: IOException) {
            Result.failure(TokenRefreshFailure.NetworkError)
        } catch (e: HttpException) {
            Result.failure(TokenRefreshFailure.TokenRejected)
        } catch (_: Exception) {
            Result.failure(TokenRefreshFailure.Unknown)
        }
    }
}
