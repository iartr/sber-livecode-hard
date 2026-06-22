package com.sber.systemdesigninterview.feature.transactions.domain.model

sealed interface PagingError {
    data object Network : PagingError
    data object Server : PagingError
    data object Unknown : PagingError
}
