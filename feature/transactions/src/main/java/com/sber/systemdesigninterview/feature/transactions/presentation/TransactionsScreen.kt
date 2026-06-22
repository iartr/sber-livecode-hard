package com.sber.systemdesigninterview.feature.transactions.presentation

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sber.systemdesigninterview.feature.transactions.R
import com.sber.systemdesigninterview.core.ui.components.MoneyText
import com.sber.systemdesigninterview.core.ui.components.VaultCard
import com.sber.systemdesigninterview.core.ui.components.VaultTextField
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.model.TransactionTypeFilter
import com.sber.systemdesigninterview.feature.transactions.domain.model.groupByDate
import com.sber.systemdesigninterview.feature.transactions.presentation.TransactionsViewModel.Companion.toMessage
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

// TODO: [Interview — Compose] 5. Везде в этом файле collectAsStateWithLifecycle,
//  а не collectAsState. Почему? Как это связано с тем, что во ViewModel используется
//  stateIn(WhileSubscribed(...))?

@Composable
fun TransactionsScreen(
    onTransactionClick: (String) -> Unit,
    viewModel: TransactionsViewModel,
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val pagedList by viewModel.pagedTransactions.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()

    TransactionsContent(
        searchQuery = searchQuery,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        isSearchActive = isSearchActive,
        searchResults = searchResults,
        transactions = pagedList.items,
        isLoading = pagedList.isLoading,
        isAppending = pagedList.isAppending,
        hasMore = pagedList.hasMore,
        error = pagedList.error?.toMessage(),
        onLastItemVisible = viewModel::onLastItemVisible,
        onTransactionClick = onTransactionClick,
        selectedFilter = selectedFilter,
        onFilterSelected = viewModel::onFilterSelected,
        title = if (viewModel.isFilteredByAccount) stringResource(R.string.transactions_by_account) else stringResource(R.string.transactions_history),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionsContent(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    isSearchActive: Boolean,
    searchResults: List<Transaction>,
    transactions: List<Transaction>,
    isLoading: Boolean,
    isAppending: Boolean,
    hasMore: Boolean,
    error: String?,
    onLastItemVisible: () -> Unit,
    onTransactionClick: (String) -> Unit,
    selectedFilter: TransactionTypeFilter,
    onFilterSelected: (TransactionTypeFilter) -> Unit,
    title: String,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VaultTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    label = "",
                    placeholder = stringResource(R.string.transactions_search_placeholder),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {},
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = stringResource(R.string.transactions_filters),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Filter chips
            val filterOptions = listOf(
                TransactionTypeFilter.All to stringResource(R.string.transactions_filter_all),
                TransactionTypeFilter.Transfer to stringResource(R.string.transactions_filter_transfers),
                TransactionTypeFilter.Payment to stringResource(R.string.transactions_filter_payments),
                TransactionTypeFilter.Deposit to stringResource(R.string.transactions_filter_deposits),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp),
            ) {
                items(filterOptions) { (filter, label) ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onFilterSelected(filter) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        border = null,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isSearchActive) {
                TransactionList(
                    transactions = searchResults,
                    onTransactionClick = onTransactionClick,
                    emptyMessage = stringResource(R.string.transactions_empty),
                )
            } else if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
            } else {
                GroupedTransactionList(
                    transactions = transactions,
                    isAppending = isAppending,
                    hasMore = hasMore,
                    error = error,
                    onLastItemVisible = onLastItemVisible,
                    onTransactionClick = onTransactionClick,
                )
            }
        }
    }
}

@Composable
private fun TransactionList(
    transactions: List<Transaction>,
    onTransactionClick: (String) -> Unit,
    emptyMessage: String,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        if (transactions.isEmpty()) {
            item {
                Text(
                    text = emptyMessage,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(items = transactions, key = { it.id.value }) { transaction ->
            TransactionListItem(
                transaction = transaction,
                onClick = { onTransactionClick(transaction.id.value) },
            )
        }
    }
}

@Composable
private fun GroupedTransactionList(
    transactions: List<Transaction>,
    isAppending: Boolean,
    hasMore: Boolean,
    error: String?,
    onLastItemVisible: () -> Unit,
    onTransactionClick: (String) -> Unit,
) {
    val grouped = transactions.groupByDate()
    val sortedDates = grouped.keys.sortedDescending()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        sortedDates.forEach { date ->
            val dateTransactions = grouped[date] ?: return@forEach

            item(key = "header_$date") {
                Text(
                    text = formatDateHeader(date),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.05.em,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            // TODO: [Interview — Compose] 3. key = { tx.id.value } в LazyColumn. Что будет без key?
            //  Как Compose понимает, какие элементы перерисовывать при изменении списка?

            itemsIndexed(
                items = dateTransactions,
                key = { _, tx -> tx.id.value },
            ) { _, transaction ->
                TransactionListItem(
                    transaction = transaction,
                    onClick = { onTransactionClick(transaction.id.value) },
                )
            }
        }

        // TODO: [Interview — Compose] 4. LaunchedEffect(transactions.size) — почему size как ключ?
        //  Когда side-effect перезапустится? Что если использовать Unit?

        // Trigger pagination on last item
        if (transactions.isNotEmpty() && hasMore) {
            item {
                LaunchedEffect(transactions.size) { onLastItemVisible() }
            }
        }

        if (isAppending) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
            }
        }
        if (error != null) {
            item {
                Text(
                    text = error,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
private fun TransactionListItem(transaction: Transaction, onClick: () -> Unit) {
    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 3.dp),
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
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = transactionTypeIcon(transaction),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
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
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (transaction is Transaction.Payment) {
                        transaction.merchant
                    } else {
                        transaction.description
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                val isIncome = transaction.amount.cents >= 0
                MoneyText(
                    money = transaction.amount,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isIncome) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    },
                )
                Text(
                    text = transaction.timestamp
                        .atZone(ZoneId.systemDefault())
                        .format(timeFormatter),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun transactionTypeIcon(transaction: Transaction): ImageVector = when (transaction) {
    is Transaction.Payment -> Icons.Default.CreditCard
    is Transaction.Transfer -> Icons.Outlined.Send
    is Transaction.Deposit -> Icons.Outlined.AddCircle
}

private fun formatDateHeader(date: LocalDate): String {
    val today = LocalDate.now()
    val yesterday = today.minusDays(1)
    val locale = Locale("ru")

    val prefix = when (date) {
        today -> "СЕГОДНЯ"
        yesterday -> "ВЧЕРА"
        else -> date.dayOfWeek.getDisplayName(JavaTextStyle.FULL, locale).uppercase()
    }
    val day = date.dayOfMonth
    val month = date.month.getDisplayName(JavaTextStyle.SHORT, locale).uppercase()
    return "$prefix, $day $month"
}
