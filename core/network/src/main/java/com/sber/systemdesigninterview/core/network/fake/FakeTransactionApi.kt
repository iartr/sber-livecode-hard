package com.sber.systemdesigninterview.core.network.fake

import com.sber.systemdesigninterview.core.network.api.TransactionApi
import com.sber.systemdesigninterview.core.network.dto.TransactionDto
import kotlin.random.Random
import kotlinx.coroutines.delay

class FakeTransactionApi : TransactionApi {

    private val allTransactions: List<TransactionDto> = buildList {
        val now = System.currentTimeMillis()
        val day = 24 * 60 * 60 * 1000L

        add(TransactionDto(
            id = "tx_1", type = "payment", amountCents = -125_000,
            currency = "RUB", timestamp = now - 1 * 3600_000,
            description = "Пятёрочка", merchant = "Пятёрочка", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_2", type = "transfer", amountCents = -1_500_000,
            currency = "RUB", timestamp = now - 3 * 3600_000,
            description = "Перевод Ивану П.",
            fromAccountId = "acc_2", toAccountId = "acc_ext_1", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_3", type = "deposit", amountCents = 8_500_000,
            currency = "RUB", timestamp = now - 1 * day,
            description = "Зарплата ООО «Ромашка»", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_4", type = "payment", amountCents = -349_900,
            currency = "RUB", timestamp = now - 1 * day - 2 * 3600_000,
            description = "Яндекс.Плюс", merchant = "Яндекс", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_5", type = "payment", amountCents = -89_050,
            currency = "RUB", timestamp = now - 2 * day,
            description = "Кофе", merchant = "Stars Coffee", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_6", type = "transfer", amountCents = 500_000,
            currency = "RUB", timestamp = now - 2 * day - 5 * 3600_000,
            description = "Перевод от Марии К.",
            fromAccountId = "acc_ext_2", toAccountId = "acc_2", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_7", type = "payment", amountCents = -210_000,
            currency = "RUB", timestamp = now - 3 * day,
            description = "Ozon", merchant = "Ozon", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_8", type = "payment", amountCents = -65_000,
            currency = "RUB", timestamp = now - 3 * day - 1 * 3600_000,
            description = "Метро", merchant = "Московский метрополитен", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_9", type = "deposit", amountCents = 200_000,
            currency = "RUB", timestamp = now - 4 * day,
            description = "Кэшбэк за март", status = "completed",
        ))
        add(TransactionDto(
            id = "tx_10", type = "payment", amountCents = -780_000,
            currency = "RUB", timestamp = now - 5 * day,
            description = "Перекрёсток", merchant = "Перекрёсток", status = "completed",
        ))

        // Fixed seed for deterministic test data
        val rng = Random(seed = 42)
        val merchants = listOf("Магнит", "Лента", "Вкусвилл", "Wildberries", "СберМаркет")
        for (i in 11..50) {
            val merchant = merchants[rng.nextInt(merchants.size)]
            add(TransactionDto(
                id = "tx_$i", type = "payment",
                amountCents = -(rng.nextLong(10_000, 500_001)),
                currency = "RUB",
                timestamp = now - (i.toLong()) * day / 2,
                description = merchant,
                merchant = merchant,
                status = "completed",
            ))
        }
    }

    override suspend fun getTransactions(
        select: String,
        order: String,
        limit: Int,
        combinedFilter: String?,
    ): List<TransactionDto> {
        delay(500)

        var result = allTransactions

        if (combinedFilter != null) {
            // Parse account filter: or(and(from_account_id.eq.X,amount_cents.lte.0),and(to_account_id.eq.X,amount_cents.gte.0))
            val accountMatch = Regex("""from_account_id\.eq\.([^,)]+)""").find(combinedFilter)
            if (accountMatch != null) {
                val id = accountMatch.groupValues[1]
                result = result.filter {
                    (it.fromAccountId == id && it.amountCents <= 0) ||
                        (it.toAccountId == id && it.amountCents >= 0)
                }
            }

            // Parse keyset cursor: or(timestamp.lt.X,and(timestamp.eq.X,id.lt.Y))
            val tsMatch = Regex("""timestamp\.lt\.(\d+)""").find(combinedFilter)
            val idMatch = Regex("""id\.lt\.([^)]+)""").find(combinedFilter)
            if (tsMatch != null && idMatch != null) {
                val cursorTs = tsMatch.groupValues[1].toLong()
                val cursorId = idMatch.groupValues[1]
                result = result.filter { it.timestamp < cursorTs || (it.timestamp == cursorTs && it.id < cursorId) }
            }
        }

        return result
            .sortedWith(compareByDescending<TransactionDto> { it.timestamp }.thenByDescending { it.id })
            .take(limit)
    }

    override suspend fun getTransactionById(id: String, select: String, accept: String): TransactionDto {
        delay(300)
        val cleanId = id.removePrefix("eq.")
        return allTransactions.first { it.id == cleanId }
    }

    override suspend fun getRecentTransactions(select: String, order: String, limit: Int): List<TransactionDto> {
        delay(400)
        return allTransactions.sortedByDescending { it.timestamp }.take(limit)
    }
}
