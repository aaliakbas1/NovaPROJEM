package com.nova.app.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nova.app.R
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink
import com.nova.app.data.CurrentUser

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserProfileScreen(
    onBack: () -> Unit,
    isPreview: Boolean = false // Added flag
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Data Source Logic
    val name = if (isPreview) CurrentUser.name else "Aras"
    val age = if (isPreview) CurrentUser.age else 27
    val bio = if (isPreview) CurrentUser.bio else "Gezmeyi, fotoğraf çekmeyi ve yeni yerler keşfetmeyi severim. 📸✈️\nKapadokya favorim!"
    val interests = if (isPreview) CurrentUser.values else listOf("Seyahat", "Fotoğrafçılık", "Kamp", "Müzik", "Kahve")
    val location = if (isPreview) "${CurrentUser.location} • Sizin Konumunuz" else "İstanbul • 2 km uzakta"
    val isVerified = if (isPreview) CurrentUser.isVerified else true
    val imageUrl = if (isPreview) CurrentUser.imageUrl else null // Use null for placeholder or actual URL logic

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // 1. Background Atmosphere
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Aurora Effects
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 100.dp, y = (-100).dp)
                    .size(400.dp)
                    .background(NovaElectricPurple.copy(alpha = 0.2f), CircleShape)
                    .blur(100.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (-100).dp)
                    .size(300.dp)
                    .background(NovaNeonPink.copy(alpha = 0.15f), CircleShape)
                    .blur(100.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp)
        ) {
            // 2. Hero Section (Photo)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
            ) {
                // Main Photo
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(R.drawable.ic_launcher_foreground) // Placeholder for Aras
                        .crossfade(true)
                        .build(),
                    contentDescription = "Profile Photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(Color.Gray) // Fallback color
                )

                // Top Nav (Transparent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIosNew,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { /* Report/Block Action */ },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = Color.White
                        )
                    }
                }

                // Info Layer (Glassmorphism)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.4f),
                                NovaElectricPurple.copy(alpha = 0.6f)
                            )
                        ))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.2f),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$name, $age",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (isVerified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = Color(0xFF3B82F6), // Blue
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = location,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Mid-Section Actions (Like/Message)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Like Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(
                            1.dp,
                            NovaNeonPink.copy(alpha = 0.5f),
                            RoundedCornerShape(50)
                        )
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = NovaNeonPink
                    )
                }

                // Message Button (Already chatting)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.linearGradient(listOf(NovaNeonPink, NovaElectricPurple))
                        )
                        .clickable { onBack() }, // Go back to chat
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Message",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mesaj Yaz",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 4. Bottom Content - Details
            
            // Bio Section
            ProfileSection(title = "Hakkımda") {
                Text(
                    text = bio,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }

            // Interests Section
            ProfileSection(title = "İlgi Alanları") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    interests.forEach { interest ->
                        GlowingInterestChip(text = interest)
                    }
                }
            }

            // Gallery Section
            ProfileSection(title = "Fotoğraflar") {
                // Mock Gallery Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GalleryPlaceholder(modifier = Modifier.weight(1f).aspectRatio(1f))
                        GalleryPlaceholder(modifier = Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
    }
}
