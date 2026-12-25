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
  - Month grid view with custom `CalendarDayCell` and `WeekdayHeader`.
  - `TravelDatePicker` and `TravelDateHeader` for check-in/check-out or range selection.
  - Robust date calculations and date utilities (`Java7DateUtils`).

### 2. Date Wheel (`datewheel`)
- **Description**: Drum-style wheel picker for dates, ranges, and custom values.
- **Key Features**:
  - `DateRangeWheelDialog` for selecting date ranges with spinning wheel selectors.
  - `SingleWheelPicker` and `DateWheelPicker`.
  - MVI architecture managed via `DateWheelViewModel`.

### 3. Dialogs (`dialog`)
- **Description**: Reusable, customizable dialog hosting and alert system.
- **Key Features**:
  - `AppDialog` and `DialogHost` for handling various dialog types (success, warning, confirmation, custom).
  - MVI state management through `DialogViewModel`.

### 4. Gradient Card (`gradientcard`)
- **Description**: Advanced visual cards featuring gradient borders and dynamic styling.
- **Key Features**:
  - `GradientBorderCard` with custom border strokes and glowing gradient effects.
  - Interactive configuration options in `GradientCardScreen`.

### 5. Inverted Text (`invertedtext`)
- **Description**: Visual text effect component with high-contrast background inversion.
- **Key Features**:
  - `InvertedTextScreen` showcasing blend modes and text masking.

### 6. Motion Layout & Animations (`motionlayout`)
- **Description**: Complex animation and transition catalog showcasing physics-based and keyframe motion in Compose.
- **Key Features**:
  - Catalog (`MotionLayoutCatalogScreen`) and Detail viewer (`MotionLayoutDetailScreen`).
  - Progressive difficulty examples: `EasyExamples`, `MediumExamples`, `HardExamples`, and `MaxDifficultyExamples`.

### 7. Animated Number Counter (`numbercounter`)
- **Description**: Smooth rolling digit counter for prices, scores, and statistics.
- **Key Features**:
  - `AnimatedNumberCounter` with vertical slot-machine style digit roll animations.

### 8. OTP & Verification (`otp`)
- **Description**: One-Time Password input and verification flow with bottom sheets.
- **Key Features**:
  - `OtpInputField` with auto-advancing focus.
  - `OtpBottomSheet` and countdown timer (`CountDownTimer`).

### 9. Privacy Text (`privacytext`)
- **Description**: Privacy text masking component for sensitive data (bank accounts, emails, API keys, balances).
- **Key Features**:
  - `PrivacyText` with multiple styles (Inline Masked, Badge Tag, Card Banner, Tap-to-Reveal).
  - Animation effects: Cross-Fade, Cipher Decramble, Slide Shutter, and Blur & Alpha.
  - `PrivacyTextScreen` showcasing configuration options and state management via `PrivacyTextViewModel`.

### 10. Racing Border (`racingborder`)
- **Description**: Continuous glowing border animation effect ("racing border").
- **Key Features**:
  - `RacingBorderCard` for attention-grabbing UI cards.

### 11. Redacted / Shimmer Loading Card (`redactedcard`)
- **Description**: Content placeholder loading animations (skeletons).
- **Key Features**:
  - `RedactedCard` and modifier extensions (`Redacted`).

### 12. Search & Content Unavailable (`search`)
- **Description**: Empty states and content unavailable views.
- **Key Features**:
  - `ContentUnavailableView` and `SearchUnavailableScreen`.

### 13. Searchable List & Biller Search (`searchablelist`)
- **Description**: High-performance searchable list with debouncing and filtering.
- **Key Features**:
  - `SearchEngine` for fuzzy search and indexing.
  - `BillerSearchScreen` and `BillerSearchBottomSheet`.

### 14. Expandable Read-More Text (`expandabletext`)
- **Description**: Collapsible long-form text component with automatic overflow detection and smooth height expansion.
- **Key Features**:
  - `ExpandableTextCard` with visual overflow detection (`hasVisualOverflow`) and conditional "Read More..." toggle.
  - Animated height expansion (`animateContentSize`) and configurable collapsed max lines.

### 15. Interactive Flight Seat Selection (`flightseat`)
- **Description**: Dynamic cabin seating map supporting flexible backend layout strings ('2-3-2', '3-4-3', '5-5'), aisle gaps, and tier pricing colors.
- **Key Features**:
  - `FlightSeatMap` dynamically parsing layout configuration strings with aisle spacing.
  - Color-coded seat tiers: Free (default), Less than ₹500 (<₹500), More than ₹500 (>₹500), Selected, and Occupied.
  - `SeatPopover` anchored to the tapped seat — a floating card with an arrow that touches that exact seat, placed below, above or beside it depending on the room available.
  - Seat details on one pipe-separated line (e.g. `Standard Seat (₹350)  |  Window Seat  |  Personal HD Screen  |  Extra Legroom (+6")`) instead of label/value rows.
  - Tapping a seat selects it outright, with no confirm step; tapping it again unselects it.
  - The popover is display-only — no Cancel/Confirm — and closes on a tap anywhere outside it, on scrolling the map, or on back.
  - Moving between seats animates as one card travelling: the old card slides off toward the new seat while the new one slides in from the old seat and grows out of the seat it points at.
  - Past the passenger count nothing is selected: an outside tap simply closes the popover. The limit snackbar appears only when there was no popover open to close.

### 16. Vertical Stepper (`stepper`)
- **Description**: Multi-step workflow component with vertical orientation.
- **Key Features**:
  - `VerticalStepperScreen` supporting step validation, expansion/collapse, and completion tracking.

---

## Getting Started

1. Open the project in **Android Studio** (Koala / Iguana or newer).
2. Sync project with Gradle files.
3. Run the `:app` module on an Android emulator or physical device.
4. Navigate through the `MainScreen` hub to test each component interactively.
