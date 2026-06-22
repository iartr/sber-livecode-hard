package com.sber.systemdesigninterview.core.network

import com.sber.systemdesigninterview.core.network.api.AccountApi
import com.sber.systemdesigninterview.core.network.api.AuthApi
import com.sber.systemdesigninterview.core.network.api.TransactionApi
import com.sber.systemdesigninterview.core.network.api.TransferApi
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthClient

@Module
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    private fun loggingInterceptor() = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.NONE
    }

    // TODO: [Interview — System Design] 1. Два OkHttp-клиента: Auth (только apikey) и Data (apikey + JWT).
    //  Зачем разделять? Что произойдёт, если использовать один клиент с TokenAuthenticator для логина?

    // Auth client
    @AuthClient
    @Provides
    @Singleton
    fun provideAuthOkHttpClient(
        supabaseApiKeyInterceptor: SupabaseApiKeyInterceptor,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(supabaseApiKeyInterceptor)
            .addInterceptor(loggingInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

    // Data client
    @Provides
    @Singleton
    fun provideDataOkHttpClient(
        supabaseApiKeyInterceptor: SupabaseApiKeyInterceptor,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(supabaseApiKeyInterceptor)
            .addInterceptor(authInterceptor)              .addInterceptor(loggingInterceptor())
            .authenticator(tokenAuthenticator)          // On 401: refresh JWT via RPC
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(@AuthClient authClient: OkHttpClient, json: Json): AuthApi =
        Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/rest/v1/")
            .client(authClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideDataRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/rest/v1/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides @Singleton
    fun provideAccountApi(retrofit: Retrofit): AccountApi = retrofit.create(AccountApi::class.java)

    @Provides @Singleton
    fun provideTransactionApi(retrofit: Retrofit): TransactionApi = retrofit.create(TransactionApi::class.java)

    @Provides @Singleton
    fun provideTransferApi(retrofit: Retrofit): TransferApi = retrofit.create(TransferApi::class.java)
}
