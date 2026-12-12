package com.poc.appcomponents.racingborder.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.racingborder.mvi.RacingBorderUiAction
import com.poc.appcomponents.racingborder.mvi.RacingBorderUiEffect
import com.poc.appcomponents.racingborder.mvi.RacingBorderUiState
import com.poc.appcomponents.racingborder.viewmodel.RacingBorderViewModel

/**
 * Stateful entry point showcasing Racing Border Cards.
 */
@Composable
fun RacingBorderScreen(
    modifier: Modifier = Modifier,
    viewModel: RacingBorderViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is RacingBorderUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    RacingBorderScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

/**
 * Stateless Showcase Content featuring interactive controls and 5 distinct racing border examples.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RacingBorderScreenContent(
    uiState: RacingBorderUiState,
    onAction: (RacingBorderUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Racing Border Showcase", fontWeight = FontWeight.Bold) },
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Racecar Dot Border Animation",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "A glowing dot races around the border track of the card container in Clockwise or Anti-Clockwise direction, leaving a smooth trailing gradient behind it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            // ==================== INTERACTIVE CONTROLS CARD ====================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Interactive Animation Controls",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Play / Pause Toggle
                    Button(
                        onClick = { onAction(RacingBorderUiAction.OnToggleAnimation) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isAnimating) Icons.Default.Refresh else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (uiState.isAnimating) "Pause Animation" else "Resume Animation")
                    }

                    // Direction Selection (Clockwise / Anti-Clockwise)
                    Text(
                        text = "Racing Direction:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            RacingBorderDirection.Clockwise to "Clockwise ↻",
                            RacingBorderDirection.AntiClockwise to "Anti-Clockwise ↺"
                        ).forEach { (dir, label) ->
                            val isSelected = uiState.direction == dir
                            OutlinedButton(
                                onClick = { onAction(RacingBorderUiAction.OnDirectionChanged(dir)) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = if (isSelected) {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else ButtonDefaults.outlinedButtonColors()
                            ) {
                                Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }

                    // Speed Selection
                    Text(
                        text = "Racecar Speed (Duration):",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1200 to "Fast (1.2s)", 2500 to "Normal (2.5s)", 4200 to "Slow (4.2s)").forEach { (speed, label) ->
                            val isSelected = uiState.speedMs == speed
                            OutlinedButton(
                                onClick = { onAction(RacingBorderUiAction.OnSpeedChanged(speed)) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = if (isSelected) {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else ButtonDefaults.outlinedButtonColors()
                            ) {
                                Text(label, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }

                    // Trail Length Selection
                    Text(
                        text = "Trail Length Fraction:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0.15f to "Short (15%)", 0.30f to "Medium (30%)", 0.55f to "Long (55%)").forEach { (frac, label) ->
                            val isSelected = uiState.trailLengthFraction == frac
                            OutlinedButton(
                                onClick = { onAction(RacingBorderUiAction.OnTrailLengthChanged(frac)) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = if (isSelected) {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                } else ButtonDefaults.outlinedButtonColors()
                            ) {
                                Text(label, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ==================== EXAMPLE 1: INTERACTIVE CONTROLLED CARD ====================
            ExampleTitle("Example 1: Interactive Racecar Track Card (${if (uiState.direction == RacingBorderDirection.Clockwise) "Clockwise ↻" else "Anti-Clockwise ↺"})")
            RacingBorderCard(
                shape = RoundedCornerShape(16.dp),
                borderWidth = 3.5.dp,
                trackColor = Color(0xFF1E293B),
                dotColor = Color(0xFF00E5FF), // Bright Cyan Racecar Dot
                trailColors = listOf(
                    Color(0xFF00E5FF).copy(alpha = 0f),
                    Color(0xFF0083B0),
                    Color(0xFF00B4DB),
                    Color(0xFF00E5FF)
                ),
                dotRadius = 6.dp,
                trailLengthFraction = uiState.trailLengthFraction,
                durationMillis = uiState.speedMs,
                isAnimating = uiState.isAnimating,
                direction = uiState.direction,
                backgroundColor = Color(0xFF0F172A),
                elevation = 4.dp,
                onClick = { onAction(RacingBorderUiAction.OnCardClicked("Example 1: Interactive Cyan Racer")) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LIVE FORMULA RACER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF00E5FF)
                        )
                        Text(
                            text = "Interactive Border Track",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Direction: ${uiState.direction.name} • Speed: ${uiState.speedMs}ms",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Active",
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // ==================== EXAMPLE 2: GOLD VIP SUNSET PASS ====================
            ExampleTitle("Example 2: Gold VIP Sunset Pass (Clockwise ↻)")
            RacingBorderCard(
                shape = CutCornerShape(18.dp),
                borderWidth = 3.dp,
                trackColor = Color(0xFF3E2723).copy(alpha = 0.6f),
                dotColor = Color(0xFFFFD700), // Glowing Gold Dot
                trailColors = listOf(
                    Color(0xFFFFD700).copy(alpha = 0f),
                    Color(0xFFFF9800),
                    Color(0xFFFF5722),
                    Color(0xFFFFD700)
                ),
                dotRadius = 5.5.dp,
                trailLengthFraction = 0.35f,
                durationMillis = 2200,
                isAnimating = uiState.isAnimating,
                direction = RacingBorderDirection.Clockwise,
                backgroundColor = Color(0xFF1E1010),
                backgroundGradient = Brush.horizontalGradient(
                    listOf(Color(0xFF2C001E), Color(0xFF4A0033), Color(0xFF2C001E))
                ),
                elevation = 6.dp,
                onClick = { onAction(RacingBorderUiAction.OnCardClicked("Example 2: Gold VIP Sunset")) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "VIP",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "VIP GOLD PASS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = Color(0xFFFFD700)
                        )
                        Text(
                            text = "Executive Lounge Pass • #8842",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // ==================== EXAMPLE 3: CYBERPUNK NEON COMET (ANTI-CLOCKWISE) ====================
            ExampleTitle("Example 3: Cyberpunk Neon Comet (Anti-Clockwise ↺)")
            RacingBorderCard(
                shape = RoundedCornerShape(22.dp),
                borderWidth = 3.dp,
                trackColor = Color(0xFF19002E),
                dotColor = Color(0xFFFF007F), // Neon Pink Dot
                trailColors = listOf(
                    Color(0xFFFF007F).copy(alpha = 0f),
                    Color(0xFF7F00FF),
                    Color(0xFFE100FF),
                    Color(0xFFFF007F)
                ),
                dotRadius = 5.dp,
                trailLengthFraction = 0.40f,
                durationMillis = 1800,
                isAnimating = uiState.isAnimating,
                direction = RacingBorderDirection.AntiClockwise,
                backgroundColor = Color(0xFF0D001A),
                backgroundGradient = Brush.verticalGradient(
                    listOf(Color(0xFF130024), Color(0xFF230040), Color(0xFF0D001A))
                ),
                elevation = 6.dp,
                onClick = { onAction(RacingBorderUiAction.OnCardClicked("Example 3: Cyberpunk Neon Comet")) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Vault",
                        tint = Color(0xFFFF007F),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "NEON CRYPTO VAULT",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFF007F)
                        )
                        Text(
                            text = "Secured Vault • 12.45 ETH",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // ==================== EXAMPLE 4: EMERALD CASHBACK TRACKER ====================
            ExampleTitle("Example 4: Emerald Cashback Tracker (Clockwise ↻)")
            RacingBorderCard(
                shape = RoundedCornerShape(14.dp),
                borderWidth = 3.dp,
                trackColor = Color(0xFFC8E6C9),
                dotColor = Color(0xFF00C853), // Electric Lime Green Dot
                trailColors = listOf(
                    Color(0xFF00C853).copy(alpha = 0f),
                    Color(0xFF69F0AE),
                    Color(0xFF00E676),
                    Color(0xFF00C853)
                ),
                dotRadius = 5.dp,
                trailLengthFraction = 0.28f,
                durationMillis = 2800,
                isAnimating = uiState.isAnimating,
                direction = RacingBorderDirection.Clockwise,
                backgroundColor = MaterialTheme.colorScheme.surface,
                elevation = 3.dp,
                onClick = { onAction(RacingBorderUiAction.OnCardClicked("Example 4: Emerald Cashback")) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GREEN CASHBACK ACCUMULATOR",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF00897B)
                        )
                        Text(
                            text = "₹3,450 Earned This Month",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "+15%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF00C853)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ExampleTitle(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
    }
}
