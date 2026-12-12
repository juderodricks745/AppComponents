package com.poc.appcomponents.motionlayout.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.motionlayout.mvi.MotionLayoutUiAction
import com.poc.appcomponents.motionlayout.mvi.MotionLayoutUiEffect
import com.poc.appcomponents.motionlayout.mvi.MotionLayoutUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel managing active state and actions for the MotionLayout showcase catalog and detail views.
 */
class MotionLayoutViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MotionLayoutUiState())
    val uiState: StateFlow<MotionLayoutUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<MotionLayoutUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<MotionLayoutUiEffect> = _uiEffect.receiveAsFlow()

    private var animJob: Job? = null

    fun onAction(action: MotionLayoutUiAction) {
        when (action) {
            is MotionLayoutUiAction.OnSelectExample -> {
                animJob?.cancel()
                _uiState.update {
                    it.copy(
                        selectedExampleId = action.exampleId,
                        animationProgress = 0f,
                        isPlaying = false,
                        isAutoPlaying = false
                    )
                }
            }

            is MotionLayoutUiAction.OnUpdateProgress -> {
                animJob?.cancel()
                _uiState.update {
                    it.copy(
                        animationProgress = action.progress.coerceIn(0f, 1f),
                        isPlaying = false,
                        isAutoPlaying = false
                    )
                }
            }

            is MotionLayoutUiAction.OnStartAnimation -> {
                val current = _uiState.value.animationProgress
                val start = if (current >= 1f) 0f else current
                _uiState.update { it.copy(animationProgress = start) }
                animateTo(1f)
            }

            is MotionLayoutUiAction.OnResetAnimation -> {
                animateTo(0f)
            }

            is MotionLayoutUiAction.OnToggleAutoPlay -> {
                animJob?.cancel()
                _uiState.update {
                    it.copy(
                        isAutoPlaying = !it.isAutoPlaying,
                        isPlaying = false
                    )
                }
            }

            is MotionLayoutUiAction.OnSpeedChanged -> {
                _uiState.update { it.copy(autoPlaySpeedMs = action.speedMs) }
            }

            is MotionLayoutUiAction.OnCardClicked -> {
                handleCardClick(action.exampleTitle)
            }
        }
    }

    private fun animateTo(target: Float) {
        animJob?.cancel()
        _uiState.update { it.copy(isAutoPlaying = false, isPlaying = true) }

        animJob = viewModelScope.launch {
            val start = _uiState.value.animationProgress
            val duration = _uiState.value.autoPlaySpeedMs.toLong()
            val startTime = System.currentTimeMillis()

            while (isActive) {
                val elapsed = System.currentTimeMillis() - startTime
                val fraction = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
                val current = start + (target - start) * fraction

                _uiState.update { it.copy(animationProgress = current) }

                if (fraction >= 1f) {
                    _uiState.update { it.copy(isPlaying = false) }
                    break
                }
                delay(16L) // ~60fps
            }
        }
    }

    private fun handleCardClick(title: String) {
        viewModelScope.launch {
            _uiEffect.send(MotionLayoutUiEffect.ShowToast(title))
        }
    }

    override fun onCleared() {
        super.onCleared()
        animJob?.cancel()
    }
}
