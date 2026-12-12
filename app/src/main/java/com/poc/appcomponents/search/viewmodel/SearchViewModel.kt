package com.poc.appcomponents.search.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.search.mvi.SearchState
import com.poc.appcomponents.search.mvi.SearchUiAction
import com.poc.appcomponents.search.mvi.SearchUiEffect
import com.poc.appcomponents.search.mvi.SearchUiState
import com.poc.appcomponents.searchablelist.data.Biller
import com.poc.appcomponents.searchablelist.data.SampleBillerData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * ViewModel managing search state and debounced query execution via flatMapLatest.
 * Ensures older in-flight API requests are cancelled when new query arrives.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel : ViewModel() {

    private val allData: List<Biller> = SampleBillerData.allBillers

    private val _uiState = MutableStateFlow<SearchUiState<Biller>>(SearchUiState())
    val uiState: StateFlow<SearchUiState<Biller>> = _uiState.asStateFlow()

    private val _uiEffect = Channel<SearchUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SearchUiEffect> = _uiEffect.receiveAsFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        setupSearchFlow()
    }

    fun onAction(action: SearchUiAction) {
        when (action) {
            is SearchUiAction.OnQueryChanged -> handleQueryChanged(action.newQuery)
            is SearchUiAction.OnClearQuery -> handleQueryChanged("")
            is SearchUiAction.OnRetry -> setupSearchFlow()
        }
    }

    private fun handleQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        queryFlow.value = newQuery
    }

    private fun setupSearchFlow() {
        viewModelScope.launch {
            queryFlow
                .debounce(300L)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    flow {
                        if (query.isBlank()) {
                            emit(SearchState.Idle)
                        } else {
                            emit(SearchState.Loading)
                            delay(400L) // Simulate network request delay

                            if (query.equals("error", ignoreCase = true)) {
                                emit(SearchState.Error("Network failure. Could not connect to search server."))
                            } else {
                                val normalized = query.lowercase(Locale.getDefault()).trim()
                                val matched = allData.filter { biller ->
                                    biller.name.lowercase(Locale.getDefault()).contains(normalized) ||
                                            biller.category.displayName.lowercase(Locale.getDefault()).contains(normalized)
                                }
                                emit(SearchState.Success(matched))
                            }
                        }
                    }
                }
                .flowOn(Dispatchers.Default)
                .collect { searchState ->
                    _uiState.update { it.copy(searchState = searchState) }
                }
        }
    }
}
