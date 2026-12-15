package com.poc.appcomponents.privacytext.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.privacytext.mvi.PrivacyAnimation
import com.poc.appcomponents.privacytext.mvi.PrivacyStyle
import com.poc.appcomponents.privacytext.mvi.PrivacyTextAction
import com.poc.appcomponents.privacytext.mvi.PrivacyTextState
import com.poc.appcomponents.privacytext.viewmodel.PrivacyTextViewModel

/**
 * Stateful entry point for PrivacyText component showcase.
 */
@Composable
fun PrivacyTextScreen(
    modifier: Modifier = Modifier,
    viewModel: PrivacyTextViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PrivacyTextScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

/**
 * Stateless Content for PrivacyText Showcase.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyTextScreenContent(
    uiState: PrivacyTextState,
    onAction: (PrivacyTextAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PrivacyText Reusable Components", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onAction(PrivacyTextAction.Reset) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset State"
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Secure Privacy Text Suite",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Reusable components for masking sensitive user data, bank accounts, emails, and API keys with fluid animations (Cross-Fade, Cipher Decramble, Slide Shutter, Blur & Alpha). Long text on buttons and options automatically wraps across multiple rows/screens.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Global Privacy Mode Switch
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Global Privacy Mode",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Instantly mask/unmask all sensitive components in this view.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.globalPrivacyMode,
                        onCheckedChange = { onAction(PrivacyTextAction.ToggleGlobalPrivacy(it)) }
                    )
                }
            }

            // Component Style Selector (Multi-row layout for long button/chip text)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Component Style (Multi-row layout):",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedStyle == PrivacyStyle.INLINE_MASKED,
                        onClick = { onAction(PrivacyTextAction.SelectStyle(PrivacyStyle.INLINE_MASKED)) },
                        label = { Text("Inline Masked", fontSize = 12.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = uiState.selectedStyle == PrivacyStyle.BADGE_TAG,
                        onClick = { onAction(PrivacyTextAction.SelectStyle(PrivacyStyle.BADGE_TAG)) },
                        label = { Text("Badge Tag", fontSize = 12.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedStyle == PrivacyStyle.CARD_BANNER,
                        onClick = { onAction(PrivacyTextAction.SelectStyle(PrivacyStyle.CARD_BANNER)) },
                        label = { Text("Card Banner", fontSize = 12.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = uiState.selectedStyle == PrivacyStyle.TAP_TO_REVEAL,
                        onClick = { onAction(PrivacyTextAction.SelectStyle(PrivacyStyle.TAP_TO_REVEAL)) },
                        label = { Text("Tap To Reveal", fontSize = 12.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Animation Effect Selector (Multi-row layout)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Animation Effect (Multi-row layout):",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedAnimation == PrivacyAnimation.CROSS_FADE_SCALE,
                        onClick = { onAction(PrivacyTextAction.SelectAnimation(PrivacyAnimation.CROSS_FADE_SCALE)) },
                        label = { Text("Cross-Fade Scale", fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = uiState.selectedAnimation == PrivacyAnimation.CIPHER_DECRAMBLE,
                        onClick = { onAction(PrivacyTextAction.SelectAnimation(PrivacyAnimation.CIPHER_DECRAMBLE)) },
                        label = { Text("Cipher Decramble", fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedAnimation == PrivacyAnimation.SLIDE_SHUTTER,
                        onClick = { onAction(PrivacyTextAction.SelectAnimation(PrivacyAnimation.SLIDE_SHUTTER)) },
                        label = { Text("Slide Shutter", fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = uiState.selectedAnimation == PrivacyAnimation.BLUR_ALPHA,
                        onClick = { onAction(PrivacyTextAction.SelectAnimation(PrivacyAnimation.BLUR_ALPHA)) },
                        label = { Text("Blur Alpha", fontSize = 11.sp, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Showcase Section: Real-world Use Cases
            Text(
                text = "Live Component Demos:",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            // 1. Credit Card Demo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Credit Card / Bank Account",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    PrivacyText(
                        text = "4532 8821 9012 4242",
                        isRevealed = !uiState.globalPrivacyMode,
                        style = uiState.selectedStyle,
                        animation = uiState.selectedAnimation,
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        onToggleReveal = { onAction(PrivacyTextAction.ToggleGlobalPrivacy(!uiState.globalPrivacyMode)) }
                    )
                }
            }

            // 2. Email / Profile Demo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "User Email & Phone",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    PrivacyText(
                        text = "alexander.merchant@enterprise.org",
                        isRevealed = !uiState.globalPrivacyMode,
                        style = uiState.selectedStyle,
                        animation = uiState.selectedAnimation,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        onToggleReveal = { onAction(PrivacyTextAction.ToggleGlobalPrivacy(!uiState.globalPrivacyMode)) }
                    )
                }
            }

            // 3. API Secret Key Demo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "API Secret Token",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    PrivacyText(
                        text = "sk-proj-983247928374928347securetoken",
                        isRevealed = !uiState.globalPrivacyMode,
                        style = uiState.selectedStyle,
                        animation = uiState.selectedAnimation,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        onToggleReveal = { onAction(PrivacyTextAction.ToggleGlobalPrivacy(!uiState.globalPrivacyMode)) }
                    )
                }
            }

            // 4. Tap-To-Reveal Specific Interactive Demo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap-To-Reveal Temporary Security",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        if (uiState.isTemporarilyRevealed) {
                            Text(
                                text = "Auto-locks in ${uiState.remainingAutoHideSeconds}s",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    PrivacyText(
                        text = "$148,290.50 USD Account Balance",
                        isRevealed = uiState.isTemporarilyRevealed,
                        style = PrivacyStyle.TAP_TO_REVEAL,
                        animation = uiState.selectedAnimation,
                        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        onToggleReveal = { onAction(PrivacyTextAction.ToggleTemporaryReveal) }
                    )
                }
            }

            // Custom Input Testing
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Test Custom Sensitive Text",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = uiState.customInputText,
                        onValueChange = { onAction(PrivacyTextAction.UpdateCustomInput(it)) },
                        label = { Text("Enter sensitive text") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    PrivacyText(
                        text = uiState.customInputText.ifBlank { "Sensitive Data" },
                        isRevealed = !uiState.globalPrivacyMode,
                        style = uiState.selectedStyle,
                        animation = uiState.selectedAnimation,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        onToggleReveal = { onAction(PrivacyTextAction.ToggleGlobalPrivacy(!uiState.globalPrivacyMode)) }
                    )
                }
            }
        }
    }
}
