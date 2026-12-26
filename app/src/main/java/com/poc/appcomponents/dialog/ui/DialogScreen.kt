package com.poc.appcomponents.dialog.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.dialog.mvi.DialogType
import com.poc.appcomponents.dialog.mvi.DialogUiAction
import com.poc.appcomponents.dialog.mvi.DialogUiEffect
import com.poc.appcomponents.dialog.mvi.DialogUiState
import com.poc.appcomponents.dialog.viewmodel.DialogViewModel

/**
 * Interactive showcase screen for AppDialog variants.
 */
@Composable
fun DialogScreen(
    modifier: Modifier = Modifier,
    viewModel: DialogViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is DialogUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    DialogScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

/**
 * Stateless Dialog Showcase Content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogScreenContent(
    uiState: DialogUiState,
    onAction: (DialogUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Slot-Based AppDialog", fontWeight = FontWeight.Bold) },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Material 3 & SwiftUI-Inspired Dialogs",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Fully slot-based dialog composable. Optional icon, title, description, and actions slots with zero spacing when absent.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Buttons triggering all 6 dialog variants
                DialogTriggerButton(
                    title = "1. Confirmation Dialog",
                    subtitle = "Icon, Title, Description & 2 Action Buttons (Delete / Cancel)",
                    onClick = {
                        onAction(
                            DialogUiAction.ShowDialog(
                                DialogType.Confirmation(
                                    title = "Delete Account?",
                                    message = "Are you sure you want to permanently delete your account? This action cannot be undone and all stored data will be lost."
                                )
                            )
                        )
                    }
                )

                DialogTriggerButton(
                    title = "2. Success Dialog",
                    subtitle = "Icon, Title, Description & 1 Action Button (Done)",
                    onClick = {
                        onAction(
                            DialogUiAction.ShowDialog(
                                DialogType.Success(
                                    title = "Payment Successful",
                                    message = "Your booking payment of ₹2,499 has been processed successfully. Transaction ID: TXN987654321."
                                )
                            )
                        )
                    }
                )

                DialogTriggerButton(
                    title = "3. Error Dialog",
                    subtitle = "Icon, Title, Description & Retry/Cancel Actions",
                    onClick = {
                        onAction(
                            DialogUiAction.ShowDialog(
                                DialogType.Error(
                                    title = "Connection Failed",
                                    message = "Unable to connect to the payment gateway server. Please check your internet network and try again."
                                )
                            )
                        )
                    }
                )

                DialogTriggerButton(
                    title = "4. Loading Dialog",
                    subtitle = "Progress Spinner, Title, Description & Non-cancellable",
                    onClick = {
                        onAction(
                            DialogUiAction.ShowDialog(
                                DialogType.Loading(
                                    message = "Please wait while we initialize your account settings..."
                                )
                            )
                        )
                    }
                )

                DialogTriggerButton(
                    title = "5. Information Dialog",
                    subtitle = "Title & Long Scrollable Description (No Icon or Action Buttons)",
                    onClick = {
                        onAction(
                            DialogUiAction.ShowDialog(
                                DialogType.Info(
                                    title = "Terms & Privacy Policy",
                                    message = "By continuing to use this application, you agree to our Terms of Service and Privacy Policy. We collect minimal telemetry data to improve application reliability and performance across devices. All payment processing complies with PCI-DSS security standards.\n\nParagraph 2: Data Encryption\nAll sensitive user identifiers and access tokens are encrypted at rest using AES-256 GCM encryption keys stored in the Android KeyStore system."
                                )
                            )
                        )
                    }
                )

                DialogTriggerButton(
                    title = "6. Three-Actions Dialog",
                    subtitle = "Icon, Title, Description & 3 Action Options (CSV, PDF, Excel)",
                    onClick = {
                        onAction(
                            DialogUiAction.ShowDialog(
                                DialogType.ThreeActions(
                                    title = "Export Billing Report",
                                    message = "Select your preferred file format to download your detailed annual transaction history."
                                )
                            )
                        )
                    }
                )
            }

            // Active Dialog Host overlay
            DialogHost(
                dialogType = uiState.activeDialog,
                onDismissRequest = { onAction(DialogUiAction.DismissDialog) },
                onConfirm = { onAction(DialogUiAction.OnConfirmClicked) },
                onRetry = { onAction(DialogUiAction.OnRetryClicked) },
                onOptionSelected = { index -> onAction(DialogUiAction.OnActionOptionClicked(index)) }
            )
        }
    }
}

@Composable
private fun DialogTriggerButton(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Show Dialog", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DialogScreenPreview() {
    com.poc.appcomponents.ui.theme.AppComponentsTheme {
        DialogScreen()
    }
}
