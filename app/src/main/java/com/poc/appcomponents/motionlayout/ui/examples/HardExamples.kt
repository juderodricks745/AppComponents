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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingCart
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
 * Example 7: Parallax Arc Credit Card Flip (Hard 🟠)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example7CreditCardParallaxFlip(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val card = createRefFor("card")
        val details = createRefFor("details")

        constrain(card) {
            top.linkTo(parent.top, margin = 40.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(300.dp)
            height = Dimension.value(180.dp)
        }

        constrain(details) {
            top.linkTo(card.bottom, margin = 20.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            alpha = 0f
        }
    }

    val endConstraints = ConstraintSet {
        val card = createRefFor("card")
        val details = createRefFor("details")

        constrain(card) {
            top.linkTo(parent.top, margin = 120.dp)
            centerHorizontallyTo(parent)
            width = Dimension.value(320.dp)
            height = Dimension.value(190.dp)
            rotationY = 180f
        }

        constrain(details) {
            top.linkTo(card.bottom, margin = 28.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            alpha = 1f
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        // Metallic Payment Card
        Card(
            modifier = Modifier.layoutId("card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFD700), Color(0xFFFF9800), Color(0xFFFF5722))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PREMIUM PLATINUM", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                    }

                    Text(
                        text = if (progress > 0.5f) "•••• •••• •••• 8842" else "4532 •••• •••• 8842",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp,
                        letterSpacing = 2.sp
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("EXPIRES 12/28", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                        Text("CVV *** ", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
            }
        }

        // Parallax Details Panel
        Card(
            modifier = Modifier.layoutId("details"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("RECENT TRANSACTIONS", fontWeight = FontWeight.Bold, color = Color(0xFFFFD700), fontSize = 12.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Apple Store Online", color = Color.White, fontSize = 14.sp)
                    Text("-₹89,900", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Starbucks Coffee", color = Color.White, fontSize = 14.sp)
                    Text("-₹650", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

/**
 * Example 8: Multi-Step Checkout Stepper (Hard 🟠)
 */
@OptIn(ExperimentalMotionApi::class)
@Composable
fun Example8CheckoutStepper(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val startConstraints = ConstraintSet {
        val tracker = createRefFor("tracker")
        val step1Panel = createRefFor("step1Panel")
        val step2Panel = createRefFor("step2Panel")

        constrain(tracker) {
            top.linkTo(parent.top, margin = 40.dp)
            start.linkTo(parent.start, margin = 40.dp)
            width = Dimension.value(32.dp)
            height = Dimension.value(32.dp)
        }

        constrain(step1Panel) {
            top.linkTo(tracker.bottom, margin = 40.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            alpha = 1f
        }

        constrain(step2Panel) {
            top.linkTo(tracker.bottom, margin = 40.dp)
            start.linkTo(parent.end, margin = 20.dp)
            width = Dimension.value(300.dp)
            alpha = 0f
        }
    }

    val endConstraints = ConstraintSet {
        val tracker = createRefFor("tracker")
        val step1Panel = createRefFor("step1Panel")
        val step2Panel = createRefFor("step2Panel")

        constrain(tracker) {
            top.linkTo(parent.top, margin = 40.dp)
            end.linkTo(parent.end, margin = 40.dp)
            width = Dimension.value(32.dp)
            height = Dimension.value(32.dp)
        }

        constrain(step1Panel) {
            top.linkTo(tracker.bottom, margin = 40.dp)
            end.linkTo(parent.start, margin = 20.dp)
            width = Dimension.value(300.dp)
            alpha = 0f
        }

        constrain(step2Panel) {
            top.linkTo(tracker.bottom, margin = 40.dp)
            start.linkTo(parent.start, margin = 20.dp)
            end.linkTo(parent.end, margin = 20.dp)
            width = Dimension.fillToConstraints
            alpha = 1f
        }
    }

    MotionLayout(
        start = startConstraints,
        end = endConstraints,
        progress = progress,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        // Step Tracker Circle
        Box(
            modifier = Modifier
                .layoutId("tracker")
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (progress > 0.5f) Icons.Default.Lock else Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }

        // Step 1 Panel
        Card(
            modifier = Modifier.layoutId("step1Panel"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("STEP 1: SHOPPING CART", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Review your selected items before proceeding to secure payment.", style = MaterialTheme.typography.bodySmall)
                Text("Total: ₹4,999 • 2 Items", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        // Step 2 Panel
        Card(
            modifier = Modifier.layoutId("step2Panel"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("STEP 2: PAYMENT & ADDRESS", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                Text("Enter credit card or UPI details to finalize purchase.", style = MaterialTheme.typography.bodySmall)
                Text("Shipping to: 42 Silicon Valley, CA", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
