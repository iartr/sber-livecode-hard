package com.sber.systemdesigninterview.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sber.systemdesigninterview.core.ui.UiText
import com.sber.systemdesigninterview.feature.auth.R
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthError
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthUiState
import com.sber.systemdesigninterview.feature.auth.domain.repository.AuthException
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthMethod
import com.sber.systemdesigninterview.feature.auth.domain.usecase.LoginUseCase
import com.sber.systemdesigninterview.feature.auth.domain.usecase.RegisterUseCase
import android.util.Patterns
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class RegisterViewModel @AssistedInject constructor(
    private val registerUseCase: RegisterUseCase,
    private val loginUseCase: LoginUseCase,
    @Assisted private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    val email: StateFlow<String> = savedStateHandle.getStateFlow(KEY_EMAIL, "")

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _navEvents = Channel<Boolean>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    fun onEmailChanged(email: String) {
        savedStateHandle[KEY_EMAIL] = email
    }

    fun onPasswordChanged(password: String) {
        _password.value = password
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _confirmPassword.value = confirmPassword
    }

    fun register() {
        val email = this.email.value
        val password = _password.value
        val confirmPassword = _confirmPassword.value

        if (email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _state.value = AuthUiState.Error(
                message = UiText.StringResource(R.string.register_empty_fields_error),
                isInputError = true,
            )
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _state.value = AuthUiState.Error(
                message = UiText.StringResource(R.string.register_invalid_email_error),
                isInputError = true,
            )
            return
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            _state.value = AuthUiState.Error(
                message = UiText.StringResource(R.string.register_password_too_short_error),
                isInputError = true,
            )
            return
        }
        if (password != confirmPassword) {
            _state.value = AuthUiState.Error(
                message = UiText.StringResource(R.string.register_passwords_mismatch_error),
                isInputError = true,
            )
            return
        }

        viewModelScope.launch {
            _state.value = AuthUiState.Loading
            registerUseCase(email, password)
                .onSuccess {
                    loginUseCase(email, AuthMethod.Credentials(password))
                        .onSuccess {
                            _state.value = AuthUiState.Idle
                            _navEvents.send(true)
                        }
                        .onFailure {
                            _state.value = AuthUiState.Idle
                            _navEvents.send(false)
                        }
                }
                .onFailure { e ->
                    _state.value = e.toRegisterUiError()
                }
        }
    }

    private fun Throwable.toRegisterUiError(): AuthUiState.Error {
        val error = (this as? AuthException)?.error
            ?: return AuthUiState.Error(UiText.StringResource(R.string.register_error_unknown))
        val isInputError = error is AuthError.EmailAlreadyExists
        val message = when (error) {
            AuthError.EmailAlreadyExists -> UiText.StringResource(R.string.register_email_already_exists_error)
            AuthError.TooManyRequests -> UiText.StringResource(R.string.register_error_too_many_requests)
            AuthError.Network -> UiText.StringResource(R.string.register_error_network)
            AuthError.ServerError -> UiText.StringResource(R.string.register_error_server)
            else -> UiText.StringResource(R.string.register_error_unknown)
        }
        return AuthUiState.Error(message = message, isInputError = isInputError)
    }

    @AssistedFactory
    interface Factory {
        fun create(savedStateHandle: SavedStateHandle): RegisterViewModel
    }

    companion object {
        private const val KEY_EMAIL = "email"
        private const val MIN_PASSWORD_LENGTH = 8
    }
}
