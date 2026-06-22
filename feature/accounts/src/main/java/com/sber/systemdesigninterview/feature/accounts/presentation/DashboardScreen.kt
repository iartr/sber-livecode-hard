package com.sber.systemdesigninterview.feature.accounts.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.core.common.AccountType
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.ui.components.ErrorScreen
import com.sber.systemdesigninterview.core.ui.components.LoadingScreen
import com.sber.systemdesigninterview.core.ui.components.MoneyText
import com.sber.systemdesigninterview.core.ui.components.VaultCard
import com.sber.systemdesigninterview.feature.accounts.R
import com.sber.systemdesigninterview.feature.accounts.domain.model.CategorySpending
import com.sber.systemdesigninterview.feature.accounts.domain.model.DashboardState
import com.sber.systemdesigninterview.feature.accounts.domain.model.RecentTransaction
import com.sber.systemdesigninterview.feature.accounts.domain.model.SpendingCategory

@Composable
fun DashboardScreen(
    onAccountClick: (String) -> Unit,
    onTransactionClick: (String) -> Unit,
    viewModel: DashboardViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    DashboardContent(
        state = state,
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refresh,
        onAccountClick = onAccountClick,
        onTransactionClick = onTransactionClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardContent(
    state: DashboardState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onAccountClick: (String) -> Unit,
    onTransactionClick: (String) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        when (state) {
            is DashboardState.Loading -> LoadingScreen(modifier = Modifier.padding(padding))
            is DashboardState.Error -> ErrorScreen(
                message = state.message,
                onRetry = onRefresh,
                modifier = Modifier.padding(padding),
            )
            is DashboardState.Content -> {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.padding(padding),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        // Hero greeting
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                Text(
                                    text = stringResource(R.string.dashboard_greeting),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.dashboard_overview),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        // Balance card
                        item {
                            BalanceCard(balance = state.totalBalance)
                        }

                        // Active Accounts
                        item {
                            Text(
                                text = stringResource(R.string.dashboard_active_accounts),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }

                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(items = state.accounts, key = { it.id.value }) { account ->
                                    AccountCard(
                                        account = account,
                                        onClick = { onAccountClick(account.id.value) },
                                    )
                                }
                            }
                        }

                        // Spending analytics
                        if (state.spendingByCategory.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.dashboard_spending_analytics),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                            }

                            item {
                                VaultCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        state.spendingByCategory.forEachIndexed { index, spending ->
                                            SpendingCategoryItem(spending = spending)
                                            if (index < state.spendingByCategory.lastIndex) {
                                                Spacer(modifier = Modifier.height(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Recent Transactions
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.dashboard_recent_transactions),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                TextButton(onClick = {}) {
                                    Text(
                                        text = stringResource(R.string.dashboard_filter),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }

                        items(items = state.recentTransactions, key = { it.id }) { transaction ->
                            TransactionItem(
                                transaction = transaction,
                                onClick = { onTransactionClick(transaction.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Money) {
    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = stringResource(R.string.dashboard_total_balance),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.05.em,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoneyText(
                    money = balance,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.02).em,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
}
    }
}

@Composable
private fun AccountCard(account: Account, onClick: () -> Unit) {
    val (icon, color) = when (account.type) {
        AccountType.Checking -> Icons.Default.CreditCard to MaterialTheme.colorScheme.secondary
        AccountType.Savings -> Icons.Default.AccountBalanceWallet to MaterialTheme.colorScheme.primary
        AccountType.Credit -> Icons.Default.CreditCard to MaterialTheme.colorScheme.tertiary
    }
    val typeName = when (account.type) {
        AccountType.Checking -> stringResource(R.string.dashboard_account_checking)
        AccountType.Savings -> stringResource(R.string.dashboard_account_savings)
        AccountType.Credit -> stringResource(R.string.dashboard_account_credit)
    }

    VaultCard(
        modifier = Modifier.width(240.dp),
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = typeName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            MoneyText(
                money = account.balance,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "**** ${account.id.value.takeLast(4)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TransactionItem(transaction: RecentTransaction, onClick: () -> Unit) {
    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = transactionIcon(transaction.type),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            MoneyText(
                money = transaction.amount,
                style = MaterialTheme.typography.bodyLarge,
                color = if (transaction.amount.cents >= 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}

@Composable
private fun SpendingCategoryItem(spending: CategorySpending) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = spendingCategoryIcon(spending.category),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = spending.category.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            MoneyText(
                money = spending.total,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { spending.percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = spending.category.color(),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    }
}

private fun transactionIcon(type: String): ImageVector = when (type) {
    "payment" -> Icons.Default.CreditCard
    "transfer" -> Icons.AutoMirrored.Outlined.Send
    else -> Icons.Outlined.AddCircle
}

private fun spendingCategoryIcon(category: SpendingCategory): ImageVector = when (category) {
    SpendingCategory.Food -> Icons.Filled.ShoppingCart
    SpendingCategory.Transport -> Icons.Filled.DirectionsBus
    SpendingCategory.Entertainment -> Icons.Filled.SportsEsports
    SpendingCategory.Shopping -> Icons.Filled.ShoppingBag
    SpendingCategory.Health -> Icons.Filled.LocalHospital
    SpendingCategory.Utilities -> Icons.Filled.Bolt
    SpendingCategory.Transfer -> Icons.AutoMirrored.Outlined.Send
    SpendingCategory.Other -> Icons.Default.CreditCard
}

private fun SpendingCategory.color(): Color = when (this) {
    SpendingCategory.Food -> Color(0xFF4CAF50)
    SpendingCategory.Transport -> Color(0xFF2196F3)
    SpendingCategory.Entertainment -> Color(0xFFFF9800)
    SpendingCategory.Shopping -> Color(0xFFE91E63)
    SpendingCategory.Health -> Color(0xFFFF5722)
    SpendingCategory.Utilities -> Color(0xFF607D8B)
    SpendingCategory.Transfer -> Color(0xFF9C27B0)
    SpendingCategory.Other -> Color(0xFF795548)
}
