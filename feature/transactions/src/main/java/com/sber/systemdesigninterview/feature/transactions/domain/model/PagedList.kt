package com.sber.systemdesigninterview.feature.transactions.domain.model

data class PagedList<T>(
    val items: List<T>,
    val isLoading: Boolean = false,
    val isAppending: Boolean = false,
    val hasMore: Boolean = true,
    val error: PagingError? = null,
)
