package com.sber.systemdesigninterview.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sber.systemdesigninterview.core.security.SessionManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sber.systemdesigninterview.core.ui.daggerAssistedViewModel
import com.sber.systemdesigninterview.di.LocalAppComponent
import com.sber.systemdesigninterview.feature.auth.di.DaggerAuthComponent
import com.sber.systemdesigninterview.feature.auth.presentation.AuthScreen
import com.sber.systemdesigninterview.feature.auth.presentation.RegisterScreen
import kotlinx.serialization.Serializable
import javax.inject.Inject

// Type-safe route objects (Navigation 2.8+)
@Serializable data object AuthRoute
@Serializable data object MainShellRoute
@Serializable data object DashboardRoute
@Serializable data class TransactionsRoute(val accountId: String? = null)
@Serializable data object RegisterRoute
@Serializable data class TransactionDetailRoute(val transactionId: String)
@Serializable data object TransferRoute

class NavViewModel(
    sessionManager: SessionManager,
) : ViewModel() {
    val isAuthenticated = sessionManager.isAuthenticated

    class Factory @Inject constructor(
        private val sessionManager: SessionManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NavViewModel(sessionManager) as T
    }
}

@Composable
fun BankNavHost() {
    val navController = rememberNavController()
    val appComponent = LocalAppComponent.current
    val navViewModel: NavViewModel = viewModel(factory = appComponent.navViewModelFactory())
    val isAuthenticated by navViewModel.isAuthenticated.collectAsStateWithLifecycle()

    LaunchedEffect(isAuthenticated) {
        if (!isAuthenticated) {
            navController.navigate(AuthRoute) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val authComponent = remember {
        DaggerAuthComponent.factory().create(appComponent)
    }

    NavHost(navController = navController, startDestination = AuthRoute) {
        composable<AuthRoute> {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(MainShellRoute) {
                        popUpTo<AuthRoute> { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(RegisterRoute)
                },
                viewModel = daggerAssistedViewModel { handle ->
                    authComponent.authViewModelFactory().create(handle)
                },
            )
        }

        composable<RegisterRoute> {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(MainShellRoute) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                },
                viewModel = daggerAssistedViewModel { handle ->
                    authComponent.registerViewModelFactory().create(handle)
                },
            )
        }

        composable<MainShellRoute> {
            MainShell()
        }
    }
}
