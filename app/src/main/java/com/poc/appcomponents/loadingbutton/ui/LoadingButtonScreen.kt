package com.poc.appcomponents.loadingbutton.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.OutlinedButton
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
import com.poc.appcomponents.loadingbutton.mvi.ButtonLoadingState
import com.poc.appcomponents.loadingbutton.mvi.LoadingButtonUiAction
import com.poc.appcomponents.loadingbutton.mvi.LoadingButtonUiState
import com.poc.appcomponents.loadingbutton.viewmodel.LoadingButtonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoadingButtonScreen(
    modifier: Modifier = Modifier,
    viewModel: LoadingButtonViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Async Loading Button", fontWeight = FontWeight.Bold) },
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
        LoadingButtonScreenContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun LoadingButtonScreenContent(
    uiState: LoadingButtonUiState,
    onAction: (LoadingButtonUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Async Loading Button Showcase",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Buttons that handle async network operations by morphing into loading spinners and transitioning to success checkmarks or failure icons.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Card 1: Success Outcome
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Simulate Success Action",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                AsyncLoadingButton(
                    text = "Complete Payment",
                    loadingState = uiState.state1,
                    onClick = { onAction(LoadingButtonUiAction.SimulateAction(1, ButtonLoadingState.SUCCESS)) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (uiState.state1 != ButtonLoadingState.IDLE && uiState.state1 != ButtonLoadingState.LOADING) {
                    OutlinedButton(
                        onClick = { onAction(LoadingButtonUiAction.ResetButton(1)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Reset Button 1")
                    }
                }
            }
        }

        // Card 2: Error Outcome
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Simulate Error Action",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )
                AsyncLoadingButton(
                    text = "Sync Account Data",
                    loadingState = uiState.state2,
                    onClick = { onAction(LoadingButtonUiAction.SimulateAction(2, ButtonLoadingState.ERROR)) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (uiState.state2 != ButtonLoadingState.IDLE && uiState.state2 != ButtonLoadingState.LOADING) {
                    OutlinedButton(
                        onClick = { onAction(LoadingButtonUiAction.ResetButton(2)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Reset Button 2")
                    }
                }
            }
        }

        // Card 3: Standard Success Action
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Simulate Profile Save",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
                AsyncLoadingButton(
                    text = "Save Changes",
                    loadingState = uiState.state3,
                    onClick = { onAction(LoadingButtonUiAction.SimulateAction(3, ButtonLoadingState.SUCCESS)) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (uiState.state3 != ButtonLoadingState.IDLE && uiState.state3 != ButtonLoadingState.LOADING) {
                    OutlinedButton(
                        onClick = { onAction(LoadingButtonUiAction.ResetButton(3)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Reset Button 3")
                    }
                }
            }
        }
    }
}
