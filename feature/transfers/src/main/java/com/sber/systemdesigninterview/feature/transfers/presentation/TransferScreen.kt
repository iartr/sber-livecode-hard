package com.sber.systemdesigninterview.feature.transfers.presentation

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.core.ui.components.GradientButton
import com.sber.systemdesigninterview.core.ui.components.LoadingScreen
import com.sber.systemdesigninterview.core.ui.components.VaultCard
import com.sber.systemdesigninterview.feature.transfers.R
import com.sber.systemdesigninterview.feature.transfers.domain.model.TransferUiState

@Composable
fun TransferScreen(
    onTransferSuccess: () -> Unit,
    viewModel: TransferViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sourceAccounts by viewModel.sourceAccounts.collectAsStateWithLifecycle()
    val destinationAccounts by viewModel.destinationAccounts.collectAsStateWithLifecycle()
    val amount by viewModel.amount.collectAsStateWithLifecycle()
    val fromAccount by viewModel.selectedFromAccount.collectAsStateWithLifecycle()
    val toAccount by viewModel.selectedToAccount.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navEvents.collect { onTransferSuccess() }
    }

    TransferContent(
        state = state,
        sourceAccounts = sourceAccounts,
        destinationAccounts = destinationAccounts,
        amount = amount,
        selectedFromAccount = fromAccount,
        selectedToAccount = toAccount,
        onAmountChanged = viewModel::onAmountChanged,
        onFromAccountSelected = viewModel::onFromAccountSelected,
        onToAccountSelected = viewModel::onToAccountSelected,
        onTransferClick = viewModel::makeTransfer,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransferContent(
    state: TransferUiState,
    sourceAccounts: List<Account>,
    destinationAccounts: List<Account>,
    amount: String,
    selectedFromAccount: String?,
    selectedToAccount: String?,
    onAmountChanged: (String) -> Unit,
    onFromAccountSelected: (String) -> Unit,
    onToAccountSelected: (String) -> Unit,
    onTransferClick: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        if (state is TransferUiState.Loading) {
            LoadingScreen(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // Offline banner
            if (state is TransferUiState.Pending) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.transfer_pending_message),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Header
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text(
                    text = stringResource(R.string.transfer_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.transfer_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Amount input card
            VaultCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.transfer_amount_header),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.05.em,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₽",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            BasicTextField(
                                value = amount,
                                onValueChange = onAmountChanged,
                                textStyle = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.02).em,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (amount.isEmpty()) {
                                Text(
                                    text = "0.00",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.02).em,
                                        textAlign = TextAlign.Center,
                                    ),
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // From account
            AccountSelectorCard(
                label = stringResource(R.string.transfer_from_label),
                accounts = sourceAccounts,
                selectedAccountId = selectedFromAccount,
                onAccountSelected = onFromAccountSelected,
            )

            // Swap icon
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = stringResource(R.string.transfer_swap),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // To account
            AccountSelectorCard(
                label = stringResource(R.string.transfer_to_label),
                accounts = destinationAccounts,
                selectedAccountId = selectedToAccount,
                onAccountSelected = onToAccountSelected,
                isDestination = true,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Info card
            VaultCard(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.transfer_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // CTA
            val amountValue = amount.toDoubleOrNull() ?: 0.0
            val isEnabled = selectedFromAccount != null
                    && selectedToAccount != null
                    && selectedFromAccount != selectedToAccount
                    && amountValue > 0

            GradientButton(
                text = if (amountValue > 0) {
                    stringResource(R.string.transfer_confirm, amount)
                } else {
                    stringResource(R.string.transfer_button)
                },
                onClick = onTransferClick,
                enabled = isEnabled,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            // Error
            if (state is TransferUiState.Error) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.message.asString(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            Spacer(modifier = Modifier.height(96.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountSelectorCard(
    label: String,
    accounts: List<Account>,
    selectedAccountId: String?,
    onAccountSelected: (String) -> Unit,
    isDestination: Boolean = false,
) {
    val selectedAccount = accounts.find { it.id.value == selectedAccountId }
    var expanded by remember { mutableStateOf(false) }

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        containerColor = if (isDestination) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
    ) {
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.05.em,
                    )
                    if (selectedAccount != null) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = selectedAccount?.name ?: stringResource(R.string.transfer_select_account),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )

                if (selectedAccount != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "**** ${selectedAccount.id.value.takeLast(4)}  •  ${selectedAccount.balance.format()} ₽",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                accounts.forEach { account ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = account.name,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${account.balance.format()} ₽",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        onClick = {
                            onAccountSelected(account.id.value)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}
