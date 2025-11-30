package com.nova.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nova.app.data.CurrentUser
import com.nova.app.domain.MatchAlgorithm
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun HomeScreen(
    onChatClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPremiumClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val profiles by viewModel.profiles.collectAsState()
    val filterOptions by viewModel.filterOptions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showFilters by remember { mutableStateOf(false) }
    var swipeCount by remember { mutableStateOf(0) }
    val dailyLimit = MatchAlgorithm.getDailySwipeLimit()
    val isLimitReached = swipeCount >= dailyLimit

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // 1. Background Atmosphere
        Box(modifier = Modifier.fillMaxSize()) {
            // Neon Halos
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-100).dp)
                    .size(500.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NovaElectricPurple.copy(alpha = 0.15f),
                                Color.Transparent
                            )
                        )
                    )
                    .blur(100.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-100).dp, y = 100.dp)
                    .size(400.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NovaNeonPink.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
                    .blur(100.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 2. Top Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo
                Text(
                    text = "Nova",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onProfileClick() } // Temporary access to profile via logo if icon is missing, or add icon
                )

                Row {
                    // Chat Icon
                    IconButton(
                        onClick = onChatClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email, // Using Email as Chat icon
                            contentDescription = "Chat",
                            tint = Color.White
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))

                    // Filter Icon
                    IconButton(
                        onClick = { showFilters = true },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = Color.White
                        )
                    }
                }
            }

            // Main Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = NovaNeonPink)
                } else if (profiles.isEmpty()) {
                    EmptyStateMessage()
                } else if (isLimitReached) {
                    LimitReachedState(onPremiumClick)
                } else {
                    // Card Stack
                    val currentProfile = profiles.first()
                    
                    Box(contentAlignment = Alignment.Center) {
                        // Background card (Depth effect)
                        if (profiles.size > 1) {
                            SwipeableCard(
                                profile = profiles[1],
                                onSwipeLeft = {},
                                onSwipeRight = {},
                                onDoubleTap = {},
                                onAiClick = {}, // Background card doesn't need action
                                modifier = Modifier
                                    .scale(0.95f)
                                    .offset(y = 20.dp) // Slight offset for stack look
                                    .alpha(0.6f)
                            )
                        }
                        
                        // Top card
                        SwipeableCard(
                            profile = currentProfile,
                            onSwipeLeft = { viewModel.onSwipeLeft(currentProfile) },
                            onSwipeRight = { viewModel.onSwipeRight(currentProfile) },
                            onDoubleTap = { viewModel.onSuperLike(currentProfile) },
                            onAiClick = onPremiumClick
                        )
                    }
                }
            }

            // 3. Floating Action Buttons
            if (!isLoading && profiles.isNotEmpty() && !isLimitReached) {
                val currentProfile = profiles.first()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp, start = 24.dp, end = 24.dp), // Space from bottom nav handled by parent scaffold padding usually, but here we might need extra if scaffold padding is applied to this screen
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pass Button (X)
                    FloatingActionButton(
                        onClick = { viewModel.onSwipeLeft(currentProfile) },
                        containerColor = Color.Transparent,
                        elevation = FloatingActionButtonDefaults.elevation(0.dp),
                        modifier = Modifier
                            .size(64.dp)
                            .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Pass",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Super Like (Star)
                    FloatingActionButton(
                        onClick = { viewModel.onSuperLike(currentProfile) },
                        containerColor = Color.Transparent,
                        elevation = FloatingActionButtonDefaults.elevation(8.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF3B82F6), Color(0xFF60A5FA))
                                ),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Super Like",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Like Button (Heart)
                    FloatingActionButton(
                        onClick = { viewModel.onSwipeRight(currentProfile) },
                        containerColor = Color.Transparent,
                        elevation = FloatingActionButtonDefaults.elevation(12.dp),
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NovaNeonPink, NovaElectricPurple)
                                ),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Like",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(100.dp)) // Placeholder space
            }
        }
    }

    if (showFilters) {
        FilterBottomSheet(
            currentFilters = filterOptions,
            onApplyFilters = { newFilters ->
                viewModel.updateFilters(newFilters)
            },
            onDismiss = { showFilters = false },
            onShowPremium = {
                showFilters = false
                onPremiumClick()
            }
        )
    }
}

@Composable
fun EmptyStateMessage() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Şimdilik bu kadar! \nYeni adaylar aranıyor...",
            color = Color.White,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Arama kriterlerini genişletmeyi dene.",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 14.sp
        )
    }
}

@Composable
fun LimitReachedState(onPremiumClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Günlük Limit Doldu!",
            color = NovaNeonPink,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Yarın tekrar gel veya Premium'a geç.",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onPremiumClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))),
                    RoundedCornerShape(50)
                )
        ) {
            Text("Premium Ol 💎", color = Color.White)
        }
    }
}
