package com.poc.appcomponents.gradientcard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Production-grade Reusable Gradient Border & Background Card Composable.
 *
 * Features:
 * - Supports custom solid color or gradient Brushes for both background and border.
 * - Configurable corner shape (RoundedCornerShape, CircleShape, CutCornerShape, etc.).
 * - Configurable border width, elevation, content padding, and click listener.
 */
@Composable
fun GradientBorderCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    borderWidth: Dp = 2.dp,
    borderGradient: Brush? = null,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    backgroundGradient: Brush? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderModifier = if (borderGradient != null) {
        Modifier.border(borderWidth, borderGradient, shape)
    } else {
        Modifier.border(borderWidth, borderColor, shape)
    }

    val backgroundModifier = if (backgroundGradient != null) {
        Modifier.background(backgroundGradient)
    } else Modifier

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else Modifier

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(borderModifier)
            .then(clickableModifier),
        shape = shape,
        color = backgroundColor,
        shadowElevation = elevation
    ) {
        Column(
            modifier = Modifier
                .then(backgroundModifier)
                .padding(contentPadding)
        ) {
            content()
        }
    }
}
