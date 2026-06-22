package com.sber.systemdesigninterview.feature.accounts.domain.model

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MerchantCategoryResolver @Inject constructor() {

    // TODO: [Interview — Алгоритмы] 1. Здесь используется HashMap для категоризации мерчантов.
    //  Почему не TreeMap? Какая сложность lookup у каждой? Как разрешаются коллизии в HashMap?

    // TODO: [Interview — Алгоритмы] 2. Если ключевых слов станет 10 000, изменится ли сложность?
    //  Что произойдёт с HashMap под капотом при росте N? Что меняется в worst case?

    private val keywordMap: HashMap<String, SpendingCategory> = hashMapOf(
        // Food
        "магнит" to SpendingCategory.Food,
        "кафе" to SpendingCategory.Food,
        "ресторан" to SpendingCategory.Food,

        // Transport
        "такси" to SpendingCategory.Transport,
        "метро" to SpendingCategory.Transport,
        "лукойл" to SpendingCategory.Transport,

        // Entertainment
        "кино" to SpendingCategory.Entertainment,
        "netflix" to SpendingCategory.Entertainment,
        "подписка" to SpendingCategory.Entertainment,

        // Shopping
        "wildberries" to SpendingCategory.Shopping,
        "ozon" to SpendingCategory.Shopping,

        // Health
        "аптека" to SpendingCategory.Health,
        "клиника" to SpendingCategory.Health,

        // Utilities
        "жкх" to SpendingCategory.Utilities,
        "мтс" to SpendingCategory.Utilities,
        "интернет" to SpendingCategory.Utilities,
    )

    fun resolve(merchant: String?): SpendingCategory {
        if (merchant.isNullOrBlank()) return SpendingCategory.Other

        return merchant.lowercase()
            .split(" ", "-", "_", ".")
            .firstNotNullOfOrNull { word -> keywordMap[word] }
            ?: SpendingCategory.Other
    }

    fun resolveTransaction(type: String, merchant: String?): SpendingCategory {
        return when (type) {
            "transfer" -> SpendingCategory.Transfer
            "deposit" -> SpendingCategory.Other
            else -> resolve(merchant)
        }
    }
}
