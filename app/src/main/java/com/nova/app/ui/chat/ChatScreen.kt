package com.nova.app.ui.chat

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nova.app.data.CurrentUser
import com.nova.app.data.chat.Message
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun ChatScreen(
    onBack: () -> Unit,
    onProfileClick: () -> Unit = {},
    onWallpaperClick: () -> Unit = {},
    viewModel: ChatViewModel = viewModel(),
    onAiPlanClick: () -> Unit
) {
    val conversationName = "Ece Yılmaz" // Mock
    val isMuted by viewModel.isMuted.collectAsState()
    val isBlocked by viewModel.isBlocked.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val currentWallpaperIndex by viewModel.currentWallpaperIndex.collectAsState()
    
    var messageText by remember { mutableStateOf("") }
    
    // UI States
    var showMenu by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showMediaToast by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf("") }

    // Mock user ID for UI testing (replace with actual auth ID)
    val currentUserId = "current_user_id" 
    
    // Get current wallpaper colors
    val wallpaperColors = viewModel.availableWallpapers.getOrElse(currentWallpaperIndex) {
        listOf(Color(0xFF1A0526), Color(0xFF1A0526)) // Default fallback
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(wallpaperColors))
    ) {
        // 1. Background Atmosphere (Subtle Neon Flow)
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.dp)
                    .align(Alignment.CenterStart)
                    .offset(x = 100.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, NovaElectricPurple.copy(alpha = 0.2f), Color.Transparent)
                        )
                    )
                    .blur(10.dp)
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // 2. Header Bar (Glassmorphic)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(70.dp)
                    .background(Color.Black.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = Color.White)
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onProfileClick() }
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = conversationName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, "Options", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(Color(0xFF2D1B36))
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (isMuted) "Sesi Aç" else "Sessize Al", color = Color.White) },
                                onClick = { 
                                    showMenu = false
                                    viewModel.toggleMute()
                                    toastMessage = if (isMuted) "Sohbet Sesi Açıldı 🔔" else "Sohbet Sessize Alındı 🔕"
                                    showMediaToast = true 
                                },
                                leadingIcon = { 
                                    Icon(
                                        if (isMuted) Icons.Default.VolumeUp else Icons.Default.VolumeOff, 
                                        null, 
                                        tint = Color.White
                                    ) 
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Duvar Kağıdı", color = Color.White) },
                                onClick = { 
                                    showMenu = false
                                    onWallpaperClick()
                                },
                                leadingIcon = { Icon(Icons.Default.Wallpaper, null, tint = Color.White) }
                            )
                            DropdownMenuItem(
                                text = { Text("Güvenlik", color = Color.White) },
                                onClick = {
                                    showMenu = false
                                    showSecurityDialog = true
                                },
                                leadingIcon = { Icon(Icons.Outlined.Shield, null, tint = Color.White) }
                            )
                            DropdownMenuItem(
                                text = { Text("Sohbeti Sil", color = NovaNeonPink) },
                                onClick = { showMenu = false },
                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = NovaNeonPink) }
                            )
                        }
                    }
                }
            }


            // 3. Message Stream
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                reverseLayout = true,
                contentPadding = PaddingValues(bottom = 16.dp, top = 16.dp)
            ) {
                items(messages.reversed()) { message ->
                    PremiumMessageBubble(
                        message = message,
                        isUser = message.senderId == currentUserId
                    )
                }
            }

            // 4. Bottom AI & Input Area
            if (!isBlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    // A. AI Suggestion Bar (Pulsing)
                    val aiSuggestion by viewModel.aiSuggestion.collectAsState()
                    
                    if (aiSuggestion != null || !CurrentUser.isAiSubscriber) {
                        val infiniteTransition = rememberInfiniteTransition(label = "ai_pulse")
                        val alpha by infiniteTransition.animateFloat(
                            initialValue = 0.7f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1500),
                                repeatMode = RepeatMode.Reverse
                            ), label = "ai_alpha"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            NovaNeonPink.copy(alpha = 0.1f),
                                            NovaElectricPurple.copy(alpha = 0.1f)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    Brush.horizontalGradient(
                                        listOf(
                                            NovaNeonPink.copy(alpha = if (CurrentUser.isAiSubscriber) alpha else 0.3f),
                                            NovaElectricPurple.copy(alpha = if (CurrentUser.isAiSubscriber) alpha else 0.3f)
                                        )
                                    ),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { 
                                    if (CurrentUser.isAiSubscriber) {
                                        messageText = aiSuggestion ?: "" 
                                    } else {
                                        onAiPlanClick()
                                    }
                                }
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (CurrentUser.isAiSubscriber) Icons.Default.AutoAwesome else Icons.Default.Lock,
                                    contentDescription = "AI",
                                    tint = NovaNeonPink,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (CurrentUser.isAiSubscriber) 
                                        (aiSuggestion ?: "AI yanıtı hazırlanıyor...") 
                                    else 
                                        "🔒 AI Önerilerini Aç (Premium)",
                                    color = if (CurrentUser.isAiSubscriber) Color.White else Color.White.copy(alpha = 0.7f),
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // B. Input Field
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { 
                                toastMessage = "📷 Galeri Açılıyor... (Demo)"
                                showMediaToast = true 
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Add, "Add", tint = Color.White)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (messageText.isEmpty()) {
                                Text(
                                    text = "Bir mesaj yaz...",
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 14.sp
                                )
                            }
                            BasicTextField(
                                value = messageText,
                                onValueChange = { messageText = it },
                                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                                cursorBrush = SolidColor(NovaNeonPink),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        IconButton(
                            onClick = { 
                                if (messageText.isNotBlank()) {
                                    viewModel.sendMessage(messageText)
                                    messageText = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(NovaNeonPink, NovaElectricPurple)
                                    ),
                                    CircleShape
                                )
                                .shadow(elevation = 8.dp, shape = CircleShape, spotColor = NovaNeonPink)
                        ) {
                            Icon(Icons.Default.Send, "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            } else {
                // Blocked State Footer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.8f))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Bu kullanıcıyı engellediniz.", color = Color.Red)
                }
            }
        }
        
        // Dialogs & Toasts
        if (showSecurityDialog) {
            AlertDialog(
                onDismissRequest = { showSecurityDialog = false },
                title = { Text("Güvenlik Merkezi", color = Color.White) },
                text = { Text("Bu kullanıcı ile ilgili ne yapmak istiyorsunuz?", color = Color.White.copy(alpha = 0.8f)) },
                containerColor = Color(0xFF2D1B36),
                confirmButton = {
                    TextButton(onClick = { 
                        showSecurityDialog = false
                        viewModel.blockUser()
                        toastMessage = "Kullanıcı Engellendi 🚫"
                        showMediaToast = true
                    }) {
                        Text("Engelle", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        showSecurityDialog = false
                        showReportDialog = true
                    }) {
                        Text("Raporla", color = NovaNeonPink)
                    }
                }
            )
        }

        if (showReportDialog) {
            var reportReason by remember { mutableStateOf("") }
            var reportDetails by remember { mutableStateOf("") }
            val reasons = listOf("Spam", "Taciz", "Sahte Profil", "Diğer")

            AlertDialog(
                onDismissRequest = { showReportDialog = false },
                title = { Text("Kullanıcıyı Raporla", color = Color.White) },
                text = {
                    Column {
                        Text("Lütfen bir neden seçin:", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        reasons.forEach { reason ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { reportReason = reason }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = reportReason == reason,
                                    onClick = { reportReason = reason },
                                    colors = RadioButtonDefaults.colors(selectedColor = NovaNeonPink, unselectedColor = Color.White)
                                )
                                Text(reason, color = Color.White, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = reportDetails,
                            onValueChange = { reportDetails = it },
                            label = { Text("Detaylar (Opsiyonel)", color = Color.White.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NovaNeonPink,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                containerColor = Color(0xFF2D1B36),
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.reportUser(reportReason, reportDetails)
                            showReportDialog = false
                            toastMessage = "Rapor Gönderildi ✅"
                            showMediaToast = true
                        },
                        enabled = reportReason.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = NovaNeonPink)
                    ) {
                        Text("Gönder", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showReportDialog = false }) {
                        Text("İptal", color = Color.White)
                    }
                }
            )
        }
        
        if (showMediaToast) {
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                showMediaToast = false
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text(toastMessage, color = Color.White)
            }
        }
    }
}

@Composable
fun PremiumMessageBubble(message: Message, isUser: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 20.dp
                    )
                )
                .background(
                    if (isUser) {
                        Brush.horizontalGradient(
                            listOf(NovaNeonPink, NovaElectricPurple)
                        )
                    } else {
                        SolidColor(Color.White.copy(alpha = 0.1f)) // Frosted glass
                    }
                )
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(text = message.content, color = Color.White)
        }
    }
}
