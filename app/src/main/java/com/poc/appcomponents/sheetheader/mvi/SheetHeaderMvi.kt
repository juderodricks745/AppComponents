package com.poc.appcomponents.sheetheader.mvi

data class SheetHeaderUiState(
    val title: String = "Select Account or Wallet",
    val subtitle: String = "Choose a payment method for this transaction",
    val showCloseButton: Boolean = true,
    val isBottomSheetVisible: Boolean = false
)

sealed interface SheetHeaderUiAction {
    data class UpdateTitle(val title: String) : SheetHeaderUiAction
    data class ToggleCloseButton(val show: Boolean) : SheetHeaderUiAction
    data class ToggleBottomSheet(val visible: Boolean) : SheetHeaderUiAction
}
