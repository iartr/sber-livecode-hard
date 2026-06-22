package com.sber.systemdesigninterview.feature.transactions.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sber.systemdesigninterview.core.common.CacheInvalidator
import com.sber.systemdesigninterview.feature.transactions.data.ManualPagingTransactionRepository
import com.sber.systemdesigninterview.feature.transactions.domain.model.PagedList
import com.sber.systemdesigninterview.feature.transactions.domain.model.PagingError
import com.sber.systemdesigninterview.feature.transactions.domain.model.Transaction
import com.sber.systemdesigninterview.feature.transactions.domain.model.TransactionTypeFilter
import com.sber.systemdesigninterview.feature.transactions.domain.usecase.GetTransactionsPagedUseCase
import com.sber.systemdesigninterview.feature.transactions.domain.usecase.SearchTransactionsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransactionsViewModel @AssistedInject constructor(
    repositoryFactory: ManualPagingTransactionRepository.Factory,
    private val searchTransactions: SearchTransactionsUseCase,
    cacheInvalidator: CacheInvalidator,
    @Assisted private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val accountId: String? = savedStateHandle.get<String>("accountId")

    // TODO: [Interview — SOLID] 4. TransactionsViewModel зависит от ManualPagingTransactionRepository.Factory (конкретный класс).
    //  Нарушает ли это DIP? Как бы вы абстрагировали фабрику через интерфейс? Стоит ли в данном случае?

    private val getTransactionsPaged = GetTransactionsPagedUseCase(
        repository = repositoryFactory.create(accountId),
    )

    private val rawPagedTransactions: StateFlow<PagedList<Transaction>> = getTransactionsPaged.pagedTransactions

    val selectedFilter: StateFlow<TransactionTypeFilter> = savedStateHandle
        .getStateFlow(KEY_FILTER, TransactionTypeFilter.All.name)
        .map { name -> TransactionTypeFilter.entries.find { it.name == name } ?: TransactionTypeFilter.All }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransactionTypeFilter.All)

    val pagedTransactions: StateFlow<PagedList<Transaction>> = combine(
        rawPagedTransactions, selectedFilter,
    ) { paged, filter ->
        if (filter == TransactionTypeFilter.All) paged
        else paged.copy(items = paged.items.filter { filter.matches(it) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PagedList(emptyList()))

    val searchQuery: StateFlow<String> = savedStateHandle.getStateFlow(KEY_SEARCH, "")

    val isSearchActive: StateFlow<Boolean> = searchQuery
        .map { it.length >= 2 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    // TODO: [Interview — Coroutines/Flow] 3. Почему flatMapLatest, а не flatMapConcat или flatMapMerge?
    //  Что произойдёт при быстром наборе текста с каждым из операторов?

    // TODO: [Interview — Алгоритмы] 6. .debounce(300) перед поиском. Чем алгоритмически отличается debounce
    //  от sample/conflate (Kotlin Flow) и от throttleFirst/throttleLatest (RxJava)?
    //  Что произойдёт при равномерном вводе одного символа в 200мс? Какой оператор подошёл бы для
    //  autocomplete, какой для «не чаще раза в N», а какой для «не отставать от UI-thread»?

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<Transaction>> = searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.length >= 2) searchTransactions(query, accountId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        refresh()
        cacheInvalidator.invalidationEvents
            .onEach { refresh() }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        savedStateHandle[KEY_SEARCH] = query
    }

    fun onFilterSelected(filter: TransactionTypeFilter) {
        savedStateHandle[KEY_FILTER] = filter.name
    }

    fun onLastItemVisible() {
        viewModelScope.launch {
            getTransactionsPaged.loadNextPage()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            getTransactionsPaged.refresh()
        }
    }

    val isFilteredByAccount: Boolean = accountId != null

    @AssistedFactory
    interface Factory {
        fun create(savedStateHandle: SavedStateHandle): TransactionsViewModel
    }

    companion object {
        private const val KEY_SEARCH = "search_query"
        private const val KEY_FILTER = "type_filter"

        fun PagingError.toMessage(): String = when (this) {
            PagingError.Network -> "Ошибка сети. Проверьте подключение."
            PagingError.Server -> "Ошибка сервера. Попробуйте позже."
            PagingError.Unknown -> "Что-то пошло не так."
        }
    }
}
