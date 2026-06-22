package com.sber.systemdesigninterview.feature.accounts.domain.usecase

import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.feature.accounts.domain.model.CategorySpending
import com.sber.systemdesigninterview.feature.accounts.domain.model.MerchantCategoryResolver
import com.sber.systemdesigninterview.feature.accounts.domain.model.SpendingCategory
import com.sber.systemdesigninterview.feature.accounts.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Aggregates recent transactions into spending-by-category breakdown.
 *
 * Uses HashMap for O(N) aggregation where N = transaction count:
 * 1. For each transaction: resolve category via [MerchantCategoryResolver] — O(1) amortized
 * 2. Accumulate into HashMap<SpendingCategory, AggregateData> — O(1) per insert
 * 3. Convert to sorted list of [CategorySpending] — O(K log K) where K = category count (≤8)
 *
 * Total: O(N) time, O(K) space where K is bounded by enum size.
 */
class GetSpendingByCategoryUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
    private val categoryResolver: MerchantCategoryResolver,
) {
    operator fun invoke(): Flow<List<CategorySpending>> =
        accountRepository.observeSpendingTransactions().map { transactions ->
            aggregateByCategory(transactions)
        }

    private fun aggregateByCategory(
        transactions: List<SpendingTransaction>,
    ): List<CategorySpending> {
        if (transactions.isEmpty()) return emptyList()

        // Phase 1: Accumulate — O(N) with HashMap
        // HashMap<SpendingCategory, Pair<totalCents, count>>
        val aggregation = HashMap<SpendingCategory, LongArray>(SpendingCategory.entries.size)

        for (transaction in transactions) {
            val category = categoryResolver.resolveTransaction(transaction.type, transaction.merchant)
            // TODO: [Interview — Алгоритмы] 3. Почему LongArray из двух элементов, а не data class с полями amount и count?
            //  Какой trade-off между читаемостью и производительностью?

            val bucket = aggregation.getOrPut(category) { longArrayOf(0L, 0L) }
            bucket[0] += transaction.amountCents  // total
            bucket[1] += 1                         // count
        }

        // Phase 2: Calculate percentages — O(K)
        val grandTotal = aggregation.values.sumOf { it[0] }
        if (grandTotal == 0L) return emptyList()

        // Phase 3: Convert to domain model and sort — O(K log K), K ≤ 8
        return aggregation.entries
            .map { (category, bucket) ->
                CategorySpending(
                    category = category,
                    total = Money(bucket[0]),
                    transactionCount = bucket[1].toInt(),
                    percentage = (bucket[0].toFloat() / grandTotal).coerceIn(0f, 1f),
                )
            }
            .sortedByDescending { it.total }
    }
}

/**
 * Minimal projection of a transaction for spending calculation.
 * Avoids pulling full domain model when only 3 fields are needed.
 */
data class SpendingTransaction(
    val type: String,
    val merchant: String?,
    val amountCents: Long,
)
