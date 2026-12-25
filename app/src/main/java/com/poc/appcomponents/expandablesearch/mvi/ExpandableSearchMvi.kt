package com.poc.appcomponents.expandablesearch.mvi

data class SearchResultItem(
    val id: String,
    val title: String,
    val category: String,
    val description: String
)

data class ExpandableSearchUiState(
    val isExpanded: Boolean = false,
    val query: String = "",
    val items: List<SearchResultItem> = listOf(
        SearchResultItem("1", "Advanced Jetpack Compose", "UI", "State hoisting, side effects, and custom layouts."),
        SearchResultItem("2", "Kotlin Coroutines Flow", "Async", "Cold flows, hot state flows, and operator composition."),
        SearchResultItem("3", "Material 3 Design System", "Design", "Color tokens, dynamic theming, and accessibility."),
        SearchResultItem("4", "Room Relational Database", "Database", "Entities, DAOs, type converters, and migrations."),
        SearchResultItem("5", "Hilt Dependency Injection", "Architecture", "ViewModel injection, scoped modules, and entry points.")
    ),
    val filteredItems: List<SearchResultItem> = items
)

sealed interface ExpandableSearchUiAction {
    data class UpdateQuery(val query: String) : ExpandableSearchUiAction
    data object ToggleExpand : ExpandableSearchUiAction
    data object ClearQuery : ExpandableSearchUiAction
}
