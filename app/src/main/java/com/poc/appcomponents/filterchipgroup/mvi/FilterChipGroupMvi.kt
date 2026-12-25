package com.poc.appcomponents.filterchipgroup.mvi

data class ChipItem(
    val id: String,
    val label: String,
    val count: Int? = null,
    val isSelected: Boolean = false,
    val iconName: String? = null
)

data class FilterChipGroupUiState(
    val singleSelectChips: List<ChipItem> = listOf(
        ChipItem("all", "All Items", 124),
        ChipItem("tech", "Technology", 45),
        ChipItem("finance", "Finance", 28),
        ChipItem("travel", "Travel & Hotels", 31),
        ChipItem("lifestyle", "Lifestyle", 20)
    ),
    val multiSelectChips: List<ChipItem> = listOf(
        ChipItem("rating", "Rating 4.0+", null, true),
        ChipItem("free_shipping", "Free Shipping", null, false),
        ChipItem("discount", "20% Off or More", null, true),
        ChipItem("express", "Express Delivery", null, false),
        ChipItem("insured", "Fully Insured", null, false)
    ),
    val selectedSingleId: String = "all",
    val isMultiSelectMode: Boolean = true
)

sealed interface FilterChipGroupUiAction {
    data class ToggleSingleChip(val id: String) : FilterChipGroupUiAction
    data class ToggleMultiChip(val id: String) : FilterChipGroupUiAction
    data object ResetFilters : FilterChipGroupUiAction
}
