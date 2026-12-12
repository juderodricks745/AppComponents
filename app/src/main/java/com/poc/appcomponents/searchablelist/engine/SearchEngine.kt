package com.poc.appcomponents.searchablelist.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Entry holding precomputed normalized text for fast indexing.
 */
data class SearchIndexEntry<T>(
    val item: T,
    val normalizedText: String
)

/**
 * Generic search engine providing precomputed indexing, case-insensitive substring
 * & token matching, and incremental filtering for high performance up to 15,000+ items.
 */
class SearchEngine<T>(
    private val extractSearchableText: (T) -> String
) {
    private var indexEntries: List<SearchIndexEntry<T>> = emptyList()
    private var lastQuery: String = ""
    private var lastFilteredEntries: List<SearchIndexEntry<T>> = emptyList()

    /**
     * Rebuilds the search index. Only called when source data changes.
     */
    suspend fun setData(data: List<T>) = withContext(Dispatchers.Default) {
        indexEntries = data.map { item ->
            coroutineContext.ensureActive()
            SearchIndexEntry(
                item = item,
                normalizedText = normalizeText(extractSearchableText(item))
            )
        }
        lastQuery = ""
        lastFilteredEntries = indexEntries
    }

    /**
     * Filters the dataset using incremental matching and multi-keyword token matching.
     */
    suspend fun filter(query: String): List<T> = withContext(Dispatchers.Default) {
        val normalizedQuery = normalizeText(query)
        coroutineContext.ensureActive()

        if (normalizedQuery.isEmpty()) {
            lastQuery = ""
            lastFilteredEntries = indexEntries
            return@withContext indexEntries.map { it.item }
        }

        // Incremental filtering optimization: if new query extends previous query,
        // search within the already filtered subset instead of full dataset
        val candidateEntries = if (lastQuery.isNotEmpty() && normalizedQuery.startsWith(lastQuery)) {
            lastFilteredEntries
        } else {
            indexEntries
        }

        val queryTokens = normalizedQuery.split(" ").filter { it.isNotBlank() }

        val filtered = candidateEntries.filter { entry ->
            coroutineContext.ensureActive()
            // Match all tokens in the query against normalized text
            queryTokens.all { token -> entry.normalizedText.contains(token) }
        }

        lastQuery = normalizedQuery
        lastFilteredEntries = filtered
        return@withContext filtered.map { it.item }
    }

    private fun normalizeText(text: String): String {
        return text.lowercase(Locale.getDefault())
            .replace("\\s+".toRegex(), " ")
            .trim()
    }
}
