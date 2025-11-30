package com.nova.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nova.app.ui.chat.ChatScreen
import com.nova.app.ui.home.HomeScreen
import com.nova.app.ui.profile.ProfileScreen
import com.nova.app.ui.components.NovaBottomNavigation
import com.nova.app.ui.notification.NotificationsScreen
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import com.nova.app.ui.theme.NovaNeonPink
import com.nova.app.ui.theme.NovaElectricPurple
import kotlinx.coroutines.delay

sealed class Screen(val route: String, val title: String, val icon: String) {
    object Home : Screen("home", "Keşfet", "🔥")
    object Chat : Screen("chat", "Sohbet", "💬")
    object Profile : Screen("profile", "Profil", "👤")
    object Conversation : Screen("conversation", "Sohbet Detay", "💬")
    object UserProfile : Screen("user_profile", "Kullanıcı Profili", "👤")
    object WallpaperSelection : Screen("wallpaper_selection", "Duvar Kağıdı", "🖼️")
    object EditProfile : Screen("edit_profile", "Profili Düzenle", "✏️")
    object ProfilePreview : Screen("profile_preview", "Profil Önizleme", "👀")
    object Notifications : Screen("notifications", "Aktiviteler", "🔔")
}

@Composable
fun MainScreen(
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    var showPlanSelection by remember { mutableStateOf(false) }
    var showAiPlan by remember { mutableStateOf(false) }
    var showPremium by remember { mutableStateOf(false) }
    var showToast by remember { mutableStateOf(false) }

    val mainViewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    var toastNotification by remember { mutableStateOf<com.nova.app.data.notification.Notification?>(null) }

    LaunchedEffect(Unit) {
        mainViewModel.toastEvent.collect { notification ->
            toastNotification = notification
            showToast = true
            delay(5000)
            showToast = false
            toastNotification = null
        }
    }

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            NovaBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onPremiumClick = { showPlanSelection = true }
            )
        }
    ) { innerPadding ->
        // Shared ViewModel for Chat Flow (Instantiated here to be in Composable scope)
        val chatViewModel: com.nova.app.ui.chat.ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Screen.Home.route) {
                
                composable(Screen.Home.route) {
                    HomeScreen(
                        onChatClick = { navController.navigate(Screen.Chat.route) },
                        onProfileClick = { navController.navigate(Screen.Profile.route) },
                        onPremiumClick = { showPremium = true }
                    )
                }
                composable(Screen.Chat.route) {
                    com.nova.app.ui.chat.ConnectionsScreen(
                        onChatClick = { navController.navigate(Screen.Conversation.route) },
                        onBack = { navController.popBackStack() },
                        onAiPlanClick = { showAiPlan = true }
                    )
                }
                composable(Screen.Conversation.route) {
                    ChatScreen(
                        onBack = { navController.popBackStack() },
                        onProfileClick = { navController.navigate(Screen.UserProfile.route) },
                        onWallpaperClick = { navController.navigate(Screen.WallpaperSelection.route) },
                        viewModel = chatViewModel, // Pass shared instance
                        onAiPlanClick = { showAiPlan = true }
                    )
                }
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onBack = { navController.popBackStack() },
                        onLogout = onLogout,
                        onEditProfile = { navController.navigate(Screen.EditProfile.route) },
                        onPreviewProfile = { navController.navigate(Screen.ProfilePreview.route) },
                        onAiPlanClick = { showAiPlan = true }
                    )
                }
                composable(Screen.UserProfile.route) {
                    com.nova.app.ui.profile.UserProfileScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.WallpaperSelection.route) {
                    com.nova.app.ui.chat.WallpaperSelectionScreen(
                        onBack = { navController.popBackStack() },
                        viewModel = chatViewModel // Pass shared instance
                    )
                }
                composable(Screen.EditProfile.route) {
                    com.nova.app.ui.profile.EditProfileScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.ProfilePreview.route) {
                    com.nova.app.ui.profile.UserProfileScreen(
                        onBack = { navController.popBackStack() },
                        isPreview = true
                    )
                }
                composable(Screen.Notifications.route) {
                    NotificationsScreen()
                }
            }

            // In-App Toast Notification (Floating above bottom bar)
            if (showToast) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 100.dp) // Float above bottom bar
                        .fillMaxWidth(0.9f)
                ) {
                    toastNotification?.let { notification ->
                        val (icon, _) = when (notification.type) {
                            com.nova.app.data.notification.NotificationType.LIKE -> Icons.Default.Favorite to NovaNeonPink
                            com.nova.app.data.notification.NotificationType.VISIT -> Icons.Default.Visibility to NovaElectricPurple
                            com.nova.app.data.notification.NotificationType.SUPER_LIKE -> Icons.Default.Star to androidx.compose.ui.graphics.Color(0xFFFFD700)
                            com.nova.app.data.notification.NotificationType.SYSTEM -> Icons.Default.Info to androidx.compose.ui.graphics.Color(0xFF3B82F6)
                        }

                        InAppToast(
                            icon = icon,
                            message = notification.content,
                            action = "Görüntüle",
                            onClick = { 
                                showToast = false
                                navController.navigate(Screen.Notifications.route)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showPremium) {
        com.nova.app.ui.premium.NovaStarsScreen(
            onDismiss = { showPremium = false }
        )
    }

    if (showAiPlan) {
        com.nova.app.ui.premium.NovaAiPlanScreen(
            onDismiss = { showAiPlan = false }
        )
    }

    if (showPlanSelection) {
        PlanSelectionDialog(
            onDismiss = { showPlanSelection = false },
            onGoldClick = {
                showPlanSelection = false
                showPremium = true
            },
            onAiClick = {
                showPlanSelection = false
                // Simulate purchase by updating local state (in real app, call repository)
                com.nova.app.data.CurrentUser.isAiSubscriber = true
                showAiPlan = true
            }
        )
    }
}

@Composable
fun PlanSelectionDialog(
    onDismiss: () -> Unit,
    onGoldClick: () -> Unit,
    onAiClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1A0526).copy(alpha = 0.9f))
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(NovaNeonPink.copy(alpha = 0.5f), NovaElectricPurple.copy(alpha = 0.5f))),
                    RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Bir Plan Seçin",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Nova Gold Option
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFD700).copy(alpha = 0.2f), Color(0xFFFFD700).copy(alpha = 0.05f))
                            )
                        )
                        .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onGoldClick)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFFFD700).copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👑", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Nova Stars", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Sınırsız Beğeni & Daha Fazlası", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nova AI Option
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(NovaNeonPink.copy(alpha = 0.2f), NovaElectricPurple.copy(alpha = 0.2f))
                            )
                        )
                        .border(
                            1.dp, 
                            Brush.horizontalGradient(listOf(NovaNeonPink, NovaElectricPurple)), 
                            RoundedCornerShape(16.dp)
                        )
                        .clickable(onClick = onAiClick)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(NovaNeonPink.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Nova AI", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Yapay Zeka Asistanı & Analiz", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                TextButton(onClick = onDismiss) {
                    Text("İptal", color = Color.White.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
fun InAppToast(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    action: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color.Black.copy(alpha = 0.4f)) // Frosted glass base
            .blur(radius = 10.dp) // Glass effect
            .border(
                1.dp,
                Brush.horizontalGradient(listOf(NovaNeonPink, NovaElectricPurple)),
                RoundedCornerShape(30.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp) // Inner padding
    ) {
        // Content Layer (on top of blur)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(NovaNeonPink.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, NovaNeonPink.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NovaNeonPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Message
                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            // Action
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = action,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
