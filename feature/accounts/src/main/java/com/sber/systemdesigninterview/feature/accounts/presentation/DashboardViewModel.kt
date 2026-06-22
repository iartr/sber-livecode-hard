package com.sber.systemdesigninterview.feature.accounts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sber.systemdesigninterview.feature.accounts.domain.model.DashboardState
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetAccountsUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetBalanceUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetRecentTransactionsUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetSpendingByCategoryUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.RefreshDashboardUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

// TODO: [Interview — Clean Architecture] 4. DashboardViewModel зависит от 5 UseCase-ов.
//  GetAccountsUseCase — одна строка. Зачем он нужен?

class DashboardViewModel(
    getAccounts: GetAccountsUseCase,
    getBalance: GetBalanceUseCase,
    getRecentTransactions: GetRecentTransactionsUseCase,
    getSpendingByCategory: GetSpendingByCategoryUseCase,
    private val refreshDashboard: RefreshDashboardUseCase,
) : ViewModel() {

    // TODO: [Interview — Coroutines/Flow] 1. combine не эмитит пока все 4 Flow не дадут значение.
    //  Как это влияет на UX при медленных источниках? Как улучшить?

    // TODO: [Interview — Presentation] 3. DashboardState — единый объект с 4 полями.
    //  Изменился только баланс — что произойдёт с остальными секциями UI?

    val state: StateFlow<DashboardState> = combine(
        getAccounts(),
        getBalance(),
        getRecentTransactions(),
        getSpendingByCategory(),
    ) { accounts, balance, transactions, spending ->
        DashboardState.Content(
            accounts = accounts,
            totalBalance = balance,
            recentTransactions = transactions,
            spendingByCategory = spending,
        ) as DashboardState
    }.stateIn(
        scope = viewModelScope,
        // TODO: [Interview — Coroutines/Flow] 2. Почему WhileSubscribed(5_000), а не Eagerly или Lazily?
        //  Что произойдёт при повороте экрана? Зачем именно 5 секунд?
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardState.Loading,
    )

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                refreshDashboard()
            } catch (e: CancellationException) {
                // TODO: [Interview — Coroutines/Flow] 5. Почему CancellationException пробрасывается, а не глотается?
                //  Что произойдёт со structured concurrency, если убрать throw e?
                throw e
            } catch (_: Exception) {
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    class Factory @Inject constructor(
        private val getAccounts: GetAccountsUseCase,
        private val getBalance: GetBalanceUseCase,
        private val getRecentTransactions: GetRecentTransactionsUseCase,
        private val getSpendingByCategory: GetSpendingByCategoryUseCase,
        private val refreshDashboard: RefreshDashboardUseCase,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DashboardViewModel(
                getAccounts, getBalance, getRecentTransactions,
                getSpendingByCategory, refreshDashboard,
            ) as T
    }
}
