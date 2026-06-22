package com.sber.systemdesigninterview.core.network.fake

import com.sber.systemdesigninterview.core.network.api.TransferApi
import com.sber.systemdesigninterview.core.network.dto.MakeTransferRequest
import com.sber.systemdesigninterview.core.network.dto.TransferResponse
import kotlinx.coroutines.delay
import java.util.UUID

class FakeTransferApi : TransferApi {

    override suspend fun makeTransfer(request: MakeTransferRequest): TransferResponse {
        delay(1000) // simulate network
        return TransferResponse(
            id = "transfer_${UUID.randomUUID()}",
            status = "completed",
        )
    }
}
