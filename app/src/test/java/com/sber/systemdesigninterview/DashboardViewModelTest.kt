package com.sber.systemdesigninterview

import app.cash.turbine.test
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.core.common.AccountType
import com.sber.systemdesigninterview.feature.accounts.domain.model.DashboardState
import com.sber.systemdesigninterview.feature.accounts.domain.model.RecentTransaction
import com.sber.systemdesigninterview.feature.accounts.domain.model.SpendingCategory
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetAccountsUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetBalanceUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetRecentTransactionsUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.GetSpendingByCategoryUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.RefreshDashboardUseCase
import com.sber.systemdesigninterview.feature.accounts.domain.usecase.SpendingTransaction
import com.sber.systemdesigninterview.feature.accounts.domain.model.MerchantCategoryResolver
import com.sber.systemdesigninterview.feature.accounts.presentation.DashboardViewModel
import com.sber.systemdesigninterview.core.common.AccountId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val mockAccounts = listOf(
        Account(
            id = AccountId("1"),
            name = "Текущий счёт",
            type = AccountType.Checking,
            balance = Money(100_000),
            currency = "RUB",
        )
    )

    private val mockTransactions = listOf(
        RecentTransaction(
            id = "tx1",
            description = "Покупка",
            amount = Money(5_000),
            timestamp = System.currentTimeMillis(),
            type = "payment",
        )
    )

    private val mockSpendingTransactions = listOf(
        SpendingTransaction(type = "payment", merchant = "Пятёрочка", amountCents = 3_000),
        SpendingTransaction(type = "payment", merchant = "Яндекс Такси", amountCents = 2_000),
    )

    private val fakeRepository = object : AccountRepository {
        override fun observeAccounts() = flowOf(mockAccounts)
        override fun observeRecentTransactions() = flowOf(mockTransactions)
        override fun observeSpendingTransactions() = flowOf(mockSpendingTransactions)
        override suspend fun refresh() {}
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state emits Content when data is available`() = runTest {
        val getAccounts = GetAccountsUseCase(fakeRepository)
        val getBalance = GetBalanceUseCase(fakeRepository)
        val getRecentTransactions = GetRecentTransactionsUseCase(fakeRepository)

        val getSpendingByCategory = GetSpendingByCategoryUseCase(fakeRepository, MerchantCategoryResolver())
        val refreshDashboard = RefreshDashboardUseCase(fakeRepository)

        val viewModel = DashboardViewModel(
            getAccounts = getAccounts,
            getBalance = getBalance,
            getRecentTransactions = getRecentTransactions,
            getSpendingByCategory = getSpendingByCategory,
            refreshDashboard = refreshDashboard,
        )

        viewModel.state.test {
            assertEquals(DashboardState.Loading, awaitItem())
            val content = awaitItem()
            assertTrue(content is DashboardState.Content)
            content as DashboardState.Content
            assertEquals(1, content.accounts.size)
            assertEquals(Money(100_000), content.totalBalance)
            assertEquals(1, content.recentTransactions.size)
            // Verify spending analytics
            assertTrue(content.spendingByCategory.isNotEmpty())
            assertEquals(2, content.spendingByCategory.sumOf { it.transactionCount })
            val foodSpending = content.spendingByCategory.find { it.category == SpendingCategory.Food }
            assertNotNull(foodSpending)
            assertEquals(3_000L, foodSpending!!.total.cents)
            val transportSpending = content.spendingByCategory.find { it.category == SpendingCategory.Transport }
            assertNotNull(transportSpending)
            assertEquals(2_000L, transportSpending!!.total.cents)
            cancelAndConsumeRemainingEvents()
        }
    }
}
