package com.poc.appcomponents.flightseat.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.poc.appcomponents.flightseat.data.SeatStatus
import com.poc.appcomponents.flightseat.data.SeatTier

/** Container / content / border triple describing how one seat state is drawn. */
@Immutable
data class SeatColors(
    val container: Color,
    val content: Color,
    val border: Color
)

/**
 * Seat-selection green plus the accent used for text and chips drawn straight onto a surface.
 * Held in one place so the map, the popover and the legend cannot drift apart.
 */
@Immutable
data class SeatPalette(
    val selected: Color,
    val onSelected: Color,
    val selectedBorder: Color,
    /** Readable green for the price chip, the confirm button and legend text. */
    val selectedAccent: Color
)

private val LightSeatPalette = SeatPalette(
    selected = Color(0xFF2E7D32),
    onSelected = Color.White,
    selectedBorder = Color(0xFF1B5E20),
    selectedAccent = Color(0xFF2E7D32)
)

// The seat fill stays deep enough to carry white labels, but #2E7D32 is too dark to read as text
// on a dark surface, so the accent lightens.
private val DarkSeatPalette = SeatPalette(
    selected = Color(0xFF2E7D32),
    onSelected = Color.White,
    selectedBorder = Color(0xFF1B5E20),
    selectedAccent = Color(0xFF81C784)
)

@Composable
fun seatPalette(): SeatPalette =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) DarkSeatPalette else LightSeatPalette

/** Colors for an available seat, by price tier. */
@Composable
fun seatTierColors(tier: SeatTier): SeatColors = when (tier) {
    SeatTier.FREE -> SeatColors(
        container = MaterialTheme.colorScheme.surfaceContainerHigh,
        content = MaterialTheme.colorScheme.onSurface,
        border = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    )
    SeatTier.STANDARD -> SeatColors(
        container = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        content = MaterialTheme.colorScheme.onPrimaryContainer,
        border = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    )
    SeatTier.PREMIUM -> SeatColors(
        container = MaterialTheme.colorScheme.tertiaryContainer,
        content = MaterialTheme.colorScheme.onTertiaryContainer,
        border = MaterialTheme.colorScheme.tertiary
    )
}

@Composable
fun selectedSeatColors(): SeatColors = with(seatPalette()) {
    SeatColors(container = selected, content = onSelected, border = selectedBorder)
}

@Composable
fun occupiedSeatColors(): SeatColors = SeatColors(
    container = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    content = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
    border = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
)

/** Colors for a seat in any state, so callers never branch on status themselves. */
@Composable
fun seatColorsFor(status: SeatStatus, tier: SeatTier): SeatColors = when (status) {
    SeatStatus.AVAILABLE -> seatTierColors(tier)
    SeatStatus.SELECTED -> selectedSeatColors()
    SeatStatus.OCCUPIED -> occupiedSeatColors()
}
