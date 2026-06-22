package com.sber.systemdesigninterview.core.network

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenReader: TokenReader,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenReader.getAccessToken()
        val request = chain.request().newBuilder().apply {
            token?.let { header("Authorization", "Bearer $it") }
        }.build()
        return chain.proceed(request)
    }
}
