package com.sber.systemdesigninterview.core.network

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class SupabaseApiKeyInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .build()
        return chain.proceed(request)
    }
}
