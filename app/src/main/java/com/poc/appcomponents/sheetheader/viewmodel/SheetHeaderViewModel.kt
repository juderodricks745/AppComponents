package com.poc.appcomponents.sheetheader.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.sheetheader.mvi.SheetHeaderUiAction
import com.poc.appcomponents.sheetheader.mvi.SheetHeaderUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SheetHeaderViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SheetHeaderUiState())
    val uiState: StateFlow<SheetHeaderUiState> = _uiState.asStateFlow()

    fun onAction(action: SheetHeaderUiAction) {
        when (action) {
            is SheetHeaderUiAction.UpdateTitle -> {
                _uiState.update { it.copy(title = action.title) }
            }
            is SheetHeaderUiAction.ToggleCloseButton -> {
                _uiState.update { it.copy(showCloseButton = action.show) }
            }
            is SheetHeaderUiAction.ToggleBottomSheet -> {
                _uiState.update { it.copy(isBottomSheetVisible = action.visible) }
            }
        }
    }
}
