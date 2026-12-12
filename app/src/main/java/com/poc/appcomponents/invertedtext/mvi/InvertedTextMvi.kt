package com.poc.appcomponents.invertedtext.mvi

/**
 * MVI State and Actions for Inverted Text Screen.
 */
data class InvertedTextState(
    val inputText: String = ""
)

sealed interface InvertedTextAction {
    data class OnInputTextChanged(val text: String) : InvertedTextAction
    data object ClearInput : InvertedTextAction
}
