package com.poc.appcomponents.flightseat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.flightseat.data.CabinConfigOption
import com.poc.appcomponents.flightseat.data.FlightSeat
import com.poc.appcomponents.flightseat.data.SeatPosition
import com.poc.appcomponents.flightseat.data.SeatStatus
import com.poc.appcomponents.flightseat.data.SeatTier
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class FlightSeatUiState(
    val selectedConfig: CabinConfigOption = CabinConfigOption("Boeing 777 (3-4-3)", "Boeing 777", "ABC DEFG HIJ"),
    val availableConfigs: List<CabinConfigOption> = listOf(
        CabinConfigOption("Airbus A320 (3-3)", "Airbus A320", "ABC DEF"),
        CabinConfigOption("Boeing 777 (3-4-3)", "Boeing 777", "ABC DEFG HIJ"),
        CabinConfigOption("Airbus A350 (2-4-2)", "Airbus A350", "AB CDEF GH"),
        CabinConfigOption("Widebody (5-5)", "Boeing 747", "ABCDE FGHIJ"),
        CabinConfigOption("Regional Jet (2-2)", "Embraer E175", "AB CD")
    ),
    val rows: List<List<FlightSeat>> = emptyList(),
    val selectedSeats: List<FlightSeat> = emptyList(),
    val activeSeatForPopover: FlightSeat? = null,
    val showSeatPopover: Boolean = false,
    val totalPassengers: Int = 1,
    val availablePassengerCounts: List<Int> = listOf(1, 2, 3, 4, 5, 6)
)

sealed interface FlightSeatUiEffect {
    data class ShowSnackbar(val message: String) : FlightSeatUiEffect
}

class FlightSeatViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FlightSeatUiState())
    val uiState: StateFlow<FlightSeatUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<FlightSeatUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<FlightSeatUiEffect> = _uiEffect.receiveAsFlow()

    init {
        generateSeatsForConfig(_uiState.value.selectedConfig)
    }

    fun selectConfig(config: CabinConfigOption) {
        // The seats are regenerated, so closing the popover here keeps it from pointing at a seat
        // that no longer exists.
        _uiState.update {
            it.copy(
                selectedConfig = config,
                selectedSeats = emptyList(),
                showSeatPopover = false,
                activeSeatForPopover = null
            )
        }
        generateSeatsForConfig(config)
    }

    fun setTotalPassengers(count: Int) {
        _uiState.update { state ->
            val trimmedSeats = state.selectedSeats.take(count)
            val unselectedIds = state.selectedSeats.drop(count).map { it.id }
            val updatedRows = state.rows.map { row ->
                row.map { seat ->
                    if (seat.id in unselectedIds) seat.copy(status = SeatStatus.AVAILABLE) else seat
                }
            }
            state.copy(
                totalPassengers = count,
                selectedSeats = trimmedSeats,
                rows = updatedRows
            )
        }
    }

    private fun generateSeatsForConfig(config: CabinConfigOption) {
        val random = Random(123)
        val rowCount = 20
        val allBlocks = config.layoutString.split(" ")

        val generatedRows = (1..rowCount).map { rowNum ->
            var colIndex = 0
            val rowSeats = mutableListOf<FlightSeat>()

            allBlocks.forEach { block ->
                block.forEach { char ->
                    val isOccupied = random.nextInt(100) < 25
                    val tier = when {
                        rowNum in 1..3 -> SeatTier.PREMIUM
                        rowNum in 4..8 -> SeatTier.STANDARD
                        else -> if (random.nextInt(100) > 60) SeatTier.STANDARD else SeatTier.FREE
                    }

                    val position = when {
                        colIndex == 0 || colIndex == config.layoutString.replace(" ", "").length - 1 -> SeatPosition.WINDOW
                        char == allBlocks.first().last() || char == allBlocks.last().first() || (allBlocks.size > 2 && (block == allBlocks[1] && (char == block.first() || char == block.last()))) -> SeatPosition.AISLE
                        else -> SeatPosition.MIDDLE
                    }

                    val hasTv = rowNum % 2 == 0 || tier != SeatTier.FREE
                    val extraLegroom = rowNum == 1 || rowNum == 10

                    rowSeats.add(
                        FlightSeat(
                            id = "$rowNum-$char",
                            rowNumber = rowNum,
                            columnLetter = char,
                            tier = tier,
                            position = position,
                            hasTv = hasTv,
                            extraLegroom = extraLegroom,
                            status = if (isOccupied) SeatStatus.OCCUPIED else SeatStatus.AVAILABLE
                        )
                    )
                    colIndex++
                }
            }
            rowSeats
        }

        _uiState.update { it.copy(rows = generatedRows) }
    }

    /**
     * Tapping a seat is the selection — there is no confirm step.
     *
     * Tapping an available seat selects it and puts the popover on it, taking it off whichever seat
     * held it before; tapping a selected seat unselects it, and the popover goes with it. With the
     * passenger count already full, a tap that lands anywhere but a selected seat closes the
     * popover and changes nothing else: the tap that dismisses the popover must not also nag.
     */
    fun onSeatClicked(seat: FlightSeat) {
        if (seat.status == SeatStatus.OCCUPIED) return

        val state = _uiState.value
        val isAlreadySelected = state.selectedSeats.any { it.id == seat.id }

        if (!isAlreadySelected && state.selectedSeats.size >= state.totalPassengers) {
            if (state.showSeatPopover) {
                _uiState.update { it.copy(showSeatPopover = false, activeSeatForPopover = null) }
            } else {
                // Nothing was open to put away, so the tap really was a try at one seat too many.
                val passengerLabel = "passenger${if (state.totalPassengers > 1) "s" else ""}"
                viewModelScope.launch {
                    _uiEffect.send(
                        FlightSeatUiEffect.ShowSnackbar(
                            "Cannot select more than ${state.totalPassengers} $passengerLabel"
                        )
                    )
                }
            }
            return
        }

        _uiState.update { currentState ->
            val newSelectedSeats = if (isAlreadySelected) {
                currentState.selectedSeats.filter { it.id != seat.id }
            } else {
                currentState.selectedSeats + seat
            }

            val selectedIds = newSelectedSeats.map { it.id }
            val updatedRows = currentState.rows.map { row ->
                row.map { s ->
                    when {
                        s.id in selectedIds -> s.copy(status = SeatStatus.SELECTED)
                        s.status == SeatStatus.SELECTED -> s.copy(status = SeatStatus.AVAILABLE)
                        else -> s
                    }
                }
            }
            currentState.copy(
                rows = updatedRows,
                selectedSeats = newSelectedSeats,
                // The popover follows the tap: it lands on this seat, and unselecting takes it away.
                showSeatPopover = !isAlreadySelected,
                activeSeatForPopover = if (isAlreadySelected) null else seat
            )
        }
    }

    /** Closes the seat popover without touching the selection. */
    fun dismissSeatPopover() {
        _uiState.update { it.copy(showSeatPopover = false, activeSeatForPopover = null) }
    }
}
