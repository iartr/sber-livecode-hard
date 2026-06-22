package com.sber.systemdesigninterview.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sber.systemdesigninterview.core.ui.daggerAssistedViewModel
import com.sber.systemdesigninterview.core.ui.components.VaultBottomNavBar
import com.sber.systemdesigninterview.core.ui.components.VaultNavItem
import com.sber.systemdesigninterview.di.LocalAppComponent
import com.sber.systemdesigninterview.feature.accounts.di.DaggerAccountsComponent
import com.sber.systemdesigninterview.feature.accounts.presentation.DashboardScreen
import com.sber.systemdesigninterview.feature.transactions.di.DaggerTransactionsComponent
import com.sber.systemdesigninterview.feature.transactions.presentation.TransactionDetailScreen
import com.sber.systemdesigninterview.feature.transactions.presentation.TransactionsScreen
import com.sber.systemdesigninterview.feature.transfers.di.DaggerTransfersComponent
import com.sber.systemdesigninterview.feature.transfers.presentation.TransferScreen

private fun NavBackStackEntry.tabIndex(): Int = when {
    destination.hasRoute<DashboardRoute>() -> 0
    destination.hasRoute<TransactionsRoute>() -> 1
    destination.hasRoute<TransferRoute>() -> 2
    else -> 0
}

private val slideAnimSpec = tween<IntOffset>(450, easing = EaseInOutCubic)

private fun AnimatedContentTransitionScope<NavBackStackEntry>.slideDirection() =
    if (targetState.tabIndex() > initialState.tabIndex())
        AnimatedContentTransitionScope.SlideDirection.Start
    else
        AnimatedContentTransitionScope.SlideDirection.End

private val bottomNavItems = listOf(
    VaultNavItem(label = "ГЛАВНАЯ", icon = Icons.Outlined.Home, selectedIcon = Icons.Filled.Home),
    VaultNavItem(label = "ИСТОРИЯ", icon = Icons.AutoMirrored.Outlined.List, selectedIcon = Icons.AutoMirrored.Filled.List),
    VaultNavItem(label = "ПЕРЕВОД", icon = Icons.Outlined.SyncAlt, selectedIcon = Icons.Filled.SyncAlt),
)

@Composable
fun MainShell() {
    val innerNavController = rememberNavController()
    val appComponent = LocalAppComponent.current
    val navBackStackEntry by innerNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val selectedIndex = when {
        currentDestination?.hasRoute<DashboardRoute>() == true -> 0
        currentDestination?.hasRoute<TransactionsRoute>() == true -> 1
        currentDestination?.hasRoute<TransferRoute>() == true -> 2
        else -> 0
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        NavHost(
            navController = innerNavController,
            startDestination = DashboardRoute,
            modifier = Modifier.weight(1f),
            enterTransition = { slideIntoContainer(slideDirection(), slideAnimSpec) },
            exitTransition = { slideOutOfContainer(slideDirection(), slideAnimSpec) },
            popEnterTransition = { slideIntoContainer(slideDirection(), slideAnimSpec) },
            popExitTransition = { slideOutOfContainer(slideDirection(), slideAnimSpec) },
        ) {
            composable<DashboardRoute> {
                val accountsComponent = remember {
                    DaggerAccountsComponent.factory().create(appComponent)
                }
                DashboardScreen(
                    onAccountClick = { accountId ->
                        innerNavController.navigate(TransactionsRoute(accountId))
                    },
                    onTransactionClick = { transactionId ->
                        innerNavController.navigate(TransactionDetailRoute(transactionId))
                    },
                    viewModel = viewModel(factory = accountsComponent.dashboardViewModelFactory()),
                )
            }

            composable<TransactionsRoute> {
                val transactionsComponent = remember {
                    DaggerTransactionsComponent.factory().create(appComponent)
                }
                TransactionsScreen(
                    onTransactionClick = { transactionId ->
                        innerNavController.navigate(TransactionDetailRoute(transactionId))
                    },
                    viewModel = daggerAssistedViewModel { handle ->
                        transactionsComponent.transactionsViewModelFactory().create(handle)
                    },
                )
            }

            // TODO: [Interview — Практика] Подключите экран деталей транзакции.
            //  Навигация и маршрут TransactionDetailRoute уже готовы.
            composable<TransactionDetailRoute> {
                val transactionsComponent = remember {
                    DaggerTransactionsComponent.factory().create(appComponent)
                }
                TransactionDetailScreen(
                    onBackClick = { innerNavController.popBackStack() },
                    viewModel = daggerAssistedViewModel { handle ->
                        transactionsComponent.transactionDetailViewModelFactory().create(handle)
                    },
                )
            }

            composable<TransferRoute> {
                val transfersComponent = remember {
                    DaggerTransfersComponent.factory().create(appComponent)
                }
                TransferScreen(
                    onTransferSuccess = {
                        innerNavController.navigate(DashboardRoute) {
                            popUpTo(innerNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    },
                    viewModel = daggerAssistedViewModel { handle ->
                        transfersComponent.transferViewModelFactory().create(handle)
                    },
                )
            }
        }

        VaultBottomNavBar(
            items = bottomNavItems,
            selectedIndex = selectedIndex,
            onItemClick = { index ->
                val route: Any = when (index) {
                    0 -> DashboardRoute
                    1 -> TransactionsRoute()
                    2 -> TransferRoute
                    else -> DashboardRoute
                }
                innerNavController.navigate(route) {
                    popUpTo(innerNavController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
        )
    }
}
