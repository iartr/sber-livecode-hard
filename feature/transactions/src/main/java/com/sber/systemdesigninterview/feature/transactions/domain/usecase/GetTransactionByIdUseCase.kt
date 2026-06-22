package com.sber.systemdesigninterview.feature.transactions.domain.usecase

import com.sber.systemdesigninterview.core.database.dao.TransactionDao
import com.sber.systemdesigninterview.core.network.api.TransactionApi
import com.sber.systemdesigninterview.feature.transactions.data.toDomain
import com.sber.systemdesigninterview.feature.transactions.data.toEntity
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import javax.inject.Inject

class GetTransactionByIdUseCase @Inject constructor(
    private val transactionDao: TransactionDao,
    private val transactionApi: TransactionApi,
) {
    suspend operator fun invoke(transactionId: String): Result<Transaction> {
        return try {
            // Cache-first: check Room
            val cached = transactionDao.getById(transactionId)
            if (cached != null) return Result.success(cached.toDomain())

            // Not in cache — fetch from API, save, return
            val dto = transactionApi.getTransactionById(id = "eq.$transactionId")
            val entity = dto.toEntity()
            transactionDao.insertAll(listOf(entity))
            Result.success(entity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
