package com.sber.systemdesigninterview.feature.auth.presentation

import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sber.systemdesigninterview.core.ui.components.GradientButton
import com.sber.systemdesigninterview.core.ui.components.VaultSecondaryButton
import com.sber.systemdesigninterview.core.ui.components.VaultCard
import com.sber.systemdesigninterview.core.ui.components.VaultTextField
import com.sber.systemdesigninterview.feature.auth.R
import com.sber.systemdesigninterview.feature.auth.domain.model.AuthUiState

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: AuthViewModel,
) {
    // TODO: [Interview — Compose] 1. AuthScreen принимает ViewModel, AuthContent — примитивы.
    //  Как Compose решает, перевызывать ли функцию при рекомпозиции?

    val state by viewModel.state.collectAsStateWithLifecycle()
    val hasSavedSession by viewModel.hasSavedSession.collectAsStateWithLifecycle()
    val email by viewModel.email.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val biometricHelper = viewModel.biometricHelper
    val snackbarHostState = remember { SnackbarHostState() }

    // TODO: [Interview — Compose] 2. LaunchedEffect(Unit) — почему Unit как ключ? Когда нужен другой?

    LaunchedEffect(Unit) {
        viewModel.navEvents.collect { onAuthSuccess() }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message.asString(context))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.biometricEvents.collect {
            val activity = context as? FragmentActivity
            if (activity != null && biometricHelper.canAuthenticate(activity)) {
                biometricHelper.authenticate(
                    activity = activity,
                    onSuccess = { viewModel.onBiometricSuccess() },
                    onError = { errorCode, _ ->
                        when (errorCode) {
                            BiometricPrompt.ERROR_LOCKOUT,
                            BiometricPrompt.ERROR_LOCKOUT_PERMANENT,
                            -> viewModel.onBiometricLockout()
                            else -> viewModel.onBiometricCancelled()
                        }
                    },
                )
            } else {
                viewModel.onBiometricCancelled()
            }
        }
    }

    val errorMessage = (state as? AuthUiState.Error)?.message?.asString()

    AuthContent(
        isLoading = state is AuthUiState.Loading,
        errorMessage = errorMessage,
        isInputError = (state as? AuthUiState.Error)?.isInputError == true,
        email = email,
        password = password,
        hasSavedSession = hasSavedSession,
        snackbarHostState = snackbarHostState,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClick = viewModel::loginWithCredentials,
        onBiometricClick = viewModel::requestBiometricPrompt,
        onRegisterClick = onRegisterClick,
    )
}

@Composable
private fun AuthContent(
    isLoading: Boolean,
    errorMessage: String?,
    isInputError: Boolean,
    email: String,
    password: String,
    hasSavedSession: Boolean,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClick: () -> Unit,
    onBiometricClick: () -> Unit,
    onRegisterClick: () -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { padding ->
        // Decorative gradient line at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Brand identity
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.auth_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.02).em,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.auth_subtitle),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Login form card
            VaultCard(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = stringResource(R.string.auth_email_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.1.em,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    VaultTextField(
                        value = email,
                        onValueChange = onEmailChanged,
                        label = "",
                        placeholder = "name@domain.com",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        isError = isInputError,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.auth_password_label).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.1.em,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = {}) {
                            Text(
                                text = stringResource(R.string.auth_forgot),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    VaultTextField(
                        value = password,
                        onValueChange = onPasswordChanged,
                        label = "",
                        placeholder = "••••••••",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { onLoginClick() }),
                        visualTransformation = PasswordVisualTransformation(),
                        isError = isInputError,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    AnimatedContent(targetState = isLoading, label = "auth_loading") { loading ->
                        if (loading) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        } else {
                            Column {
                                GradientButton(
                                    text = stringResource(R.string.auth_login_button),
                                    onClick = onLoginClick,
                                    enabled = email.isNotBlank() && password.isNotBlank(),
                                )

                                if (hasSavedSession) {
                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        HorizontalDivider(
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        )
                                        Text(
                                            text = stringResource(R.string.auth_biometric_section),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            fontWeight = FontWeight.Bold,
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    VaultSecondaryButton(
                                        text = stringResource(R.string.auth_biometric_button),
                                        onClick = onBiometricClick,
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Default.Fingerprint,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error message
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Footer
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.auth_no_account),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRegisterClick) {
                    Text(
                        text = stringResource(R.string.auth_register),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthContentIdlePreview() {
    AuthContent(
        isLoading = false,
        errorMessage = null,
        isInputError = false,
        email = "",
        password = "",
        hasSavedSession = false,
        onEmailChanged = {},
        onPasswordChanged = {},
        onLoginClick = {},
        onBiometricClick = {},
        onRegisterClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun AuthContentWithBiometricPreview() {
    AuthContent(
        isLoading = false,
        errorMessage = null,
        isInputError = false,
        email = "",
        password = "",
        hasSavedSession = true,
        onEmailChanged = {},
        onPasswordChanged = {},
        onLoginClick = {},
        onBiometricClick = {},
        onRegisterClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun AuthContentErrorPreview() {
    AuthContent(
        isLoading = false,
        errorMessage = "Неверный email или пароль",
        isInputError = true,
        email = "test@mail.ru",
        password = "123",
        hasSavedSession = true,
        onEmailChanged = {},
        onPasswordChanged = {},
        onLoginClick = {},
        onBiometricClick = {},
        onRegisterClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun AuthContentLoadingPreview() {
    AuthContent(
        isLoading = true,
        errorMessage = null,
        isInputError = false,
        email = "test@mail.ru",
        password = "123",
        hasSavedSession = false,
        onEmailChanged = {},
        onPasswordChanged = {},
        onLoginClick = {},
        onBiometricClick = {},
        onRegisterClick = {},
    )
}
