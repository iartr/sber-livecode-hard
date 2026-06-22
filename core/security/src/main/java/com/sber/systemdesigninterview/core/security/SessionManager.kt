package com.sber.systemdesigninterview.core.security

import android.content.SharedPreferences
import com.sber.systemdesigninterview.core.network.SessionInvalidator
import com.sber.systemdesigninterview.core.network.TokenReader
import com.sber.systemdesigninterview.core.network.TokenWriter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val tokenReader: TokenReader,
    private val tokenWriter: TokenWriter,
    @SessionPrefs private val prefs: SharedPreferences,
) : SessionInvalidator {
    // TODO: [Interview — ООП] 4. При logout() нужно очищать Room-кэш и отменять pending-переводы в WorkManager.
    //  Как добавить эту логику, не нарушая SRP SessionManager? Какой паттерн + механизм Dagger использовать?

    private val _isAuthenticated = MutableStateFlow(
        prefs.getBoolean(KEY_IS_AUTHENTICATED, false) && tokenReader.getAccessToken() != null
    )
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    fun onUserActivity() {
        prefs.edit().putLong(KEY_LAST_ACTIVITY, System.currentTimeMillis()).apply()
    }

    fun hasValidSession(): Boolean =
        tokenReader.getAccessToken() != null && tokenReader.getRefreshToken() != null

    fun softLock() {
        _isAuthenticated.value = false
        prefs.edit().putBoolean(KEY_IS_AUTHENTICATED, false).commit()
    }

    fun checkSessionTimeout(): Boolean {
        if (!_isAuthenticated.value) return false
        val lastActivity = prefs.getLong(KEY_LAST_ACTIVITY, 0L)
        if (lastActivity == 0L) return false
        if (System.currentTimeMillis() - lastActivity > SESSION_TIMEOUT_MS) {
            softLock()
            return true
        }
        return false
    }

    fun onLoginSuccess() {
        _isAuthenticated.value = true
        prefs.edit().putBoolean(KEY_IS_AUTHENTICATED, true).commit()
        onUserActivity()
    }

    override fun invalidateSession() = logout()

    // TODO: [Interview — Android SDK] 2. Здесь commit(), а не apply(). Почему?

    fun logout() {
        _isAuthenticated.value = false
        prefs.edit()
            .putBoolean(KEY_IS_AUTHENTICATED, false)
            .remove(KEY_LAST_ACTIVITY)
            .commit()
        tokenWriter.clearTokens()
    }

    companion object {
        private const val SESSION_TIMEOUT_MS = 5 * 60 * 1000L
        private const val KEY_LAST_ACTIVITY = "last_activity_time"
        private const val KEY_IS_AUTHENTICATED = "is_authenticated"
    }
}
