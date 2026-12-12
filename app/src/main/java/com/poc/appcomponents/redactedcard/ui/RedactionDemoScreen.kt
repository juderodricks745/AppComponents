package com.poc.appcomponents.redactedcard.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RedactionDemoScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {}
) {
    RedactedCardScreen(
        modifier = modifier,
        onNavigateBack = onNavigateBack
    )
}
