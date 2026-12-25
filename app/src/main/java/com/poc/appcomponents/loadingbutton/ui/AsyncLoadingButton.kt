package com.poc.appcomponents.loadingbutton.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.loadingbutton.mvi.ButtonLoadingState

@Composable
fun AsyncLoadingButton(
    text: String,
    loadingState: ButtonLoadingState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    Button(
        onClick = {
            if (loadingState == ButtonLoadingState.IDLE) {
                onClick()
            }
        },
        enabled = enabled && loadingState == ButtonLoadingState.IDLE,
        shape = RoundedCornerShape(12.dp),
        colors = when (loadingState) {
            ButtonLoadingState.SUCCESS -> ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ButtonLoadingState.ERROR -> ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
            else -> colors
        },
        modifier = modifier.height(50.dp)
    ) {
        AnimatedContent(
            targetState = loadingState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "AsyncButtonState"
        ) { state ->
            when (state) {
                ButtonLoadingState.IDLE -> {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                }
                ButtonLoadingState.LOADING -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                }
                ButtonLoadingState.SUCCESS -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                ButtonLoadingState.ERROR -> {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Error",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
