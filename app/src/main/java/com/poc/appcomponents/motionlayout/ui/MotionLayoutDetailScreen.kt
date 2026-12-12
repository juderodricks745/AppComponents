package com.poc.appcomponents.motionlayout.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.motionlayout.mvi.MotionExampleItem
import com.poc.appcomponents.motionlayout.mvi.MotionLayoutUiAction
import com.poc.appcomponents.motionlayout.mvi.MotionLayoutUiState
import com.poc.appcomponents.motionlayout.ui.examples.Example10CyberpunkDashboardMorph
import com.poc.appcomponents.motionlayout.ui.examples.Example1BasicMorphBox
import com.poc.appcomponents.motionlayout.ui.examples.Example2ExpandingSearchBar
import com.poc.appcomponents.motionlayout.ui.examples.Example3CollapsingProfileHeader
import com.poc.appcomponents.motionlayout.ui.examples.Example4FabSpeedDial
import com.poc.appcomponents.motionlayout.ui.examples.Example5ProductCartAddButton
import com.poc.appcomponents.motionlayout.ui.examples.Example6MusicPlayerMiniToFull
import com.poc.appcomponents.motionlayout.ui.examples.Example7CreditCardParallaxFlip
import com.poc.appcomponents.motionlayout.ui.examples.Example8CheckoutStepper
import com.poc.appcomponents.motionlayout.ui.examples.Example9TinderCardSwiper

/**
 * Dedicated Screen displaying a specific MotionLayout Example with live controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotionLayoutDetailScreen(
    example: MotionExampleItem,
    uiState: MotionLayoutUiState,
    onAction: (MotionLayoutUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Infinite transition for auto-play loop
    val infiniteTransition = rememberInfiniteTransition(label = "AutoPlayProgress")
    val autoPlayProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = uiState.autoPlaySpeedMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MotionAutoProgress"
    )

    val activeProgress = if (uiState.isAutoPlaying) autoPlayProgress else uiState.animationProgress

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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Motion Canvas Area
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (example.id) {
                        1 -> Example1BasicMorphBox(progress = activeProgress)
                        2 -> Example2ExpandingSearchBar(progress = activeProgress)
                        3 -> Example3CollapsingProfileHeader(progress = activeProgress)
                        4 -> Example4FabSpeedDial(progress = activeProgress)
                        5 -> Example5ProductCartAddButton(progress = activeProgress)
                        6 -> Example6MusicPlayerMiniToFull(progress = activeProgress)
                        7 -> Example7CreditCardParallaxFlip(progress = activeProgress)
                        8 -> Example8CheckoutStepper(progress = activeProgress)
                        9 -> Example9TinderCardSwiper(progress = activeProgress)
                        10 -> Example10CyberpunkDashboardMorph(progress = activeProgress)
                    }
                }
            }

            // Interactive Controls Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Motion Progress: ${(activeProgress * 100).toInt()}%",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = example.difficulty.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(example.difficulty.badgeColorHex)
                        )
                    }

                    // Scrubber Slider
                    Slider(
                        value = activeProgress,
                        onValueChange = { onAction(MotionLayoutUiAction.OnUpdateProgress(it)) },
                        enabled = !uiState.isAutoPlaying && !uiState.isPlaying,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Start & Reset Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onAction(MotionLayoutUiAction.OnStartAnimation) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Start",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start")
                        }

                        OutlinedButton(
                            onClick = { onAction(MotionLayoutUiAction.OnResetAnimation) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset")
                        }
                    }

                    // Auto-Play & Speed Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onAction(MotionLayoutUiAction.OnToggleAutoPlay) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isAutoPlaying) Icons.Default.Refresh else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (uiState.isAutoPlaying) "Pause Auto-Loop" else "Play Auto-Loop")
                        }
                    }

                    // Key features tags
                    Text(
                        text = "Key Features: " + example.keyFeatures.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
