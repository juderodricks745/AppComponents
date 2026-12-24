package appcomponents.ExpandableTextScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.poc.appcomponents.expandabletext.mvi.ExpandableTextItem
import com.poc.appcomponents.expandabletext.mvi.ExpandableTextUiState
import com.poc.appcomponents.expandabletext.ui.ExpandableTextScreenContent
import com.poc.appcomponents.ui.theme.AppComponentsTheme

@PreviewTest
@Preview(showBackground = true)
@Composable
fun ExpandableTextCollapsedPreviewTest() {
    AppComponentsTheme {
        ExpandableTextScreenContent(
            uiState = ExpandableTextUiState(
                items = listOf(
                    ExpandableTextItem(
                        id = "1",
                        title = "App Architecture & Clean Code Guidelines",
                        content = "Jetpack Compose transforms how UI is built on Android by replacing imperative XML view hierarchies with declarative, reactive composable functions. By combining Compose with UDF and MVI architecture, apps gain exceptional testability, predictable state management, and separation of concerns.",
                        category = "Engineering",
                        isExpanded = false
                    )
                ),
                collapsedMaxLines = 3,
                showAnimation = true
            ),
            onAction = {}
        )
    }
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun ExpandableTextExpandedPreviewTest() {
    AppComponentsTheme {
        ExpandableTextScreenContent(
            uiState = ExpandableTextUiState(
                items = listOf(
                    ExpandableTextItem(
                        id = "1",
                        title = "App Architecture & Clean Code Guidelines",
                        content = "Jetpack Compose transforms how UI is built on Android by replacing imperative XML view hierarchies with declarative, reactive composable functions. By combining Compose with UDF and MVI architecture, apps gain exceptional testability, predictable state management, and separation of concerns.",
                        category = "Engineering",
                        isExpanded = true
                    )
                ),
                collapsedMaxLines = 3,
                showAnimation = true
            ),
            onAction = {}
        )
    }
}
