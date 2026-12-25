package com.poc.appcomponents.copysnippet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.copysnippet.mvi.CopySnippetUiAction
import com.poc.appcomponents.copysnippet.mvi.CopySnippetUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CopySnippetViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CopySnippetUiState())
    val uiState: StateFlow<CopySnippetUiState> = _uiState.asStateFlow()

    fun onAction(action: CopySnippetUiAction) {
        when (action) {
            is CopySnippetUiAction.CopyToClipboard -> {
                val id = action.id
                _uiState.update { state ->
                    state.copy(
                        snippets = state.snippets.map {
                            if (it.id == id) it.copy(isCopied = true) else it
                        }
                    )
                }
                viewModelScope.launch {
                    delay(2000)
                    onAction(CopySnippetUiAction.ResetCopiedState(id))
                }
            }
            is CopySnippetUiAction.ResetCopiedState -> {
                val id = action.id
                _uiState.update { state ->
                    state.copy(
                        snippets = state.snippets.map {
                            if (it.id == id) it.copy(isCopied = false) else it
                        }
                    )
                }
            }
        }
    }
}
