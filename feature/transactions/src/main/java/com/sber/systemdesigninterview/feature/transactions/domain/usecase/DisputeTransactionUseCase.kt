package com.sber.systemdesigninterview.feature.transactions.domain.usecase

import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Отправка заявки на оспаривание транзакции.
 *
 * Реального эндпоинта в бэкенде нет, поэтому вызов имитируется задержкой и всегда
 * завершается успехом. Путь сетевой ошибки (Result.failure) проверяется юнит-тестами
 * через подмену use case.
 *
 * Важно: [CancellationException] пробрасывается, а не оборачивается в [Result.failure].
 * Иначе `onFailure` во ViewModel сработал бы на уже отменённой корутине (например,
 * после ухода пользователя с экрана) и попытался бы показать снэкбар.
 */
class DisputeTransactionUseCase @Inject constructor() {
    suspend operator fun invoke(transactionId: String): Result<Unit> = try {
        delay(800)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
