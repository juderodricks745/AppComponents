package com.poc.appcomponents.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.calendar.ui.CalendarScreen
import com.poc.appcomponents.datewheel.ui.DateWheelScreen
import com.poc.appcomponents.dialog.ui.DialogScreen
import com.poc.appcomponents.gradientcard.ui.GradientCardScreen
import com.poc.appcomponents.motionlayout.ui.MotionLayoutCatalogScreen
import com.poc.appcomponents.numbercounter.ui.NumberCounterScreen
import com.poc.appcomponents.otp.ui.OtpBottomSheet
import com.poc.appcomponents.otp.ui.OtpScreen
import com.poc.appcomponents.racingborder.ui.RacingBorderScreen
import com.poc.appcomponents.search.ui.SearchUnavailableScreen
import com.poc.appcomponents.searchablelist.ui.BillerSearchBottomSheet
import com.poc.appcomponents.invertedtext.ui.InvertedTextScreen
import com.poc.appcomponents.redactedcard.ui.RedactionDemoScreen
import com.poc.appcomponents.searchablelist.ui.BillerSearchScreen
import com.poc.appcomponents.stepper.ui.VerticalStepperScreen
import com.poc.appcomponents.privacytext.ui.PrivacyTextScreen
import com.poc.appcomponents.expandabletext.ui.ExpandableTextScreen
import com.poc.appcomponents.flightseat.ui.FlightSeatScreen
import com.poc.appcomponents.filterchipgroup.ui.FilterChipGroupScreen
import com.poc.appcomponents.statusbadge.ui.StatusBadgeScreen
import com.poc.appcomponents.loadingbutton.ui.LoadingButtonScreen
import com.poc.appcomponents.shimmer.ui.ShimmerScreen
import com.poc.appcomponents.alertbanner.ui.AlertBannerScreen
import com.poc.appcomponents.searchbar.ui.SearchBarScreen
import com.poc.appcomponents.rangeslider.ui.RangeSliderScreen
import com.poc.appcomponents.expandablesearch.ui.ExpandableSearchScreen
import com.poc.appcomponents.copysnippet.ui.CopySnippetScreen
import com.poc.appcomponents.sheetheader.ui.SheetHeaderScreen

/**
 * Available screen destinations in the AppComponents catalog.
 */
sealed interface AppDestination {
    data object Home : AppDestination
    data object OtpFullScreen : AppDestination
    data object BillerSearchFullScreen : AppDestination
    data object CalendarFullScreen : AppDestination
    data object NumberCounterFullScreen : AppDestination
    data object DialogFullScreen : AppDestination
    data object SearchUnavailableFullScreen : AppDestination
    data object DateWheelFullScreen : AppDestination
    data object GradientCardFullScreen : AppDestination
    data object RacingBorderFullScreen : AppDestination
    data object MotionLayoutFullScreen : AppDestination
    data object InvertedTextFullScreen : AppDestination
    data object RedactedCardFullScreen : AppDestination
    data object VerticalStepperFullScreen : AppDestination
    data object PrivacyTextFullScreen : AppDestination
    data object ExpandableTextFullScreen : AppDestination
    data object FlightSeatFullScreen : AppDestination
    data object FilterChipGroupFullScreen : AppDestination
    data object StatusBadgeFullScreen : AppDestination
    data object LoadingButtonFullScreen : AppDestination
    data object ShimmerFullScreen : AppDestination
    data object AlertBannerFullScreen : AppDestination
    data object SearchBarFullScreen : AppDestination
    data object RangeSliderFullScreen : AppDestination
    data object ExpandableSearchFullScreen : AppDestination
    data object CopySnippetFullScreen : AppDestination
    data object SheetHeaderFullScreen : AppDestination
}

/**
 * Main container hosting navigation between component screens.
 * Guarantees only one full-screen component is active at a time.
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier
) {
    var currentDestination by remember { mutableStateOf<AppDestination>(AppDestination.Home) }
    var showOtpBottomSheet by remember { mutableStateOf(false) }
    var showBillerBottomSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Handle hardware/gesture back button to return to catalog screen
    BackHandler(enabled = currentDestination != AppDestination.Home) {
        currentDestination = AppDestination.Home
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = currentDestination,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "ScreenTransition"
        ) { destination ->
            when (destination) {
                is AppDestination.Home -> {
                    HomeScreen(
                        onOpenOtpFullScreen = {
                            currentDestination = AppDestination.OtpFullScreen
                        },
                        onOpenOtpBottomSheet = {
                            showOtpBottomSheet = true
                        },
                        onOpenBillerSearchFullScreen = {
                            currentDestination = AppDestination.BillerSearchFullScreen
                        },
                        onOpenBillerSearchBottomSheet = {
                            showBillerBottomSheet = true
                        },
                        onOpenCalendarFullScreen = {
                            currentDestination = AppDestination.CalendarFullScreen
                        },
                        onOpenNumberCounterFullScreen = {
                            currentDestination = AppDestination.NumberCounterFullScreen
                        },
                        onOpenDialogFullScreen = {
                            currentDestination = AppDestination.DialogFullScreen
                        },
                        onOpenSearchUnavailableFullScreen = {
                            currentDestination = AppDestination.SearchUnavailableFullScreen
                        },
                        onOpenDateWheelFullScreen = {
                            currentDestination = AppDestination.DateWheelFullScreen
                        },
                        onOpenGradientCardFullScreen = {
                            currentDestination = AppDestination.GradientCardFullScreen
                        },
                        onOpenRacingBorderFullScreen = {
                            currentDestination = AppDestination.RacingBorderFullScreen
                        },
                        onOpenMotionLayoutFullScreen = {
                            currentDestination = AppDestination.MotionLayoutFullScreen
                        },
                        onOpenInvertedTextFullScreen = {
                            currentDestination = AppDestination.InvertedTextFullScreen
                        },
                        onOpenRedactedCardFullScreen = {
                            currentDestination = AppDestination.RedactedCardFullScreen
                        },
                        onOpenVerticalStepperFullScreen = {
                            currentDestination = AppDestination.VerticalStepperFullScreen
                        },
                        onOpenPrivacyTextFullScreen = {
                            currentDestination = AppDestination.PrivacyTextFullScreen
                        },
                        onOpenExpandableTextFullScreen = {
                            currentDestination = AppDestination.ExpandableTextFullScreen
                        },
                        onOpenFlightSeatFullScreen = {
                            currentDestination = AppDestination.FlightSeatFullScreen
                        },
                        onOpenFilterChipGroupFullScreen = {
                            currentDestination = AppDestination.FilterChipGroupFullScreen
                        },
                        onOpenStatusBadgeFullScreen = {
                            currentDestination = AppDestination.StatusBadgeFullScreen
                        },
                        onOpenLoadingButtonFullScreen = {
                            currentDestination = AppDestination.LoadingButtonFullScreen
                        },
                        onOpenShimmerFullScreen = {
                            currentDestination = AppDestination.ShimmerFullScreen
                        },
                        onOpenAlertBannerFullScreen = {
                            currentDestination = AppDestination.AlertBannerFullScreen
                        },
                        onOpenSearchBarFullScreen = {
                            currentDestination = AppDestination.SearchBarFullScreen
                        },
                        onOpenRangeSliderFullScreen = {
                            currentDestination = AppDestination.RangeSliderFullScreen
                        },
                        onOpenExpandableSearchFullScreen = {
                            currentDestination = AppDestination.ExpandableSearchFullScreen
                        },
                        onOpenCopySnippetFullScreen = {
                            currentDestination = AppDestination.CopySnippetFullScreen
                        },
                        onOpenSheetHeaderFullScreen = {
                            currentDestination = AppDestination.SheetHeaderFullScreen
                        }
                    )
                }

                is AppDestination.OtpFullScreen -> {
                    OtpScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        },
                        onVerificationSuccess = {
                            Toast.makeText(context, "OTP Verified Successfully!", Toast.LENGTH_LONG).show()
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.BillerSearchFullScreen -> {
                    BillerSearchScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.CalendarFullScreen -> {
                    CalendarScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.NumberCounterFullScreen -> {
                    NumberCounterScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.DialogFullScreen -> {
                    DialogScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.SearchUnavailableFullScreen -> {
                    SearchUnavailableScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.DateWheelFullScreen -> {
                    DateWheelScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.GradientCardFullScreen -> {
                    GradientCardScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.RacingBorderFullScreen -> {
                    RacingBorderScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.MotionLayoutFullScreen -> {
                    MotionLayoutCatalogScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.InvertedTextFullScreen -> {
                    InvertedTextScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.RedactedCardFullScreen -> {
                    RedactionDemoScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.VerticalStepperFullScreen -> {
                    VerticalStepperScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.PrivacyTextFullScreen -> {
                    PrivacyTextScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.ExpandableTextFullScreen -> {
                    ExpandableTextScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.FlightSeatFullScreen -> {
                    FlightSeatScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.FilterChipGroupFullScreen -> {
                    FilterChipGroupScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.StatusBadgeFullScreen -> {
                    StatusBadgeScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.LoadingButtonFullScreen -> {
                    LoadingButtonScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.ShimmerFullScreen -> {
                    ShimmerScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.AlertBannerFullScreen -> {
                    AlertBannerScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.SearchBarFullScreen -> {
                    SearchBarScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.RangeSliderFullScreen -> {
                    RangeSliderScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.ExpandableSearchFullScreen -> {
                    ExpandableSearchScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.CopySnippetFullScreen -> {
                    CopySnippetScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }

                is AppDestination.SheetHeaderFullScreen -> {
                    SheetHeaderScreen(
                        onNavigateBack = {
                            currentDestination = AppDestination.Home
                        }
                    )
                }
            }
        }

        // OTP Bottom Sheet overlay dialog
        if (showOtpBottomSheet) {
            OtpBottomSheet(
                onDismissRequest = { showOtpBottomSheet = false },
                onVerificationSuccess = {
                    showOtpBottomSheet = false
                    Toast.makeText(context, "OTP Verified via Bottom Sheet!", Toast.LENGTH_LONG).show()
                }
            )
        }

        // Searchable Biller List Bottom Sheet overlay dialog
        if (showBillerBottomSheet) {
            BillerSearchBottomSheet(
                onDismissRequest = { showBillerBottomSheet = false },
                onBillerSelected = { biller ->
                    showBillerBottomSheet = false
                    Toast.makeText(context, "Selected Biller: ${biller.name}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}

/**
 * Main component catalog screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    onOpenOtpFullScreen: () -> Unit,
    onOpenOtpBottomSheet: () -> Unit,
    onOpenBillerSearchFullScreen: () -> Unit,
    onOpenBillerSearchBottomSheet: () -> Unit,
    onOpenCalendarFullScreen: () -> Unit,
    onOpenNumberCounterFullScreen: () -> Unit,
    onOpenDialogFullScreen: () -> Unit,
    onOpenSearchUnavailableFullScreen: () -> Unit,
    onOpenDateWheelFullScreen: () -> Unit,
    onOpenGradientCardFullScreen: () -> Unit,
    onOpenRacingBorderFullScreen: () -> Unit,
    onOpenMotionLayoutFullScreen: () -> Unit,
    onOpenInvertedTextFullScreen: () -> Unit,
    onOpenRedactedCardFullScreen: () -> Unit,
    onOpenVerticalStepperFullScreen: () -> Unit,
    onOpenPrivacyTextFullScreen: () -> Unit,
    onOpenExpandableTextFullScreen: () -> Unit,
    onOpenFlightSeatFullScreen: () -> Unit,
    onOpenFilterChipGroupFullScreen: () -> Unit,
    onOpenStatusBadgeFullScreen: () -> Unit,
    onOpenLoadingButtonFullScreen: () -> Unit,
    onOpenShimmerFullScreen: () -> Unit,
    onOpenAlertBannerFullScreen: () -> Unit,
    onOpenSearchBarFullScreen: () -> Unit,
    onOpenRangeSliderFullScreen: () -> Unit,
    onOpenExpandableSearchFullScreen: () -> Unit,
    onOpenCopySnippetFullScreen: () -> Unit,
    onOpenSheetHeaderFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Components", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Component Library Showcase",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Select a component screen or dialog below to launch:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Card for Dual-Thumb Range Slider
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Dual-Thumb Range Slider",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Material 3 RangeSlider component configured for filtering numeric ranges such as price bounds and demographics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenRangeSliderFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Range Slider Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Expandable Search Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Expandable Search Bar",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "A search icon button that smoothly expands into a full-width search input bar upon tap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenExpandableSearchFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Expandable Search Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Copy-to-Clipboard Snippet Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Copy-to-Clipboard Snippet Card",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Code and text snippet display cards with built-in clipboard copy action and animated checkmark feedback.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenCopySnippetFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Copy Snippet Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Pill Drag Handle Bottom Sheet Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Pill Drag Handle Bottom Sheet Header",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Reusable bottom sheet header component featuring a pill drag handle, title, subtitle, and close button.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenSheetHeaderFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Sheet Header Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Scrollable Filter Chip Group
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Scrollable Filter Chip Group",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Wrapping chip group supporting single-selection and multi-selection with badge counters and check icons.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenFilterChipGroupFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Filter Chip Group Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Status Indicator Pill & Badge
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Status Indicator Pill & Badge",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Semantic status pills with indicator dots, contrast color containers, and live pulsing animation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenStatusBadgeFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Status Badge Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Async Loading Button
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Async Loading Button",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Buttons that handle async network tasks by morphing into spinners and transitioning to success or error icons.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenLoadingButtonFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Async Loading Button Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Shimmer / Skeleton Placeholder Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Shimmer / Skeleton Placeholder Box",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Reusable shimmer gradient sweep effect for placeholder loading states in lists, profiles, and media cards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenShimmerFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Shimmer Skeleton Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Inline Banner / Alert Notice
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Inline Banner / Alert Notice",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Contextual inline alert banners supporting semantic color variants, action buttons, and dismiss controls.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenAlertBannerFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Alert Banner Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Reusable Search Bar Widget
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Reusable Search Bar Widget",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Standalone OutlinedTextField search bar with leading search icon, clear button, and real-time filtering.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenSearchBarFullScreen,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Search Bar Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Interactive Flight Seat Selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Interactive Flight Seat Selection",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Dynamic cabin seating map supporting flexible backend layout strings ('2-3-2', '3-4-3', '5-5'), aisle gaps, tier pricing colors (Free, <₹500, >₹500), and seat detail popup modals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenFlightSeatFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Flight Seat Selector", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Expandable Read-More Text Showcase
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Expandable Read-More Text",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    Text(
                        text = "Collapsible long-form text component that automatically detects overflow using text layout measurement, displays 'Read More...' conditionally, and animates smooth height expansion.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenExpandableTextFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Expandable Text Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for PrivacyText Reusable Components Showcase
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "PrivacyText Reusable Components",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "Reusable components for masking sensitive data (bank accounts, emails, API keys, balances) with different styles (Inline Masked, Badge Tag, Card Banner, Tap-to-Reveal) and animation effects (Cross-Fade, Cipher Decramble, Slide Shutter, Blur & Alpha).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenPrivacyTextFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open PrivacyText Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Vertical Stepper Workflow Showcase
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Vertical Stepper Workflows",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Five sector-specific multi-step workflows (payments, utility service status, bill payments, loans, healthcare admission) with connecting lines, async loading states, and Next/Previous/Reset navigation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenVerticalStepperFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Vertical Stepper Workflows", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for iOS-Style Redacted Cards Showcase
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "iOS-Style Redacted Cards (.redacted)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    Text(
                        text = "Inspired by SwiftUI's .redacted(reason: .placeholder). Provides shimmer skeleton placeholder shapes for cards, avatars, and text fields with a live toggle switch.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenRedactedCardFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open iOS-Style Redacted Cards Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Inverted TextView Showcase Component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Inverted TextView (TextField & Inverted View)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Features a TextField and an inverted TextView. The inverted TextView is hidden initially and automatically appears in real-time as soon as you enter text.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenInvertedTextFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Inverted TextView Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Compose MotionLayout Animation Showcase
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "MotionLayout Animation Showcase (10 Demos)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "10 progressive MotionLayout examples ranging from Easy (morphing box, expanding search, collapsing header) to Max Difficulty (card deck swiper, 3D card flip, cyberpunk radar HUD).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenMotionLayoutFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open MotionLayout Showcase (10 Demos)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Reusable Racing Border Card Component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Racing Border Card (RacingBorderCard)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    Text(
                        text = "Production-grade card with a glowing racecar dot racing over the border track, leaving a trailing gradient tail behind it. Features play/pause controls, speed & trail length adjustments, and multiple UI themes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenRacingBorderFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Racing Border Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Reusable Gradient Border & Background Card Component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Gradient Border & Background Card (GradientBorderCard)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Production-grade, highly customizable card container with gradient background, gradient border, custom corner shapes, and 8 distinct production examples.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenGradientCardFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Gradient Card Showcase (8 Examples)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Date Wheel Picker Dialog Component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Date Wheel Picker Dialog (DateRangeWheelDialog)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Production-ready Date Wheel Picker Dialog matching target UI. Features From/To date sections, 3-wheel Month/Day/Year pickers with center snapping, and range validation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenDateWheelFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Date Wheel Picker Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for SearchUnavailableView (SwiftUI ContentUnavailableView.search Inspired)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "SearchUnavailableView (SwiftUI-Inspired)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "Production-grade, slot-based empty search state built on top of ContentUnavailableView. Includes 9 usage examples, MVI integration, and ModalBottomSheet support.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenSearchUnavailableFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open SearchUnavailableView Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Fully Slot-Based AppDialog Component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Fully Slot-Based AppDialog (Material 3 & SwiftUI)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Production-grade, fully slot-based dialog component with BasicAlertDialog. Supports 0 to multiple actions, scrollable content, and MVI DialogHost.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenDialogFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open AppDialog Showcase", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Animated Number Counter (Odometer) Component
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Animated Odometer Number Counter (AnimatedNumberCounter)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    Text(
                        text = "Production-grade vertical rolling odometer animation for prices, rewards, points, and counters. Supports 0..9999+, auto-ticker, and leading zero padding.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenNumberCounterFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Odometer Number Counter", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Travel Calendar Date Picker Component (Java 7 Date APIs, Dynamic Pricing, Koin)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Travel Calendar Date Picker (TravelDatePicker)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "Production-grade Compose date picker built strictly with Java 7 Date APIs (Date, Calendar). Supports single & round-trip ranges, dynamic Rupee (₹) pricing, and Koin DI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenCalendarFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Travel Calendar Date Picker", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for Searchable List Component (100 Unique Billers, Debounced Engine)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Generic Searchable List (SearchableList<T>)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Production-grade searchable list with 100 unique static biller records, precomputed search index, 250ms debounced filtering (built for 15,000 items), and zero flicker.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenBillerSearchFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Full Screen Searchable List", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }

                    OutlinedButton(
                        onClick = onOpenBillerSearchBottomSheet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Searchable List Bottom Sheet", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Card for OTP Verification Components
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "OTP Verification",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Production-grade MVI OTP verification component with Coroutines SystemClock timer, 6-digit input, and rate-limit handling.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onOpenOtpFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open Full Screen OTP", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }

                    OutlinedButton(
                        onClick = onOpenOtpBottomSheet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open OTP Bottom Sheet", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
