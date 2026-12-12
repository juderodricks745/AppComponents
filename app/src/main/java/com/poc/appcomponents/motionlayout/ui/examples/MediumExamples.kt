package com.poc.appcomponents.motionlayout.ui.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout

/**
 * Example 4: FAB Speed Dial Menu (Medium 🟡)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example4FabSpeedDial(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val fab = createRefFor("fab")
        val sub1 = createRefFor("sub1")
        val sub2 = createRefFor("sub2")
        val sub3 = createRefFor("sub3")

        constrain(fab) {
            bottom.linkTo(parent.bottom, margin = 24.dp)
            end.linkTo(parent.end, margin = 24.dp)
            width = Dimension.value(56.dp)
            height = Dimension.value(56.dp)
        }

        constrain(sub1) {
            centerTo(fab)
            alpha = 0f
        }
        constrain(sub2) {
            centerTo(fab)
            alpha = 0f
        }
        constrain(sub3) {
            centerTo(fab)
            alpha = 0f
        }
    }

    val endConstraints = ConstraintSet {
        val fab = createRefFor("fab")
        val sub1 = createRefFor("sub1")
        val sub2 = createRefFor("sub2")
        val sub3 = createRefFor("sub3")

        constrain(fab) {
            bottom.linkTo(parent.bottom, margin = 24.dp)
            end.linkTo(parent.end, margin = 24.dp)
            width = Dimension.value(56.dp)
            height = Dimension.value(56.dp)
            rotationZ = 45f
        }

        constrain(sub1) {
            bottom.linkTo(fab.top, margin = 16.dp)
            centerHorizontallyTo(fab)
            width = Dimension.value(44.dp)
            height = Dimension.value(44.dp)
            alpha = 1f
        }

        constrain(sub2) {
            bottom.linkTo(sub1.top, margin = 12.dp)
            centerHorizontallyTo(fab)
            width = Dimension.value(44.dp)
            height = Dimension.value(44.dp)
            alpha = 1f
        }

        constrain(sub3) {
            bottom.linkTo(sub2.top, margin = 12.dp)
            centerHorizontallyTo(fab)
            width = Dimension.value(44.dp)
            height = Dimension.value(44.dp)
            alpha = 1f
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        // Sub action 3
        Box(
            modifier = Modifier
                .layoutId("sub3")
                .clip(CircleShape)
                .background(Color(0xFFE91E63)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }

        // Sub action 2
        Box(
            modifier = Modifier
                .layoutId("sub2")
                .clip(CircleShape)
                .background(Color(0xFFFF9800)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }

        // Sub action 1
        Box(
            modifier = Modifier
                .layoutId("sub1")
                .clip(CircleShape)
                .background(Color(0xFF4CAF50)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }

        // Main FAB
        Box(
            modifier = Modifier
                .layoutId("fab")
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Expand Actions",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * Example 5: Product Cart Add Morphing Button (Medium 🟡)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example5ProductCartAddButton(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val button = createRefFor("button")
        val addText = createRefFor("addText")
        val counterContent = createRefFor("counterContent")

        constrain(button) {
            bottom.linkTo(parent.bottom, margin = 40.dp)
            start.linkTo(parent.start, margin = 24.dp)
            end.linkTo(parent.end, margin = 24.dp)
            width = Dimension.fillToConstraints
            height = Dimension.value(54.dp)
        }

        constrain(addText) {
            centerTo(button)
            alpha = 1f
        }

        constrain(counterContent) {
            centerTo(button)
            alpha = 0f
        }
    }

    val endConstraints = ConstraintSet {
        val button = createRefFor("button")
        val addText = createRefFor("addText")
        val counterContent = createRefFor("counterContent")

        constrain(button) {
            bottom.linkTo(parent.bottom, margin = 40.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(180.dp)
            height = Dimension.value(54.dp)
        }

        constrain(addText) {
            centerTo(button)
            alpha = 0f
        }

        constrain(counterContent) {
            centerTo(button)
            alpha = 1f
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .layoutId("button")
                .clip(RoundedCornerShape(27.dp))
                .background(
                    if (progress > 0.5f) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.primary
                )
        )

        Row(
            modifier = Modifier.layoutId("addText"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
            Text(
                text = "Add to Cart • ₹1,499",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Row(
            modifier = Modifier.layoutId("counterContent"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "3 items added",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 14.sp
            )
        }
    }
}

/**
 * Example 6: Music Player Mini-to-Full Motion (Medium 🟡)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example6MusicPlayerMiniToFull(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val container = createRefFor("container")
        val artwork = createRefFor("artwork")
        val title = createRefFor("title")
        val playBtn = createRefFor("playBtn")

        constrain(container) {
            bottom.linkTo(parent.bottom, margin = 16.dp)
            start.linkTo(parent.start, margin = 16.dp)
            end.linkTo(parent.end, margin = 16.dp)
            width = Dimension.fillToConstraints
            height = Dimension.value(64.dp)
        }

        constrain(artwork) {
            start.linkTo(container.start, margin = 8.dp)
            centerVerticallyTo(container)
            width = Dimension.value(48.dp)
            height = Dimension.value(48.dp)
        }

        constrain(title) {
            start.linkTo(artwork.end, margin = 12.dp)
            centerVerticallyTo(container)
        }

        constrain(playBtn) {
            end.linkTo(container.end, margin = 12.dp)
            centerVerticallyTo(container)
        }
    }

    val endConstraints = ConstraintSet {
        val container = createRefFor("container")
        val artwork = createRefFor("artwork")
        val title = createRefFor("title")
        val playBtn = createRefFor("playBtn")

        constrain(container) {
            top.linkTo(parent.top, margin = 40.dp)
            bottom.linkTo(parent.bottom, margin = 40.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            height = Dimension.fillToConstraints
        }

        constrain(artwork) {
            top.linkTo(container.top, margin = 32.dp)
            centerHorizontallyTo(container)
            width = Dimension.value(220.dp)
            height = Dimension.value(220.dp)
        }

        constrain(title) {
            top.linkTo(artwork.bottom, margin = 24.dp)
            centerHorizontallyTo(container)
        }

        constrain(playBtn) {
            top.linkTo(title.bottom, margin = 32.dp)
            centerHorizontallyTo(container)
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        Card(
            modifier = Modifier.layoutId("container"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {}

        Box(
            modifier = Modifier
                .layoutId("artwork")
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFF007F), Color(0xFF7F00FF))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (progress > 0.5f) 72.dp else 24.dp)
            )
        }

        Column(
            modifier = Modifier.layoutId("title"),
            horizontalAlignment = if (progress > 0.5f) Alignment.CenterHorizontally else Alignment.Start
        ) {
            Text(
                text = "Cyberpunk Synthwave",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = if (progress > 0.5f) 20.sp else 14.sp
            )
            Text(
                text = "Midnight Neon • 3:45",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }

        Box(
            modifier = Modifier
                .layoutId("playBtn")
                .clip(CircleShape)
                .background(Color(0xFF00E5FF))
                .padding(if (progress > 0.5f) 18.dp else 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
