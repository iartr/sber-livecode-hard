package com.sber.systemdesigninterview.feature.accounts.data

import com.sber.systemdesigninterview.core.common.AccountId
import com.sber.systemdesigninterview.core.common.Money
import com.sber.systemdesigninterview.core.database.entity.AccountEntity
import com.sber.systemdesigninterview.core.database.entity.TransactionEntity
import com.sber.systemdesigninterview.core.network.dto.AccountDto
import com.sber.systemdesigninterview.core.network.dto.TransactionDto
import com.sber.systemdesigninterview.core.common.Account
import com.sber.systemdesigninterview.core.common.AccountType
import com.sber.systemdesigninterview.feature.accounts.domain.model.RecentTransaction

// TODO: [Interview — Clean Architecture] 3. Данные проходят три слоя: AccountDto → AccountEntity → Account.
//  Зачем три модели, а не одна?

fun AccountDto.toEntity() = AccountEntity(
    id = id, name = name, type = type, balanceCents = balanceCents, currency = currency,
)

fun AccountEntity.toDomain() = Account(
    id = AccountId(id),
    name = name,
    type = when (type) {
        "savings" -> AccountType.Savings
        "credit" -> AccountType.Credit
        else -> AccountType.Checking
    },
    balance = Money(balanceCents),
    currency = currency,
)

fun TransactionDto.toEntity() = TransactionEntity(
    id = id, type = type, amountCents = amountCents, currency = currency,
    timestamp = timestamp, description = description, fromAccountId = fromAccountId,
    toAccountId = toAccountId, merchant = merchant, status = status,
)

fun TransactionEntity.toRecentTransaction() = RecentTransaction(
    id = id, description = description, amount = Money(amountCents),
    timestamp = timestamp, type = type,
)
