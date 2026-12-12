package com.poc.appcomponents.stepper.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.stepper.mvi.StepStatus
import com.poc.appcomponents.stepper.mvi.StepperExampleItem
import com.poc.appcomponents.stepper.mvi.StepperItem
import com.poc.appcomponents.stepper.mvi.StepperUiAction
import com.poc.appcomponents.stepper.mvi.StepperUiEffect
import com.poc.appcomponents.stepper.mvi.StepperUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing the stepper catalog selection and the currently running
 * workflow, including asynchronous (loading) steps.
 */
class StepperViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(StepperUiState())
    val uiState: StateFlow<StepperUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<StepperUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<StepperUiEffect> = _uiEffect.receiveAsFlow()

    private var processingJob: Job? = null

    fun onAction(action: StepperUiAction) {
        when (action) {
            is StepperUiAction.OnSelectExample -> selectExample(action.exampleId)
            is StepperUiAction.OnNextStep -> advanceToNextStep()
            is StepperUiAction.OnPreviousStep -> moveToPreviousStep()
            is StepperUiAction.OnStepClicked -> jumpToStep(action.index)
            is StepperUiAction.OnResetStepper -> resetStepper()
            is StepperUiAction.OnUpdateStepSummary -> updateSummary(action.index, action.summary)
            is StepperUiAction.OnRefreshStatus -> refreshStatus()
        }
    }

    private fun selectExample(exampleId: Int?) {
        cancelProcessing()
        if (exampleId == null) {
            _uiState.update { current ->
                StepperUiState(examples = current.examples)
            }
            return
        }

        val example = _uiState.value.examples.firstOrNull { it.id == exampleId } ?: return
        _uiState.update { current ->
            StepperUiState(
                examples = current.examples,
                selectedExampleId = example.id,
                currentStepIndex = 0,
                steps = example.buildInitialSteps()
            )
        }
    }

    private fun advanceToNextStep() {
        val state = _uiState.value
        if (state.selectedExample == null || state.isProcessing) return

        val currentIndex = state.currentStepIndex
        val currentStep = state.steps.getOrNull(currentIndex) ?: return
        val isLast = currentIndex == state.steps.size - 1

        if (currentStep.processingActionLabel != null) {
            startProcessingStep(currentIndex, isLast)
        } else {
            completeStepAndAdvance(currentIndex, isLast)
        }
    }

    /**
     * Marks a step as [StepStatus.LOADING], exposes the loading message, and
     * resolves it after a simulated network round-trip.
     */
    private fun startProcessingStep(index: Int, isLast: Boolean) {
        val example = _uiState.value.selectedExample ?: return
        val exampleId = example.id

        _uiState.update { state ->
            state.copy(
                isProcessing = true,
                processingStepIndex = index,
                statusMessage = example.processingMessage,
                errorMessage = null,
                steps = state.steps.mapIndexed { i, step ->
                    if (i == index) {
                        step.copy(status = StepStatus.LOADING, summary = example.processingMessage)
                    } else {
                        step
                    }
                }
            )
        }

        processingJob = viewModelScope.launch {
            delay(PROCESSING_DELAY_MS)

            // Ignore the result if the user left this workflow or reset it.
            val latest = _uiState.value
            if (latest.selectedExampleId != exampleId || latest.processingStepIndex != index) {
                return@launch
            }

            _uiState.update {
                it.copy(
                    isProcessing = false,
                    processingStepIndex = null,
                    statusMessage = null
                )
            }
            completeStepAndAdvance(index, isLast)
        }
    }

    private fun completeStepAndAdvance(index: Int, isLast: Boolean) {
        val state = _uiState.value
        val example = state.selectedExample ?: return

        if (isLast) {
            val completedSteps = state.steps.mapIndexed { i, step ->
                when {
                    i == index -> step.copy(status = StepStatus.COMPLETED, summary = "Completed Successfully")
                    step.status == StepStatus.UPCOMING -> step.copy(status = StepStatus.COMPLETED, summary = "Completed")
                    else -> step
                }
            }
            _uiState.update {
                it.copy(
                    steps = completedSteps,
                    isCompleted = true,
                    isProcessing = false,
                    processingStepIndex = null,
                    statusMessage = null,
                    errorMessage = null
                )
            }
            viewModelScope.launch {
                _uiEffect.send(StepperUiEffect.ShowToast("${example.title} completed successfully!"))
                _uiEffect.send(StepperUiEffect.OnStepperFinished)
            }
            return
        }

        _uiState.update {
            it.copy(
                currentStepIndex = index + 1,
                steps = it.steps.mapIndexed { i, step ->
                    when (i) {
                        index -> step.copy(status = StepStatus.COMPLETED, summary = "Completed")
                        index + 1 -> step.copy(status = StepStatus.ACTIVE, summary = "In Progress")
                        else -> step
                    }
                },
                errorMessage = null
            )
        }
    }

    private fun moveToPreviousStep() {
        val state = _uiState.value
        if (state.isProcessing) return

        val currentIndex = state.currentStepIndex
        if (currentIndex <= 0) return

        val updatedSteps = state.steps.mapIndexed { index, step ->
            when {
                index == currentIndex - 1 -> step.copy(status = StepStatus.ACTIVE, summary = "In Progress")
                index >= currentIndex -> step.copy(status = StepStatus.UPCOMING, summary = "Pending")
                else -> step
            }
        }

        _uiState.update {
            it.copy(
                currentStepIndex = currentIndex - 1,
                steps = updatedSteps,
                isCompleted = false,
                errorMessage = null
            )
        }
    }

    private fun jumpToStep(targetIndex: Int) {
        val state = _uiState.value
        if (state.isProcessing) return
        if (targetIndex !in state.steps.indices) return

        val updatedSteps = state.steps.mapIndexed { index, step ->
            when {
                index < targetIndex -> step.copy(status = StepStatus.COMPLETED, summary = "Completed")
                index == targetIndex -> step.copy(status = StepStatus.ACTIVE, summary = "In Progress")
                else -> step.copy(status = StepStatus.UPCOMING, summary = "Pending")
            }
        }

        _uiState.update {
            it.copy(
                currentStepIndex = targetIndex,
                steps = updatedSteps,
                isCompleted = false,
                errorMessage = null
            )
        }
    }

    private fun resetStepper() {
        cancelProcessing()
        val example = _uiState.value.selectedExample ?: return

        _uiState.update {
            it.copy(
                currentStepIndex = 0,
                steps = example.buildInitialSteps(),
                isCompleted = false,
                isProcessing = false,
                processingStepIndex = null,
                statusMessage = null,
                errorMessage = null
            )
        }
    }

    /**
     * Re-polls the live status of the current service step without advancing.
     * Only surfaced for examples with [StepperExampleItem.supportsStatusRefresh].
     */
    private fun refreshStatus() {
        val state = _uiState.value
        val example = state.selectedExample ?: return
        if (state.isProcessing) return

        val index = state.currentStepIndex
        val step = state.steps.getOrNull(index) ?: return
        if (step.status == StepStatus.LOADING) return
        val exampleId = example.id

        _uiState.update {
            it.copy(
                isProcessing = true,
                processingStepIndex = index,
                statusMessage = "Refreshing live service status…",
                steps = it.steps.mapIndexed { i, current ->
                    if (i == index) {
                        current.copy(status = StepStatus.LOADING, summary = "Checking live status…")
                    } else {
                        current
                    }
                }
            )
        }

        processingJob = viewModelScope.launch {
            delay(STATUS_REFRESH_DELAY_MS)

            val latest = _uiState.value
            if (latest.selectedExampleId != exampleId || latest.processingStepIndex != index) {
                return@launch
            }

            _uiState.update { currentState ->
                currentState.copy(
                    isProcessing = false,
                    processingStepIndex = null,
                    statusMessage = null,
                    steps = currentState.steps.mapIndexed { i, item ->
                        if (i == index) {
                            item.copy(
                                status = if (currentState.isCompleted) StepStatus.COMPLETED else StepStatus.ACTIVE,
                                summary = "Live status verified just now"
                            )
                        } else {
                            item
                        }
                    }
                )
            }
            _uiEffect.send(StepperUiEffect.ShowToast("Live service status refreshed"))
        }
    }

    private fun updateSummary(index: Int, summary: String) {
        _uiState.update { state ->
            val newSteps = state.steps.mapIndexed { i, step ->
                if (i == index) step.copy(summary = summary) else step
            }
            state.copy(steps = newSteps)
        }
    }

    private fun cancelProcessing() {
        processingJob?.cancel()
        processingJob = null
    }

    private fun StepperExampleItem.buildInitialSteps(): List<StepperItem> =
        steps.mapIndexed { index, template ->
            StepperItem(
                id = index,
                title = template.title,
                subtitle = template.subtitle,
                status = if (index == 0) StepStatus.ACTIVE else StepStatus.UPCOMING,
                summary = if (index == 0) "In Progress" else "Pending",
                processingActionLabel = template.processingAction
            )
        }

    override fun onCleared() {
        super.onCleared()
        cancelProcessing()
    }

    private companion object {
        const val PROCESSING_DELAY_MS = 1600L
        const val STATUS_REFRESH_DELAY_MS = 1200L
    }
}
