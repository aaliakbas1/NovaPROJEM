package com.nova.app.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.filled.Info
import com.nova.app.data.notification.NotificationType
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun NotificationsScreen(
    viewModel: NotificationViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val notifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A0526)) // Deep Dark Purple Background
    ) {
        // 1. Background Atmosphere (Subtle Neon Flow)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            NovaElectricPurple.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // 2. Header Bar (Glassmorphic)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(70.dp)
                    .background(Color.Black.copy(alpha = 0.3f))
                    .blur(radius = 10.dp) // Frosted glass effect simulation
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Aktiviteler",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "Mark all as read",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { viewModel.markAllAsRead() }
                    )
                }
            }

            // 3. Main Notification List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp) // Space for bottom nav
            ) {
                if (isLoading) {
                    items(5) {
                        SkeletonNotificationItem()
                    }
                } else if (notifications.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Henüz bir aktivite yok.",
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                } else {
                    items(notifications) { notification ->
                        val (icon, color) = when (notification.type) {
                            NotificationType.LIKE -> Icons.Default.Favorite to NovaNeonPink
                            NotificationType.VISIT -> Icons.Default.Visibility to NovaElectricPurple
                            NotificationType.SUPER_LIKE -> Icons.Default.Star to Color(0xFFFFD700)
                            NotificationType.SYSTEM -> Icons.Default.Info to Color(0xFF3B82F6)
                        }
                        
                        NotificationItem(
                            icon = icon,
                            iconColor = color,
                            text = notification.content,
                            time = "Az önce", // Timestamp formatting needed
                            isUnread = !notification.isRead,
                            highlight = !notification.isRead
                        )
                        
                        if (!notification.isRead) {
                            LaunchedEffect(Unit) {
                                viewModel.markAsRead(notification.id)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    icon: ImageVector,
    iconColor: Color,
    text: String,
    time: String,
    isUnread: Boolean,
    highlight: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (highlight) NovaNeonPink.copy(alpha = 0.1f) 
                else Color.White.copy(alpha = 0.05f) // Subtle glass
            )
            .border(
                width = 1.dp,
                brush = if (highlight) Brush.horizontalGradient(listOf(NovaNeonPink.copy(alpha = 0.3f), Color.Transparent))
                        else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.1f), Color.Transparent)),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.2f))
                    .border(1.dp, iconColor.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text & Time
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = time,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }

            // Unread Dot
            if (isUnread) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(NovaNeonPink, CircleShape)
                )
            }
        }
    }
}
@Composable
fun SkeletonNotificationItem() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Icon Skeleton
            com.nova.app.ui.components.SkeletonBox(
                modifier = Modifier.size(48.dp),
                shape = CircleShape
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Text Skeleton
            Column(modifier = Modifier.weight(1f)) {
                com.nova.app.ui.components.SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(20.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                com.nova.app.ui.components.SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.3f)
                        .height(12.dp)
                )
            }
        }
    }
}
