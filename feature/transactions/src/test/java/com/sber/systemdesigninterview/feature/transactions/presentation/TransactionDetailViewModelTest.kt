package com.sber.systemdesigninterview.feature.transactions.presentation

import androidx.lifecycle.SavedStateHandle
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.common.TransactionId
import com.sber.systemdesigninterview.core.ui.UiText
import com.sber.systemdesigninterview.feature.transactions.domain.model.DisputeEligibility
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.usecase.DisputeTransactionUseCase
import com.sber.systemdesigninterview.feature.transactions.domain.usecase.GetTransactionByIdUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Duration
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val now: Instant = Instant.parse("2026-06-22T12:00:00Z")

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- helpers -----------------------------------------------------------

    private fun payment(timestamp: Instant = now.minus(Duration.ofDays(5))) = Transaction.Payment(
        id = TransactionId("tx1"),
        amount = Money(5_000),
        timestamp = timestamp,
        description = "Покупка",
        merchant = "Пятёрочка",
    )

    private fun deposit() = Transaction.Deposit(
        id = TransactionId("tx1"),
        amount = Money(5_000),
        timestamp = now,
        description = "Пополнение",
    )

    private fun stubGetById(result: Result<Transaction>) = mockk<GetTransactionByIdUseCase>().also {
        coEvery { it(any()) } returns result
    }

    private fun stubDispute(result: Result<Unit>) = mockk<DisputeTransactionUseCase>().also {
        coEvery { it(any()) } returns result
    }

    private fun buildViewModel(
        getById: GetTransactionByIdUseCase,
        dispute: DisputeTransactionUseCase,
    ): TransactionDetailViewModel = TransactionDetailViewModel(
        getTransactionById = getById,
        disputeTransaction = dispute,
        savedStateHandle = SavedStateHandle(mapOf("transactionId" to "tx1")),
    ).apply { clock = { now } }

    private fun TransactionDetailState.dispute(): DisputeState =
        (this as TransactionDetailState.Content).dispute

    /** Собирает one-shot события на UnconfinedTestDispatcher — коллектор подписывается и
     *  обрабатывает эмиссии немедленно, поэтому отправленный снэкбар не теряется. */
    private fun TestScope.collectSnackbars(viewModel: TransactionDetailViewModel): List<UiText> {
        val received = mutableListOf<UiText>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.snackbarEvents.collect { received += it }
        }
        return received
    }

    // --- загрузка + retry --------------------------------------------------

    @Test
    fun `init starts in Loading then emits Content with Idle dispute`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(stubGetById(Result.success(payment())), stubDispute(Result.success(Unit)))

        assertEquals(TransactionDetailState.Loading, viewModel.state.value)

        advanceUntilIdle()
        val content = viewModel.state.value as TransactionDetailState.Content
        assertEquals(DisputeEligibility.Eligible, content.eligibility)
        assertEquals(DisputeState.Idle, content.dispute)
    }

    @Test
    fun `init emits Error on load failure`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(
            stubGetById(Result.failure(RuntimeException("network"))),
            stubDispute(Result.success(Unit)),
        )

        advanceUntilIdle()
        assertTrue(viewModel.state.value is TransactionDetailState.Error)
    }

    @Test
    fun `retry reloads from Error to Content`() = runTest(testDispatcher) {
        val getById = mockk<GetTransactionByIdUseCase>()
        coEvery { getById(any()) } returnsMany listOf(
            Result.failure(RuntimeException("network")),
            Result.success(payment()),
        )
        val viewModel = buildViewModel(getById, stubDispute(Result.success(Unit)))
        advanceUntilIdle()
        assertTrue(viewModel.state.value is TransactionDetailState.Error)

        viewModel.retry()
        assertEquals(TransactionDetailState.Loading, viewModel.state.value)

        advanceUntilIdle()
        assertTrue(viewModel.state.value is TransactionDetailState.Content)
    }

    @Test
    fun `retry is a no-op when not in Error`() = runTest(testDispatcher) {
        val getById = stubGetById(Result.success(payment()))
        val viewModel = buildViewModel(getById, stubDispute(Result.success(Unit)))
        advanceUntilIdle()

        viewModel.retry()
        advanceUntilIdle()

        assertTrue(viewModel.state.value is TransactionDetailState.Content)
        coVerify(exactly = 1) { getById(any()) } // только начальная загрузка
    }

    // --- оспаривание -------------------------------------------------------

    @Test
    fun `successful dispute goes Idle then Submitting then Submitted`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(stubGetById(Result.success(payment())), stubDispute(Result.success(Unit)))
        advanceUntilIdle()
        assertEquals(DisputeState.Idle, viewModel.state.value.dispute())

        viewModel.disputeTransaction()
        assertEquals(DisputeState.Submitting, viewModel.state.value.dispute()) // синхронно, до ответа сервера

        advanceUntilIdle()
        assertEquals(DisputeState.Submitted, viewModel.state.value.dispute()) // пессимистично: только после успеха
    }

    @Test
    fun `failed dispute returns to Idle and emits exactly one snackbar`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(
            stubGetById(Result.success(payment())),
            stubDispute(Result.failure(RuntimeException("network"))),
        )
        val snackbars = collectSnackbars(viewModel)
        advanceUntilIdle()

        viewModel.disputeTransaction()
        assertEquals(DisputeState.Submitting, viewModel.state.value.dispute())

        advanceUntilIdle()
        assertEquals(DisputeState.Idle, viewModel.state.value.dispute())
        assertEquals(1, snackbars.size)
        assertTrue(snackbars.first() is UiText.StringResource)
    }

    @Test
    fun `double tap submits dispute only once`() = runTest(testDispatcher) {
        val dispute = stubDispute(Result.success(Unit))
        val viewModel = buildViewModel(stubGetById(Result.success(payment())), dispute)
        advanceUntilIdle()

        viewModel.disputeTransaction()
        viewModel.disputeTransaction() // вторая попытка во время Submitting — игнорируется
        assertEquals(DisputeState.Submitting, viewModel.state.value.dispute())

        advanceUntilIdle()
        assertEquals(DisputeState.Submitted, viewModel.state.value.dispute())
        coVerify(exactly = 1) { dispute(any()) }
    }

    @Test
    fun `dispute re-validates at submit time and shows ValidationError, not a snackbar`() = runTest(testDispatcher) {
        // На момент загрузки платёж в окне (eligible)…
        val dispute = stubDispute(Result.success(Unit))
        val viewModel = buildViewModel(stubGetById(Result.success(payment(now.minus(Duration.ofDays(5))))), dispute)
        val snackbars = collectSnackbars(viewModel)
        advanceUntilIdle()
        assertEquals(
            DisputeEligibility.Eligible,
            (viewModel.state.value as TransactionDetailState.Content).eligibility,
        )

        // …но к моменту нажатия время ушло за 30 дней.
        viewModel.clock = { now.plus(Duration.ofDays(40)) }
        viewModel.disputeTransaction()

        assertTrue(viewModel.state.value.dispute() is DisputeState.ValidationError)
        advanceUntilIdle()
        assertEquals(0, snackbars.size) // валидация ≠ сетевая ошибка
        coVerify(exactly = 0) { dispute(any()) }
    }

    @Test
    fun `non-payment yields ValidationError and dismiss returns to Idle`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(stubGetById(Result.success(deposit())), stubDispute(Result.success(Unit)))
        advanceUntilIdle()
        assertEquals(
            DisputeEligibility.NotPayment,
            (viewModel.state.value as TransactionDetailState.Content).eligibility,
        )

        viewModel.disputeTransaction()
        assertTrue(viewModel.state.value.dispute() is DisputeState.ValidationError)

        viewModel.dismissDispute()
        assertEquals(DisputeState.Idle, viewModel.state.value.dispute())
    }

    @Test
    fun `dismissDispute does not clear terminal Submitted`() = runTest(testDispatcher) {
        val viewModel = buildViewModel(stubGetById(Result.success(payment())), stubDispute(Result.success(Unit)))
        advanceUntilIdle()
        viewModel.disputeTransaction()
        advanceUntilIdle()
        assertEquals(DisputeState.Submitted, viewModel.state.value.dispute())

        viewModel.dismissDispute()
        assertEquals(DisputeState.Submitted, viewModel.state.value.dispute())
    }

    @Test(expected = IllegalStateException::class)
    fun `missing transactionId throws`() {
        TransactionDetailViewModel(
            getTransactionById = mockk(),
            disputeTransaction = mockk(),
            savedStateHandle = SavedStateHandle(),
        )
    }
}
