package com.poc.appcomponents.otp.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.otp.mvi.OtpUiAction
import com.poc.appcomponents.otp.mvi.OtpUiEffect
import com.poc.appcomponents.otp.mvi.OtpUiState
import com.poc.appcomponents.otp.viewmodel.OtpViewModel
import com.poc.appcomponents.ui.theme.AppComponentsTheme

/**
 * Stateful Bottom Sheet Dialog for OTP Verification.
 * - Non-cancellable on outside touch
 * - Non-draggable
 * - Stripped of demo formatting controls
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OtpViewModel = viewModel(),
    onVerificationSuccess: () -> Unit = {}
) {
    // confirmValueChange = { false } makes bottom sheet non-draggable by swipe gestures
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    ) { false }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is OtpUiEffect.NavigateToHome -> {
                    onVerificationSuccess()
                    onDismissRequest()
                }
                is OtpUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is OtpUiEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = effect.message,
                        duration = effect.duration
                    )
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            // No-op: Prevents dismissing when user touches outside the sheet
        },
        sheetState = sheetState,
        dragHandle = null, // Removes drag handle bar
        modifier = modifier
    ) {
        OtpBottomSheetContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            onClose = onDismissRequest,
            snackbarHostState = snackbarHostState
        )
    }
}

/**
 * Stateless Bottom Sheet Content without demo/formatting controls.
 */
@Composable
fun OtpBottomSheetContent(
    uiState: OtpUiState,
    onAction: (OtpUiAction) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Close Button Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close"
                    )
                }
            }

            Text(
                text = "Enter Verification Code",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "We have sent a 6-digit verification code to\n+1 (555) 019-2834",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 6-Digit OTP Input
            OtpInputField(
                otpCode = uiState.otpCode,
                onOtpChanged = { newOtp -> onAction(OtpUiAction.OnOtpChanged(newOtp)) },
                otpLength = uiState.otpLength,
                isError = uiState.errorMessage != null,
                enabled = !uiState.isVerifying && !uiState.isSuccess,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Timer & Resend OTP Section positioned directly below OtpInputField on the right hand side
            ResendTimerSection(
                remainingSeconds = uiState.remainingSeconds.toLong(),
                isTimerRunning = uiState.isTimerRunning,
                isResending = uiState.isResending,
                onResendClick = { onAction(OtpUiAction.OnResendClicked) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Error Banner
            AnimatedVisibility(
                visible = uiState.errorMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.errorMessage?.let { message ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Verify OTP Action Button
            Button(
                onClick = { onAction(OtpUiAction.OnVerifyClicked) },
                enabled = uiState.isOtpValid && !uiState.isVerifying && !uiState.isSuccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isVerifying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                } else if (uiState.isSuccess) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verified", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text("Verify OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OtpBottomSheetContentPreview() {
    AppComponentsTheme {
        OtpBottomSheetContent(
            uiState = OtpUiState(
                otpCode = "1234",
                remainingSeconds = 24,
                isTimerRunning = true
            ),
            onAction = {},
            onClose = {}
        )
    }
}
