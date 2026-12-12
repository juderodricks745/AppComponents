package com.poc.appcomponents.dialog.mvi

/**
 * Sealed interface representing all supported dialog types in the application.
 */
sealed interface DialogType {
    data object None : DialogType
    data class Confirmation(val title: String, val message: String) : DialogType
    data class Success(val title: String, val message: String) : DialogType
    data class Error(val title: String, val message: String) : DialogType
    data class Loading(val message: String) : DialogType
    data class Info(val title: String, val message: String) : DialogType
    data class ThreeActions(val title: String, val message: String) : DialogType
}

/**
 * MVI UI State for dialog presentation.
 */
data class DialogUiState(
    val activeDialog: DialogType = DialogType.None
)

/**
 * MVI Actions / Intents for triggering dialogs and user choices.
 */
sealed interface DialogUiAction {
    data class ShowDialog(val type: DialogType) : DialogUiAction
    data object DismissDialog : DialogUiAction
    data object OnConfirmClicked : DialogUiAction
    data object OnRetryClicked : DialogUiAction
    data class OnActionOptionClicked(val optionIndex: Int) : DialogUiAction
}

/**
 * One-time side effects emitted when user interacts with dialog actions.
 */
sealed interface DialogUiEffect {
    data class ShowToast(val message: String) : DialogUiEffect
}
