package appcomponents.BillerSearchScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.poc.appcomponents.searchablelist.data.Biller
import com.poc.appcomponents.searchablelist.data.BillerCategory
import com.poc.appcomponents.searchablelist.mvi.SearchUiState
import com.poc.appcomponents.searchablelist.ui.BillerSearchScreenContent
import com.poc.appcomponents.ui.theme.AppComponentsTheme

@PreviewTest
@Preview(showBackground = true)
@Composable
fun BillerSearchDefaultPreviewTest() {
    AppComponentsTheme {
        BillerSearchScreenContent(
            uiState = SearchUiState(
                query = "",
                items = listOf(
                    Biller("biller-001", "NextEra Energy Services", BillerCategory.ELECTRICITY, "Clean renewable energy for residential", "10-Digit Account Number"),
                    Biller("biller-002", "Consolidated Edison (ConEd)", BillerCategory.ELECTRICITY, "New York metropolitan electric power", "15-Digit Customer ID"),
                    Biller("biller-011", "American Water Works", BillerCategory.WATER, "Nationwide clean drinking water", "10-Digit Water Account"),
                    Biller("biller-021", "Atmos Energy Natural Gas", BillerCategory.GAS, "Natural gas distribution", "12-Digit Account Code")
                ),
                isLoadingData = false,
                isSearching = false
            ),
            onAction = {},
            onBillerClick = {}
        )
    }
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun BillerSearchActiveQueryPreviewTest() {
    AppComponentsTheme {
        BillerSearchScreenContent(
            uiState = SearchUiState(
                query = "Electric",
                items = listOf(
                    Biller("biller-001", "NextEra Energy Services", BillerCategory.ELECTRICITY, "Clean renewable energy for residential", "10-Digit Account Number"),
                    Biller("biller-002", "Consolidated Edison (ConEd)", BillerCategory.ELECTRICITY, "New York metropolitan electric power", "15-Digit Customer ID")
                ),
                isLoadingData = false,
                isSearching = true
            ),
            onAction = {},
            onBillerClick = {}
        )
    }
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun BillerSearchEmptyPreviewTest() {
    AppComponentsTheme {
        BillerSearchScreenContent(
            uiState = SearchUiState(
                query = "NonExistentBiller12345",
                items = emptyList(),
                isLoadingData = false,
                isSearching = false
            ),
            onAction = {},
            onBillerClick = {}
        )
    }
}
