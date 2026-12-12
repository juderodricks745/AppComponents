# AppComponents

A rich showcase Android application built with **Jetpack Compose** and **Kotlin**, demonstrating production-grade UI components, advanced animations, custom layouts, MVI (Model-View-Intent) architecture, and state management patterns.

---

## Architecture & Tech Stack

- **UI Toolkit**: Jetpack Compose & Material 3
- **Architecture Pattern**: MVI (Model-View-Intent) with Unidirectional Data Flow (UDF)
- **State Management**: Kotlin Coroutines & `StateFlow`
- **Navigation**: Compose Navigation / MainScreen Hub

---

## Component Catalog

### 1. Calendar (`calendar`)
- **Description**: A fully customizable travel date picker and calendar system.
- **Key Features**:
  - Month grid view with custom [CalendarDayCell](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/calendar/ui/CalendarDayCell.kt) and [WeekdayHeader](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/calendar/ui/WeekdayHeader.kt).
  - [TravelDatePicker](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/calendar/ui/TravelDatePicker.kt) and [TravelDateHeader](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/calendar/ui/TravelDateHeader.kt) for check-in/check-out or range selection.
  - Robust date calculations and date utilities ([Java7DateUtils](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/calendar/util/Java7DateUtils.kt)).

### 2. Date Wheel (`datewheel`)
- **Description**: Drum-style wheel picker for dates, ranges, and custom values.
- **Key Features**:
  - [DateRangeWheelDialog](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/datewheel/ui/DateRangeWheelDialog.kt) for selecting date ranges with spinning wheel selectors.
  - [SingleWheelPicker](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/datewheel/ui/SingleWheelPicker.kt) and [DateWheelPicker](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/datewheel/ui/DateWheelPicker.kt).
  - MVI architecture managed via [DateWheelViewModel](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/datewheel/viewmodel/DateWheelViewModel.kt).

### 3. Dialogs (`dialog`)
- **Description**: Reusable, customizable dialog hosting and alert system.
- **Key Features**:
  - [AppDialog](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/dialog/ui/AppDialog.kt) and [DialogHost](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/dialog/ui/DialogHost.kt) for handling various dialog types (success, warning, confirmation, custom).
  - MVI state management through [DialogViewModel](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/dialog/viewmodel/DialogViewModel.kt).

### 4. Gradient Card (`gradientcard`)
- **Description**: Advanced visual cards featuring gradient borders and dynamic styling.
- **Key Features**:
  - [GradientBorderCard](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/gradientcard/ui/GradientBorderCard.kt) with custom border strokes and glowing gradient effects.
  - Interactive configuration options in [GradientCardScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/gradientcard/ui/GradientCardScreen.kt).

### 5. Inverted Text (`invertedtext`)
- **Description**: Visual text effect component with high-contrast background inversion.
- **Key Features**:
  - [InvertedTextScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/invertedtext/ui/InvertedTextScreen.kt) showcasing blend modes and text masking.

### 6. Motion Layout & Animations (`motionlayout`)
- **Description**: Complex animation and transition catalog showcasing physics-based and keyframe motion in Compose.
- **Key Features**:
  - Catalog ([MotionLayoutCatalogScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/motionlayout/ui/MotionLayoutCatalogScreen.kt)) and Detail viewer ([MotionLayoutDetailScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/motionlayout/ui/MotionLayoutDetailScreen.kt)).
  - Progressive difficulty examples: [EasyExamples](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/motionlayout/ui/examples/EasyExamples.kt), [MediumExamples](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/motionlayout/ui/examples/MediumExamples.kt), [HardExamples](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/motionlayout/ui/examples/HardExamples.kt), and [MaxDifficultyExamples](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/motionlayout/ui/examples/MaxDifficultyExamples.kt).

### 7. Animated Number Counter (`numbercounter`)
- **Description**: Smooth rolling digit counter for prices, scores, and statistics.
- **Key Features**:
  - [AnimatedNumberCounter](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/numbercounter/ui/AnimatedNumberCounter.kt) with vertical slot-machine style digit roll animations.

### 8. OTP & Verification (`otp`)
- **Description**: One-Time Password input and verification flow with bottom sheets.
- **Key Features**:
  - [OtpInputField](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/otp/ui/OtpInputField.kt) with auto-advancing focus.
  - [OtpBottomSheet](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/otp/ui/OtpBottomSheet.kt) and countdown timer ([CountDownTimer](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/otp/timer/CountDownTimer.kt)).

### 9. Racing Border (`racingborder`)
- **Description**: Continuous glowing border animation effect ("racing border").
- **Key Features**:
  - [RacingBorderCard](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/racingborder/ui/RacingBorderCard.kt) for attention-grabbing UI cards.

### 10. Redacted / Shimmer Loading Card (`redactedcard`)
- **Description**: Content placeholder loading animations (skeletons).
- **Key Features**:
  - [RedactedCard](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/redactedcard/ui/RedactedCard.kt) and modifier extensions ([Redacted.kt](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/redactedcard/ui/Redacted.kt)).

### 11. Search & Content Unavailable (`search`)
- **Description**: Empty states and content unavailable views.
- **Key Features**:
  - [ContentUnavailableView](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/search/ui/ContentUnavailableView.kt) and [SearchUnavailableScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/search/ui/SearchUnavailableScreen.kt).

### 12. Searchable List & Biller Search (`searchablelist`)
- **Description**: High-performance searchable list with debouncing and filtering.
- **Key Features**:
  - [SearchEngine](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/searchablelist/engine/SearchEngine.kt) for fuzzy search and indexing.
  - [BillerSearchScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/searchablelist/ui/BillerSearchScreen.kt) and [BillerSearchBottomSheet](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/searchablelist/ui/BillerSearchBottomSheet.kt).

### 13. Vertical Stepper (`stepper`)
- **Description**: Multi-step workflow component with vertical orientation.
- **Key Features**:
  - [VerticalStepperScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/stepper/ui/VerticalStepperScreen.kt) supporting step validation, expansion/collapse, and completion tracking.

---

## Getting Started

1. Open the project in **Android Studio** (Koala / Iguana or newer).
2. Sync project with Gradle files.
3. Run the `:app` module on an Android emulator or physical device.
4. Navigate through the [MainScreen](file:///Users/juderodricks/Documents/POCProjects/Android/AppComponents/app/src/main/java/com/poc/appcomponents/ui/MainScreen.kt) hub to test each component interactively.
