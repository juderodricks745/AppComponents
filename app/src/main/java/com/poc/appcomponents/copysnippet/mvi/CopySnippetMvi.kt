package com.poc.appcomponents.copysnippet.mvi

data class SnippetItem(
    val id: String,
    val title: String,
    val language: String,
    val code: String,
    val isCopied: Boolean = false
)

data class CopySnippetUiState(
    val snippets: List<SnippetItem> = listOf(
        SnippetItem(
            "1",
            "API Authorization Header",
            "HTTP",
            "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        ),
        SnippetItem(
            "2",
            "Room Database Dependency",
            "Gradle",
            "implementation(\"androidx.room:room-runtime:2.6.1\")\nkapt(\"androidx.room:room-compiler:2.6.1\")"
        ),
        SnippetItem(
            "3",
            "Coroutines StateFlow Collector",
            "Kotlin",
            "val uiState by viewModel.uiState.collectAsStateWithLifecycle()"
        ),
        SnippetItem(
            "4",
            "Git Submodule Command",
            "Bash",
            "git submodule add https://github.com/example/repo.git libs/module"
        )
    )
)

sealed interface CopySnippetUiAction {
    data class CopyToClipboard(val id: String) : CopySnippetUiAction
    data class ResetCopiedState(val id: String) : CopySnippetUiAction
}
