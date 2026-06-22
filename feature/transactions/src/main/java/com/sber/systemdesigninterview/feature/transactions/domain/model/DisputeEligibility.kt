package com.sber.systemdesigninterview.feature.transactions.domain.model

import java.time.Duration
import java.time.Instant

/**
 * Право на оспаривание транзакции — чистое бизнес-правило (без корутин и DI),
 * поэтому тестируется в изоляции и переиспользуется как для дизейбла кнопки,
 * так и для повторной проверки в момент сабмита.
 */
sealed interface DisputeEligibility {
    /** Транзакцию можно оспорить. */
    data object Eligible : DisputeEligibility

    /** Не карточный платёж (Transfer/Deposit идут через другой бизнес-процесс). */
    data object NotPayment : DisputeEligibility

    /** Платёж старше окна оспаривания. */
    data class TooOld(val daysOld: Long) : DisputeEligibility
}

/** Окно оспаривания. Граница включительная: ровно 30 дней — ещё можно оспорить. */
private val DISPUTE_WINDOW: Duration = Duration.ofDays(30)

/**
 * Сравнение на [Instant], а не на [java.time.LocalDate] — чтобы правило не зависело
 * от таймзоны устройства и было детерминированным в тестах.
 */
fun Transaction.disputeEligibility(now: Instant): DisputeEligibility = when {
    this !is Transaction.Payment -> DisputeEligibility.NotPayment
    timestamp.isBefore(now.minus(DISPUTE_WINDOW)) ->
        DisputeEligibility.TooOld(Duration.between(timestamp, now).toDays())
    else -> DisputeEligibility.Eligible
}
