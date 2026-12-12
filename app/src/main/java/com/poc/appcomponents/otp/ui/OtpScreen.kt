package com.poc.appcomponents.otp.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.poc.appcomponents.otp.timer.CountDownTimer
import com.poc.appcomponents.otp.timer.formatMmSs
import com.poc.appcomponents.otp.timer.formatSecondsText
import com.poc.appcomponents.otp.timer.formatShortSeconds
import com.poc.appcomponents.otp.viewmodel.OtpViewModel
import com.poc.appcomponents.ui.theme.AppComponentsTheme

/**
 * Stateful entry point for the OTP Verification Screen.
 * Uses lifecycle-aware state collection and handles one-time side effects.
 */
@Composable
fun OtpScreen(
    modifier: Modifier = Modifier,
    viewModel: OtpViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onVerificationSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Collect one-time side effects safely
    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is OtpUiEffect.NavigateToHome -> {
                    onVerificationSuccess()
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

    OtpScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

/**
 * Stateless OTP Screen Content Composable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpScreenContent(
    uiState: OtpUiState,
    onAction: (OtpUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    var timerFormatIndex by remember { mutableStateOf(0) } // 0: 30s, 1: 30 secs, 2: 00:30

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OTP Verification") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header Section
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

            Spacer(modifier = Modifier.height(32.dp))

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

            // Reusable Timer & Resend OTP Section positioned directly below OtpInputField on the right hand side
            ResendTimerSection(
                remainingSeconds = uiState.remainingSeconds.toLong(),
                isTimerRunning = uiState.isTimerRunning,
                isResending = uiState.isResending,
                timerFormatIndex = timerFormatIndex,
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

            Spacer(modifier = Modifier.height(32.dp))

            // Developer / Demo Controls Card
            DemoControlPanel(
                timerFormatIndex = timerFormatIndex,
                onFormatChange = { timerFormatIndex = it },
                onFillValidCode = { onAction(OtpUiAction.OnOtpChanged("123456")) },
                onFillInvalidCode = { onAction(OtpUiAction.OnOtpChanged("000000")) },
                onResetDemo = { onAction(OtpUiAction.OnResetDemo) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Reusable timer & resend UI slot composable aligned to the right-hand side.
 */
@Composable
internal fun ResendTimerSection(
    remainingSeconds: Long,
    isTimerRunning: Boolean,
    isResending: Boolean,
    onResendClick: () -> Unit,
    modifier: Modifier = Modifier,
    timerFormatIndex: Int = 0
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        if (isResending) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Requesting new OTP...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        } else if (isTimerRunning) {
            // Using slot-based CountDownTimer composable
            CountDownTimer(remainingSeconds = remainingSeconds) { seconds ->
                val formattedTime = when (timerFormatIndex) {
                    1 -> formatSecondsText(seconds)
                    2 -> formatMmSs(seconds)
                    else -> formatShortSeconds(seconds)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Resend OTP in ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            TextButton(
                onClick = onResendClick,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Text(
                    text = "Resend OTP",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

/**
 * Demo control card to easily test different formats and mock scenario responses.
 */
@Composable
private fun DemoControlPanel(
    timerFormatIndex: Int,
    onFormatChange: (Int) -> Unit,
    onFillValidCode: () -> Unit,
    onFillInvalidCode: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Demo & Format Testing",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            // Format switcher for Requirement 3
            Text(
                text = "Timer Format Slot:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val formats = listOf("10s", "10 secs", "00:10")
                formats.forEachIndexed { index, label ->
                    val selected = timerFormatIndex == index
                    OutlinedButton(
                        onClick = { onFormatChange(index) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = if (selected) {
                            androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
                        }
                    ) {
                        Text(label, fontSize = 11.sp)
                    }
                }
            }

            // Quick Fill buttons for testing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onFillValidCode,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Fill 123456", fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = onFillInvalidCode,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Fill 000000", fontSize = 11.sp)
                }

                IconButton(
                    onClick = onResetDemo,
                    modifier = Modifier.background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset Demo State",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OtpScreenPreview() {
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

@Preview(showBackground = true)
@Composable
fun OtpScreenResendAvailablePreview() {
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

@Preview(showBackground = true)
@Composable
fun OtpScreenErrorPreview() {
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
