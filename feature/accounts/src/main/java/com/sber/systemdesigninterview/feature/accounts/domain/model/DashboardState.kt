package com.sber.systemdesigninterview.feature.accounts.domain.model

import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.core.common.Money

sealed interface DashboardState {
    data object Loading : DashboardState
    data class Content(
        val accounts: List<Account>,
        val recentTransactions: List<RecentTransaction>,
        val totalBalance: Money,
        val spendingByCategory: List<CategorySpending> = emptyList(),
    ) : DashboardState
    data class Error(val message: String?) : DashboardState
}

// Domain model — not tied to any UI concept
data class RecentTransaction(
    val id: String,
    val description: String,
    val amount: Money,
    val timestamp: Long,
    val type: String,
)
