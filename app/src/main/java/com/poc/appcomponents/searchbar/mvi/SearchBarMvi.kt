package com.poc.appcomponents.searchbar.mvi

data class SearchItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String
)

data class SearchBarUiState(
    val query: String = "",
    val allItems: List<SearchItem> = listOf(
        SearchItem("1", "Kotlin Coroutines & Flow", "Asynchronous programming guide", "Development"),
        SearchItem("2", "Jetpack Compose Performance", "Minimizing recompositions & layout phases", "UI"),
        SearchItem("3", "Material 3 Theming", "Dynamic color schemes & typography tokens", "Design"),
        SearchItem("4", "Room Database & Migrations", "Local persistence and type converters", "Database"),
        SearchItem("5", "Hilt Dependency Injection", "Scoped modules and ViewModel injection", "Architecture")
    ),
    val filteredItems: List<SearchItem> = allItems,
    val isFilterEnabled: Boolean = false
)

sealed interface SearchBarUiAction {
    data class UpdateQuery(val newQuery: String) : SearchBarUiAction
    data object ClearQuery : SearchBarUiAction
    data object ToggleFilter : SearchBarUiAction
}
