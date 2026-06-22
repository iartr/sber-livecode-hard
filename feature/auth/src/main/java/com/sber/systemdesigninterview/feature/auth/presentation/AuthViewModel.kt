package com.sber.systemdesigninterview.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sber.systemdesigninterview.core.network.TokenReader
import com.sber.systemdesigninterview.core.security.BiometricHelper
import com.sber.systemdesigninterview.core.ui.UiText
import com.sber.systemdesigninterview.feature.auth.R
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthError
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthMethod
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthUiState
import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthException
import com.sber.systemdesigninterview.feature.auth.domain.usecase.LoginUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AuthViewModel @AssistedInject constructor(
    private val loginUseCase: LoginUseCase,
    private val tokenReader: TokenReader,
    val biometricHelper: BiometricHelper,
    @Assisted private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // TODO: [Interview — Presentation] 1. Почему StateFlow, а не LiveData?
    //  Назовите минимум 3 преимущества StateFlow в контексте Clean Architecture и Compose.

    // TODO: [Interview — Presentation] 4. ViewModel выставляет StateFlow + Channel для событий.
    //  Это MVVM или MVI? Чем отличаются?

    // TODO: [Interview — Presentation] 5. Мутации идут через _state.value = ... в 6 разных местах
    //  (loginWithCredentials, onBiometricSuccess, requestBiometricPrompt и т.д.). Это «честный» MVI
    //  или MVVM, заплетённый в MVI-стиль? Какие альтернативные структуры можно применить
    //  для централизации переходов состояния, и что они дадут?

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _hasSavedSession = MutableStateFlow(
        tokenReader.getAccessToken() != null && tokenReader.getRefreshToken() != null
    )
    val hasSavedSession: StateFlow<Boolean> = _hasSavedSession.asStateFlow()

    // TODO: [Interview — Coroutines/Flow] 4. Почему Channel для навигации, а не SharedFlow(replay=0)?
    //  Что произойдёт с событием при повороте экрана в каждом случае?

    private val _navEvents = Channel<Unit>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    private val _biometricEvents = Channel<Unit>(Channel.BUFFERED)
    val biometricEvents = _biometricEvents.receiveAsFlow()

    private val _snackbarEvents = Channel<UiText>(Channel.BUFFERED)
    val snackbarEvents = _snackbarEvents.receiveAsFlow()

    // TODO: [Interview — Android SDK] 5. почему email в SavedStateHandle, password в MutableStateFlow?

    val email: StateFlow<String> = savedStateHandle.getStateFlow(KEY_EMAIL, "")

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    init {
        if (tokenReader.getAccessToken() != null && tokenReader.getRefreshToken() != null) {
            requestBiometricPrompt()
        }
    }

    fun onEmailChanged(email: String) {
        savedStateHandle[KEY_EMAIL] = email
    }

    fun onPasswordChanged(password: String) {
        _password.value = password
    }

    fun loginWithCredentials() {
        val email = this.email.value
        val password = _password.value
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState.Error(
                message = UiText.StringResource(R.string.auth_empty_credentials_error),
                isInputError = true,
            )
            return
        }

        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            loginUseCase(email, AuthMethod.Credentials(password))
                .onSuccess {
                    _state.value = AuthUiState.Idle
                    _hasSavedSession.value = true
                    _navEvents.send(Unit)
                }
                .onFailure { e ->
                    _state.value = e.toAuthUiError()
                }
        }
    }

    fun onBiometricSuccess() {
        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            loginUseCase(email.value, AuthMethod.Biometric)
                .onSuccess {
                    _state.value = AuthUiState.Idle
                    _navEvents.send(Unit)
                }
                .onFailure { e ->
                    _hasSavedSession.value = false
                    _state.value = e.toAuthUiError()
                }
        }
    }

    fun onBiometricCancelled() {
        _state.value = AuthUiState.Idle
    }

    fun onBiometricLockout() {
        viewModelScope.launch {
            _snackbarEvents.send(UiText.StringResource(R.string.auth_biometric_lockout))
        }
    }

    fun requestBiometricPrompt() {
        if (tokenReader.getAccessToken() != null && tokenReader.getRefreshToken() != null) {
            viewModelScope.launch { _biometricEvents.send(Unit) }
        } else {
            _state.value = AuthUiState.Error(UiText.StringResource(R.string.auth_no_saved_session))
        }
    }

    // TODO: [Interview — Presentation] 2. toAuthUiError() возвращает AuthUiState.Error с UiText.StringResource внутри.
    //  Почему UiText, а не String?

    private fun Throwable.toAuthUiError(): AuthUiState.Error {
        val error = (this as? AuthException)?.error
            ?: return AuthUiState.Error(UiText.StringResource(R.string.auth_error_unknown))
        val isInputError = error is AuthError.InvalidCredentials
        val message = when (error) {
            AuthError.InvalidCredentials -> UiText.StringResource(R.string.auth_error_invalid_credentials)
            AuthError.EmailAlreadyExists -> UiText.StringResource(R.string.auth_error_unknown) // login flow never produces this
            AuthError.TooManyRequests -> UiText.StringResource(R.string.auth_error_too_many_requests)
            AuthError.Network -> UiText.StringResource(R.string.auth_error_network)
            AuthError.ServerError -> UiText.StringResource(R.string.auth_error_server)
            AuthError.SessionExpired -> UiText.StringResource(R.string.auth_error_invalid_credentials)
            AuthError.NoSavedSession -> UiText.StringResource(R.string.auth_no_saved_session)
            AuthError.Unknown -> UiText.StringResource(R.string.auth_error_unknown)
        }
        return AuthUiState.Error(message = message, isInputError = isInputError)
    }

    @AssistedFactory
    interface Factory {
        fun create(savedStateHandle: SavedStateHandle): AuthViewModel
    }

    companion object {
        private const val KEY_EMAIL = "email"
    }
}
