package com.poc.appcomponents.alertbanner.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.alertbanner.mvi.AlertBannerUiAction
import com.poc.appcomponents.alertbanner.mvi.AlertBannerUiState
import com.poc.appcomponents.alertbanner.mvi.AlertVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AlertBannerViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AlertBannerUiState())
    val uiState: StateFlow<AlertBannerUiState> = _uiState.asStateFlow()

    fun onAction(action: AlertBannerUiAction) {
        when (action) {
            is AlertBannerUiAction.DismissBanner -> {
                _uiState.update { state ->
                    when (action.variant) {
                        AlertVariant.INFO -> state.copy(showInfoBanner = false)
                        AlertVariant.SUCCESS -> state.copy(showSuccessBanner = false)
                        AlertVariant.WARNING -> state.copy(showWarningBanner = false)
                        AlertVariant.ERROR -> state.copy(showErrorBanner = false)
                    }
                }
            }
            is AlertBannerUiAction.ResetAllBanners -> {
                _uiState.update {
                    it.copy(
                        showInfoBanner = true,
                        showSuccessBanner = true,
                        showWarningBanner = true,
                        showErrorBanner = true
                    )
                }
            }
        }
    }
}
