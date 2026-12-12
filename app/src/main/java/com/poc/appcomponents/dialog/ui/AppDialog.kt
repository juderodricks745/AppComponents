package com.poc.appcomponents.dialog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

/**
 * Production-grade, fully slot-based AppDialog composable inspired by Material 3 AlertDialog
 * and SwiftUI dialogs.
 *
 * @param onDismissRequest Callback executed when the dialog is dismissed via back press or outside tap.
 * @param modifier Composable modifier.
 * @param icon Optional composable slot for top leading icon.
 * @param title Optional composable slot for dialog headline title.
 * @param description Optional composable slot for body description content (scrollable).
 * @param actions Optional composable slot for action buttons (RowScope).
 * @param properties DialogProperties controlling back press and outside click behavior.
 * @param shape Dialog container shape (defaults to Material 3 extraLarge).
 * @param containerColor Dialog container background color (defaults to surfaceContainerHigh).
 * @param tonalElevation Surface tonal elevation (defaults to 6.dp).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    description: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
    shape: Shape = MaterialTheme.shapes.extraLarge,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    tonalElevation: Dp = 6.dp
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
        modifier = modifier
    ) {
        Surface(
            shape = shape,
            color = containerColor,
            tonalElevation = tonalElevation
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon Slot
                if (icon != null) {
                    Box(
                        modifier = Modifier.padding(
                            bottom = if (title != null || description != null || actions != null) 16.dp else 0.dp
                        )
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides MaterialTheme.colorScheme.secondary
                        ) {
                            icon()
                        }
                    }
                }

                // Title Slot
                if (title != null) {
                    Box(
                        modifier = Modifier.padding(
                            bottom = if (description != null || actions != null) 16.dp else 0.dp
                        )
                    ) {
                        CompositionLocalProvider(
                            LocalTextStyle provides MaterialTheme.typography.headlineSmall,
                            LocalContentColor provides MaterialTheme.colorScheme.onSurface
                        ) {
                            title()
                        }
                    }
                }

                // Description Slot (Scrollable for long content / small screens)
                if (description != null) {
                    Box(
                        modifier = Modifier
                            .weight(weight = 1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(
                                bottom = if (actions != null) 24.dp else 0.dp
                            )
                    ) {
                        CompositionLocalProvider(
                            LocalTextStyle provides MaterialTheme.typography.bodyMedium,
                            LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            description()
                        }
                    }
                }

                // Actions Slot
                if (actions != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        actions()
                    }
                }
            }
        }
    }
}
