package com.poc.appcomponents.otp.mvi

import androidx.compose.material3.SnackbarDuration

/**
 * Immutable state representing the OTP Verification screen UI.
 */
data class OtpUiState(
    val otpCode: String = "",
    val otpLength: Int = 6,
    val isOtpValid: Boolean = false,
    val isVerifying: Boolean = false,
    val isResending: Boolean = false,
    val remainingSeconds: Int = 30,
    val isTimerRunning: Boolean = true,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val resendSuccessMessage: String? = null
)

/**
 * User actions / intents in MVI architecture.
 */
sealed interface OtpUiAction {
    data class OnOtpChanged(val newOtp: String) : OtpUiAction
    data object OnVerifyClicked : OtpUiAction
    data object OnResendClicked : OtpUiAction
    data object OnTimerFinished : OtpUiAction
    data object OnDismissError : OtpUiAction
    data object OnResetDemo : OtpUiAction
}

/**
 * One-time side effects emitted by ViewModel to the UI (e.g. navigation, toasts, snackbars).
 */
sealed interface OtpUiEffect {
    data object NavigateToHome : OtpUiEffect
    data class ShowToast(val message: String) : OtpUiEffect
    data class ShowSnackbar(
        val message: String,
        val duration: SnackbarDuration = SnackbarDuration.Long
    ) : OtpUiEffect
}
