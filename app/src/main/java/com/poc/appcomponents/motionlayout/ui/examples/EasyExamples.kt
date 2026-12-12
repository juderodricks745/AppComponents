package com.poc.appcomponents.motionlayout.ui.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout

/**
 * Example 1: Basic Morphing Box & Card (Easy 🟢)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example1BasicMorphBox(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val box = createRefFor("box")
        constrain(box) {
            top.linkTo(parent.top, margin = 20.dp)
            start.linkTo(parent.start, margin = 20.dp)
            width = Dimension.value(90.dp)
            height = Dimension.value(90.dp)
        }
    }

    val endConstraints = ConstraintSet {
        val box = createRefFor("box")
        constrain(box) {
            bottom.linkTo(parent.bottom, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.value(220.dp)
            height = Dimension.value(160.dp)
            rotationZ = 180f
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .layoutId("box")
                .clip(RoundedCornerShape(lerpDp(12.dp, 32.dp, progress))),
            colors = CardDefaults.cardColors(
                containerColor = lerpColor(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.tertiary,
                    progress
                )
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (progress < 0.5f) "Start State\n90x90 dp" else "End State\n220x160 dp",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

/**
 * Example 2: Expanding Search Bar (Easy 🟢)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example2ExpandingSearchBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val searchBar = createRefFor("searchBar")
        val searchIcon = createRefFor("searchIcon")
        val hintText = createRefFor("hintText")
        val cancelIcon = createRefFor("cancelIcon")

        constrain(searchBar) {
            top.linkTo(parent.top, margin = 40.dp)
            start.linkTo(parent.start, margin = 20.dp)
            width = Dimension.value(52.dp)
            height = Dimension.value(52.dp)
        }

        constrain(searchIcon) {
            centerTo(searchBar)
        }

        constrain(hintText) {
            start.linkTo(searchIcon.end, margin = 8.dp)
            centerVerticallyTo(searchBar)
            alpha = 0f
        }

        constrain(cancelIcon) {
            end.linkTo(searchBar.end, margin = 12.dp)
            centerVerticallyTo(searchBar)
            alpha = 0f
        }
    }

    val endConstraints = ConstraintSet {
        val searchBar = createRefFor("searchBar")
        val searchIcon = createRefFor("searchIcon")
        val hintText = createRefFor("hintText")
        val cancelIcon = createRefFor("cancelIcon")

        constrain(searchBar) {
            top.linkTo(parent.top, margin = 40.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            height = Dimension.value(52.dp)
        }

        constrain(searchIcon) {
            start.linkTo(searchBar.start, margin = 16.dp)
            centerVerticallyTo(searchBar)
        }

        constrain(hintText) {
            start.linkTo(searchIcon.end, margin = 12.dp)
            centerVerticallyTo(searchBar)
            alpha = 1f
        }

        constrain(cancelIcon) {
            end.linkTo(searchBar.end, margin = 16.dp)
            centerVerticallyTo(searchBar)
            alpha = 1f
        }
    }

    var searchQuery by remember { mutableStateOf("") }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .layoutId("searchBar")
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(26.dp)
                )
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = progress),
                    shape = RoundedCornerShape(26.dp)
                )
        )

        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.layoutId("searchIcon")
        )

        Box(
            modifier = Modifier.layoutId("hintText"),
            contentAlignment = Alignment.CenterStart
        ) {
            if (searchQuery.isEmpty()) {
                Text(
                    text = "Search billers, cards, accounts...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }

        IconButton(
            onClick = { searchQuery = "" },
            modifier = Modifier.layoutId("cancelIcon")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Example 3: Collapsing Profile Header (Easy 🟢)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example3CollapsingProfileHeader(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val cover = createRefFor("cover")
        val avatar = createRefFor("avatar")
        val name = createRefFor("name")
        val subtitle = createRefFor("subtitle")

        constrain(cover) {
            top.linkTo(parent.top)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
            height = Dimension.value(180.dp)
        }

        constrain(avatar) {
            top.linkTo(cover.bottom, margin = (-40).dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(80.dp)
            height = Dimension.value(80.dp)
        }

        constrain(name) {
            top.linkTo(avatar.bottom, margin = 12.dp)
            centerHorizontallyTo(parent)
        }

        constrain(subtitle) {
            top.linkTo(name.bottom, margin = 4.dp)
            centerHorizontallyTo(parent)
            alpha = 1f
        }
    }

    val endConstraints = ConstraintSet {
        val cover = createRefFor("cover")
        val avatar = createRefFor("avatar")
        val name = createRefFor("name")
        val subtitle = createRefFor("subtitle")

        constrain(cover) {
            top.linkTo(parent.top)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
            height = Dimension.value(60.dp)
        }

        constrain(avatar) {
            start.linkTo(parent.start, margin = 16.dp)
            centerVerticallyTo(cover)
            width = Dimension.value(36.dp)
            height = Dimension.value(36.dp)
        }

        constrain(name) {
            start.linkTo(avatar.end, margin = 12.dp)
            centerVerticallyTo(cover)
        }

        constrain(subtitle) {
            start.linkTo(name.start)
            top.linkTo(name.bottom)
            alpha = 0f
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .layoutId("cover")
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF673AB7), Color(0xFF3F51B5), Color(0xFF00BCD4))
                    )
                )
        )

        Box(
            modifier = Modifier
                .layoutId("avatar")
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(if (progress < 0.5f) 44.dp else 22.dp)
            )
        }

        Text(
            text = "Sarah Jenkins",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (progress > 0.6f) Color.White else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.layoutId("name")
        )

        Text(
            text = "Senior Android Architect • San Francisco",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.layoutId("subtitle")
        )
    }
}

// Helpers for lerp
private fun lerpDp(start: Dp, stop: Dp, fraction: Float): Dp {
    return start + (stop - start) * fraction.coerceIn(0f, 1f)
}

private fun lerpColor(start: Color, stop: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + f * (stop.red - start.red),
        green = start.green + f * (stop.green - start.green),
        blue = start.blue + f * (stop.blue - start.blue),
        alpha = start.alpha + f * (stop.alpha - start.alpha)
    )
}
