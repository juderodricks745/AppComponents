package com.poc.appcomponents.datewheel.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Individual Wheel Picker rendering items with center snapping, 3 visible slots,
 * horizontal guide lines, and faded adjacent text.
 */
@Composable
fun <T> SingleWheelPicker(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    itemLabel: (T) -> String = { it.toString() },
    itemHeight: Dp = 40.dp
) {
    val listState = rememberLazyListState()
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    // Calculate selected index
    val selectedIndex = remember(items, selectedItem) {
        items.indexOf(selectedItem).coerceAtLeast(0)
    }

    // Programmatic scroll to selectedIndex on state changes
    LaunchedEffect(selectedIndex) {
        if (listState.firstVisibleItemIndex != selectedIndex) {
            listState.scrollToItem(selectedIndex)
        }
    }

    // Derive current centered index during scroll
    val currentCenteredIndex by remember {
        derivedStateOf { listState.firstVisibleItemIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)) }
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress && items.isNotEmpty()) {
            val newlySelected = items[currentCenteredIndex]
            if (newlySelected != selectedItem) {
                onItemSelected(newlySelected)
            }
        }
    }

    val totalHeight = itemHeight * 3
    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier.height(totalHeight),
        contentAlignment = Alignment.Center
    ) {
        // Center Guide Lines
        Canvas(
            modifier = Modifier
                .height(totalHeight)
                .fillMaxWidth()
        ) {
            val yTop = itemHeight.toPx()
            val yBottom = itemHeight.toPx() * 2
            drawLine(
                color = dividerColor,
                start = Offset(0f, yTop),
                end = Offset(size.width, yTop),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = dividerColor,
                start = Offset(0f, yBottom),
                end = Offset(size.width, yBottom),
                strokeWidth = 1.dp.toPx()
            )
        }

        // LazyColumn with top & bottom padding items to center slot 1
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier
                .height(totalHeight)
                .fillMaxWidth()
        ) {
            // Top Padding Item
            item {
                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth()
                )
            }

            // Actual Items
            items(items.size) { index ->
                val item = items[index]
                val isSelected = index == currentCenteredIndex
                val alpha by animateFloatAsState(
                    targetValue = if (isSelected) 1.0f else 0.35f,
                    label = "WheelItemAlpha"
                )

                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth()
                        .alpha(alpha),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = itemLabel(item),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = if (isSelected) 16.sp else 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Padding Item
            item {
                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth()
                )
            }
        }
    }
}
