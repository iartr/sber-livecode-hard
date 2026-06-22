package com.sber.systemdesigninterview.core.security

import android.content.SharedPreferences
import com.sber.systemdesigninterview.core.network.TokenProvider
import javax.inject.Inject
import javax.inject.Singleton

// TODO: [Interview — ООП] 3. Приходит требование: логировать каждую запись токена для аудита, не трогая SecureTokenStorage.
//  Какой паттерн GoF применишь? Как будет выглядеть в Dagger-графе?

// TODO: [Interview — Android SDK] 4. EncryptedSharedPreferences — что под капотом?
//  Какой алгоритм шифрования? Где хранится MasterKey? Что произойдёт при factory reset?

@Singleton
class SecureTokenStorage @Inject constructor(
    @SecurePrefs private val prefs: SharedPreferences,
) : TokenProvider {

    override fun saveTokens(accessToken: String, refreshToken: String, userId: String?) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply {
                if (userId != null) putString(KEY_USER_ID, userId)
            }
            .commit()
    }

    override fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    override fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    override fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    override fun clearTokens() {
        prefs.edit().clear().commit()
    }

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
    }
}
