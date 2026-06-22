package com.sber.systemdesigninterview.core.network

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

// TODO: [Interview — SOLID] 2. При отклонении токена вызывается sessionInvalidator.invalidateSession().
//  Почему не навигировать на экран логина прямо отсюда?

// TODO: [Interview — ООП] 5. TokenAuthenticator получает TokenReader/TokenWriter/TokenRefresher/SessionInvalidator
//  через конструктор, а не наследует их. Какой принцип ООП здесь применён?
//  Какие альтернативные способы организации этих зависимостей возможны и чем они хуже
//  с точки зрения тестирования, расширения и SRP?

class TokenAuthenticator @Inject constructor(
    private val tokenReader: TokenReader,
    private val tokenWriter: TokenWriter,
    private val tokenRefresher: TokenRefresher,
    private val sessionInvalidator: SessionInvalidator,
) : Authenticator {

    // TODO: [Interview — Многопоточка] 1. Зачем Mutex в TokenAuthenticator? Что произойдёт без него,
    //  если 5 запросов одновременно получат 401?

    // TODO: [Interview — Многопоточка] 2. Внутри Mutex.withLock проверяется currentToken != usedToken.
    //  Зачем эта проверка? Какой паттерн многопоточности здесь применён?

    // TODO: [Interview — Многопоточка] 6. currentToken — обычное поле, без @Volatile и
    //  AtomicReference. Безопасно ли его читать внутри withLock? Что изменится,
    //  если заменить Mutex на synchronized?

    private val mutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        // TODO: [Interview — Многопоточка] 3. Почему runBlocking здесь допустим?
        //  В каких случаях runBlocking — антипаттерн и чем его заменить?

        val newAccessToken = runBlocking {
            mutex.withLock {
                val currentToken = tokenReader.getAccessToken()
                val usedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
                if (currentToken != null && currentToken != usedToken) {
                    return@withLock currentToken
                }

                val refreshToken = tokenReader.getRefreshToken() ?: return@withLock null

                tokenRefresher.performTokenRefresh(refreshToken).fold(
                    onSuccess = { result ->
                        tokenWriter.saveTokens(result.accessToken, result.refreshToken)
                        result.accessToken
                    },
                    onFailure = { error ->
                        when (error) {
                            is TokenRefreshFailure.NetworkError -> {
                                // Transient network error — don't invalidate session, just fail this request
                                null
                            }
                            else -> {
                                // Token rejected or unknown — invalidate session, redirect to login
                                sessionInvalidator.invalidateSession()
                                null
                            }
                        }
                    }
                )
            }
        } ?: return null

        return response.request.newBuilder()
            .header("Authorization", "Bearer $newAccessToken")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var current = response.priorResponse
        while (current != null) {
            count++
            current = current.priorResponse
        }
        return count
    }
}
