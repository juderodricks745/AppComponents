package com.poc.appcomponents.searchablelist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.searchablelist.data.Biller
import com.poc.appcomponents.searchablelist.data.SampleBillerData
import com.poc.appcomponents.searchablelist.engine.SearchEngine
import com.poc.appcomponents.searchablelist.mvi.SearchUiAction
import com.poc.appcomponents.searchablelist.mvi.SearchUiEffect
import com.poc.appcomponents.searchablelist.mvi.SearchUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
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

/**
 * MVI ViewModel managing generic searchable list logic, index construction,
 * 250ms debounced reactive filtering, and state preservation.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class BillerSearchViewModel(
    initialData: List<Biller> = SampleBillerData.allBillers
) : ViewModel() {

    private val searchEngine = SearchEngine<Biller> { biller ->
        "${biller.name} ${biller.category.displayName} ${biller.description} ${biller.accountFormatHint}"
    }

    private val _uiState = MutableStateFlow(SearchUiState<Biller>(isLoadingData = true))
    val uiState: StateFlow<SearchUiState<Biller>> = _uiState.asStateFlow()

    private val _uiEffect = Channel<SearchUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SearchUiEffect> = _uiEffect.receiveAsFlow()

    private val _queryFlow = MutableStateFlow("")

    init {
        loadDataAndSetupSearch(initialData)
    }

    fun onAction(action: SearchUiAction) {
        when (action) {
            is SearchUiAction.OnQueryChanged -> handleQueryChanged(action.newQuery)
            is SearchUiAction.OnClearQuery -> handleQueryChanged("")
            is SearchUiAction.OnRefreshData -> loadDataAndSetupSearch(SampleBillerData.allBillers)
        }
    }

    private fun handleQueryChanged(newQuery: String) {
        // Immediate UI state update for instant TextField responsiveness
        _uiState.update { it.copy(query = newQuery) }
        _queryFlow.value = newQuery
    }

    private fun loadDataAndSetupSearch(data: List<Biller>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingData = true) }

            // Precompute search index once per dataset
            searchEngine.setData(data)

            _uiState.update {
                it.copy(
                    items = data,
                    totalItemCount = data.size,
                    isLoadingData = false
                )
            }

            // Setup reactive debounced search flow
            setupDebouncedSearch()
        }
    }

    private fun setupDebouncedSearch() {
        viewModelScope.launch {
            _queryFlow
                .debounce(250L)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    flow {
                        _uiState.update { it.copy(isSearching = true) }
                        val results = searchEngine.filter(query)
                        emit(results)
                    }
                }
                .flowOn(Dispatchers.Default)
                .collect { filteredList ->
                    _uiState.update {
                        it.copy(
                            items = filteredList,
                            isSearching = false
                        )
                    }
                }
        }
    }
}
