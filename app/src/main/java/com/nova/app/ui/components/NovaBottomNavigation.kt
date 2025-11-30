package com.nova.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nova.app.ui.Screen
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun NovaBottomNavigation(
    currentRoute: String?,
    onNavigate: (Screen) -> Unit,
    onPremiumClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp) // Floating effect
            .height(80.dp) // Taller to accommodate floating center button
    ) {
        // 1. Glassmorphic Bar Background
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.Black.copy(alpha = 0.6f)) // Semi-transparent dark
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NovaElectricPurple.copy(alpha = 0.5f), // Top rim light
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                )
                .blur(radius = 0.dp) // Blur handled by background usually, but here simulating glass
        ) {
            // Icons Row
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Icons
                NavIcon(
                    icon = Icons.Outlined.Explore, // Compass/Cards
                    isSelected = currentRoute == Screen.Home.route,
                    onClick = { onNavigate(Screen.Home) }
                )
                NavIcon(
                    icon = Icons.Outlined.ChatBubbleOutline, // Matches
                    isSelected = currentRoute == Screen.Chat.route,
                    onClick = { onNavigate(Screen.Chat) }
                )

                Spacer(modifier = Modifier.width(48.dp)) // Space for Center Button

                // Right Icons
                NavIcon(
                    icon = Icons.Outlined.Notifications,
                    isSelected = currentRoute == Screen.Notifications.route,
                    onClick = { onNavigate(Screen.Notifications) }
                )
                NavIcon(
                    icon = Icons.Default.Person,
                    isSelected = currentRoute == Screen.Profile.route,
                    onClick = { onNavigate(Screen.Profile) }
                )
            }
        }

        // 2. Center Premium Button (Floating)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 4.dp) // Slightly embedded but floating
        ) {
            PulsingPremiumButton(onClick = onPremiumClick)
        }
    }
}

@Composable
fun NavIcon(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f)
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
        
        if (isSelected) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(NovaNeonPink, CircleShape)
                    // .shadow(4.dp, CircleShape, spotColor = NovaNeonPink) // spotColor might be API 28+ or specific compose version
            )
        }
    }
}

@Composable
fun PulsingPremiumButton(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .size(64.dp)
            .scale(scale)
            // .shadow(16.dp, CircleShape, spotColor = NovaElectricPurple.copy(alpha = 0.5f))
            .shadow(16.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(NovaNeonPink, NovaElectricPurple)
                )
            )
            .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Diamond, // Crown or Diamond
            contentDescription = "Premium",
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}
