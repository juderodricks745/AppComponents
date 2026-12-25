package com.poc.appcomponents.statusbadge.mvi

enum class StatusVariant {
    SUCCESS, WARNING, ERROR, INFO, NEUTRAL
}

data class StatusItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val statusText: String,
    val variant: StatusVariant
)

data class StatusBadgeUiState(
    val isPulsingEnabled: Boolean = true,
    val items: List<StatusItem> = listOf(
        StatusItem("1", "Server Cluster Alpha", "US-East Region (Primary)", "Operational", StatusVariant.SUCCESS),
        StatusItem("2", "Payment Gateway API", "Stripe Connect v3", "Degraded Performance", StatusVariant.WARNING),
        StatusItem("3", "Database Replicas", "Cluster Sync Latency > 500ms", "Critical Outage", StatusVariant.ERROR),
        StatusItem("4", "CDN Edge Nodes", "Global Caching Active", "Syncing", StatusVariant.INFO),
        StatusItem("5", "Legacy Auth Service", "Scheduled Sunset Q4", "Archived", StatusVariant.NEUTRAL)
    )
)

sealed interface StatusBadgeUiAction {
    data object TogglePulsing : StatusBadgeUiAction
    data class UpdateStatusVariant(val id: String, val newVariant: StatusVariant) : StatusBadgeUiAction
}
