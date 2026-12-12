package com.poc.appcomponents.calendar.ui

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.calendar.data.CalendarUiEffect
import com.poc.appcomponents.calendar.util.Java7DateUtils
import com.poc.appcomponents.calendar.viewmodel.CalendarViewModel

/**
 * Screen container for Travel Calendar Date Picker showcasing MVI state integration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is CalendarUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is CalendarUiEffect.OnSelectionConfirmed -> {
                    val depStr = Java7DateUtils.formatDateShort(effect.departureDate)
                    val retStr = if (effect.returnDate != null) Java7DateUtils.formatDateShort(effect.returnDate) else "One-Way"
                    Toast.makeText(context, "Confirmed: $depStr ($retStr)", Toast.LENGTH_LONG).show()
                    onNavigateBack()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Travel Dates", fontWeight = FontWeight.Bold) },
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
        TravelDatePicker(
            selectionMode = uiState.selectionMode,
            departureDate = uiState.departureDate,
            returnDate = uiState.returnDate,
            months = uiState.months,
            isLoadingPrices = uiState.isLoadingPrices,
            onDateSelected = { date ->
                viewModel.onAction(com.poc.appcomponents.calendar.data.CalendarUiAction.OnDateSelected(date))
            },
            onSelectionModeChanged = { mode ->
                viewModel.onAction(com.poc.appcomponents.calendar.data.CalendarUiAction.OnSelectionModeChanged(mode))
            },
            onConfirmSelection = {
                viewModel.onAction(com.poc.appcomponents.calendar.data.CalendarUiAction.OnConfirmSelection)
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
