package com.poc.appcomponents.flightseat.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.flightseat.data.FlightSeat
import com.poc.appcomponents.flightseat.data.SeatStatus
import com.poc.appcomponents.flightseat.data.priceLabel

private val SeatSpacing = 4.dp
private val RowSpacing = 4.dp
private val AisleGapWidth = 26.dp
private val MinSeatSize = 24.dp
private val MaxSeatSize = 36.dp
private val FallbackSeatSize = 32.dp
private val SeatCornerShape = RoundedCornerShape(6.dp)

/** Smallest size a seat label is allowed to render at, in dp. */
private val MinSeatLabelSize = 9.dp
private const val SeatLabelRatio = 0.33f

/** Keeps seats off the screen edge when the row would otherwise fit exactly. */
private val LayoutSlack = 12.dp

/** How many rows from the bottom the popover moves to the top of the map. */
private const val BottomRowsThreshold = 2

/**
 * Interactive cabin seat map.
 *
 * Must be given a bounded height (e.g. `Modifier.weight(1f)` inside a `Column`), because the
 * seat list scrolls vertically inside it.
 *
 * @param layoutString cabin layout such as `"ABC DEFG HIJ"` — space separates the aisles.
 * @param rows seats per row, in cabin order, matching [layoutString] column by column.
 */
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
    // Parsed once per layout rather than on every recomposition and every row.
    val blocks = remember(layoutString) { layoutString.split(" ") }
    val horizontalScrollState = rememberScrollState()
    // A new cabin layout starts at the left edge instead of a stale scroll offset.
    LaunchedEffect(layoutString) { horizontalScrollState.scrollTo(0) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        // The measured width is read on this lambda's first line; everything derived from it is
        // laid out by SeatMapContent, so this scope is used right here and nowhere else.
        val availableWidth = this.maxWidth
        SeatMapContent(
            availableWidth = availableWidth,
            blocks = blocks,
            rows = rows,
            activeSeat = activeSeat,
            horizontalScrollState = horizontalScrollState,
            onSeatClick = onSeatClick,
            onDismissDialog = onDismissDialog,
            onConfirmSeat = onConfirmSeat
        )
    }
}

/**
 * Sizes the cabin from [availableWidth] and draws it: letters header, seat rows and the floating
 * seat popover.
 */
@Composable
private fun SeatMapContent(
    availableWidth: Dp,
    blocks: List<String>,
    rows: List<List<FlightSeat>>,
    activeSeat: FlightSeat?,
    horizontalScrollState: ScrollState,
    onSeatClick: (FlightSeat) -> Unit,
    onDismissDialog: () -> Unit,
    onConfirmSeat: (FlightSeat) -> Unit
) {
    val totalSeatsInRow = remember(blocks) { blocks.sumOf { it.length } }
    val aisleGapCount = remember(blocks) { (blocks.size - 1).coerceAtLeast(0) }
    val seatGapCount = remember(blocks, totalSeatsInRow) { (totalSeatsInRow - blocks.size).coerceAtLeast(0) }

    val density = LocalDensity.current
    val spacingsWidth = SeatSpacing * seatGapCount + AisleGapWidth * aisleGapCount
    val rawSeatSize = if (totalSeatsInRow > 0) {
        (availableWidth - spacingsWidth - LayoutSlack) / totalSeatsInRow
    } else {
        FallbackSeatSize
    }
    val seatSize = rawSeatSize.coerceIn(MinSeatSize, MaxSeatSize)
    val contentWidth = seatSize * totalSeatsInRow + spacingsWidth
    // Wide cabins on a narrow window (3-4-3 in split screen, a cover display) stop shrinking at
    // MinSeatSize and scroll sideways, instead of having their edge seats clipped away.
    val needsHorizontalScroll = contentWidth > availableWidth
    val mapWidth = maxOf(contentWidth, availableWidth)
    // Rows are centred inside mapWidth, so the layout is inset by half the leftover width.
    val contentOffset = (mapWidth - contentWidth) / 2

    val seatLabelSize = with(density) {
        // Pinned to the cell: a large system font scale would otherwise overflow a fixed seat.
        (seatSize * SeatLabelRatio).coerceAtLeast(MinSeatLabelSize).toSp()
    }

    // Horizontal centre of every column in map coordinates. Aisle gaps are included because a
    // raw letter index ignores them; the first occurrence wins for a repeated letter.
    val columnCenters = remember(blocks, seatSize) {
        var x = 0.dp
        buildMap {
            blocks.forEachIndexed { blockIndex, block ->
                if (blockIndex > 0) x += AisleGapWidth
                block.forEachIndexed { charIndex, char ->
                    if (charIndex > 0) x += SeatSpacing
                    putIfAbsent(char, x + seatSize / 2)
                    x += seatSize
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (needsHorizontalScroll) {
                        Modifier.horizontalScroll(horizontalScrollState)
                    } else {
                        Modifier
                    }
                )
        ) {
            Column(
                modifier = Modifier
                    .width(mapWidth)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ColumnLettersHeader(
                    blocks = blocks,
                    seatSize = seatSize,
                    textSize = seatLabelSize
                )

                // Rows stay put when the popover appears — it floats over them instead.
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(RowSpacing)
                ) {
                    itemsIndexed(
                        items = rows,
                        key = { index, row -> row.firstOrNull()?.id ?: "row-$index" }
                    ) { _, rowSeats ->
                        SeatRow(
                            rowSeats = rowSeats,
                            blocks = blocks,
                            seatSize = seatSize,
                            textSize = seatLabelSize,
                            onSeatClick = onSeatClick
                        )
                    }
                }
            }
        }

        // Floating overlay popover — does not shift the seats underneath it.
        if (activeSeat != null) {
            val activeRowIndex = rows.indexOfFirst { row -> row.any { it.id == activeSeat.id } }
                .takeIf { it >= 0 }
                ?: (activeSeat.rowNumber - 1).coerceIn(0, (rows.size - 1).coerceAtLeast(0))
            val isNearBottom = activeRowIndex >= rows.size - BottomRowsThreshold
            val seatCentre = columnCenters[activeSeat.columnLetter]
            val arrowBias = if (seatCentre != null && mapWidth > 0.dp) {
                (((seatCentre + contentOffset) / mapWidth) * 2f - 1f).coerceIn(-1f, 1f)
            } else {
                0f
            }

            // Tapping the map outside the popover cancels, the way a dialog scrim would.
            // Declared before the popover so the popover stays on top for pointer input.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissDialog
                    )
            )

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

@Composable
private fun ColumnLettersHeader(
    blocks: List<String>,
    seatSize: Dp,
    textSize: TextUnit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        blocks.forEachIndexed { blockIndex, block ->
            if (blockIndex > 0) {
                Spacer(modifier = Modifier.width(AisleGapWidth))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(SeatSpacing)) {
                block.forEach { char ->
                    Box(
                        modifier = Modifier.size(seatSize),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char.toString(),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = (textSize.value * 1.1f).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatRow(
    rowSeats: List<FlightSeat>,
    blocks: List<String>,
    seatSize: Dp,
    textSize: TextUnit,
    onSeatClick: (FlightSeat) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        var seatsBeforeBlock = 0
        blocks.forEachIndexed { blockIndex, block ->
            if (blockIndex > 0) {
                AisleGap(seatSize = seatSize)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(SeatSpacing)) {
                block.forEachIndexed { charIndex, _ ->
                    val seat = rowSeats.getOrNull(seatsBeforeBlock + charIndex)
                    if (seat != null) {
                        SeatButton(
                            seat = seat,
                            seatSize = seatSize,
                            textSize = textSize,
                            onClick = { onSeatClick(seat) }
                        )
                    } else {
                        // Holds the column open when a row is short, instead of sliding every
                        // seat after it out of line with the letters above.
                        Spacer(modifier = Modifier.size(seatSize))
                    }
                }
            }

            seatsBeforeBlock += block.length
        }
    }
}

@Composable
private fun AisleGap(seatSize: Dp) {
    Box(
        modifier = Modifier
            .width(AisleGapWidth)
            .height(seatSize),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(seatSize * 0.6f)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        )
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
    val colors = seatColorsFor(status = seat.status, tier = seat.tier)
    val isSelectable = seat.status != SeatStatus.OCCUPIED
    val seatLabel = "${seat.rowNumber}${seat.columnLetter}"
    val stateLabel = when (seat.status) {
        SeatStatus.AVAILABLE -> "Available"
        SeatStatus.SELECTED -> "Selected"
        SeatStatus.OCCUPIED -> "Occupied"
    }

    Surface(
        modifier = modifier
            .size(seatSize)
            .clip(SeatCornerShape)
            .border(1.dp, colors.border, SeatCornerShape)
            .clickable(enabled = isSelectable, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription =
                    "$seatLabel, ${seat.position.name.lowercase()} seat, ${seat.tier.priceLabel}"
                stateDescription = stateLabel
                role = Role.Button
                if (isSelectable) {
                    // Re-stated here because clearAndSetSemantics drops the clickable above.
                    onClick(label = "Select seat $seatLabel") {
                        onClick.invoke()
                        true
                    }
                } else {
                    disabled()
                }
            },
        color = colors.container,
        shape = SeatCornerShape
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = seatLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = textSize,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.content,
                maxLines = 1
            )
        }
    }
}
