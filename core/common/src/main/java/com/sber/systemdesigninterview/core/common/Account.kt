package com.sber.systemdesigninterview.core.common

data class Account(
    val id: AccountId,
    val name: String,
    val type: AccountType,
    val balance: Money,
    val currency: String,
)

sealed interface AccountType {
    data object Checking : AccountType
    data object Savings : AccountType
    data object Credit : AccountType
}
