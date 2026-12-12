package com.poc.appcomponents.otp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Sealed interface representing API response result.
 */
sealed interface ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>
    data class Error(val code: Int? = null, val message: String) : ApiResult<Nothing>
}

/**
 * Repository performing mock API calls for OTP operations.
 */
class OtpRepository {

    private var resendAttempts = 0

    /**
     * Mock function to verify OTP.
     * - "123456" / "654321": Success
     * - "000000": Internal Server Error (HTTP 500)
     * - Any other code: Invalid OTP (HTTP 400)
     */
    suspend fun verifyOtp(code: String): ApiResult<Unit> = withContext(Dispatchers.IO) {
        delay(1200) // Simulate network latency
        when (code) {
            "123456", "654321" -> ApiResult.Success(Unit)
            "000000" -> ApiResult.Error(
                code = 500,
                message = "Server error (500). Please try again later."
            )
            else -> ApiResult.Error(
                code = 400,
                message = "Invalid OTP code entered. Please try again (Hint: Use '123456')."
            )
        }
    }

    /**
     * Mock function to resend OTP.
     * - First 3 attempts: Success
     * - 4th attempt onwards: HTTP 429 Rate Limit error
     */
    suspend fun resendOtp(): ApiResult<Unit> = withContext(Dispatchers.IO) {
        delay(1000) // Simulate network latency
        resendAttempts++
        if (resendAttempts > 3) {
            ApiResult.Error(
                code = 429,
                message = "Rate limit exceeded (HTTP 429). Too many resend requests. Please wait."
            )
        } else {
            ApiResult.Success(Unit)
        }
    }

    /**
     * Resets resend attempt counter for demo testing.
     */
    fun resetResendLimit() {
        resendAttempts = 0
    }
}
