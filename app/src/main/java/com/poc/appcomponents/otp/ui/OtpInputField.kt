package com.poc.appcomponents.otp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Custom 6-digit OTP Input Composable supporting:
 * - Automatic focus on launch and on error state
 * - Soft numeric keyboard
 * - Automatic input clearing on verification error
 * - Paste support for 6-digit codes
 * - Active box highlighting and error states
 */
@Composable
fun OtpInputField(
    otpCode: String,
    onOtpChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    otpLength: Int = 6,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val pureDigits = otpCode.filter { it.isDigit() }.take(otpLength)
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(text = pureDigits, selection = TextRange(pureDigits.length)))
    }

    // Keep TextFieldValue synchronized if otpCode changes externally (e.g. demo fill buttons or error reset)
    LaunchedEffect(otpCode) {
        val currentPure = otpCode.filter { it.isDigit() }.take(otpLength)
        if (currentPure != textFieldValue.text) {
            textFieldValue = TextFieldValue(text = currentPure, selection = TextRange(currentPure.length))
        }
    }

    // Automatically request focus on screen load
    LaunchedEffect(Unit) {
        delay(300L)
        try {
            focusRequester.requestFocus()
            keyboardController?.show()
        } catch (_: Exception) {
            // Ignore focus request errors if view detached
        }
    }

    // Automatically re-request focus and open keyboard when error is displayed
    LaunchedEffect(isError) {
        if (isError) {
            delay(100L)
            try {
                focusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {
                // Ignore focus request errors if view detached
            }
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Hidden BasicTextField capturing native keyboard input, backspace, and pastes
        BasicTextField(
            value = textFieldValue,
            onValueChange = { newTfv ->
                val digitsOnly = newTfv.text.filter { it.isDigit() }.take(otpLength)
                textFieldValue = TextFieldValue(text = digitsOnly, selection = TextRange(digitsOnly.length))
                onOtpChanged(digitsOnly)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            enabled = enabled,
            modifier = Modifier
                .focusRequester(focusRequester)
                .alpha(0.01f) // Retain focusability while remaining visually hidden
                .fillMaxWidth()
        )

        // Visual row of OTP boxes
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            val activeIndex = if (pureDigits.length >= otpLength) otpLength - 1 else pureDigits.length

            repeat(otpLength) { index ->
                val char = pureDigits.getOrNull(index)?.toString() ?: ""
                val isFocused = (index == activeIndex)

                OtpBox(
                    char = char,
                    isFocused = isFocused && enabled,
                    isError = isError,
                    enabled = enabled,
                    onClick = {
                        if (isError && otpCode.isNotEmpty()) {
                            onOtpChanged("")
                        }
                        try {
                            focusRequester.requestFocus()
                            keyboardController?.show()
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Individual digit box rendering character, focus border, and error state.
 */
@Composable
private fun OtpBox(
    char: String,
    isFocused: Boolean,
    isError: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        char.isNotEmpty() -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val borderWidth = if (isFocused || isError) 2.dp else 1.dp
    val backgroundColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
        isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
        isFocused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }

    Surface(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = char,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
