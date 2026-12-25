package com.poc.appcomponents.flightseat.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poc.appcomponents.flightseat.data.FlightSeat
import com.poc.appcomponents.flightseat.data.priceLabel

@Composable
fun SeatPopover(
    seat: FlightSeat,
    arrowBias: Float, // -1f (left) to 1f (right), 0f is center
    isAbove: Boolean, // true if popover is above the row (arrow points down), false if below (arrow points up)
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = MaterialTheme.colorScheme.surfaceVariant
    val palette = seatPalette()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isAbove) {
            // Arrow pointing UP towards seat row
            ArrowIndicator(arrowBias = arrowBias, isUp = true, color = containerColor)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = containerColor
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Seat ${seat.rowNumber}${seat.columnLetter}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.selectedAccent.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = seat.tier.priceLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.selectedAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                DetailRow(label = "Type", value = seat.tier.displayName)
                DetailRow(label = "Position", value = "${seat.position.name} Seat")
                DetailRow(label = "Entertainment", value = if (seat.hasTv) "Personal HD Screen" else "Overhead Display")
                DetailRow(label = "Legroom", value = if (seat.extraLegroom) "Extra Legroom (+6\")" else "Standard Pitch")

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.selected,
                            contentColor = palette.onSelected
                        )
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }

        if (isAbove) {
            // Arrow pointing DOWN towards seat row
            ArrowIndicator(arrowBias = arrowBias, isUp = false, color = containerColor)
        }
    }
}

@Composable
private fun ArrowIndicator(arrowBias: Float, isUp: Boolean, color: Color) {
    // Positioned from inside the draw pass, where size.width is already known, so no
    // BoxWithConstraints (and no extra measure pass) is needed just to read the width.
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .padding(horizontal = 24.dp)
    ) {
        val halfArrowWidth = 10.dp.toPx()
        // Slides continuously across the popover instead of snapping between three positions, so
        // it keeps pointing at the seat under a popover that spans most of the map.
        val travel = ((size.width - halfArrowWidth * 2f) / 2f).coerceAtLeast(0f)
        val centreX = size.width / 2f + travel * arrowBias.coerceIn(-1f, 1f)

        val path = Path().apply {
            if (isUp) {
                moveTo(centreX, 0f)
                lineTo(centreX - halfArrowWidth, size.height)
                lineTo(centreX + halfArrowWidth, size.height)
            } else {
                moveTo(centreX - halfArrowWidth, 0f)
                lineTo(centreX + halfArrowWidth, 0f)
                lineTo(centreX, size.height)
            }
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
