package com.poc.appcomponents.flightseat

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Density
import com.poc.appcomponents.flightseat.ui.PopoverArrowDirection
import com.poc.appcomponents.flightseat.ui.PopoverArrowHalfWidth
import com.poc.appcomponents.flightseat.ui.PopoverArrowThickness
import com.poc.appcomponents.flightseat.ui.PopoverPlacement
import com.poc.appcomponents.flightseat.ui.arrowTip
import com.poc.appcomponents.flightseat.ui.placePopover
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * The arrow is the whole point of the popover: it has to touch the seat the user tapped, whichever
 * side of that seat the card ends up on.
 *
 * Density is 1f here, so one dp and one px are the same number.
 */
class SeatPopoverPlacementTest {

    private val density = Density(density = 1f, fontScale = 1f)
    private val arrowThickness = with(density) { PopoverArrowThickness.roundToPx() }
    private val arrowHalfWidth = with(density) { PopoverArrowHalfWidth.roundToPx() }

    @Test
    fun `card sits below the seat and the arrow points up at it`() {
        val seatCentre = Offset(200f, 300f)

        val placement = place(
            seatCentre = seatCentre,
            seatHalf = 16f,
            cardWidth = 320,
            cardHeight = 200,
            containerWidth = 400,
            containerHeight = 800
        )

        assertEquals(PopoverArrowDirection.Up, placement.direction)
        // The tip lands on the seat's bottom edge, the card hangs off it.
        assertOffset(Offset(seatCentre.x, 316f), placement.tip())
        assertEquals(325, placement.cardY)
        assertEquals(40, placement.cardX) // centred on the seat
    }

    @Test
    fun `card moves above the seat near the bottom of the map and the arrow points down at it`() {
        val seatCentre = Offset(200f, 760f)

        val placement = place(
            seatCentre = seatCentre,
            seatHalf = 16f,
            cardWidth = 320,
            cardHeight = 200,
            containerWidth = 400,
            containerHeight = 800
        )

        assertEquals(PopoverArrowDirection.Down, placement.direction)
        assertOffset(Offset(seatCentre.x, 744f), placement.tip()) // the seat's top edge
        assertEquals(535, placement.cardY) // 744 - arrow - card height
    }

    @Test
    fun `card moves beside the seat when the map is too short for it above or below`() {
        val seatCentre = Offset(200f, 50f)

        val placement = place(
            seatCentre = seatCentre,
            seatHalf = 16f,
            cardWidth = 150,
            cardHeight = 60,
            containerWidth = 400,
            containerHeight = 100
        )

        assertEquals(PopoverArrowDirection.Left, placement.direction)
        assertOffset(Offset(216f, seatCentre.y), placement.tip()) // the seat's right edge
        assertEquals(225, placement.cardX)
    }

    @Test
    fun `card moves to the other side of the seat when there is no room on the right either`() {
        val seatCentre = Offset(350f, 50f)

        val placement = place(
            seatCentre = seatCentre,
            seatHalf = 16f,
            cardWidth = 150,
            cardHeight = 60,
            containerWidth = 400,
            containerHeight = 100
        )

        assertEquals(PopoverArrowDirection.Right, placement.direction)
        assertOffset(Offset(334f, seatCentre.y), placement.tip()) // the seat's left edge
        assertEquals(175, placement.cardX)
    }

    @Test
    fun `arrow stays on the seat for a seat in the first column`() {
        // A card this wide cannot be centred on the leftmost seat, so it is pushed to the map edge
        // and the arrow slides along it instead.
        val seatCentre = Offset(20f, 300f)

        val placement = place(
            seatCentre = seatCentre,
            seatHalf = 12f,
            cardWidth = 320,
            cardHeight = 200,
            containerWidth = 360,
            containerHeight = 800
        )

        assertEquals(PopoverArrowDirection.Up, placement.direction)
        assertEquals(8, placement.cardX) // pinned to the map edge
        val tip = placement.tip()
        // Still pointing at that seat rather than at a neighbouring column.
        assertTrue("tip $tip missed the seat", abs(tip.x - seatCentre.x) <= 2 * arrowHalfWidth)
        // And still attached to the card rather than hanging off its rounded corner.
        assertTrue("arrow $tip left the card", tip.x >= placement.cardX)
        assertTrue("arrow $tip left the card", tip.x <= placement.cardX + 320)
    }

    @Test
    fun `card and arrow stay inside the map for every seat position`() {
        val containers = listOf(200 to 140, 320 to 300, 360 to 640, 400 to 800)
        val fractions = listOf(0.1f, 0.35f, 0.6f, 0.9f)

        containers.forEach { (containerWidth, containerHeight) ->
            // The measure pass caps the card at the map width, and a card taller than the map
            // cannot fit in it at all — neither is what this test is about.
            val cardWidth = minOf(320, containerWidth - 16)
            listOf(60, 200).map { minOf(it, containerHeight - 16) }.forEach { cardHeight ->
                fractions.forEach { fractionX ->
                    fractions.forEach { fractionY ->
                        val seatCentre = Offset(containerWidth * fractionX, containerHeight * fractionY)
                        val placement = place(
                            seatCentre = seatCentre,
                            seatHalf = 12f,
                            cardWidth = cardWidth,
                            cardHeight = cardHeight,
                            containerWidth = containerWidth,
                            containerHeight = containerHeight
                        )
                        val where = "seat $seatCentre in ${containerWidth}x$containerHeight " +
                            "with a ${cardWidth}x$cardHeight card"

                        assertTrue("card left the map: $where", placement.cardX >= 0)
                        assertTrue("card left the map: $where", placement.cardY >= 0)
                        assertTrue(
                            "card left the map: $where",
                            placement.cardX + cardWidth <= containerWidth
                        )
                        assertTrue(
                            "card left the map: $where",
                            placement.cardY + cardHeight <= containerHeight
                        )

                        val tip = placement.tip()
                        assertTrue("arrow tip left the map: $where", tip.x >= 0f)
                        assertTrue("arrow tip left the map: $where", tip.y >= 0f)
                        assertTrue("arrow tip left the map: $where", tip.x <= containerWidth)
                        assertTrue("arrow tip left the map: $where", tip.y <= containerHeight)
                    }
                }
            }
        }
    }

    private fun place(
        seatCentre: Offset,
        seatHalf: Float,
        cardWidth: Int,
        cardHeight: Int,
        containerWidth: Int,
        containerHeight: Int
    ): PopoverPlacement = with(density) {
        placePopover(
            anchorX = seatCentre.x,
            anchorY = seatCentre.y,
            seatHalf = seatHalf,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            containerWidth = containerWidth,
            containerHeight = containerHeight
        )
    }

    /** The point of the triangle — the one spot that has to land on the seat. */
    private fun PopoverPlacement.tip(): Offset = arrowTip(arrowThickness, arrowHalfWidth)

    private fun assertOffset(expected: Offset, actual: Offset) {
        assertEquals("x", expected.x, actual.x, 0.01f)
        assertEquals("y", expected.y, actual.y, 0.01f)
    }
}
