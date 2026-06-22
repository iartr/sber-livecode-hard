package com.sber.systemdesigninterview.feature.transfers.domain.model

import com.sber.systemdesigninterview.core.ui.UiText

sealed interface TransferUiState {
    data object Idle : TransferUiState
    data object Loading : TransferUiState
    data class Error(val message: UiText) : TransferUiState
    data object Pending : TransferUiState
}
