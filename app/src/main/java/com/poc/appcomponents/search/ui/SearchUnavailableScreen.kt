package com.poc.appcomponents.search.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poc.appcomponents.search.mvi.SearchState
import com.poc.appcomponents.search.mvi.SearchUiAction
import com.poc.appcomponents.search.mvi.SearchUiEffect
import com.poc.appcomponents.search.mvi.SearchUiState
import com.poc.appcomponents.search.viewmodel.SearchViewModel
import com.poc.appcomponents.searchablelist.data.Biller
import com.poc.appcomponents.searchablelist.ui.BillerItemCard
import com.poc.appcomponents.ui.theme.AppComponentsTheme

/**
 * Showcase screen demonstrating SearchUnavailableView across 9 required usage examples.
 */
@Composable
fun SearchUnavailableScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is SearchUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    SearchUnavailableScreenContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

/**
 * Main Showcase Content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchUnavailableScreenContent(
    uiState: SearchUiState<Biller>,
    onAction: (SearchUiAction) -> Unit,
    onNavigateBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    var selectedExampleIndex by remember { mutableIntStateOf(0) }
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SearchUnavailableView", fontWeight = FontWeight.Bold) },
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live MVI Search Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = { onAction(SearchUiAction.OnQueryChanged(it)) },
                        placeholder = { Text("Type query e.g. 'crypto', 'error', 'NextEra'") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (uiState.query.isNotEmpty()) {
                                IconButton(onClick = { onAction(SearchUiAction.OnClearQuery) }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Example selector tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { selectedExampleIndex = 0 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("MVI Live", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { selectedExampleIndex = 1 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("5 Examples", fontSize = 11.sp)
                        }

                        Button(
                            onClick = { showBottomSheet = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Sheet", fontSize = 11.sp)
                        }
                    }
                }
            }

            // Main Body Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (selectedExampleIndex == 0) {
                    // Example 8: MVI Integration with StateFlow & SearchState
                    MviSearchStateContent(
                        query = uiState.query,
                        searchState = uiState.searchState,
                        onClearQuery = { onAction(SearchUiAction.OnClearQuery) },
                        onRetry = { onAction(SearchUiAction.OnRetry) }
                    )
                } else {
                    // Static Showcase for Examples 1-5
                    StaticExamplesColumn(
                        onClearSearch = { onAction(SearchUiAction.OnClearQuery) }
                    )
                }
            }
        }

        // Example 7: ModalBottomSheet with SearchUnavailableView
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Bottom Sheet Search",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Example 7: SearchUnavailableView inside ModalBottomSheet
                    SearchUnavailableView(
                        query = "NonExistentProvider",
                        title = { Text("No Operator Found", fontWeight = FontWeight.Bold) },
                        description = { Text("We couldn't find any telecom operator matching 'NonExistentProvider'.") },
                        actions = {
                            Button(onClick = { showBottomSheet = false }) {
                                Text("Close Sheet")
                            }
                        },
                        modifier = Modifier.height(300.dp)
                    )
                }
            }
        }
    }
}

/**
 * Example 8: MVI State Handler rendering SearchState correctly.
 */
@Composable
private fun MviSearchStateContent(
    query: String,
    searchState: SearchState<Biller>,
    onClearQuery: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (searchState) {
            is SearchState.Idle -> {
                Text(
                    text = "Start typing above to search 100+ billers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is SearchState.Loading -> {
                CircularProgressIndicator()
            }

            is SearchState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = searchState.message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text("Retry Search")
                    }
                }
            }

            is SearchState.Success -> {
                if (searchState.results.isEmpty()) {
                    // Display SearchUnavailableView ONLY when search completes with 0 results
                    SearchUnavailableView(
                        query = query,
                        actions = {
                            TextButton(onClick = onClearQuery) {
                                Text("Clear Search", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                } else {
                    // Example 6: Full-screen LazyColumn integration
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            count = searchState.results.size,
                            key = { index -> searchState.results[index].id }
                        ) { index ->
                            val biller = searchState.results[index]
                            BillerItemCard(
                                biller = biller,
                                onClick = {}
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Column demonstrating Examples 1, 2, 3, 4, and 5.
 */
@Composable
private fun StaticExamplesColumn(
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Example 1: Default SearchUnavailableView
        ExampleContainer(title = "Example 1: Default SearchUnavailableView") {
            SearchUnavailableView(
                query = "crypto",
                modifier = Modifier.height(220.dp)
            )
        }

        // Example 2: Custom Biller Search
        ExampleContainer(title = "Example 2: Custom Bill Payment Biller Search") {
            SearchUnavailableView(
                query = "Tesla Power",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Biller Search",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = { Text("Biller Not Found", fontWeight = FontWeight.Bold) },
                description = { Text("No bill payment provider matches 'Tesla Power'. Try searching for 'ConEd' or 'PG&E'.") },
                modifier = Modifier.height(240.dp)
            )
        }

        // Example 3: Search with Clear Action
        ExampleContainer(title = "Example 3: Search Empty State with Clear Action") {
            SearchUnavailableView(
                query = "xyz123",
                actions = {
                    Button(onClick = onClearSearch) {
                        Text("Clear Search Query")
                    }
                },
                modifier = Modifier.height(240.dp)
            )
        }

        // Example 4: Recharge Operator Search
        ExampleContainer(title = "Example 4: Recharge Operator Search") {
            SearchUnavailableView(
                query = "Jio 6G",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Operator Search",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                },
                title = { Text("Operator Unavailable", fontWeight = FontWeight.Bold) },
                description = { Text("No mobile recharge plan found for 'Jio 6G'. Try 5G or 4G plans.") },
                modifier = Modifier.height(240.dp)
            )
        }

        // Example 5: Transaction Search
        ExampleContainer(title = "Example 5: Transaction Search No Records") {
            SearchUnavailableView(
                query = "TXN9999",
                title = { Text("No Transactions Found", fontWeight = FontWeight.Bold) },
                description = { Text("No past payment transactions match ID 'TXN9999'.") },
                modifier = Modifier.height(220.dp)
            )
        }
    }
}

@Composable
private fun ExampleContainer(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

// Example 9: Compose Previews
@Preview(showBackground = true)
@Composable
fun DefaultSearchUnavailableViewPreview() {
    AppComponentsTheme {
        SearchUnavailableView(query = "quantum energy")
    }
}

@Preview(showBackground = true)
@Composable
fun CustomSearchUnavailableViewPreview() {
    AppComponentsTheme {
        SearchUnavailableView(
            query = "Jio 6G",
            icon = {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Operator",
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("No Operator Found", fontWeight = FontWeight.Bold) },
            description = { Text("No operator matching 'Jio 6G'.") },
            actions = {
                Button(onClick = {}) {
                    Text("Clear Filter")
                }
            }
        )
    }
}
