package com.sber.systemdesigninterview.feature.transactions.domain.model

import com.sber.systemdesigninterview.core.common.AccountId
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.common.TransactionId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class DisputeEligibilityTest {

    private val now: Instant = Instant.parse("2026-06-22T12:00:00Z")

    private fun payment(timestamp: Instant) = Transaction.Payment(
        id = TransactionId("1"),
        amount = Money(1_000),
        timestamp = timestamp,
        description = "Покупка",
        merchant = "Пятёрочка",
    )

    @Test
    fun `payment within window is eligible`() {
        assertEquals(
            DisputeEligibility.Eligible,
            payment(now.minus(Duration.ofDays(5))).disputeEligibility(now),
        )
    }

    @Test
    fun `payment one second under 30 days is eligible`() {
        val timestamp = now.minus(Duration.ofDays(30)).plusSeconds(1)
        assertEquals(DisputeEligibility.Eligible, payment(timestamp).disputeEligibility(now))
    }

    @Test
    fun `payment exactly 30 days old is eligible (inclusive boundary)`() {
        val timestamp = now.minus(Duration.ofDays(30))
        assertEquals(DisputeEligibility.Eligible, payment(timestamp).disputeEligibility(now))
    }

    @Test
    fun `payment one second over 30 days is too old`() {
        val timestamp = now.minus(Duration.ofDays(30)).minusSeconds(1)
        assertTrue(payment(timestamp).disputeEligibility(now) is DisputeEligibility.TooOld)
    }

    @Test
    fun `transfer is not disputable`() {
        val transfer = Transaction.Transfer(
            id = TransactionId("1"),
            amount = Money(1_000),
            timestamp = now,
            description = "Перевод",
            from = AccountId("a"),
            to = AccountId("b"),
        )
        assertEquals(DisputeEligibility.NotPayment, transfer.disputeEligibility(now))
    }

    @Test
    fun `deposit is not disputable`() {
        val deposit = Transaction.Deposit(
            id = TransactionId("1"),
            amount = Money(1_000),
            timestamp = now,
            description = "Пополнение",
        )
        assertEquals(DisputeEligibility.NotPayment, deposit.disputeEligibility(now))
    }
}
