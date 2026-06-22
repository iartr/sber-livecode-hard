package com.sber.systemdesigninterview.feature.accounts.domain.model

import com.sber.systemdesigninterview.core.common.Money

enum class SpendingCategory(val displayName: String) {
    Food("Еда"),
    Transport("Транспорт"),
    Entertainment("Развлечения"),
    Shopping("Покупки"),
    Health("Здоровье"),
    Utilities("ЖКХ"),
    Transfer("Переводы"),
    Other("Прочее"),
}

data class CategorySpending(
    val category: SpendingCategory,
    val total: Money,
    val transactionCount: Int,
    val percentage: Float,
)
