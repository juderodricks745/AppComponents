package com.poc.appcomponents.flightseat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.flightseat.data.FlightSeat
import com.poc.appcomponents.flightseat.data.SeatStatus

@Composable
fun FlightSeatMap(
    layoutString: String,
    rows: List<List<FlightSeat>>,
    activeSeat: FlightSeat?,
    onSeatClick: (FlightSeat) -> Unit,
    onDismissDialog: () -> Unit,
    onConfirmSeat: (FlightSeat) -> Unit,
    modifier: Modifier = Modifier
) {
    val blocks = layoutString.split(" ")
    val totalSeatsInRow = blocks.sumOf { it.length }
    val aisleGapCount = maxOf(0, blocks.size - 1)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        val availableWidth = maxWidth
        val horizontalPadding = 12.dp
        val aisleGapWidth = 26.dp
        val seatSpacing = 4.dp

        val totalSpacingWidth = (seatSpacing * (totalSeatsInRow - blocks.size)) +
                (aisleGapWidth * aisleGapCount) + horizontalPadding
        val netWidthForSeats = availableWidth - totalSpacingWidth

        val calculatedSeatSize = if (totalSeatsInRow > 0) {
            (netWidthForSeats / totalSeatsInRow).coerceIn(22.dp, 36.dp)
        } else {
            32.dp
        }
        val seatTextSize = (calculatedSeatSize.value * 0.29f).sp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Column Letters Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    blocks.forEachIndexed { blockIndex, block ->
                        if (blockIndex > 0) {
                            Spacer(modifier = Modifier.width(aisleGapWidth))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(seatSpacing)) {
                            block.forEach { char ->
                                Box(
                                    modifier = Modifier.size(calculatedSeatSize),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = char.toString(),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = (seatTextSize.value * 1.1f).sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Rows (Static, never shift when popover appears)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(rows) { rowSeats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            var seatIndex = 0
                            blocks.forEachIndexed { blockIndex, block ->
                                if (blockIndex > 0) {
                                    Box(
                                        modifier = Modifier
                                            .width(aisleGapWidth)
                                            .height(calculatedSeatSize),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(1.5.dp)
                                                .height(calculatedSeatSize * 0.6f)
                                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(seatSpacing)) {
                                    block.forEach { _ ->
                                        if (seatIndex < rowSeats.size) {
                                            val seat = rowSeats[seatIndex]
                                            SeatButton(
                                                seat = seat,
                                                seatSize = calculatedSeatSize,
                                                textSize = seatTextSize,
                                                onClick = { onSeatClick(seat) }
                                            )
                                            seatIndex++
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hovering Overlay Popover (Floats on top, does not shift seats)
            if (activeSeat != null) {
                val layoutChars = layoutString.replace(" ", "")
                val colIndex = layoutChars.indexOf(activeSeat.columnLetter)
                val arrowBias = if (layoutChars.length > 1) (colIndex.toFloat() / (layoutChars.length - 1)) * 2f - 1f else 0f
                val isNearBottom = activeSeat.rowNumber >= rows.size - 2

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(if (isNearBottom) Alignment.TopCenter else Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    SeatPopover(
                        seat = activeSeat,
                        arrowBias = arrowBias,
                        isAbove = isNearBottom,
                        onDismiss = onDismissDialog,
                        onConfirm = { onConfirmSeat(activeSeat) }
                    )
                }
            }
        }
    }
}

@Composable
fun SeatButton(
    seat: FlightSeat,
    seatSize: Dp,
    textSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, borderColor) = when (seat.status) {
        SeatStatus.OCCUPIED -> Triple(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
        SeatStatus.SELECTED -> Triple(
            Color(0xFF2E7D32), // Green
            Color.White,
            Color(0xFF1B5E20)
        )
        SeatStatus.AVAILABLE -> when {
            seat.tier.price == 0L -> Triple(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                MaterialTheme.colorScheme.onSurface,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
            seat.tier.price < 500L -> Triple(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                MaterialTheme.colorScheme.onPrimaryContainer,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
            else -> Triple(
                MaterialTheme.colorScheme.tertiaryContainer,
                MaterialTheme.colorScheme.onTertiaryContainer,
                MaterialTheme.colorScheme.tertiary
            )
        }
    }

    Surface(
        modifier = modifier
            .size(seatSize)
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .clickable(enabled = seat.status != SeatStatus.OCCUPIED, onClick = onClick),
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "${seat.rowNumber}${seat.columnLetter}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = textSize, fontWeight = FontWeight.Bold),
                color = textColor
            )
        }
    }
}
