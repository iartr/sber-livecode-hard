package com.sber.systemdesigninterview.core.network.api

import com.sber.systemdesigninterview.core.network.dto.MakeTransferRequest
import com.sber.systemdesigninterview.core.network.dto.TransferResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface TransferApi {
    @POST("rpc/make_my_transfer")
    suspend fun makeTransfer(@Body request: MakeTransferRequest): TransferResponse
}
