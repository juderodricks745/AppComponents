package com.poc.appcomponents.alertbanner.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.alertbanner.mvi.AlertBannerUiAction
import com.poc.appcomponents.alertbanner.mvi.AlertBannerUiState
import com.poc.appcomponents.alertbanner.mvi.AlertVariant
import com.poc.appcomponents.alertbanner.viewmodel.AlertBannerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertBannerScreen(
    modifier: Modifier = Modifier,
    viewModel: AlertBannerViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inline Banner / Alert Notice", fontWeight = FontWeight.Bold) },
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
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        AlertBannerScreenContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun AlertBannerScreenContent(
    uiState: AlertBannerUiState,
    onAction: (AlertBannerUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Alert Banner Showcase",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Contextual inline alert banners supporting semantic color variants (Info, Success, Warning, Error), optional action buttons, and dismiss controls.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Info Banner
        AnimatedVisibility(
            visible = uiState.showInfoBanner,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            InlineAlertBanner(
                title = "New Software Update Available",
                message = "Version 2.4.0 includes enhanced security protocols and faster database query synchronization.",
                variant = AlertVariant.INFO,
                actionText = "Update Now",
                onActionClick = { /* Handle action */ },
                onDismiss = { onAction(AlertBannerUiAction.DismissBanner(AlertVariant.INFO)) }
            )
        }

        // Success Banner
        AnimatedVisibility(
            visible = uiState.showSuccessBanner,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            InlineAlertBanner(
                title = "Profile Successfully Updated",
                message = "Your billing preferences and default shipping address have been saved securely.",
                variant = AlertVariant.SUCCESS,
                onDismiss = { onAction(AlertBannerUiAction.DismissBanner(AlertVariant.SUCCESS)) }
            )
        }

        // Warning Banner
        AnimatedVisibility(
            visible = uiState.showWarningBanner,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            InlineAlertBanner(
                title = "Storage Limit Nearing Capacity",
                message = "You have used 85% of your cloud backup storage quota. Consider archiving older logs.",
                variant = AlertVariant.WARNING,
                actionText = "Manage Storage",
                onActionClick = { /* Handle action */ },
                onDismiss = { onAction(AlertBannerUiAction.DismissBanner(AlertVariant.WARNING)) }
            )
        }

        // Error Banner
        AnimatedVisibility(
            visible = uiState.showErrorBanner,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            InlineAlertBanner(
                title = "Payment Authorization Failed",
                message = "The transaction was declined by the issuer bank due to insufficient funds or expired card.",
                variant = AlertVariant.ERROR,
                actionText = "Retry Payment",
                onActionClick = { /* Handle action */ },
                onDismiss = { onAction(AlertBannerUiAction.DismissBanner(AlertVariant.ERROR)) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onAction(AlertBannerUiAction.ResetAllBanners) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Reset All Dismissed Banners", fontWeight = FontWeight.Bold)
        }
    }
}
