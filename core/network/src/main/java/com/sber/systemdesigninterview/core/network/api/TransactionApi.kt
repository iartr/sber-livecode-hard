package com.sber.systemdesigninterview.core.network.api

import com.sber.systemdesigninterview.core.network.dto.TransactionDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface TransactionApi {
    // Direct PostgREST — RLS filters by user_id from JWT
    // Keyset pagination + account filter combined in a single "and" parameter
    @GET("transactions")
    suspend fun getTransactions(
        @Query("select") select: String = "id,type,amount_cents,currency,timestamp,description,from_account_id,to_account_id,merchant,status",
        @Query("order") order: String = "timestamp.desc,id.desc",
        @Query("limit") limit: Int = 20,
        // Combined PostgREST filter: and=(or(account_filter),or(cursor_filter))
        // Null on first page without account filter
        @Query("and") combinedFilter: String? = null,
    ): List<TransactionDto>

    @GET("transactions")
    suspend fun getTransactionById(
        @Query("id") id: String,
        @Query("select") select: String = "id,type,amount_cents,currency,timestamp,description,from_account_id,to_account_id,merchant,status",
        @Header("Accept") accept: String = "application/vnd.pgrst.object+json",
    ): TransactionDto

    @GET("transactions")
    suspend fun getRecentTransactions(
        @Query("select") select: String = "id,type,amount_cents,currency,timestamp,description,from_account_id,to_account_id,merchant,status",
        @Query("order") order: String = "timestamp.desc",
        @Query("limit") limit: Int = 5,
    ): List<TransactionDto>
}
