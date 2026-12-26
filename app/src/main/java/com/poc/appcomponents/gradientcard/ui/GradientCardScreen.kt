package com.poc.appcomponents.gradientcard.ui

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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.gradientcard.mvi.GradientCardUiAction
import com.poc.appcomponents.gradientcard.mvi.GradientCardUiEffect
import com.poc.appcomponents.gradientcard.mvi.GradientCardUiState
import com.poc.appcomponents.gradientcard.viewmodel.GradientCardViewModel

/**
 * Stateful entry point showcasing Gradient Border & Background Cards.
 */
@Composable
fun GradientCardScreen(
    modifier: Modifier = Modifier,
    viewModel: GradientCardViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is GradientCardUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    GradientCardScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

/**
 * Stateless Showcase Content featuring 8 examples progressing from Easy UI to Fancy UI.
 * All gradients use horizontal or vertical orientation with max 2-3 colors.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradientCardScreenContent(
    uiState: GradientCardUiState,
    onAction: (GradientCardUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gradient Cards (Easy ➔ Fancy)", fontWeight = FontWeight.Bold) },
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
                text = "Progressive UI Examples (Easy to Fancy)",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "All examples use either horizontal or vertical gradients with at most 2-3 colors for border and background.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            // ==================== EASY / BASIC UI EXAMPLES ====================

            // Example 1 (Easy): Solid Background with 2-Color Horizontal Border Gradient
            ExampleSectionTitle(number = 1, title = "Easy - Minimalist Outline Card")
            GradientBorderCard(
                shape = RoundedCornerShape(14.dp),
                borderWidth = 2.dp,
                borderGradient = Brush.horizontalGradient(
                    listOf(Color(0xFF6200EE), Color(0xFF03DAC6)) // 2 colors, Horizontal
                ),
                backgroundColor = MaterialTheme.colorScheme.surface,
                elevation = 2.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 1: Minimalist Outline")) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ACCOUNT ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "ACC-9824-001",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "ACTIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF00C853)
                    )
                }
            }

            // Example 2 (Easy): Soft Surface with 2-Color Vertical Border Gradient
            ExampleSectionTitle(number = 2, title = "Easy - Soft Notification Card")
            GradientBorderCard(
                shape = RoundedCornerShape(14.dp),
                borderWidth = 2.dp,
                borderGradient = Brush.verticalGradient(
                    listOf(Color(0xFF2196F3), Color(0xFF00BCD4)) // 2 colors, Vertical
                ),
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                elevation = 1.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 2: Soft Notification")) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notice",
                        tint = Color(0xFF2196F3),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "BILL PAYMENT REMINDER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "ConEd Electricity due in 3 days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Example 3 (Easy): 2-Color Vertical Background Gradient with Solid Border
            ExampleSectionTitle(number = 3, title = "Easy - Soft Pastel Summary Card")
            GradientBorderCard(
                shape = RoundedCornerShape(16.dp),
                borderWidth = 1.5.dp,
                borderColor = Color(0xFFD1C4E9), // Solid border
                backgroundColor = Color(0xFFEDE7F6), // Base solid color
                backgroundGradient = Brush.verticalGradient(
                    listOf(Color(0xFFEDE7F6), Color(0xFFE1BEE7)) // 2 colors, Vertical
                ),
                elevation = 2.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 3: Soft Pastel Summary")) }
            ) {
                Column {
                    Text(
                        text = "MONTHLY SPENDING",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4A148C)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹4,250 spent in October",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF311B92)
                    )
                }
            }

            // ==================== MEDIUM / STANDARD UI EXAMPLES ====================

            // Example 4 (Medium): 2-Color Horizontal Background & 2-Color Horizontal Border
            ExampleSectionTitle(number = 4, title = "Medium - Ocean Savings Pass")
            GradientBorderCard(
                shape = RoundedCornerShape(18.dp),
                borderWidth = 2.dp,
                borderGradient = Brush.horizontalGradient(
                    listOf(Color(0xFF00E5FF), Color(0xFF00B0FF)) // 2 colors, Horizontal
                ),
                backgroundColor = Color(0xFF0083B0), // Base solid color
                backgroundGradient = Brush.horizontalGradient(
                    listOf(Color(0xFF0083B0), Color(0xFF00B4DB)) // 2 colors, Horizontal
                ),
                elevation = 4.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 4: Ocean Savings")) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL SAVINGS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "₹28,450.00",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified",
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Example 5 (Medium): 3-Color Vertical Background & 2-Color Vertical Border
            ExampleSectionTitle(number = 5, title = "Medium - Emerald Forest Eco Card")
            GradientBorderCard(
                shape = RoundedCornerShape(18.dp),
                borderWidth = 2.dp,
                borderGradient = Brush.verticalGradient(
                    listOf(Color(0xFFA8FF78), Color(0xFF78FFD6)) // 2 colors, Vertical
                ),
                backgroundColor = Color(0xFF11998E), // Base solid color
                backgroundGradient = Brush.verticalGradient(
                    listOf(Color(0xFF11998E), Color(0xFF28C76F), Color(0xFF11998E)) // 3 colors, Vertical
                ),
                elevation = 4.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 5: Emerald Forest")) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cashback",
                        tint = Color(0xFFA8FF78),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "GREEN CASHBACK SAVINGS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "You saved ₹1,250 this month!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Example 6 (Medium): 3-Color Horizontal Metallic Platinum Card
            ExampleSectionTitle(number = 6, title = "Medium - Metallic Platinum Tier Card")
            GradientBorderCard(
                shape = RoundedCornerShape(16.dp),
                borderWidth = 2.5.dp,
                borderGradient = Brush.horizontalGradient(
                    listOf(Color(0xFFE0E0E0), Color(0xFF9E9E9E), Color(0xFFE0E0E0)) // 3 colors, Horizontal
                ),
                backgroundColor = Color(0xFF2C3E50), // Base solid color
                backgroundGradient = Brush.horizontalGradient(
                    listOf(Color(0xFF485563), Color(0xFF29323C), Color(0xFF485563)) // 3 colors, Horizontal
                ),
                elevation = 5.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 6: Metallic Platinum")) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PLATINUM CREDIT PASS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE0E0E0)
                        )
                        Text(
                            text = "•••• •••• •••• 8842",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Platinum",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // ==================== FANCY / ADVANCED UI EXAMPLES ====================

            // Example 7 (Fancy): 3-Color Vertical Dark Gradient & 3-Color Horizontal Neon Border
            ExampleSectionTitle(number = 7, title = "Fancy - Cyberpunk Crypto Vault")
            GradientBorderCard(
                shape = RoundedCornerShape(20.dp),
                borderWidth = 3.dp,
                borderGradient = Brush.horizontalGradient(
                    listOf(Color(0xFFFF007F), Color(0xFF7F00FF), Color(0xFFFF007F)) // 3 colors, Horizontal
                ),
                backgroundColor = Color(0xFF10101E), // Base solid color
                backgroundGradient = Brush.verticalGradient(
                    listOf(Color(0xFF10101E), Color(0xFF1A1A2E), Color(0xFF16213E)) // 3 colors, Vertical
                ),
                elevation = 8.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 7: Cyberpunk Crypto")) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Crypto",
                        tint = Color(0xFFFF007F),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "SECURED CRYPTO VAULT",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF007F)
                        )
                        Text(
                            text = "3.452 ETH (~$11,240)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Example 8 (Fancy): Cut Corner Shape with 3-Color Horizontal Gold Pass
            ExampleSectionTitle(number = 8, title = "Fancy - Gold VIP Sunset Pass (Cut Corners)")
            GradientBorderCard(
                shape = CutCornerShape(16.dp),
                borderWidth = 2.5.dp,
                borderGradient = Brush.horizontalGradient(
                    listOf(Color(0xFFFFD700), Color(0xFFFFA500), Color(0xFFFFD700)) // 3 colors, Horizontal
                ),
                backgroundColor = Color(0xFFFF512F), // Base solid color
                backgroundGradient = Brush.horizontalGradient(
                    listOf(Color(0xFFFF512F), Color(0xFFF09819), Color(0xFFDD2476)) // 3 colors, Horizontal
                ),
                elevation = 6.dp,
                onClick = { onAction(GradientCardUiAction.OnCardClicked("Example 8: Gold VIP Sunset")) }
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
                            text = "VIP PLATINUM PASS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = Color(0xFFFFD700)
                        )
                        Text(
                            text = "Alex Johnson • 8,450 Points",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ExampleSectionTitle(number: Int, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Example $number: $title",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun GradientCardScreenPreview() {
    com.poc.appcomponents.ui.theme.AppComponentsTheme {
        GradientCardScreen()
    }
}
