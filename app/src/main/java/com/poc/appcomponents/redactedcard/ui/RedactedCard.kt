package com.poc.appcomponents.redactedcard.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * iOS-style redacted modifier (similar to SwiftUI's .redacted(reason: .placeholder)).
 * Replaces content or views with an animated shimmering placeholder block when redacted,
 * or displays original content normally when not redacted.
 */
fun Modifier.iosRedacted(
    isRedacted: Boolean,
    shape: Shape = RoundedCornerShape(6.dp)
): Modifier = composed {
    if (!isRedacted) {
        this
    } else {
        val transition = rememberInfiniteTransition(label = "RedactedShimmer")
        val translateAnim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1000f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ShimmerTranslate"
        )

        val baseColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)

        val brush = Brush.linearGradient(
            colors = listOf(baseColor, highlightColor, baseColor),
            start = Offset(translateAnim - 200f, translateAnim - 200f),
            end = Offset(translateAnim, translateAnim)
        )

        this
            .clip(shape)
            .background(brush)
    }
}

/**
 * SwiftUI-inspired RedactedText: renders actual text when not redacted,
 * or a shimmering placeholder bar when redacted.
 */
@Composable
fun RedactedText(
    text: String,
    isRedacted: Boolean,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    placeholderWidthFraction: Float = 0.7f,
    placeholderHeight: Dp = 16.dp
) {
    if (isRedacted) {
        Box(
            modifier = modifier
                .height(placeholderHeight)
                .fillMaxWidth(placeholderWidthFraction)
                .iosRedacted(true)
        )
    } else {
        Text(
            text = text,
            style = style,
            color = color,
            modifier = modifier
        )
    }
}
