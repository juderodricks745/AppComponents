package com.poc.appcomponents.search.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Production-grade, reusable SearchUnavailableView inspired by SwiftUI's ContentUnavailableView.search.
 * Built strictly on top of ContentUnavailableView without duplicating layout or styling logic.
 *
 * @param query The active search query text.
 * @param modifier Composable modifier.
 * @param icon Optional custom icon slot (defaults to SearchOff icon).
 * @param title Optional custom title slot (defaults to "No Results Found").
 * @param description Optional custom description slot (defaults to query-interpolated message).
 * @param actions Optional custom action buttons slot.
 */
@Composable
fun SearchUnavailableView(
    query: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "No search results found",
            modifier = Modifier.size(48.dp)
        )
    },
    title: (@Composable () -> Unit)? = {
        Text(
            text = "No Results Found",
            fontWeight = FontWeight.Bold
        )
    },
    description: (@Composable () -> Unit)? = {
        Text(
            text = if (query.isBlank()) {
                "No results available. Please try a different search term."
            } else {
                "No results found for \"$query\". Try another keyword."
            }
        )
    },
    actions: (@Composable ColumnScope.() -> Unit)? = null
) {
    ContentUnavailableView(
        title = title ?: { Text("No Results Found", fontWeight = FontWeight.Bold) },
        modifier = modifier,
        icon = icon,
        description = description,
        actions = actions
    )
}
