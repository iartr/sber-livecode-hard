package com.sber.systemdesigninterview.core.network.fake

import com.sber.systemdesigninterview.core.network.api.AccountApi
import com.sber.systemdesigninterview.core.network.dto.AccountDto
import kotlinx.coroutines.delay

class FakeAccountApi : AccountApi {

    private val accounts = listOf(
        AccountDto(
            id = "acc_1",
            name = "Сберегательный",
            type = "savings",
            balanceCents = 1_523_470L, // 15 234,70 ₽
            currency = "RUB",
        ),
        AccountDto(
            id = "acc_2",
            name = "Зарплатный",
            type = "checking",
            balanceCents = 8_742_150L, // 87 421,50 ₽
            currency = "RUB",
        ),
        AccountDto(
            id = "acc_3",
            name = "Кредитная карта",
            type = "credit",
            balanceCents = -420_000L, // -4 200,00 ₽
            currency = "RUB",
        ),
    )

    override suspend fun getAccounts(select: String, order: String): List<AccountDto> {
        delay(600)
        return accounts
    }
}
