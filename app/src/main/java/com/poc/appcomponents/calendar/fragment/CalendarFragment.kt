package com.poc.appcomponents.calendar.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.poc.appcomponents.calendar.ui.CalendarScreen
import com.poc.appcomponents.ui.theme.AppComponentsTheme

/**
 * Example Android Fragment demonstrating ComposeView embedding for TravelDatePicker.
 */
class CalendarFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            // Dispose composition when Fragment view lifecycle is destroyed
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AppComponentsTheme {
                    CalendarScreen(
                        onNavigateBack = {
                            Toast.makeText(context, "Fragment back pressed", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}
