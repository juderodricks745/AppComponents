package com.poc.appcomponents.filterchipgroup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.poc.appcomponents.filterchipgroup.mvi.ChipItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScrollableFilterChipGroup(
    chips: List<ChipItem>,
    onChipClick: (ChipItem) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        chips.forEach { chip ->
            FilterChip(
                selected = chip.isSelected,
                onClick = { onChipClick(chip) },
                enabled = enabled,
                label = {
                    val labelText = if (chip.count != null) {
                        "${chip.label} (${chip.count})"
                    } else {
                        chip.label
                    }
                    Text(text = labelText)
                },
                leadingIcon = if (chip.isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}
