package com.sber.systemdesigninterview.feature.auth.domain.model

import com.sber.systemdesigninterview.core.ui.UiText

sealed interface AuthMethod {
    data class Credentials(val password: String) : AuthMethod
    data object Biometric : AuthMethod
}

sealed interface AuthError {
    data object InvalidCredentials : AuthError
    data object EmailAlreadyExists : AuthError
    data object TooManyRequests : AuthError
    data object Network : AuthError
    data object ServerError : AuthError
    data object SessionExpired : AuthError
    data object NoSavedSession : AuthError
    data object Unknown : AuthError
}

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val message: UiText, val isInputError: Boolean = false) : AuthUiState
}
