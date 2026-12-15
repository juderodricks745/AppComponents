package appcomponents.OtpScreen

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.poc.appcomponents.otp.mvi.OtpUiState
import com.poc.appcomponents.otp.ui.OtpScreenContent
import com.poc.appcomponents.ui.theme.AppComponentsTheme

@PreviewTest
@Preview(showBackground = true)
@Composable
fun OtpScreenPreviewTest() {
    AppComponentsTheme {
        OtpScreenContent(
            uiState = OtpUiState(
                otpCode = "1234",
                remainingSeconds = 24,
                isTimerRunning = true
            ),
            onAction = {},
            onNavigateBack = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun OtpScreenResendAvailablePreviewTest() {
    AppComponentsTheme {
        OtpScreenContent(
            uiState = OtpUiState(
                otpCode = "123456",
                isOtpValid = true,
                remainingSeconds = 0,
                isTimerRunning = false
            ),
            onAction = {},
            onNavigateBack = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun OtpScreenErrorPreviewTest() {
    AppComponentsTheme {
        OtpScreenContent(
            uiState = OtpUiState(
                otpCode = "000000",
                isOtpValid = true,
                remainingSeconds = 0,
                isTimerRunning = false,
                errorMessage = "Rate limit exceeded (HTTP 429). Too many resend requests. Please wait."
            ),
            onAction = {},
            onNavigateBack = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}
