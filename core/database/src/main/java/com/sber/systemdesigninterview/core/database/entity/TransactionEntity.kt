package com.sber.systemdesigninterview.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["timestamp", "id"]),
        Index(value = ["from_account_id"]),
        Index(value = ["to_account_id"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String,
    @ColumnInfo(name = "amount_cents") val amountCents: Long,
    val currency: String,
    val timestamp: Long,
    val description: String,
    @ColumnInfo(name = "from_account_id") val fromAccountId: String?,
    @ColumnInfo(name = "to_account_id") val toAccountId: String?,
    val merchant: String?,
    val status: String,
)
