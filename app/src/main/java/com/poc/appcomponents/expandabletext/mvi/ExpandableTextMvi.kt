package com.poc.appcomponents.expandabletext.mvi

data class ExpandableTextItem(
    val id: String,
    val title: String,
    val content: String,
    val category: String,
    val isExpanded: Boolean = false
)

data class ExpandableTextUiState(
    val items: List<ExpandableTextItem> = emptyList(),
    val collapsedMaxLines: Int = 3,
    val showAnimation: Boolean = true
)

sealed interface ExpandableTextUiAction {
    data class ToggleExpand(val itemId: String) : ExpandableTextUiAction
    data class SetCollapsedMaxLines(val maxLines: Int) : ExpandableTextUiAction
    data object ToggleAnimation : ExpandableTextUiAction
}
