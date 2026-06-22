package com.sber.systemdesigninterview

import com.sber.systemdesigninterview.core.common.Money
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyTest {

    @Test
    fun `fromRubles converts correctly`() {
        val money = Money.fromRubles(100.50)
        assertEquals(10050L, money.cents)
        assertEquals(100.50, money.rubles, 0.001)
    }

    @Test
    fun `plus adds correctly`() {
        val a = Money(100)
        val b = Money(250)
        assertEquals(Money(350), a + b)
    }

    @Test
    fun `minus subtracts correctly`() {
        val a = Money(500)
        val b = Money(200)
        assertEquals(Money(300), a - b)
    }

    @Test
    fun `ZERO is zero`() {
        assertEquals(0L, Money.ZERO.cents)
    }
}
