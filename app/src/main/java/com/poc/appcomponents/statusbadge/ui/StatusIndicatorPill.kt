package com.poc.appcomponents.statusbadge.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.statusbadge.mvi.StatusVariant

@Composable
fun StatusIndicatorPill(
    text: String,
    variant: StatusVariant,
    modifier: Modifier = Modifier,
    isPulsing: Boolean = true
) {
    val (containerColor, contentColor, dotColor) = when (variant) {
        StatusVariant.SUCCESS -> Triple(
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32),
            Color(0xFF4CAF50)
        )
        StatusVariant.WARNING -> Triple(
            Color(0xFFFFF8E1),
            Color(0xFFF57F17),
            Color(0xFFFFC107)
        )
        StatusVariant.ERROR -> Triple(
            Color(0xFFFFEBEE),
            Color(0xFFC62828),
            Color(0xFFF44336)
        )
        StatusVariant.INFO -> Triple(
            Color(0xFFE3F2FD),
            Color(0xFF1565C0),
            Color(0xFF2196F3)
        )
        StatusVariant.NEUTRAL -> Triple(
            Color(0xFFECEFF1),
            Color(0xFF455A64),
            Color(0xFF90A4AE)
        )
    }

    val alphaAnim = if (isPulsing) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
        alpha
    } else {
        1f
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(alphaAnim)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = contentColor
            )
        }
    }
}
