package com.poc.appcomponents.expandabletext.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.expandabletext.mvi.ExpandableTextUiAction
import com.poc.appcomponents.expandabletext.mvi.ExpandableTextUiState
import com.poc.appcomponents.expandabletext.viewmodel.ExpandableTextViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpandableTextScreen(
    modifier: Modifier = Modifier,
    viewModel: ExpandableTextViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expandable Read-More Text", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        ExpandableTextScreenContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun ExpandableTextScreenContent(
    uiState: ExpandableTextUiState,
    onAction: (ExpandableTextUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Collapsible Text & Read-More Showcase",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Automatically detects text overflow using text layout measurement, displays 'Read More...' conditionally, and animates smooth height expansion.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Configuration Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Animate Height Expansion",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Switch(
                checked = uiState.showAnimation,
                onCheckedChange = { onAction(ExpandableTextUiAction.ToggleAnimation) }
            )
        }

        // Max lines selector chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Collapsed Lines:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
            )
            listOf(2, 3, 4).forEach { lines ->
                FilterChip(
                    selected = uiState.collapsedMaxLines == lines,
                    onClick = { onAction(ExpandableTextUiAction.SetCollapsedMaxLines(lines)) },
                    label = { Text("$lines lines") }
                )
            }
        }

        // List of Expandable Text Cards
        uiState.items.forEach { item ->
            ExpandableTextCard(
                title = item.title,
                content = item.content,
                category = item.category,
                isExpanded = item.isExpanded,
                onToggleExpand = { onAction(ExpandableTextUiAction.ToggleExpand(item.id)) },
                collapsedMaxLines = uiState.collapsedMaxLines,
                showAnimation = uiState.showAnimation
            )
        }
    }
}
