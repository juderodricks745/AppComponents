package com.poc.appcomponents.flightseat.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.flightseat.data.CabinConfigOption
import com.poc.appcomponents.flightseat.data.FlightSeat
import com.poc.appcomponents.flightseat.data.SeatPosition
import com.poc.appcomponents.flightseat.data.SeatStatus
import com.poc.appcomponents.flightseat.data.SeatTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
    val selectedSeat: FlightSeat? = null,
    val showSeatDialog: Boolean = false,
    val totalPassengers: Int = 1
)

class FlightSeatViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FlightSeatUiState())
    val uiState: StateFlow<FlightSeatUiState> = _uiState.asStateFlow()

    init {
        generateSeatsForConfig(_uiState.value.selectedConfig)
    }

    fun selectConfig(config: CabinConfigOption) {
        _uiState.update { it.copy(selectedConfig = config, selectedSeat = null) }
        generateSeatsForConfig(config)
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

    fun onSeatClicked(seat: FlightSeat) {
        if (seat.status == SeatStatus.OCCUPIED) return
        _uiState.update { it.copy(selectedSeat = seat, showSeatDialog = true) }
    }

    fun dismissSeatDialog() {
        _uiState.update { it.copy(showSeatDialog = false) }
    }

    fun confirmSeatSelection(seat: FlightSeat) {
        _uiState.update { state ->
            val updatedRows = state.rows.map { row ->
                row.map { s ->
                    when {
                        s.id == seat.id -> s.copy(status = SeatStatus.SELECTED)
                        s.status == SeatStatus.SELECTED && s.rowNumber == seat.rowNumber -> s.copy(status = SeatStatus.AVAILABLE)
                        else -> s
                    }
                }
            }
            state.copy(rows = updatedRows, showSeatDialog = false, selectedSeat = seat)
        }
    }
}
