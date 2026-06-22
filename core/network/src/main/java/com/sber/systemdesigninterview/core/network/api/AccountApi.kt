package com.sber.systemdesigninterview.core.network.api

import com.sber.systemdesigninterview.core.network.dto.AccountDto
import retrofit2.http.GET
import retrofit2.http.Query

interface AccountApi {
    // TODO: [Interview — Coroutines/Flow] 6. suspend fun getAccounts() и весь Retrofit/Room в проекте
    //  вызываются без явного withContext(Dispatchers.IO). Почему это безопасно для main-потока?
    //  На каком диспетчере реально исполняется Retrofit-suspend? А Room? Когда withContext(IO)
    //  всё-таки нужен?

    // Direct PostgREST query — RLS filters by user_id from JWT automatically
    @GET("accounts")
    suspend fun getAccounts(
        @Query("select") select: String = "id,name,type,balance_cents,currency",
        @Query("order") order: String = "name.asc",
    ): List<AccountDto>
}
