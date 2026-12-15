package com.poc.appcomponents.privacytext.mvi

/**
 * Available visual styles for PrivacyText components.
 */
enum class PrivacyStyle {
    INLINE_MASKED,
    BADGE_TAG,
    CARD_BANNER,
    TAP_TO_REVEAL
}

/**
 * Available animation effects for PrivacyText revealing/masking.
 */
enum class PrivacyAnimation {
    CROSS_FADE_SCALE,
    CIPHER_DECRAMBLE,
    SLIDE_SHUTTER,
    BLUR_ALPHA
}

/**
 * UI State for PrivacyText Showcase and components.
 */
data class PrivacyTextState(
    val globalPrivacyMode: Boolean = true,
    val selectedStyle: PrivacyStyle = PrivacyStyle.INLINE_MASKED,
    val selectedAnimation: PrivacyAnimation = PrivacyAnimation.CROSS_FADE_SCALE,
    val maskCharacter: Char = '•',
    val isTemporarilyRevealed: Boolean = false,
    val remainingAutoHideSeconds: Int = 5,
    val customInputText: String = "sk-proj-983247928374928347"
)

/**
 * User actions for PrivacyText MVI contract.
 */
sealed interface PrivacyTextAction {
    data class ToggleGlobalPrivacy(val enabled: Boolean) : PrivacyTextAction
    data class SelectStyle(val style: PrivacyStyle) : PrivacyTextAction
    data class SelectAnimation(val animation: PrivacyAnimation) : PrivacyTextAction
    data object ToggleTemporaryReveal : PrivacyTextAction
    data class UpdateCustomInput(val text: String) : PrivacyTextAction
    data object Reset : PrivacyTextAction
}
