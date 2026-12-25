package com.poc.appcomponents.flightseat.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.flightseat.data.SeatTier
import com.poc.appcomponents.flightseat.data.priceLabel
import com.poc.appcomponents.flightseat.viewmodel.FlightSeatUiEffect
import com.poc.appcomponents.flightseat.viewmodel.FlightSeatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSeatScreen(
    modifier: Modifier = Modifier,
    viewModel: FlightSeatViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var layoutDropdownExpanded by remember { mutableStateOf(false) }
    var passengerDropdownExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is FlightSeatUiEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    // While the seat popover is open, back cancels the selection instead of leaving the screen.
    BackHandler(enabled = uiState.showSeatDialog) {
        viewModel.dismissSeatDialog()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flight Seat Selection", fontWeight = FontWeight.Bold) },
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
        ) {
            // Dropdowns Column (Aircraft Layout & Passengers stacked vertically)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Layout Dropdown
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aircraft Configuration Layout",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = layoutDropdownExpanded,
                        onExpandedChange = { layoutDropdownExpanded = !layoutDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedConfig.title,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = layoutDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = layoutDropdownExpanded,
                            onDismissRequest = { layoutDropdownExpanded = false }
                        ) {
                            uiState.availableConfigs.forEach { config ->
                                DropdownMenuItem(
                                    text = { Text("${config.title} (${config.layoutString})") },
                                    onClick = {
                                        viewModel.selectConfig(config)
                                        layoutDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Passengers Dropdown
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Number of Passengers",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = passengerDropdownExpanded,
                        onExpandedChange = { passengerDropdownExpanded = !passengerDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = "${uiState.totalPassengers} Passenger${if (uiState.totalPassengers > 1) "s" else ""}",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = passengerDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = passengerDropdownExpanded,
                            onDismissRequest = { passengerDropdownExpanded = false }
                        ) {
                            uiState.availablePassengerCounts.forEach { count ->
                                DropdownMenuItem(
                                    text = { Text("$count Passenger${if (count > 1) "s" else ""}") },
                                    onClick = {
                                        viewModel.setTotalPassengers(count)
                                        passengerDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Legend Row — drawn from the same colour sources as the map, so the two cannot drift
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem(color = seatTierColors(SeatTier.FREE).container, label = SeatTier.FREE.priceLabel)
                LegendItem(color = seatTierColors(SeatTier.STANDARD).container, label = SeatTier.STANDARD.priceLabel)
                LegendItem(color = seatTierColors(SeatTier.PREMIUM).container, label = SeatTier.PREMIUM.priceLabel)
                LegendItem(color = selectedSeatColors().container, label = "Selected")
                LegendItem(color = occupiedSeatColors().container, label = "Occupied")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Seat Map Grid with inline anchored popover
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                FlightSeatMap(
                    layoutString = uiState.selectedConfig.layoutString,
                    rows = uiState.rows,
                    activeSeat = if (uiState.showSeatDialog) uiState.activeSeatForDialog else null,
                    onSeatClick = viewModel::onSeatClicked,
                    onDismissDialog = viewModel::dismissSeatDialog,
                    onConfirmSeat = viewModel::confirmSeatSelection
                )
            }

            // Bottom Summary Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val selectedText = if (uiState.selectedSeats.isNotEmpty()) {
                            "Seats: " + uiState.selectedSeats.joinToString(", ") { "${it.rowNumber}${it.columnLetter}" }
                        } else {
                            "No seats selected"
                        }
                        Text(
                            text = selectedText,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val totalPrice = uiState.selectedSeats.sumOf { it.tier.price }
                        val priceText = when {
                            uiState.selectedSeats.isEmpty() -> "Select ${uiState.totalPassengers} seat${if (uiState.totalPassengers > 1) "s" else ""}"
                            uiState.selectedSeats.size < uiState.totalPassengers -> "Selected ${uiState.selectedSeats.size}/${uiState.totalPassengers} seats"
                            else -> "Total: ₹$totalPrice for ${uiState.totalPassengers} pax"
                        }
                        Text(
                            text = priceText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        onClick = {},
                        enabled = uiState.selectedSeats.size == uiState.totalPassengers,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Confirm Seats")
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
