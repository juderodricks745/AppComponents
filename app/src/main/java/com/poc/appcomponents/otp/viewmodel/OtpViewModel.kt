package com.poc.appcomponents.otp.viewmodel

import android.os.SystemClock
import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.otp.data.ApiResult
import com.poc.appcomponents.otp.data.OtpRepository
import com.poc.appcomponents.otp.mvi.OtpUiAction
import com.poc.appcomponents.otp.mvi.OtpUiEffect
import com.poc.appcomponents.otp.mvi.OtpUiState
import kotlinx.coroutines.Dispatchers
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
import kotlin.math.ceil

/**
 * ViewModel for OTP Verification screen adhering to MVI principles.
 * Manages UI state, stateful timer logic with SystemClock, and mock API calls.
 */
class OtpViewModel(
    private val repository: OtpRepository = OtpRepository(),
    private val defaultTimerDurationSec: Int = 30
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtpUiState(remainingSeconds = defaultTimerDurationSec))
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<OtpUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<OtpUiEffect> = _uiEffect.receiveAsFlow()

    private var timerJob: Job? = null
    private var targetEndTimeMs: Long = 0L

    init {
        // Start countdown timer on screen initialization
        startTimer(defaultTimerDurationSec)
    }

    /**
     * Entry point for handling MVI UI Actions.
     */
    fun onAction(action: OtpUiAction) {
        when (action) {
            is OtpUiAction.OnOtpChanged -> handleOtpChanged(action.newOtp)
            is OtpUiAction.OnVerifyClicked -> verifyOtp()
            is OtpUiAction.OnResendClicked -> resendOtp()
            is OtpUiAction.OnTimerFinished -> handleTimerFinished()
            is OtpUiAction.OnDismissError -> _uiState.update { it.copy(errorMessage = null) }
            is OtpUiAction.OnResetDemo -> resetDemo()
        }
    }

    private fun handleOtpChanged(newOtp: String) {
        val digitsOnly = newOtp.filter { it.isDigit() }.take(_uiState.value.otpLength)
        val isValid = digitsOnly.length == _uiState.value.otpLength

        _uiState.update {
            it.copy(
                otpCode = digitsOnly,
                isOtpValid = isValid,
                errorMessage = null // Clear error state as user edits input
            )
        }
    }

    private fun verifyOtp() {
        val currentState = _uiState.value
        val pureDigits = currentState.otpCode.filter { it.isDigit() }
        // Prevent duplicate API calls
        if (pureDigits.length != currentState.otpLength || currentState.isVerifying) return

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifying = true, errorMessage = null) }

            when (val result = repository.verifyOtp(pureDigits)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isVerifying = false,
                            isSuccess = true,
                            errorMessage = null
                        )
                    }
                    _uiEffect.send(
                        OtpUiEffect.ShowSnackbar(
                            message = "OTP Verified Successfully!",
                            duration = SnackbarDuration.Short
                        )
                    )
                    _uiEffect.send(OtpUiEffect.NavigateToHome)
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isVerifying = false,
                            otpCode = "", // Automatically clear the invalid OTP input field
                            isOtpValid = false,
                            errorMessage = result.message
                        )
                    }
                    _uiEffect.send(OtpUiEffect.ShowToast(result.message))
                }
            }
        }
    }

    private fun resendOtp() {
        val currentState = _uiState.value
        // Prevent duplicate API calls or resending while timer is active
        if (currentState.isResending || currentState.isTimerRunning) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isResending = true,
                    errorMessage = null,
                    resendSuccessMessage = null
                )
            }

            when (val result = repository.resendOtp()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            errorMessage = null,
                            resendSuccessMessage = null
                        )
                    }
                    _uiEffect.send(
                        OtpUiEffect.ShowSnackbar(
                            message = "A new verification code has been sent",
                            duration = SnackbarDuration.Long
                        )
                    )
                    // Restart timer ONLY after successful API response
                    startTimer(defaultTimerDurationSec)
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            errorMessage = result.message
                        )
                    }
                    _uiEffect.send(OtpUiEffect.ShowToast(result.message))
                }
            }
        }
    }

    /**
     * Starts or restarts the countdown timer using SystemClock.elapsedRealtime().
     * Recalculates remaining time dynamically to ensure accuracy across pause/resume & rotation.
     */
    private fun startTimer(seconds: Int) {
        timerJob?.cancel()
        targetEndTimeMs = SystemClock.elapsedRealtime() + (seconds * 1000L)

        _uiState.update {
            it.copy(
                remainingSeconds = seconds,
                isTimerRunning = true
            )
        }

        timerJob = viewModelScope.launch(Dispatchers.Main.immediate) {
            while (isActive) {
                val remainingMs = targetEndTimeMs - SystemClock.elapsedRealtime()

                if (remainingMs <= 0) {
                    _uiState.update {
                        it.copy(
                            remainingSeconds = 0,
                            isTimerRunning = false
                        )
                    }
                    break
                } else {
                    val sec = ceil(remainingMs / 1000.0).toInt()
                    _uiState.update {
                        it.copy(
                            remainingSeconds = sec,
                            isTimerRunning = true
                        )
                    }
                }
                delay(200L) // Smooth polling step
            }
        }
    }

    private fun handleTimerFinished() {
        _uiState.update { it.copy(remainingSeconds = 0, isTimerRunning = false) }
    }

    private fun resetDemo() {
        repository.resetResendLimit()
        _uiState.update {
            OtpUiState(remainingSeconds = defaultTimerDurationSec)
        }
        startTimer(defaultTimerDurationSec)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
