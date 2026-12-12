package com.poc.appcomponents.searchablelist.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.searchablelist.data.Biller
import com.poc.appcomponents.searchablelist.mvi.SearchUiAction
import com.poc.appcomponents.searchablelist.mvi.SearchUiState
import com.poc.appcomponents.searchablelist.viewmodel.BillerSearchViewModel

/**
 * Full-Screen ModalBottomSheet view reusing generic SearchableList composable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillerSearchBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BillerSearchViewModel = viewModel(),
    onBillerSelected: (Biller) -> Unit = {}
) {
    // skipPartiallyExpanded = true ensures full-screen bottom sheet presentation
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = modifier.fillMaxHeight(0.95f) // Near full screen height
    ) {
        BillerSearchBottomSheetContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            onClose = onDismissRequest,
            onBillerClick = { biller ->
                Toast.makeText(context, "Selected: ${biller.name}", Toast.LENGTH_SHORT).show()
                onBillerSelected(biller)
                onDismissRequest()
            },
            snackbarHostState = snackbarHostState
        )
    }
}

/**
 * Stateless Bottom Sheet Content.
 */
@Composable
fun BillerSearchBottomSheetContent(
    uiState: SearchUiState<Biller>,
    onAction: (SearchUiAction) -> Unit,
    onClose: () -> Unit,
    onBillerClick: (Biller) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
        ) {
            // Header Top Bar with Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Select Biller Provider",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close"
                    )
                }
            }

            // Generic Searchable List reused cleanly
            SearchableList(
                query = uiState.query,
                onQueryChange = { newQuery -> onAction(SearchUiAction.OnQueryChanged(newQuery)) },
                items = uiState.items,
                key = { biller -> biller.id },
                contentType = { biller -> biller.category },
                isSearching = uiState.isSearching,
                isLoadingData = uiState.isLoadingData,
                placeholderText = "Search billers by name, category...",
                onClearQuery = { onAction(SearchUiAction.OnClearQuery) },
                itemContent = { biller ->
                    BillerItemCard(
                        biller = biller,
                        onClick = { onBillerClick(biller) }
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
