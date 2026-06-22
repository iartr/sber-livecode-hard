package com.sber.systemdesigninterview.feature.transactions.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.usecase.GetTransactionByIdUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * TODO: [Interview — Практика] Реализуйте ViewModel для экрана деталей транзакции
 * с возможностью оспаривания.
 *
 * Доступная инфраструктура:
 * — GetTransactionByIdUseCase возвращает Result<Transaction> (cache-first: Room → API).
 * — sealed Transaction: Payment, Transfer, Deposit (см. domain/model/Transaction.kt).
 * — SavedStateHandle с ключом "transactionId" приходит через @AssistedInject.
 *
 * Часть 1 — State design:
 * 1. Спроектируйте state-машину экрана. Один экран = одно отображение, без рассинхрона
 *    между состояниями загрузки и состояниями операции оспаривания.
 * 2. Выберите механизм для one-shot-сообщений пользователю (сетевые ошибки).
 *    Важные критерии: переживание поворота экрана, удобство в Compose, гарантия доставки.
 *
 * Часть 2 — Загрузка:
 * 3. В init загрузите транзакцию по transactionId. Реализуйте retry() для повтора при ошибке.
 *
 * Часть 3 — Оспаривание:
 * 4. Метод disputeTransaction() с правилами:
 *    — Только Transaction.Payment (MVP — карточные операции; Transfer/Deposit идут
 *      через другой бизнес-процесс и в скоуп не входят).
 *    — Транзакция не старше 30 дней.
 *    Подумайте: валидационная ошибка и сетевая ошибка — это один и тот же сценарий?
 *    Стоит ли показывать их одинаково?
 * 5. Выберите между оптимистичным и пессимистичным UI. Что случится, если пользователь
 *    уйдёт с экрана до ответа сервера?
 * 6. Дайте пользователю возможность закрыть валидационную ошибку и вернуть UI в исходное.
 */

// TODO: объявите sealed interface TransactionDetailState

// TODO: объявите sealed interface DisputeState

class TransactionDetailViewModel @AssistedInject constructor(
    private val getTransactionById: GetTransactionByIdUseCase,
    @Assisted private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val transactionId: String = savedStateHandle.get<String>("transactionId")
        ?: error("transactionId is required")

    // TODO: объявите state: StateFlow<TransactionDetailState>

    // TODO: объявите snackbarEvents: Channel<String>

    init {
        // TODO: загрузите транзакцию
    }

    // TODO: реализуйте fun disputeTransaction()

    // TODO: реализуйте fun retry()

    // TODO: реализуйте fun dismissDispute()

    @AssistedFactory
    interface Factory {
        fun create(savedStateHandle: SavedStateHandle): TransactionDetailViewModel
    }
}
