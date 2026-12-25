package com.poc.appcomponents.flightseat.data

enum class SeatTier(val price: Long, val displayName: String) {
    FREE(0L, "Standard Free Seat"),
    STANDARD(350L, "Standard Seat (₹350)"),
    PREMIUM(750L, "Premium Extra Legroom (₹750)")
}

/** "Free" or "₹350" — one source for the seat map, the popover and the legend. */
val SeatTier.priceLabel: String
    get() = if (price == 0L) "Free" else "₹$price"

enum class SeatPosition {
    WINDOW, AISLE, MIDDLE
}

enum class SeatStatus {
    AVAILABLE, SELECTED, OCCUPIED
}

data class FlightSeat(
    val id: String,
    val rowNumber: Int,
    val columnLetter: Char,
    val tier: SeatTier,
    val position: SeatPosition,
    val hasTv: Boolean,
    val extraLegroom: Boolean,
    val status: SeatStatus = SeatStatus.AVAILABLE
)

data class CabinConfigOption(
    val title: String,
    val aircraft: String,
    val layoutString: String // e.g. "AB CDF EF" or "ABC DEF" or "ABCDE FGHIJ"
)
