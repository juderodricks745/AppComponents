package com.poc.appcomponents.alertbanner.mvi

enum class AlertVariant {
    INFO, SUCCESS, WARNING, ERROR
}

data class AlertBannerUiState(
    val showInfoBanner: Boolean = true,
    val showSuccessBanner: Boolean = true,
    val showWarningBanner: Boolean = true,
    val showErrorBanner: Boolean = true
)

sealed interface AlertBannerUiAction {
    data class DismissBanner(val variant: AlertVariant) : AlertBannerUiAction
    data object ResetAllBanners : AlertBannerUiAction
}
