package com.sber.systemdesigninterview.feature.transfers.domain.model

sealed interface TransferResult {
    data class Completed(val transferId: String) : TransferResult
    data class Pending(val pendingId: String) : TransferResult
    data class Failed(val message: String) : TransferResult
}
