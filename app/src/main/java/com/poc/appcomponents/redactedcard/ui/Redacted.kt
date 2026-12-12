package com.poc.appcomponents.redactedcard.ui

import androidx.compose.animation.core.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * CompositionLocal providing the current redaction state across subtrees (SwiftUI style).
 */
val LocalRedacted = compositionLocalOf { false }

/**
 * Parent-level Redacted container composable (SwiftUI style .redacted(reason: .placeholder)).
 * Automatically propagates redaction state to all child composables via [LocalRedacted].
 */
@Composable
fun Redacted(
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalRedacted provides enabled,
        content = content
    )
}

/**
 * Unredacted container to override inherited redaction (SwiftUI style .unredacted()).
 * Allows specific child subtrees to opt out of an active parent [Redacted] scope.
 */
@Composable
fun Unredacted(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalRedacted provides false,
        content = content
    )
}

/**
 * Highly optimized, SwiftUI-style .redacted(reason: .placeholder) modifier using [Modifier.Node].
 * Renders authentic iOS-style rounded pill/capsule placeholder skeleton bars with a smooth animated shimmer effect.
 */
@Composable
fun Modifier.redacted(
    enabled: Boolean = LocalRedacted.current,
    color: Color = Color.Unspecified,
    cornerRadius: Dp = 6.dp
): Modifier {
    val resolvedColor = if (color == Color.Unspecified) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    } else {
        color
    }

    if (!enabled) return this

    // Infinite shimmer transition animation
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

    return this then RedactedElement(
        enabled = enabled,
        baseColor = resolvedColor,
        shimmerTranslate = translateAnim,
        cornerRadius = cornerRadius
    )
}

private data class RedactedElement(
    val enabled: Boolean,
    val baseColor: Color,
    val shimmerTranslate: Float,
    val cornerRadius: Dp
) : ModifierNodeElement<RedactedNode>() {
    override fun create(): RedactedNode {
        return RedactedNode(
            enabled = enabled,
            baseColor = baseColor,
            shimmerTranslate = shimmerTranslate,
            cornerRadius = cornerRadius
        )
    }

    override fun update(node: RedactedNode) {
        node.enabled = enabled
        node.baseColor = baseColor
        node.shimmerTranslate = shimmerTranslate
        node.cornerRadius = cornerRadius
    }
}

private class RedactedNode(
    var enabled: Boolean,
    var baseColor: Color,
    var shimmerTranslate: Float,
    var cornerRadius: Dp
) : DrawModifierNode, SemanticsModifierNode, Modifier.Node() {

    override fun ContentDrawScope.draw() {
        if (enabled) {
            val radius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            val verticalPadding = size.height * 0.12f

            // Create shimmering gradient brush
            val highlightColor = baseColor.copy(alpha = (baseColor.alpha * 2.2f).coerceAtMost(1f))
            val brush = Brush.linearGradient(
                colors = listOf(baseColor, highlightColor, baseColor),
                start = Offset(shimmerTranslate - 300f, shimmerTranslate - 300f),
                end = Offset(shimmerTranslate, shimmerTranslate)
            )

            drawRoundRect(
                brush = brush,
                topLeft = Offset(0f, verticalPadding),
                size = Size(size.width, size.height - (verticalPadding * 2f)),
                cornerRadius = radius
            )
        } else {
            drawContent()
        }
    }

    override fun SemanticsPropertyReceiver.applySemantics() {
        if (enabled) {
            invisibleToUser()
        }
    }
}
