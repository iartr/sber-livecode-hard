package com.sber.systemdesigninterview.feature.transfers.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.ui.UiText
import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.core.common.AccountProvider
import com.sber.systemdesigninterview.feature.transfers.R
import com.sber.systemdesigninterview.feature.transfers.domain.model.TransferResult
import com.sber.systemdesigninterview.feature.transfers.domain.model.TransferUiState
import com.sber.systemdesigninterview.feature.transfers.domain.usecase.MakeTransferUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class TransferViewModel @AssistedInject constructor(
    accountProvider: AccountProvider,
    private val makeTransfer: MakeTransferUseCase,
    @Assisted private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val sourceAccounts: StateFlow<List<Account>> = accountProvider.observeSourceAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val allAccounts = accountProvider.observeAllAccounts()

    // Exclude the selected "from" account from the "to" list
    val destinationAccounts: StateFlow<List<Account>> = combine(
        allAccounts,
        savedStateHandle.getStateFlow(KEY_FROM, null as String?),
    ) { accounts, fromId ->
        if (fromId != null) accounts.filter { it.id.value != fromId } else accounts
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _state = MutableStateFlow<TransferUiState>(TransferUiState.Idle)
    val state: StateFlow<TransferUiState> = _state.asStateFlow()

    private val _navEvents = Channel<Unit>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    val amount: StateFlow<String> = savedStateHandle.getStateFlow(KEY_AMOUNT, "")
    val selectedFromAccount: StateFlow<String?> = savedStateHandle.getStateFlow(KEY_FROM, null)
    val selectedToAccount: StateFlow<String?> = savedStateHandle.getStateFlow(KEY_TO, null)

    fun onAmountChanged(amount: String) { savedStateHandle[KEY_AMOUNT] = amount }
    fun onFromAccountSelected(accountId: String) {
        savedStateHandle[KEY_FROM] = accountId
        // Reset "to" if it matches the new "from" to avoid self-transfer
        if (savedStateHandle.get<String>(KEY_TO) == accountId) {
            savedStateHandle[KEY_TO] = null
        }
    }
    fun onToAccountSelected(accountId: String) { savedStateHandle[KEY_TO] = accountId }

    fun makeTransfer() {
        val from = selectedFromAccount.value ?: return
        val to = selectedToAccount.value ?: return
        val amountCents = Money.fromRubles(amount.value.toDoubleOrNull() ?: return).cents

        viewModelScope.launch {
            _state.value = TransferUiState.Loading
            try {
                when (val result = makeTransfer(from, to, amountCents)) {
                    is TransferResult.Completed -> {
                        _state.value = TransferUiState.Idle
                        _navEvents.send(Unit)
                    }
                    is TransferResult.Pending -> _state.value = TransferUiState.Pending
                    is TransferResult.Failed -> _state.value = TransferUiState.Error(UiText.DynamicString(result.message))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = TransferUiState.Error(
                    if (e.message != null) UiText.DynamicString(e.message!!)
                    else UiText.StringResource(R.string.transfer_error_generic)
                )
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(savedStateHandle: SavedStateHandle): TransferViewModel
    }

    companion object {
        private const val KEY_AMOUNT = "amount"
        private const val KEY_FROM = "from_account"
        private const val KEY_TO = "to_account"
    }
}
