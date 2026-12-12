package com.poc.appcomponents.motionlayout.mvi

/**
 * Difficulty tier for MotionLayout examples.
 */
enum class MotionDifficulty(val label: String, val badgeColorHex: Long) {
    EASY("Easy 🟢", 0xFF4CAF50),
    MEDIUM("Medium 🟡", 0xFFFF9800),
    HARD("Hard 🟠", 0xFFFF5722),
    MAX_DIFFICULTY("Max Difficulty 🔴", 0xFFE91E63)
}

/**
 * Data model representing a MotionLayout animation example.
 */
data class MotionExampleItem(
    val id: Int,
    val title: String,
    val difficulty: MotionDifficulty,
    val summary: String,
    val details: String,
    val keyFeatures: List<String>
)

val MOTION_EXAMPLES = listOf(
    MotionExampleItem(
        id = 1,
        title = "Basic Morphing Box & Card",
        difficulty = MotionDifficulty.EASY,
        summary = "Size, position, color, corner shape, and rotation transformation.",
        details = "Demonstrates fundamental MotionLayout constraint interpolation between start and end ConstraintSets.",
        keyFeatures = listOf("Position translation", "Size expansion", "Corner radius morphing", "Color tint shift")
    ),
    MotionExampleItem(
        id = 2,
        title = "Expanding Search Bar",
        difficulty = MotionDifficulty.EASY,
        summary = "Compact pill icon expanding into a full-width input container.",
        details = "Classic search bar expansion animating width, icon position, hint text visibility, and cancel button fade.",
        keyFeatures = listOf("Width constraint transition", "Alpha fade-in", "Icon alignment move", "Slot morphing")
    ),
    MotionExampleItem(
        id = 3,
        title = "Collapsing Profile Header",
        difficulty = MotionDifficulty.EASY,
        summary = "Large cover image & avatar collapsing into a compact top app bar.",
        details = "Simulates a collapsing header bar with avatar shrinking and title moving to toolbar position.",
        keyFeatures = listOf("Avatar scaling (80dp -> 36dp)", "Title translation", "Cover backdrop fade", "App bar snap")
    ),
    MotionExampleItem(
        id = 4,
        title = "FAB Speed Dial Menu",
        difficulty = MotionDifficulty.MEDIUM,
        summary = "Floating Action Button rotates 45° while 3 sub-action items fan out.",
        details = "Floating Action Button morphing into a close icon with staggered scaling and translation for sub-action buttons.",
        keyFeatures = listOf("45° FAB rotation", "Vertical fanning out", "Staggered keyframe scale", "Sub-action alpha fade")
    ),
    MotionExampleItem(
        id = 5,
        title = "Product Cart Add Morphing Button",
        difficulty = MotionDifficulty.MEDIUM,
        summary = "Add to Cart button morphs into an interactive quantity stepper with checkmark.",
        details = "Morphs a wide action button into a compact 3-part stepper counter with success state indicator.",
        keyFeatures = listOf("Width morphing", "Quantity stepper reveal", "Checkmark icon scale", "Background color transition")
    ),
    MotionExampleItem(
        id = 6,
        title = "Music Player Mini-to-Full Expansion",
        difficulty = MotionDifficulty.MEDIUM,
        summary = "Bottom floating mini-player expanding into a full-screen audio player HUD.",
        details = "Animates artwork enlargement, scrubber bar layout expansion, controls rearrangement, and background blur backdrop.",
        keyFeatures = listOf("Full-screen expansion", "Artwork thumbnail to large hero", "Track controls reveal", "Progress bar width expansion")
    ),
    MotionExampleItem(
        id = 7,
        title = "Parallax Arc Credit Card Flip",
        difficulty = MotionDifficulty.HARD,
        summary = "3D Card flip with parabolic arc path motion and transaction details slide-up.",
        details = "Uses arc path interpolation combined with 3D Y-axis rotation and parallax sliding content cards.",
        keyFeatures = listOf("Arc motion path", "3D Y-axis flip (0° -> 180°)", "Parallax card details reveal", "Chip shine keyframe")
    ),
    MotionExampleItem(
        id = 8,
        title = "Multi-Step Checkout Stepper",
        difficulty = MotionDifficulty.HARD,
        summary = "3-step checkout flow (Cart -> Shipping -> Payment) with active indicator node tracking.",
        details = "Tracks an active progress indicator node moving across step anchors with dynamic label highlights and form panel sliding.",
        keyFeatures = listOf("Multi-node tracking", "Form panel slide transition", "Active step highlight keyframe", "Step connector progress")
    ),
    MotionExampleItem(
        id = 9,
        title = "Tinder Style Card Deck Swiper",
        difficulty = MotionDifficulty.MAX_DIFFICULTY,
        summary = "Swipeable card deck with dynamic rotation, scale decay, and Like/Nope badges.",
        details = "Drag-driven MotionLayout animating card tilt angle, background card scaling, and alpha badge overlays.",
        keyFeatures = listOf("Interactive drag gesture binding", "Dynamic rotation angle", "Background card scale boost", "Like/Nope badge alpha fade")
    ),
    MotionExampleItem(
        id = 10,
        title = "Futuristic Cyberpunk Dashboard Morph",
        difficulty = MotionDifficulty.MAX_DIFFICULTY,
        summary = "Multi-element dashboard morphing between compact stats widgets and full HUD radar graph.",
        details = "Complex multi-target MotionLayout animating 6 simultaneous views with arc paths, keyframe scaling, and staggered text bounds.",
        keyFeatures = listOf("6 simultaneous layout targets", "Radar gauge expansion", "Arc motion curve", "Keyframe staggered timings", "HUD grid transition")
    )
)

/**
 * Immutable UI State for MotionLayout Showcase.
 */
data class MotionLayoutUiState(
    val examples: List<MotionExampleItem> = MOTION_EXAMPLES,
    val selectedExampleId: Int? = null,
    val animationProgress: Float = 0f,
    val isPlaying: Boolean = false,
    val isAutoPlaying: Boolean = false,
    val autoPlaySpeedMs: Int = 2000
)

/**
 * MVI Actions for MotionLayout screen.
 */
sealed interface MotionLayoutUiAction {
    data class OnSelectExample(val exampleId: Int?) : MotionLayoutUiAction
    data class OnUpdateProgress(val progress: Float) : MotionLayoutUiAction
    data object OnStartAnimation : MotionLayoutUiAction
    data object OnResetAnimation : MotionLayoutUiAction
    data object OnToggleAutoPlay : MotionLayoutUiAction
    data class OnSpeedChanged(val speedMs: Int) : MotionLayoutUiAction
    data class OnCardClicked(val exampleTitle: String) : MotionLayoutUiAction
}

/**
 * One-time side effects for MotionLayout screen.
 */
sealed interface MotionLayoutUiEffect {
    data class ShowToast(val message: String) : MotionLayoutUiEffect
}
