package com.sber.systemdesigninterview

import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.common.TransactionId
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.model.groupByDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TransactionGroupingTest {

    @Test
    fun `groupByDate groups transactions by date`() {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val todayInstant = today.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val yesterdayInstant = yesterday.atStartOfDay(ZoneId.systemDefault()).toInstant()

        val transactions = listOf(
            Transaction.Deposit(
                id = TransactionId("1"),
                amount = Money(100),
                timestamp = todayInstant,
                description = "Deposit 1",
            ),
            Transaction.Deposit(
                id = TransactionId("2"),
                amount = Money(200),
                timestamp = todayInstant.plusSeconds(3600),
                description = "Deposit 2",
            ),
            Transaction.Deposit(
                id = TransactionId("3"),
                amount = Money(300),
                timestamp = yesterdayInstant,
                description = "Deposit 3",
            ),
        )

        val grouped = transactions.groupByDate()
        assertEquals(2, grouped.size)
        assertEquals(2, grouped[today]?.size)
        assertEquals(1, grouped[yesterday]?.size)
    }
}
