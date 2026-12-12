package com.poc.appcomponents.numbercounter.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.pow

/**
 * Production-grade Reusable Animated Number Counter Composable.
 * Uses vertical rolling odometer animations for each digit.
 *
 * @param value The current integer value to display.
 * @param digits Number of digit columns to render (default 4).
 * @param modifier Composable modifier.
 * @param digitWidth Width of each digit slot (default 24.dp).
 * @param digitHeight Height of each digit slot (default 36.dp).
 * @param animationDurationMillis Duration of the vertical rolling animation in ms (default 400).
 * @param textStyle Typography style for the digits.
 * @param padLeadingZeros Whether to display leading zeros (e.g., 0025 vs "  25").
 */
@Composable
fun AnimatedNumberCounter(
    value: Int,
    modifier: Modifier = Modifier,
    digits: Int = 4,
    digitWidth: Dp = 26.dp,
    digitHeight: Dp = 40.dp,
    animationDurationMillis: Int = 400,
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),
    padLeadingZeros: Boolean = true
) {
    val maxVal = (10.0.pow(digits.toDouble()) - 1).toInt()
    val safeValue = value.coerceIn(0, maxVal)

    // Formatted digit string
    val formattedString = if (padLeadingZeros) {
        String.format(Locale.US, "%0${digits}d", safeValue)
    } else {
        safeValue.toString().padStart(digits, ' ')
    }

    // Merge descendants for TalkBack accessibility so it reads full number e.g. "Twenty-Five"
    Row(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = safeValue.toString()
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        formattedString.forEach { char ->
            RollingDigit(
                char = char,
                digitWidth = digitWidth,
                digitHeight = digitHeight,
                animationDurationMillis = animationDurationMillis,
                textStyle = textStyle
            )
        }
    }
}

/**
 * Private reusable RollingDigit composable displaying a single digit with mechanical odometer roll.
 */
@Composable
private fun RollingDigit(
    char: Char,
    digitWidth: Dp,
    digitHeight: Dp,
    animationDurationMillis: Int,
    textStyle: TextStyle,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(digitWidth)
            .height(digitHeight)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = char,
            transitionSpec = {
                val isIncrease = targetState > initialState
                if (isIncrease) {
                    (slideInVertically(
                        animationSpec = tween(animationDurationMillis)
                    ) { height -> height } + fadeIn(animationSpec = tween(animationDurationMillis))) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(animationDurationMillis)
                            ) { height -> -height } + fadeOut(animationSpec = tween(animationDurationMillis)))
                } else {
                    (slideInVertically(
                        animationSpec = tween(animationDurationMillis)
                    ) { height -> -height } + fadeIn(animationSpec = tween(animationDurationMillis))) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(animationDurationMillis)
                            ) { height -> height } + fadeOut(animationSpec = tween(animationDurationMillis)))
                }.using(SizeTransform(clip = true))
            },
            label = "RollingDigit"
        ) { digitChar ->
            Text(
                text = if (digitChar == ' ') "" else digitChar.toString(),
                style = textStyle,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}
