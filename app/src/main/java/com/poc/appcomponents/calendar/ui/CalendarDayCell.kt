package com.poc.appcomponents.calendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.calendar.data.DayCellData
import com.poc.appcomponents.calendar.util.Java7DateUtils
import java.util.Date

/**
 * Individual Day Cell rendering day number, dynamic pricing, selection circles, and range backgrounds.
 */
@Composable
fun CalendarDayCell(
    cell: DayCellData,
    departureDate: Date?,
    returnDate: Date?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!cell.isCurrentMonth || cell.date == null) {
        // Empty placeholder cell for grid padding
        Box(modifier = modifier.height(52.dp))
        return
    }

    val isDeparture = Java7DateUtils.isSameDay(cell.date, departureDate)
    val isReturn = Java7DateUtils.isSameDay(cell.date, returnDate)
    val isInRange = Java7DateUtils.isDateInRange(cell.date, departureDate, returnDate)

    val isSelected = isDeparture || isReturn
    val isEnabled = !cell.isDisabled

    // Range connecting background
    val rangeBackground = when {
        isInRange -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        isDeparture && isReturn -> Color.Transparent
        isDeparture -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        isReturn -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        else -> Color.Transparent
    }

    // Selected pill / circle background
    val selectedCircleBackground = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else Color.Transparent

    // Text colors
    val dayTextColor = when {
        !isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
        isSelected -> MaterialTheme.colorScheme.onPrimary
        cell.isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }

    val priceTextColor = when {
        !isEnabled -> Color.Transparent
        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
        else -> MaterialTheme.colorScheme.secondary
    }

    Box(
        modifier = modifier
            .height(52.dp)
            .background(rangeBackground)
            .clickable(enabled = isEnabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(48.dp)
                .clip(if (isSelected) CircleShape else RoundedCornerShape(8.dp))
                .background(selectedCircleBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = cell.dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected || cell.isToday) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp
                    ),
                    color = dayTextColor
                )

                if (cell.priceText.isNotBlank() && isEnabled) {
                    Text(
                        text = cell.priceText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = priceTextColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
