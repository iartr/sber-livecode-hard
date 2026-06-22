package com.sber.systemdesigninterview.feature.transactions.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sber.systemdesigninterview.core.ui.UiText
import com.sber.systemdesigninterview.feature.transactions.R
import com.sber.systemdesigninterview.feature.transactions.domain.model.DisputeEligibility
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.model.disputeEligibility
import com.sber.systemdesigninterview.feature.transactions.domain.usecase.DisputeTransactionUseCase
import com.sber.systemdesigninterview.feature.transactions.domain.usecase.GetTransactionByIdUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Экран деталей транзакции с возможностью оспаривания.
 *
 * Принятые решения (ответы на вопросы практического задания):
 *
 * 1. State-машина. Один [StateFlow] на весь экран, а состояние операции оспаривания
 *    ([DisputeState]) вложено в [TransactionDetailState.Content]. Это единственный
 *    источник истины: невозможно отрендерить «загрузка транзакции + Submitting
 *    оспаривания» — нелегальные комбинации просто непредставимы.
 *
 * 2. One-shot сообщения. Сетевые ошибки идут через [Channel] с BUFFERED + receiveAsFlow():
 *    событие переживает поворот экрана (ViewModel жив, событие лежит в буфере до
 *    появления коллектора) и доставляется ровно один раз. SharedFlow(replay=0) потерял бы
 *    событие, отправленное в момент пересоздания экрана.
 *
 * 3. Валидация ≠ сетевая ошибка. Валидационная ошибка детерминирована и восстановима —
 *    живёт в состоянии ([DisputeState.ValidationError]), «липкая», закрывается
 *    [dismissDispute]. Сетевая ошибка транзиентна — это one-shot снэкбар.
 *
 * 4. Пессимистичный UI. Для финансовой операции [DisputeState.Submitted] выставляется
 *    только после подтверждения сервера. Если пользователь уйдёт с экрана до ответа —
 *    viewModelScope отменится, ложный успех не покажется.
 */

sealed interface TransactionDetailState {
    data object Loading : TransactionDetailState
    data class Error(val message: UiText) : TransactionDetailState
    data class Content(
        val transaction: Transaction,
        val eligibility: DisputeEligibility,
        val dispute: DisputeState,
    ) : TransactionDetailState
}

sealed interface DisputeState {
    data object Idle : DisputeState
    data object Submitting : DisputeState
    data class ValidationError(val message: UiText) : DisputeState
    data object Submitted : DisputeState
}

class TransactionDetailViewModel @AssistedInject constructor(
    private val getTransactionById: GetTransactionByIdUseCase,
    private val disputeTransaction: DisputeTransactionUseCase,
    @Assisted private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val transactionId: String = savedStateHandle.get<String>("transactionId")
        ?: error("transactionId is required")

    /** Источник текущего времени. Seam для тестов (зеркалит AccountCacheInvalidator.clock). */
    internal var clock: () -> Instant = Instant::now

    private val _state = MutableStateFlow<TransactionDetailState>(TransactionDetailState.Loading)
    val state: StateFlow<TransactionDetailState> = _state.asStateFlow()

    private val _snackbarEvents = Channel<UiText>(Channel.BUFFERED)
    val snackbarEvents = _snackbarEvents.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        _state.value = TransactionDetailState.Loading
        viewModelScope.launch {
            getTransactionById(transactionId)
                .onSuccess { transaction ->
                    _state.value = TransactionDetailState.Content(
                        transaction = transaction,
                        eligibility = transaction.disputeEligibility(clock()),
                        dispute = DisputeState.Idle,
                    )
                }
                .onFailure {
                    _state.value = TransactionDetailState.Error(
                        UiText.StringResource(R.string.transaction_detail_load_error),
                    )
                }
        }
    }

    fun retry() {
        if (_state.value !is TransactionDetailState.Error) return
        load()
    }

    fun disputeTransaction() {
        val content = _state.value as? TransactionDetailState.Content ?: return
        // Защита от двойного сабмита и от повторного оспаривания после успеха.
        if (content.dispute is DisputeState.Submitting || content.dispute is DisputeState.Submitted) return

        // Повторная валидация на момент нажатия: транзакция могла «перевалить» за 30 дней,
        // пока экран был открыт.
        val validationMessage = content.transaction.disputeEligibility(clock()).toMessage()
        if (validationMessage != null) {
            _state.value = content.copy(dispute = DisputeState.ValidationError(validationMessage))
            return
        }

        _state.value = content.copy(dispute = DisputeState.Submitting)
        viewModelScope.launch {
            disputeTransaction(transactionId)
                .onSuccess {
                    // Состояние могло смениться, пока шёл запрос — пишем только поверх Content.
                    (_state.value as? TransactionDetailState.Content)?.let {
                        _state.value = it.copy(dispute = DisputeState.Submitted)
                    }
                }
                .onFailure {
                    (_state.value as? TransactionDetailState.Content)?.let {
                        _state.value = it.copy(dispute = DisputeState.Idle)
                    }
                    _snackbarEvents.send(UiText.StringResource(R.string.dispute_error_network))
                }
        }
    }

    fun dismissDispute() {
        val content = _state.value as? TransactionDetailState.Content ?: return
        // Закрываем только валидационную ошибку — Submitted терминально и не сбрасывается.
        if (content.dispute !is DisputeState.ValidationError) return
        _state.value = content.copy(dispute = DisputeState.Idle)
    }

    /** Сообщение о валидационной ошибке; null — оспаривание разрешено. */
    private fun DisputeEligibility.toMessage(): UiText? = when (this) {
        DisputeEligibility.Eligible -> null
        DisputeEligibility.NotPayment -> UiText.StringResource(R.string.dispute_error_not_payment)
        is DisputeEligibility.TooOld -> UiText.StringResource(R.string.dispute_error_too_old)
    }

    @AssistedFactory
    interface Factory {
        fun create(savedStateHandle: SavedStateHandle): TransactionDetailViewModel
    }
}
