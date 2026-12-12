package com.poc.appcomponents.stepper.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.stepper.mvi.StepStatus
import com.poc.appcomponents.stepper.mvi.StepperExampleItem
import com.poc.appcomponents.stepper.mvi.StepperItem
import com.poc.appcomponents.stepper.mvi.StepperSector
import com.poc.appcomponents.stepper.mvi.StepperUiAction
import com.poc.appcomponents.stepper.mvi.StepperUiEffect
import com.poc.appcomponents.stepper.mvi.StepperUiState
import com.poc.appcomponents.stepper.viewmodel.StepperViewModel

/**
 * Stateful entry point: shows the 5-workflow catalog, or the selected workflow.
 */
@Composable
fun VerticalStepperScreen(
    modifier: Modifier = Modifier,
    viewModel: StepperViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is StepperUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is StepperUiEffect.OnStepperFinished -> {
                    // Workflow finished; the final step renders the success state.
                }
            }
        }
    }

    val selectedExample = uiState.selectedExample
    if (selectedExample != null) {
        StepperDetailScreen(
            example = selectedExample,
            uiState = uiState,
            onAction = viewModel::onAction,
            onNavigateBack = { viewModel.onAction(StepperUiAction.OnSelectExample(null)) },
            modifier = modifier
        )
    } else {
        StepperCatalogScreenContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            onNavigateBack = onNavigateBack,
            modifier = modifier
        )
    }
}

/**
 * Catalog listing one stepper workflow per sector.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepperCatalogScreenContent(
    uiState: StepperUiState,
    onAction: (StepperUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vertical Stepper Catalog (5 Demos)", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Sector-Specific Stepper Workflows",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Five production-style vertical steppers from different sectors — retail payments, " +
                    "utility service status, telecom billing, consumer lending, and healthcare admission. " +
                    "Async steps show live loading feedback. Tap a card to run its workflow:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            uiState.examples.forEach { example ->
                StepperExampleCard(
                    example = example,
                    onOpen = { onAction(StepperUiAction.OnSelectExample(example.id)) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StepperExampleCard(
    example: StepperExampleItem,
    onOpen: () -> Unit
) {
    val asyncSteps = example.steps.count { it.processingAction != null }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectorBadge(sector = example.sector)

            Text(
                text = "${example.id}. ${example.title}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = example.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "${example.steps.size} steps · $asyncSteps async with loading" +
                    if (example.supportsStatusRefresh) " · live status refresh" else "",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Key features: " + example.keyFeatures.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Workflow ${example.id}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun SectorBadge(sector: StepperSector) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(sector.badgeColorHex).copy(alpha = 0.16f)
    ) {
        Text(
            text = sector.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(sector.badgeColorHex),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

/**
 * Detail screen rendering the selected example's live workflow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepperDetailScreen(
    example: StepperExampleItem,
    uiState: StepperUiState,
    onAction: (StepperUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentStep = uiState.steps.getOrNull(uiState.currentStepIndex)
    val isLastStep = uiState.currentStepIndex == uiState.steps.size - 1

    val primaryLabel: String = when {
        uiState.isCompleted -> "Restart Workflow"
        uiState.isProcessing -> "Processing…"
        currentStep?.processingActionLabel != null -> currentStep.processingActionLabel ?: "Continue"
        isLastStep -> "Confirm & Finish"
        else -> "Continue"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${example.id}. ${example.title}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Workflow header
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SectorBadge(sector = example.sector)

                Text(
                    text = example.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = example.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = if (uiState.steps.isEmpty()) {
                        "No steps available"
                    } else {
                        "Step ${uiState.currentStepIndex + 1} of ${uiState.steps.size}" +
                            if (uiState.isCompleted) " · Workflow complete" else ""
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Vertical stepper component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        uiState.steps.forEachIndexed { index, step ->
                            VerticalStepperStep(
                                stepNumber = index + 1,
                                step = step,
                                currentStepIndex = uiState.currentStepIndex,
                                isLast = index == uiState.steps.size - 1,
                                onClick = {
                                    if (!uiState.isProcessing) {
                                        onAction(StepperUiAction.OnStepClicked(index))
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Live loading banner for async steps
            AnimatedVisibility(
                visible = uiState.isProcessing,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = uiState.statusMessage ?: "Processing…",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Please wait — this step runs asynchronously.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Navigation controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.currentStepIndex > 0 && !uiState.isCompleted) {
                    OutlinedButton(
                        onClick = { onAction(StepperUiAction.OnPreviousStep) },
                        enabled = !uiState.isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Previous", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        if (uiState.isCompleted) {
                            onAction(StepperUiAction.OnResetStepper)
                        } else {
                            onAction(StepperUiAction.OnNextStep)
                        }
                    },
                    enabled = !uiState.isProcessing && uiState.steps.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = primaryLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Live status refresh (service-status workflows only)
            if (example.supportsStatusRefresh) {
                OutlinedButton(
                    onClick = { onAction(StepperUiAction.OnRefreshStatus) },
                    enabled = !uiState.isProcessing && uiState.steps.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Refresh Live Service Status", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Reset this workflow
            OutlinedButton(
                onClick = { onAction(StepperUiAction.OnResetStepper) },
                enabled = !uiState.isProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset Workflow", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "Key features: " + example.keyFeatures.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Renders one step row: status circle, connector, title/subtitle, and the
 * expandable details/loading card for the active step.
 */
@Composable
fun VerticalStepperStep(
    stepNumber: Int,
    step: StepperItem,
    currentStepIndex: Int,
    isLast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = step.status
    val isLoading = status == StepStatus.LOADING
    val isCompleted = status == StepStatus.COMPLETED
    val isActive = status == StepStatus.ACTIVE || isLoading

    val circleColor = when (status) {
        StepStatus.COMPLETED, StepStatus.ACTIVE, StepStatus.LOADING -> MaterialTheme.colorScheme.primary
        StepStatus.ERROR -> MaterialTheme.colorScheme.error
        StepStatus.UPCOMING -> MaterialTheme.colorScheme.outlineVariant
    }

    val contentColor = when (status) {
        StepStatus.COMPLETED, StepStatus.ACTIVE, StepStatus.LOADING -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val lineColor = if (stepNumber - 1 < currentStepIndex) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left Column: Circle indicator and connecting line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isCompleted -> {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = contentColor
                        )
                    }
                    else -> {
                        Text(
                            text = stepNumber.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = contentColor
                        )
                    }
                }
            }

            if (!isLast) {
                // The connector starts just below the circle and runs all the way to the
                // bottom edge of this step (no trailing spacer), so it visually joins the
                // next step's circle instead of stopping short of it.
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(1.dp))
                        .background(lineColor)
                )
            }
        }

        // Right Column: Step Title, Subtitle, and Expandable Active Content.
        // Vertical padding lives here (not on the Row) so the left connector column
        // can run edge-to-edge and reach the next step.
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isActive || isCompleted) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            Text(
                text = step.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Active, loading, or completed summary badge / details card
            AnimatedVisibility(
                visible = isActive || step.summary.isNotBlank(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isActive) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = when {
                                isLoading -> "Processing: ${step.summary}"
                                isActive -> "Active Step Details & Form Input..."
                                else -> "Status: ${step.summary}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        if (isLoading) {
                            Text(
                                text = "Running asynchronously — navigation is locked until this step completes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else if (isActive) {
                            Text(
                                text = "Please fill in the required information above and click Continue to proceed to the next step.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
