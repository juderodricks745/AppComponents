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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
 * Example 9: Tinder Style Card Deck Swiper (Max Difficulty 🔴)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example9TinderCardSwiper(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val bgCard = createRefFor("bgCard")
        val mainCard = createRefFor("mainCard")
        val likeBadge = createRefFor("likeBadge")

        constrain(bgCard) {
            top.linkTo(parent.top, margin = 60.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(280.dp)
            height = Dimension.value(360.dp)
            scaleX = 0.92f
            scaleY = 0.92f
        }

        constrain(mainCard) {
            top.linkTo(parent.top, margin = 40.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(300.dp)
            height = Dimension.value(380.dp)
        }

        constrain(likeBadge) {
            top.linkTo(mainCard.top, margin = 20.dp)
            start.linkTo(mainCard.start, margin = 20.dp)
            alpha = 0f
        }
    }

    val endConstraints = ConstraintSet {
        val bgCard = createRefFor("bgCard")
        val mainCard = createRefFor("mainCard")
        val likeBadge = createRefFor("likeBadge")

        constrain(bgCard) {
            top.linkTo(parent.top, margin = 40.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(300.dp)
            height = Dimension.value(380.dp)
            scaleX = 1.0f
            scaleY = 1.0f
        }

        constrain(mainCard) {
            top.linkTo(parent.top, margin = 40.dp)
            start.linkTo(parent.start, margin = 220.dp)
            width = Dimension.value(300.dp)
            height = Dimension.value(380.dp)
            rotationZ = 28f
        }

        constrain(likeBadge) {
            top.linkTo(mainCard.top, margin = 20.dp)
            start.linkTo(mainCard.start, margin = 20.dp)
            alpha = 1f
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F1A))
            .padding(16.dp)
    ) {
        // Background Stacked Card
        Card(
            modifier = Modifier.layoutId("bgCard"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E30))
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("NEXT MATCH CARD", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 16.sp)
            }
        }

        // Foreground Active Swiping Card
        Card(
            modifier = Modifier.layoutId("mainCard"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFFF007F), Color(0xFF7F00FF), Color(0xFF101026))
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text("Elena Rostova, 26", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 24.sp)
                    Text("Lead UX Designer • Tokyo, Japan", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
            }
        }

        // LIKE Badge Overlay
        Box(
            modifier = Modifier
                .layoutId("likeBadge")
                .border(3.dp, Color(0xFF00E676), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("MATCH LIKE", fontWeight = FontWeight.Bold, color = Color(0xFF00E676), fontSize = 18.sp, letterSpacing = 2.sp)
        }
    }
}

/**
 * Example 10: Futuristic Cyberpunk Dashboard Morph (Max Difficulty 🔴)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example10CyberpunkDashboardMorph(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val gauge = createRefFor("gauge")
        val speedWidget = createRefFor("speedWidget")
        val shieldWidget = createRefFor("shieldWidget")
        val signalWidget = createRefFor("signalWidget")

        constrain(gauge) {
            top.linkTo(parent.top, margin = 20.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(90.dp)
            height = Dimension.value(90.dp)
        }

        constrain(speedWidget) {
            top.linkTo(gauge.bottom, margin = 20.dp)
            start.linkTo(parent.start, margin = 20.dp)
            width = Dimension.value(140.dp)
            height = Dimension.value(100.dp)
        }

        constrain(shieldWidget) {
            top.linkTo(gauge.bottom, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.value(140.dp)
            height = Dimension.value(100.dp)
        }

        constrain(signalWidget) {
            top.linkTo(speedWidget.bottom, margin = 16.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            height = Dimension.value(60.dp)
        }
    }

    val endConstraints = ConstraintSet {
        val gauge = createRefFor("gauge")
        val speedWidget = createRefFor("speedWidget")
        val shieldWidget = createRefFor("shieldWidget")
        val signalWidget = createRefFor("signalWidget")

        constrain(gauge) {
            top.linkTo(parent.top, margin = 20.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(200.dp)
            height = Dimension.value(200.dp)
            rotationZ = 360f
        }

        constrain(speedWidget) {
            top.linkTo(gauge.bottom, margin = 20.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            height = Dimension.value(64.dp)
        }

        constrain(shieldWidget) {
            top.linkTo(speedWidget.bottom, margin = 12.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            height = Dimension.value(64.dp)
        }

        constrain(signalWidget) {
            top.linkTo(shieldWidget.bottom, margin = 12.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            height = Dimension.value(64.dp)
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D001A))
            .padding(16.dp)
    ) {
        // Central Radar Gauge
        Box(
            modifier = Modifier
                .layoutId("gauge")
                .clip(CircleShape)
                .background(
                    Brush.sweepGradient(
                        listOf(Color(0xFF00E5FF), Color(0xFFFF007F), Color(0xFF7F00FF), Color(0xFF00E5FF))
                    )
                )
                .border(2.dp, Color(0xFF00E5FF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(if (progress > 0.5f) 64.dp else 28.dp))
        }

        // Speed Tile
        Card(
            modifier = Modifier.layoutId("speedWidget"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E0038))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.Center) {
                Text("WARP SPEED", fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF), fontSize = 11.sp)
                Text("9.8 Mach", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
            }
        }

        // Shield Tile
        Card(
            modifier = Modifier.layoutId("shieldWidget"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF28004D))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.Center) {
                Text("PLASMA SHIELD", fontWeight = FontWeight.Bold, color = Color(0xFFFF007F), fontSize = 11.sp)
                Text("100% ONLINE", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
            }
        }

        // Signal Status Bar
        Card(
            modifier = Modifier.layoutId("signalWidget"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF130024))
        ) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("QUANTUM COMM LINK", fontWeight = FontWeight.Bold, color = Color(0xFF00E676), fontSize = 12.sp)
                Text("CONNECTED 5G", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}
