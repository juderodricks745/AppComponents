package com.poc.appcomponents.flightseat.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.flightseat.data.FlightSeat
import com.poc.appcomponents.flightseat.data.SeatStatus
import com.poc.appcomponents.flightseat.data.priceLabel
import kotlinx.coroutines.flow.drop
import kotlin.math.hypot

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

/** Gap under the column-letters header. The popover's anchor math measures the header with it. */
private val HeaderBottomPadding = 8.dp

/** How long the popover takes to fade in on the tapped seat, and to fade off a seat it leaves. */
private const val PopoverFadeInMillis = 190
private const val PopoverFadeOutMillis = 150

/** Longest slide the popover gives as a hint of its journey between two seats. */
private val PopoverTravelHint = 40.dp

/** How much of the distance to the seat it left the popover replays as that slide. */
private const val PopoverTravelShare = 0.4f

/**
 * Interactive cabin seat map.
 *
 * Must be given a bounded height (e.g. `Modifier.weight(1f)` inside a `Column`), because the
 * seat list scrolls vertically inside it. [activeSeat] floats the seat popover over the rows,
 * anchored to that seat; the map keeps taking taps everywhere else, so the caller's [onSeatClick]
 * stays one tap away.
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
    onDismissPopover: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Parsed once per layout rather than on every recomposition and every row.
    val blocks = remember(layoutString) { layoutString.split(" ") }
    val horizontalScrollState = rememberScrollState()
    val listState = rememberLazyListState()
    // A new cabin layout starts at the top-left instead of a stale scroll offset into rows that
    // may no longer exist.
    LaunchedEffect(layoutString) {
        horizontalScrollState.scrollTo(0)
        listState.scrollToItem(0)
    }

    // The map stays live under the popover, so a scroll would otherwise slide the seat out from
    // under the arrow. Closing the popover on the first scroll keeps that from happening — and this
    // runs only while a popover is open, so a scroll costs the map nothing the rest of the time.
    val dismissPopover by rememberUpdatedState(onDismissPopover)
    val popoverOpen = activeSeat != null
    LaunchedEffect(listState, horizontalScrollState, popoverOpen) {
        if (!popoverOpen) return@LaunchedEffect
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                horizontalScrollState.value
            )
        }
            .drop(1) // the first emission is where the popover opened, not a scroll
            .collect { dismissPopover() }
    }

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
            listState = listState,
            onSeatClick = onSeatClick,
            onDismissPopover = onDismissPopover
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
    listState: LazyListState,
    onSeatClick: (FlightSeat) -> Unit,
    onDismissPopover: () -> Unit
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

    // Taps that no seat claims dismiss the popover, so dismissing never depends on a seat tap.
    val dismissPopover by rememberUpdatedState(onDismissPopover)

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
                // A tap no seat claims — the aisles, the gaps between rows, the letters header, the
                // space under the last row — puts the popover away, so dismissing it never needs a
                // seat tap and the snackbar one would bring. Seats consume their own taps and are
                // deeper in the hit path, so this never fires for one.
                .pointerInput(Unit) { detectTapGestures { dismissPopover() } }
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
                    state = listState,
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

        // Where a seat sits in the map's own coordinates, before the scroll offsets come off.
        val seatPosition: (FlightSeat) -> DpOffset = { seat ->
            val rowIndex = rows.indexOfFirst { row -> row.any { it.id == seat.id } }
                .takeIf { it >= 0 }
                ?: (seat.rowNumber - 1).coerceIn(0, (rows.size - 1).coerceAtLeast(0))
            DpOffset(
                x = (columnCenters[seat.columnLetter] ?: (mapWidth / 2 - contentOffset)) +
                    contentOffset,
                y = seatSize + HeaderBottomPadding +
                    (seatSize + RowSpacing) * rowIndex + seatSize / 2
            )
        }

        // The same position on screen right now. The popover reads this in its own layout pass, so
        // a scroll re-places the popover instead of recomposing the map it floats over.
        val anchorFor: (FlightSeat) -> DpOffset = { seat ->
            val position = seatPosition(seat)
            with(density) {
                // Rows are a uniform stack, so the scrolled row's offset is arithmetic rather than
                // another measurement pass over the lazy list.
                val scrollY = (
                    listState.firstVisibleItemIndex * (seatSize + RowSpacing).toPx() +
                        listState.firstVisibleItemScrollOffset
                    ).toDp()
                DpOffset(position.x - horizontalScrollState.value.toDp(), position.y - scrollY)
            }
        }

        // How far the popover replays of the journey from the seat it left, as a hint that it
        // travelled. Capped, so a seat far across the map does not fling the card in from the edge;
        // near seats get a share of the real distance, which reads as a short glide.
        //
        // Measured on the map rather than on screen: the scroll offsets cancel out of the
        // difference anyway, and building a transition must not read them, or every scroll frame
        // would recompose the map.
        val travelHint: (FlightSeat?, FlightSeat?) -> DpOffset = { from, to ->
            if (from == null || to == null) {
                DpOffset.Zero
            } else {
                val start = seatPosition(from)
                val end = seatPosition(to)
                val delta = DpOffset(end.x - start.x, end.y - start.y)
                val distance = hypot(delta.x.value, delta.y.value).dp
                if (distance <= 0.dp) {
                    DpOffset.Zero
                } else {
                    val share = minOf(distance * PopoverTravelShare, PopoverTravelHint) / distance
                    DpOffset(delta.x * share, delta.y * share)
                }
            }
        }

        // Floating popover for the tapped seat. It floats over the rows instead of shifting them,
        // and the map stays live underneath: the only taps it takes are the ones on the card
        // itself, so tapping another seat selects that seat and moves the popover there.
        AnimatedContent(
            targetState = activeSeat,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                // One card moving, rather than two cards swapping: the popover leaves along the line
                // between the seats and arrives from the seat it came from, sliding far enough for
                // the eye to read the journey. The first popover, and a dismissal, have no other end
                // to travel from or to, so those only fade.
                val hint = travelHint(initialState, targetState)
                val hintX = with(density) { hint.x.roundToPx() }
                val hintY = with(density) { hint.y.roundToPx() }
                val arrive = tween<IntOffset>(PopoverFadeInMillis, easing = LinearOutSlowInEasing)
                val depart = tween<IntOffset>(PopoverFadeOutMillis, easing = FastOutLinearInEasing)

                (fadeIn(tween(PopoverFadeInMillis, easing = LinearOutSlowInEasing)) +
                    slideInHorizontally(arrive) { -hintX } +
                    slideInVertically(arrive) { -hintY }) togetherWith
                    (fadeOut(tween(PopoverFadeOutMillis, easing = FastOutLinearInEasing)) +
                        slideOutHorizontally(depart) { hintX } +
                        slideOutVertically(depart) { hintY })
            },
            label = "seatPopover"
        ) { seat ->
            if (seat != null) {
                SeatPopover(
                    seat = seat,
                    anchor = { anchorFor(seat) },
                    seatSize = seatSize,
                    onDismiss = onDismissPopover,
                    modifier = Modifier.fillMaxSize()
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
            .padding(bottom = HeaderBottomPadding),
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

    // A plain Box rather than a Material3 Surface. Surface applies its own clip to the seat, on top
    // of the clip below that keeps the ripple inside the rounded corners — a second graphics layer
    // for every seat on screen, which is the heaviest thing this screen does while scrolling.
    Box(
        modifier = modifier
            .size(seatSize)
            .clip(SeatCornerShape)
            .background(color = colors.container, shape = SeatCornerShape)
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
        contentAlignment = Alignment.Center
    ) {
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
