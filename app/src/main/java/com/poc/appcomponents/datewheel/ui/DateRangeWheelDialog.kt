package com.poc.appcomponents.datewheel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.time.LocalDate

/**
 * Production-grade Date Range Wheel Picker Dialog.
 *
 * Features:
 * - Two sections: From Date and To Date separated by a horizontal divider.
 * - Formatted date headers (Thu, Nov 19, '26).
 * - 3-wheel Month, Day, Year pickers with center snapping.
 * - Flag [continueWithPreviousSelection]: Controls whether 2nd selection continues with previously
 *   selected dates or starts completely fresh with default/today dates.
 * - Validation: Ensures From Date <= To Date, disabling DONE button for invalid range.
 * - CANCEL and DONE bottom buttons.
 */
@Composable
fun DateRangeWheelDialog(
    initialFromDate: LocalDate,
    initialToDate: LocalDate,
    onDismissRequest: () -> Unit,
    onConfirmRange: (fromDate: LocalDate, toDate: LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    continueWithPreviousSelection: Boolean = true,
    minDate: LocalDate = LocalDate.of(2020, 1, 1),
    maxDate: LocalDate = LocalDate.of(2035, 12, 31)
) {
    val defaultFromDate = remember { LocalDate.of(2026, 11, 19) }
    val defaultToDate = remember { LocalDate.of(2026, 11, 26) }

    var fromDate by remember(initialFromDate, continueWithPreviousSelection) {
        mutableStateOf(if (continueWithPreviousSelection) initialFromDate else defaultFromDate)
    }
    var toDate by remember(initialToDate, continueWithPreviousSelection) {
        mutableStateOf(if (continueWithPreviousSelection) initialToDate else defaultToDate)
    }

    val isValidRange = !fromDate.isAfter(toDate)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                // From Date Section
                DateWheelSection(
                    label = "From Date",
                    date = fromDate,
                    onDateChanged = { newFrom -> fromDate = newFrom },
                    minDate = minDate,
                    maxDate = maxDate
                )

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                // To Date Section
                DateWheelSection(
                    label = "To Date",
                    date = toDate,
                    onDateChanged = { newTo -> toDate = newTo },
                    minDate = minDate,
                    maxDate = maxDate
                )

                // Error Warning Text if range is invalid
                if (!isValidRange) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "From Date must be on or before To Date",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons (CANCEL / DONE)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text(
                            text = "CANCEL",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {
                            if (isValidRange) {
                                onConfirmRange(fromDate, toDate)
                            }
                        },
                        enabled = isValidRange
                    ) {
                        Text(
                            text = "DONE",
                            fontWeight = FontWeight.Bold,
                            color = if (isValidRange) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Production-grade Single Date Wheel Picker Dialog.
 */
@Composable
fun SingleDateWheelDialog(
    initialDate: LocalDate,
    onDismissRequest: () -> Unit,
    onConfirmDate: (selectedDate: LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Select Date",
    minDate: LocalDate = LocalDate.of(2020, 1, 1),
    maxDate: LocalDate = LocalDate.of(2035, 12, 31)
) {
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                DateWheelSection(
                    label = label,
                    date = selectedDate,
                    onDateChanged = { newDate -> selectedDate = newDate },
                    minDate = minDate,
                    maxDate = maxDate
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text(
                            text = "CANCEL",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = { onConfirmDate(selectedDate) }
                    ) {
                        Text(
                            text = "DONE",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
