package com.poc.appcomponents.flightseat.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.poc.appcomponents.flightseat.data.FlightSeat
import com.poc.appcomponents.flightseat.data.priceLabel
import kotlin.math.roundToInt

// The popover's geometry is `internal` rather than private so the placement arithmetic can be
// unit tested without an emulator — it is the part that decides whether the arrow lands on the
// seat the user tapped.

/** Widest the card grows; on a narrower map it shrinks to fit instead. */
internal val PopoverMaxWidth = 320.dp

/** Space kept between the card and the edge of the map. */
internal val PopoverEdgeMargin = 8.dp

/** How far the arrow sticks out of the card — the gap it bridges back to the seat. */
internal val PopoverArrowThickness = 9.dp

/** Half the arrow's base width. */
internal val PopoverArrowHalfWidth = 11.dp

/** Keeps the arrow clear of the card's rounded corners. */
internal val PopoverArrowCornerInset = 14.dp

/** How small the popover starts out before growing into place, and how long that takes. */
private const val PopoverArrivalScale = 0.9f
private const val PopoverArrivalMillis = 170

/** Which way the arrow points — that is, which side of the seat the card sits on. */
internal enum class PopoverArrowDirection { Up, Down, Left, Right }

/** Where the card and its arrow go, in pixels, inside the popover's container. */
internal data class PopoverPlacement(
    val direction: PopoverArrowDirection,
    val cardX: Int,
    val cardY: Int,
    val arrowX: Int,
    val arrowY: Int
)

/**
 * The point of the triangle — the one spot that lands on the seat. The popover grows out of this
 * point too, which is what keeps the card and its arrow joined while it scales up.
 */
internal fun PopoverPlacement.arrowTip(arrowThickness: Int, arrowHalfWidth: Int): Offset =
    when (direction) {
        PopoverArrowDirection.Up ->
            Offset((arrowX + arrowHalfWidth).toFloat(), arrowY.toFloat())
        PopoverArrowDirection.Down ->
            Offset((arrowX + arrowHalfWidth).toFloat(), (arrowY + arrowThickness).toFloat())
        PopoverArrowDirection.Left ->
            Offset(arrowX.toFloat(), (arrowY + arrowHalfWidth).toFloat())
        PopoverArrowDirection.Right ->
            Offset((arrowX + arrowThickness).toFloat(), (arrowY + arrowHalfWidth).toFloat())
    }

/**
 * Grows a placed node out of [pivot], which is given in the popover's coordinate space. Called on
 * both the card and the arrow with the same pivot, so the pair scales as one shape.
 */
private fun GraphicsLayerScope.growOutOf(pivot: Offset, left: Int, top: Int, growth: Float) {
    // Fully grown is the resting state: leave the node on the plain path, with no layer at all.
    if (growth >= 1f) return
    scaleX = growth
    scaleY = growth
    transformOrigin = TransformOrigin(
        pivotFractionX = if (size.width > 0f) (pivot.x - left) / size.width else 0.5f,
        pivotFractionY = if (size.height > 0f) (pivot.y - top) / size.height else 0.5f
    )
}

/** Card colour of the popover. The arrow is drawn in it too, so the two read as one shape. */
@Composable
fun seatPopoverContainerColor(): Color = MaterialTheme.colorScheme.surfaceVariant

/**
 * The tapped seat's details, drawn beside [anchor] with an arrow that touches the seat itself, so
 * there is no doubt which seat was tapped.
 *
 * The popover carries no buttons: tapping a seat is what selects it. Tapping the popover dismisses
 * it, which also keeps those taps away from the seats behind it. Give this a container covering
 * the whole map: the card is measured, then the card and the arrow are placed in the same layout
 * pass, so nothing is drawn in the wrong spot first.
 *
 * A popover arriving on a seat grows out of the point where its arrow meets that seat, so a card
 * that has moved onto a new seat grows into its new place rather than blinking there.
 *
 * @param anchor where the tapped seat is right now. Read during layout rather than during
 *   composition, so a scroll that moves the seat re-measures the popover instead of recomposing
 *   the whole map underneath it.
 * @param seatSize edge length of the tapped seat; the arrow starts at the seat's edge.
 */
@Composable
fun SeatPopover(
    seat: FlightSeat,
    anchor: () -> DpOffset,
    seatSize: Dp,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val arrowColor = seatPopoverContainerColor()
    // A card arriving on a seat — the first one, or one that moved there from another seat — grows
    // into place instead of appearing at full size. The caller hands each seat a fresh instance, so
    // this runs once per seat rather than once per recomposition.
    val arrival = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        arrival.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = PopoverArrivalMillis, easing = LinearOutSlowInEasing)
        )
    }

    SubcomposeLayout(modifier = modifier) { constraints ->
        val margin = PopoverEdgeMargin.roundToPx()
        val containerWidth = constraints.maxWidth
        val containerHeight = constraints.maxHeight
        val maxCardWidth =
            minOf(PopoverMaxWidth.roundToPx(), containerWidth - margin * 2).coerceAtLeast(0)

        val card = subcompose("card") {
            // Tapping the card dismisses it and — more to the point — keeps the tap off the seats
            // behind it, which the map below would otherwise take as a seat selection.
            val dismissOnTap = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = "Dismiss",
                onClick = onDismiss
            )
            SeatPopoverCard(seat = seat, modifier = dismissOnTap)
        }.first()
            .measure(Constraints(maxWidth = maxCardWidth))

        // Read here, in the layout pass: the only thing a scroll has to invalidate is this popover.
        val anchorPosition = anchor()
        val placement = placePopover(
            anchorX = anchorPosition.x.toPx(),
            anchorY = anchorPosition.y.toPx(),
            seatHalf = seatSize.toPx() / 2f,
            cardWidth = card.width,
            cardHeight = card.height,
            containerWidth = containerWidth,
            containerHeight = containerHeight
        )

        val arrowThickness = PopoverArrowThickness.roundToPx()
        val arrowHalfWidth = PopoverArrowHalfWidth.roundToPx()
        val arrow = subcompose("arrow") { PopoverArrow(placement.direction, arrowColor) }
            .first()
            .measure(
                when (placement.direction) {
                    PopoverArrowDirection.Up, PopoverArrowDirection.Down ->
                        Constraints.fixed(arrowHalfWidth * 2, arrowThickness)
                    PopoverArrowDirection.Left, PopoverArrowDirection.Right ->
                        Constraints.fixed(arrowThickness, arrowHalfWidth * 2)
                }
            )

        layout(containerWidth, containerHeight) {
            // Read here rather than in composition: the growth is a placement-time figure, so the
            // animation never recomposes the card, only re-places it.
            val growth = PopoverArrivalScale + (1f - PopoverArrivalScale) * arrival.value
            val tip = placement.arrowTip(arrowThickness, arrowHalfWidth)
            card.placeWithLayer(placement.cardX, placement.cardY) {
                growOutOf(tip, placement.cardX, placement.cardY, growth)
            }
            arrow.placeWithLayer(placement.arrowX, placement.arrowY) {
                growOutOf(tip, placement.arrowX, placement.arrowY, growth)
            }
        }
    }
}

/**
 * Places the card on the first side of the seat with room for it — under the seat, over it, then
 * beside it — and slides the arrow along the card's edge so its tip stays on the seat. When the
 * map is smaller than the card on every side, the roomiest side wins and the clamps below keep the
 * card inside the map.
 */
internal fun Density.placePopover(
    anchorX: Float,
    anchorY: Float,
    seatHalf: Float,
    cardWidth: Int,
    cardHeight: Int,
    containerWidth: Int,
    containerHeight: Int
): PopoverPlacement {
    val margin = PopoverEdgeMargin.roundToPx()
    val arrowThickness = PopoverArrowThickness.roundToPx()
    val arrowHalfWidth = PopoverArrowHalfWidth.roundToPx()
    val arrowWidth = arrowHalfWidth * 2
    val cornerInset = PopoverArrowCornerInset.roundToPx()

    val centreX = anchorX.roundToInt()
    val centreY = anchorY.roundToInt()
    val seatLeft = (anchorX - seatHalf).roundToInt()
    val seatTop = (anchorY - seatHalf).roundToInt()
    val seatRight = (anchorX + seatHalf).roundToInt()
    val seatBottom = (anchorY + seatHalf).roundToInt()

    // Room for the card itself, each side keeping the arrow its bridge back to the seat.
    val roomBelow = containerHeight - seatBottom - arrowThickness - margin
    val roomAbove = seatTop - arrowThickness - margin
    val roomRight = containerWidth - seatRight - arrowThickness - margin
    val roomLeft = seatLeft - arrowThickness - margin

    val direction = when {
        roomBelow >= cardHeight -> PopoverArrowDirection.Up
        roomAbove >= cardHeight -> PopoverArrowDirection.Down
        roomRight >= cardWidth -> PopoverArrowDirection.Left
        roomLeft >= cardWidth -> PopoverArrowDirection.Right
        roomBelow >= roomAbove && roomBelow >= roomRight && roomBelow >= roomLeft ->
            PopoverArrowDirection.Up
        roomAbove >= roomRight && roomAbove >= roomLeft -> PopoverArrowDirection.Down
        roomRight >= roomLeft -> PopoverArrowDirection.Left
        else -> PopoverArrowDirection.Right
    }

    // Each clamp keeps the card inside the map and slides the arrow along the card's edge. The
    // arrow is then clamped into the map as well: a card pinned to the map edge — which is what a
    // map barely bigger than the card produces — would otherwise leave the arrow hanging off it.
    return when (direction) {
        PopoverArrowDirection.Up, PopoverArrowDirection.Down -> {
            val cardX = (centreX - cardWidth / 2).clampTo(margin, containerWidth - cardWidth - margin)
            val cardY = (
                if (direction == PopoverArrowDirection.Up) seatBottom + arrowThickness
                else seatTop - arrowThickness - cardHeight
                ).clampTo(margin, containerHeight - cardHeight - margin)
            PopoverPlacement(
                direction = direction,
                cardX = cardX,
                cardY = cardY,
                arrowX = (centreX - arrowHalfWidth)
                    .clampTo(cardX + cornerInset, cardX + cardWidth - cornerInset - arrowWidth),
                arrowY = (
                    if (direction == PopoverArrowDirection.Up) cardY - arrowThickness
                    else cardY + cardHeight
                    ).clampTo(0, containerHeight - arrowThickness)
            )
        }

        PopoverArrowDirection.Left, PopoverArrowDirection.Right -> {
            val cardY = (centreY - cardHeight / 2).clampTo(margin, containerHeight - cardHeight - margin)
            val cardX = (
                if (direction == PopoverArrowDirection.Left) seatRight + arrowThickness
                else seatLeft - arrowThickness - cardWidth
                ).clampTo(margin, containerWidth - cardWidth - margin)
            PopoverPlacement(
                direction = direction,
                cardX = cardX,
                cardY = cardY,
                arrowX = (
                    if (direction == PopoverArrowDirection.Left) cardX - arrowThickness
                    else cardX + cardWidth
                    ).clampTo(0, containerWidth - arrowThickness),
                arrowY = (centreY - arrowHalfWidth)
                    .clampTo(cardY + cornerInset, cardY + cardHeight - cornerInset - arrowWidth)
            )
        }
    }
}

/** `coerceIn` that tolerates an inverted range, which a card narrower than the arrow produces. */
private fun Int.clampTo(min: Int, max: Int): Int = coerceIn(min, max.coerceAtLeast(min))

@Composable
private fun PopoverArrow(direction: PopoverArrowDirection, color: Color) {
    // Measured at exactly the size it is placed at, so the triangle can fill its bounds.
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val path = Path().apply {
            when (direction) {
                PopoverArrowDirection.Up -> {
                    moveTo(width / 2f, 0f)
                    lineTo(width, height)
                    lineTo(0f, height)
                }
                PopoverArrowDirection.Down -> {
                    moveTo(0f, 0f)
                    lineTo(width, 0f)
                    lineTo(width / 2f, height)
                }
                PopoverArrowDirection.Left -> {
                    moveTo(width, 0f)
                    lineTo(width, height)
                    lineTo(0f, height / 2f)
                }
                PopoverArrowDirection.Right -> {
                    moveTo(0f, 0f)
                    lineTo(0f, height)
                    lineTo(width, height / 2f)
                }
            }
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun SeatPopoverCard(seat: FlightSeat, modifier: Modifier = Modifier) {
    val palette = seatPalette()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = seatPopoverContainerColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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

            SeatFactsLine(seat = seat)
        }
    }
}

/**
 * The seat's facts on one wrapping line, pipe separated rather than in label/value rows, e.g.
 * `Standard Seat (₹350)  |  Window Seat  |  Personal HD Screen  |  Extra Legroom (+6")`.
 */
@Composable
private fun SeatFactsLine(seat: FlightSeat) {
    val separatorColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val text = remember(seat, separatorColor) {
        buildAnnotatedString {
            seat.facts.forEachIndexed { index, fact ->
                if (index > 0) {
                    // Dimmed, so the pipes read as separators instead of as part of the facts.
                    withStyle(SpanStyle(color = separatorColor)) { append("  |  ") }
                }
                append(fact)
            }
        }
    }

    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface
    )
}

private val FlightSeat.facts: List<String>
    get() = listOf(
        tier.displayName,
        "${position.name.lowercase().replaceFirstChar { it.uppercase() }} Seat",
        if (hasTv) "Personal HD Screen" else "Overhead Display",
        if (extraLegroom) "Extra Legroom (+6\")" else "Standard Pitch"
    )
