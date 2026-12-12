package com.poc.appcomponents.redactedcard.mvi

/**
 * MVI State and Actions for iOS-Style Redacted Card Screen.
 */
data class RedactedCardState(
    val isRedacted: Boolean = true
)

sealed interface RedactedCardAction {
    data class SetRedacted(val redacted: Boolean) : RedactedCardAction
    data object ToggleRedacted : RedactedCardAction
}
