package com.poc.appcomponents.dialog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.poc.appcomponents.dialog.mvi.DialogType

/**
 * Feature-specific Dialog Host rendering the active DialogType using AppDialog.
 */
@Composable
fun DialogHost(
    dialogType: DialogType,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    onRetry: () -> Unit,
    onOptionSelected: (Int) -> Unit
) {
    when (dialogType) {
        is DialogType.None -> { /* No dialog displayed */ }

        is DialogType.Confirmation -> {
            AppDialog(
                onDismissRequest = onDismissRequest,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = { Text(dialogType.title, fontWeight = FontWeight.Bold) },
                description = { Text(dialogType.message) },
                actions = {
                    TextButton(onClick = onDismissRequest) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Delete")
                    }
                }
            )
        }

        is DialogType.Success -> {
            AppDialog(
                onDismissRequest = onDismissRequest,
                icon = {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = { Text(dialogType.title, fontWeight = FontWeight.Bold) },
                description = { Text(dialogType.message) },
                actions = {
                    Button(
                        onClick = onDismissRequest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        is DialogType.Error -> {
            AppDialog(
                onDismissRequest = onDismissRequest,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = { Text(dialogType.title, fontWeight = FontWeight.Bold) },
                description = { Text(dialogType.message) },
                actions = {
                    TextButton(onClick = onDismissRequest) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onRetry) {
                        Text("Retry", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        is DialogType.Loading -> {
            AppDialog(
                onDismissRequest = { /* Non-cancellable while loading */ },
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                ),
                title = { Text("Processing Request", fontWeight = FontWeight.Bold) },
                description = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(dialogType.message, fontSize = 14.sp)
                    }
                }
                // No actions slot provided
            )
        }

        is DialogType.Info -> {
            AppDialog(
                onDismissRequest = onDismissRequest,
                title = { Text(dialogType.title, fontWeight = FontWeight.Bold) },
                description = { Text(dialogType.message) },
                actions = {
                    TextButton(onClick = onDismissRequest) {
                        Text("Got it", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        is DialogType.ThreeActions -> {
            AppDialog(
                onDismissRequest = onDismissRequest,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Export",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = { Text(dialogType.title, fontWeight = FontWeight.Bold) },
                description = { Text(dialogType.message) },
                actions = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOptionSelected(1) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CSV", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { onOptionSelected(2) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("PDF", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { onOptionSelected(3) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Excel", fontSize = 12.sp)
                        }
                    }
                }
            )
        }
    }
}
