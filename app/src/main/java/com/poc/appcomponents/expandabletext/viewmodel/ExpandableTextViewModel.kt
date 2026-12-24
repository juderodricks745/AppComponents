package com.poc.appcomponents.expandabletext.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.expandabletext.mvi.ExpandableTextItem
import com.poc.appcomponents.expandabletext.mvi.ExpandableTextUiAction
import com.poc.appcomponents.expandabletext.mvi.ExpandableTextUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ExpandableTextViewModel : ViewModel() {
    private val initialItems = listOf(
        ExpandableTextItem(
            id = "item-1",
            title = "App Architecture & Clean Code Guidelines",
            content = "Jetpack Compose transforms how UI is built on Android by replacing imperative XML view hierarchies with declarative, reactive composable functions. By combining Compose with UDF (Unidirectional Data Flow) and MVI (Model-View-Intent) architecture, apps gain exceptional testability, predictable state management, and separation of concerns across Data, Domain, and Presentation layers. Coroutines and StateFlow power asynchronous operations efficiently without callback hell.",
            category = "Engineering"
        ),
        ExpandableTextItem(
            id = "item-2",
            title = "Customer Review: Travel Booking Experience",
            content = "I booked a round-trip flight through the travel calendar date picker, and the entire flow was remarkably seamless! The price indicators in Indian Rupees helped me pick the cheapest weekend dates, and the round-trip date range highlighting made selecting departure and return dates effortless. Highly recommended for anyone building modern fintech or travel apps in Compose!",
            category = "Testimonial"
        ),
        ExpandableTextItem(
            id = "item-3",
            title = "Terms & Conditions & Privacy Policy Excerpt",
            content = "By accessing and using this application, you agree to comply with and be bound by the following terms and conditions of use, which together with our privacy policy govern our relationship with you in relation to this mobile software. The term 'AppComponents' or 'us' or 'we' refers to the owner of the software. The term 'you' refers to the user or viewer of our application. Use of this product is subject to strict adherence to data protection standards, zero-knowledge encryption principles, and local regulatory compliance guidelines.",
            category = "Legal"
        ),
        ExpandableTextItem(
            id = "item-4",
            title = "Short Excerpt (No Overflow Test)",
            content = "This is a short snippet that fits entirely within three lines and therefore does not require a read-more expand toggle.",
            category = "Short Text"
        )
    )

    private val _uiState = MutableStateFlow(ExpandableTextUiState(items = initialItems))
    val uiState: StateFlow<ExpandableTextUiState> = _uiState.asStateFlow()

    fun onAction(action: ExpandableTextUiAction) {
        when (action) {
            is ExpandableTextUiAction.ToggleExpand -> {
                _uiState.update { state ->
                    state.copy(
                        items = state.items.map { item ->
                            if (item.id == action.itemId) item.copy(isExpanded = !item.isExpanded) else item
                        }
                    )
                }
            }
            is ExpandableTextUiAction.SetCollapsedMaxLines -> {
                _uiState.update { it.copy(collapsedMaxLines = action.maxLines) }
            }
            is ExpandableTextUiAction.ToggleAnimation -> {
                _uiState.update { it.copy(showAnimation = !it.showAnimation) }
            }
        }
    }
}
