package com.poc.appcomponents.privacytext.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.privacytext.mvi.PrivacyAnimation
import com.poc.appcomponents.privacytext.mvi.PrivacyStyle
import kotlin.random.Random

/**
 * Reusable PrivacyText Composable with different styles and animation effects.
 */
@Composable
fun PrivacyText(
    text: String,
    modifier: Modifier = Modifier,
    isRevealed: Boolean = false,
    style: PrivacyStyle = PrivacyStyle.INLINE_MASKED,
    animation: PrivacyAnimation = PrivacyAnimation.CROSS_FADE_SCALE,
    maskChar: Char = '•',
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    onToggleReveal: () -> Unit = {}
) {
    val maskedText = rememberMaskedText(text = text, maskChar = maskChar)
    val displayContent = if (isRevealed) text else maskedText

    when (style) {
        PrivacyStyle.INLINE_MASKED -> {
            InlineMaskedPrivacyView(
                displayContent = displayContent,
                isRevealed = isRevealed,
                animation = animation,
                textStyle = textStyle,
                modifier = modifier,
                onToggleReveal = onToggleReveal
            )
        }
        PrivacyStyle.BADGE_TAG -> {
            BadgeTagPrivacyView(
                displayContent = displayContent,
                isRevealed = isRevealed,
                animation = animation,
                textStyle = textStyle,
                modifier = modifier,
                onToggleReveal = onToggleReveal
            )
        }
        PrivacyStyle.CARD_BANNER -> {
            CardBannerPrivacyView(
                displayContent = displayContent,
                isRevealed = isRevealed,
                animation = animation,
                textStyle = textStyle,
                modifier = modifier,
                onToggleReveal = onToggleReveal
            )
        }
        PrivacyStyle.TAP_TO_REVEAL -> {
            TapToRevealPrivacyView(
                displayContent = displayContent,
                isRevealed = isRevealed,
                animation = animation,
                textStyle = textStyle,
                modifier = modifier,
                onToggleReveal = onToggleReveal
            )
        }
    }
}

@Composable
private fun InlineMaskedPrivacyView(
    displayContent: String,
    isRevealed: Boolean,
    animation: PrivacyAnimation,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    onToggleReveal: () -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.weight(1f, fill = false)) {
            AnimatedPrivacyContent(
                displayContent = displayContent,
                isRevealed = isRevealed,
                animation = animation,
                textStyle = textStyle
            )
        }

        IconButton(
            onClick = onToggleReveal,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = if (isRevealed) Icons.Default.Check else Icons.Default.Lock,
                contentDescription = if (isRevealed) "Hide" else "Reveal",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun BadgeTagPrivacyView(
    displayContent: String,
    isRevealed: Boolean,
    animation: PrivacyAnimation,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    onToggleReveal: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggleReveal),
        color = if (isRevealed) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        },
        border = BorderStroke(1.dp, if (isRevealed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isRevealed) Icons.Default.Check else Icons.Default.Lock,
                contentDescription = null,
                tint = if (isRevealed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )

            AnimatedPrivacyContent(
                displayContent = displayContent,
                isRevealed = isRevealed,
                animation = animation,
                textStyle = textStyle.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

@Composable
private fun CardBannerPrivacyView(
    displayContent: String,
    isRevealed: Boolean,
    animation: PrivacyAnimation,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    onToggleReveal: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleReveal),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRevealed) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isRevealed) "SECURE DATA (UNLOCKED)" else "SENSITIVE DATA (PROTECTED)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = if (isRevealed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )

                AnimatedPrivacyContent(
                    displayContent = displayContent,
                    isRevealed = isRevealed,
                    animation = animation,
                    textStyle = textStyle.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isRevealed) Icons.Default.Check else Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TapToRevealPrivacyView(
    displayContent: String,
    isRevealed: Boolean,
    animation: PrivacyAnimation,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    onToggleReveal: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isRevealed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .clickable(onClick = onToggleReveal)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedPrivacyContent(
                displayContent = displayContent,
                isRevealed = isRevealed,
                animation = animation,
                textStyle = textStyle
            )

            Text(
                text = if (isRevealed) "Tap to Hide" else "Tap to Reveal",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AnimatedPrivacyContent(
    displayContent: String,
    isRevealed: Boolean,
    animation: PrivacyAnimation,
    textStyle: TextStyle
) {
    when (animation) {
        PrivacyAnimation.CROSS_FADE_SCALE -> {
            AnimatedContent(
                targetState = displayContent,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.92f, animationSpec = tween(300)))
                        .togetherWith(fadeOut(animationSpec = tween(200)) + scaleOut(targetScale = 1.08f, animationSpec = tween(200)))
                },
                label = "CrossFadeScale"
            ) { targetText ->
                Text(text = targetText, style = textStyle)
            }
        }
        PrivacyAnimation.CIPHER_DECRAMBLE -> {
            val cipherText = rememberCipherDecramble(targetText = displayContent, isRevealed = isRevealed)
            Text(
                text = cipherText,
                style = textStyle.copy(fontFamily = FontFamily.Monospace)
            )
        }
        PrivacyAnimation.SLIDE_SHUTTER -> {
            AnimatedContent(
                targetState = displayContent,
                transitionSpec = {
                    (slideInVertically(animationSpec = tween(300)) { height -> -height } + fadeIn(tween(300)))
                        .togetherWith(slideOutVertically(animationSpec = tween(300)) { height -> height } + fadeOut(tween(300)))
                },
                label = "SlideShutter"
            ) { targetText ->
                Text(text = targetText, style = textStyle)
            }
        }
        PrivacyAnimation.BLUR_ALPHA -> {
            val alphaVal by animateFloatAsState(
                targetValue = if (isRevealed) 1f else 0.5f,
                animationSpec = tween(400, easing = FastOutSlowInEasing),
                label = "BlurAlpha"
            )
            val scaleVal by animateFloatAsState(
                targetValue = if (isRevealed) 1f else 0.96f,
                animationSpec = tween(400, easing = FastOutSlowInEasing),
                label = "BlurScale"
            )

            Text(
                text = displayContent,
                style = textStyle,
                modifier = Modifier
                    .alpha(alphaVal)
                    .scale(scaleVal)
            )
        }
    }
}

@Composable
private fun rememberMaskedText(text: String, maskChar: Char): String {
    return if (text.contains("@")) {
        val parts = text.split("@")
        if (parts.size == 2) {
            val name = parts[0]
            val maskedName = if (name.length > 2) {
                name.first() + name.substring(1, name.length - 1).map { maskChar }.joinToString("") + name.last()
            } else {
                "***"
            }
            "$maskedName@${parts[1]}"
        } else {
            text.map { maskChar }.joinToString("")
        }
    } else if (text.startsWith("sk-") || text.length > 16) {
        if (text.length > 8) {
            text.take(4) + "••••••••••••"
        } else {
            text.map { maskChar }.joinToString("")
        }
    } else if (text.contains(" ") && text.any { it.isDigit() }) {
        val lastWord = text.substringAfterLast(" ")
        "•••• •••• •••• $lastWord"
    } else {
        text.map { maskChar }.joinToString("")
    }
}

@Composable
private fun rememberCipherDecramble(targetText: String, isRevealed: Boolean): String {
    val progress by animateFloatAsState(
        targetValue = if (isRevealed) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "CipherProgress"
    )

    return remember(targetText, progress) {
        if (progress >= 1f) {
            targetText
        } else if (progress <= 0f) {
            targetText.map { if (it.isWhitespace()) ' ' else '•' }.joinToString("")
        } else {
            val revealCount = (targetText.length * progress).toInt().coerceIn(0, targetText.length)
            buildString {
                append(targetText.take(revealCount))
                for (i in revealCount until targetText.length) {
                    val char = targetText[i]
                    if (char.isWhitespace()) {
                        append(' ')
                    } else {
                        append(getRandomCipherChar())
                    }
                }
            }
        }
    }
}

private fun getRandomCipherChar(): Char {
    val symbols = "#@$%&*!?§±¢£"
    return symbols[Random.nextInt(symbols.length)]
}
