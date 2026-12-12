package com.poc.appcomponents.racingborder.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Direction of the racing dot animation around the card border track.
 */
enum class RacingBorderDirection {
    Clockwise,
    AntiClockwise
}

/**
 * Production-grade Reusable Racing Border Card Composable.
 *
 * Features:
 * - A dot ("racecar") continuously races around the border track of the card shape.
 * - Leaves a trailing gradient tail behind it that moves seamlessly with the dot.
 * - Supports both Clockwise and Anti-Clockwise travel directions.
 * - Configurable card shape (RoundedCornerShape, CutCornerShape, CircleShape, etc.).
 * - Configurable track color, dot color/radius, trailing gradient colors & length.
 * - Configurable animation speed (duration) and play/pause state.
 * - Supports custom solid or gradient backgrounds, elevation, content padding, and click listener.
 */
@Composable
fun RacingBorderCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    borderWidth: Dp = 3.dp,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
    dotColor: Color = Color(0xFFFFD700), // Glowing Gold Headlight
    trailColors: List<Color> = listOf(
        Color(0xFFFFD700).copy(alpha = 0f),
        Color(0xFFFF9800),
        Color(0xFFFF5722),
        Color(0xFFFFD700)
    ),
    dotRadius: Dp = 5.dp,
    trailLengthFraction: Float = 0.30f,
    durationMillis: Int = 2500,
    isAnimating: Boolean = true,
    direction: RacingBorderDirection = RacingBorderDirection.Clockwise,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    backgroundGradient: Brush? = null,
    elevation: Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RacingDotTransition")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RacingDotProgress"
    )

    val backgroundModifier = if (backgroundGradient != null) {
        Modifier.background(backgroundGradient)
    } else Modifier

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else Modifier

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val path = Path().apply { addOutline(outline) }
                val pathMeasure = PathMeasure()
                pathMeasure.setPath(path, forceClosed = true)
                val totalLength = pathMeasure.length

                onDrawWithContent {
                    // Draw content first so border overlay and racing dot sit above content
                    drawContent()

                    if (totalLength > 0f) {
                        val bwPx = borderWidth.toPx()
                        val dotRadPx = dotRadius.toPx()
                        val currentProgress = if (isAnimating) animProgress else 0f

                        val isClockwise = direction == RacingBorderDirection.Clockwise
                        val headDist = if (isClockwise) {
                            currentProgress * totalLength
                        } else {
                            (1f - currentProgress) * totalLength
                        }
                        val trailLen = (trailLengthFraction.coerceIn(0.05f, 0.95f) * totalLength)
                        val startDist = headDist - trailLen

                        // 1. Draw static border track
                        if (trackColor.alpha > 0f) {
                            drawPath(
                                path = path,
                                color = trackColor,
                                style = Stroke(width = bwPx)
                            )
                        }

                        // 2. Draw multi-segment trailing gradient moving behind the dot
                        val steps = 24
                        for (i in 0 until steps) {
                            val fStart = i.toFloat() / steps
                            val fEnd = (i + 1).toFloat() / steps

                            val (fromDist, toDist) = if (isClockwise) {
                                val d1 = startDist + fStart * trailLen
                                val d2 = startDist + fEnd * trailLen
                                d1 to d2
                            } else {
                                val d1 = headDist + (1f - fEnd) * trailLen
                                val d2 = headDist + (1f - fStart) * trailLen
                                d1 to d2
                            }

                            // Interpolate trail color along gradient steps with smooth tail fade
                            val baseColor = interpolateColorList(trailColors, fEnd)
                            val stepAlpha = (fEnd * fEnd).coerceIn(0f, 1f)
                            val colorAtStep = baseColor.copy(alpha = baseColor.alpha * stepAlpha)

                            drawPathSegment(
                                pathMeasure = pathMeasure,
                                totalLength = totalLength,
                                startDist = fromDist,
                                endDist = toDist,
                                color = colorAtStep,
                                strokeWidth = bwPx
                            )
                        }

                        // 3. Draw racecar dot at head position with bright glow effect
                        val headPos = pathMeasure.getPosition(
                            ((headDist % totalLength) + totalLength) % totalLength
                        )

                        // Outer glow aura
                        drawCircle(
                            color = dotColor.copy(alpha = 0.35f),
                            radius = dotRadPx * 2.2f,
                            center = headPos
                        )
                        // Main racing dot
                        drawCircle(
                            color = dotColor,
                            radius = dotRadPx,
                            center = headPos
                        )
                        // Inner bright core highlight
                        drawCircle(
                            color = Color.White,
                            radius = dotRadPx * 0.45f,
                            center = headPos
                        )
                    }
                }
            }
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

/**
 * Draws a segment of the shape perimeter path, correctly handling wrapping around the start/end of the closed path.
 */
private fun DrawScope.drawPathSegment(
    pathMeasure: PathMeasure,
    totalLength: Float,
    startDist: Float,
    endDist: Float,
    color: Color,
    strokeWidth: Float
) {
    if (totalLength <= 0f || color.alpha <= 0.001f) return

    val clampedStart = ((startDist % totalLength) + totalLength) % totalLength
    val clampedEnd = ((endDist % totalLength) + totalLength) % totalLength

    if (clampedStart < clampedEnd) {
        val segPath = Path()
        pathMeasure.getSegment(clampedStart, clampedEnd, segPath, startWithMoveTo = true)
        drawPath(path = segPath, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    } else if (clampedStart > clampedEnd) {
        val segPath1 = Path()
        pathMeasure.getSegment(clampedStart, totalLength, segPath1, startWithMoveTo = true)
        drawPath(path = segPath1, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))

        val segPath2 = Path()
        pathMeasure.getSegment(0f, clampedEnd, segPath2, startWithMoveTo = true)
        drawPath(path = segPath2, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    }
}

/**
 * Linearly interpolates a fraction across a list of colors.
 */
private fun interpolateColorList(colors: List<Color>, fraction: Float): Color {
    if (colors.isEmpty()) return Color.Unspecified
    if (colors.size == 1) return colors[0]

    val clamped = fraction.coerceIn(0f, 1f)
    val scaled = clamped * (colors.size - 1)
    val index = scaled.toInt().coerceIn(0, colors.size - 2)
    val remainder = scaled - index

    return lerpColor(colors[index], colors[index + 1], remainder)
}

/**
 * Helper to lerp between two colors.
 */
private fun lerpColor(c1: Color, c2: Color, t: Float): Color {
    return Color(
        red = c1.red + t * (c2.red - c1.red),
        green = c1.green + t * (c2.green - c1.green),
        blue = c1.blue + t * (c2.blue - c1.blue),
        alpha = c1.alpha + t * (c2.alpha - c1.alpha)
    )
}
