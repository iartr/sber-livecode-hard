package com.sber.systemdesigninterview.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.sber.systemdesigninterview.core.network.SessionInvalidator
import com.sber.systemdesigninterview.core.network.TokenProvider
import com.sber.systemdesigninterview.core.network.TokenReader
import com.sber.systemdesigninterview.core.network.TokenRefresher
import com.sber.systemdesigninterview.core.network.TokenWriter
import dagger.Binds
import dagger.Module
import dagger.Provides
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SecurePrefs

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SessionPrefs

@Module
object SecurityProvidesModule {

    @SecurePrefs
    @Provides
    @Singleton
    fun provideSecurePrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            "secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    @SessionPrefs
    @Provides
    @Singleton
    fun provideSessionPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences("session_prefs", Context.MODE_PRIVATE)
}

@Module
abstract class SecurityBindsModule {

    @Binds
    @Singleton
    abstract fun bindTokenProvider(impl: SecureTokenStorage): TokenProvider

    // TODO: [Interview — SOLID] 1. SecurityModule биндит SecureTokenStorage к трём интерфейсам. Избыточно?

    @Binds
    @Singleton
    abstract fun bindTokenReader(impl: SecureTokenStorage): TokenReader

    @Binds
    @Singleton
    abstract fun bindTokenWriter(impl: SecureTokenStorage): TokenWriter

    @Binds
    @Singleton
    abstract fun bindTokenRefresher(impl: TokenRefreshService): TokenRefresher

    @Binds
    @Singleton
    abstract fun bindSessionInvalidator(impl: SessionManager): SessionInvalidator
}
