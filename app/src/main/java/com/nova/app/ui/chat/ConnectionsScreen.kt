package com.nova.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nova.app.data.CurrentUser
import com.nova.app.data.Profile
import com.nova.app.data.mockProfiles
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink
import androidx.compose.runtime.*
import com.nova.app.data.ai.GeminiService
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString

@Composable
fun ConnectionsScreen(
    onChatClick: (String) -> Unit,
    onBack: () -> Unit, // Not used in bottom nav flow usually, but good for flexibility
    onAiPlanClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var showIcebreakerDialog by remember { mutableStateOf(false) }
    var icebreakerText by remember { mutableStateOf("") }
    var isGeneratingIcebreaker by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bağlantılar",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                
                // User Profile Icon (Settings)
                AsyncImage(
                    model = CurrentUser.imageUrl,
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp) // Space for Bottom Nav
            ) {
                // 2. New Matches Section
                item {
                    Column(modifier = Modifier.padding(vertical = 16.dp)) {
                        Text(
                            text = "Yeni Eşleşmeler (Henüz Konuşulmadı)",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // AI Starter
                            item {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(NovaNeonPink.copy(alpha = 0.2f), NovaElectricPurple.copy(alpha = 0.2f))
                                                )
                                            )
                                            .border(2.dp, NovaNeonPink, CircleShape)
                                            .clickable {
                                                if (!CurrentUser.isAiSubscriber) {
                                                    onAiPlanClick()
                                                } else if (!isGeneratingIcebreaker) {
                                                    isGeneratingIcebreaker = true
                                                    showIcebreakerDialog = true
                                                    scope.launch {
                                                        // Mock interests for now, in real app pass selected user's interests
                                                        val interests = listOf("Seyahat", "Müzik", "Fotoğrafçılık")
                                                        icebreakerText = GeminiService.generateIcebreaker(interests)
                                                        isGeneratingIcebreaker = false
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (CurrentUser.isAiSubscriber) Icons.Default.Bolt else Icons.Default.Lock,
                                            contentDescription = "AI Start",
                                            tint = NovaNeonPink,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (CurrentUser.isAiSubscriber) "AI ile\nBaşlat" else "AI Kilidi\nAç",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        lineHeight = 14.sp
                                    )
                                }
                            }

                            // Mock Matches
                            items(mockProfiles.take(4)) { profile ->
                                MatchCircle(profile = profile)
                            }
                        }
                    }
                }

                // 3. Chat List Section
                item {
                    Text(
                        text = "Sohbetler",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
                    )
                }

                // Mock Chats
                item {
                    ChatRow(
                        name = "Elena",
                        message = "Hahaha, cidden mi? Buna inanamıyorum! 😂",
                        time = "Şimdi",
                        isUnread = true,
                        imageUrl = null, // Placeholder
                        onClick = { onChatClick("Elena") }
                    )
                }
                item {
                    ChatRow(
                        name = "Murat",
                        message = "Evet, geçen yaz oradaydım. Harikaydı.",
                        time = "2s önce",
                        isUnread = false,
                        aiSuggestion = "Ona en sevdiği plajı sor.",
                        imageUrl = null,
                        onClick = { onChatClick("Murat") }
                    )
                }
                item {
                    ChatRow(
                        name = "Selin",
                        message = "Yarın görüşürüz o zaman!",
                        time = "Dün",
                        isUnread = false,
                        imageUrl = null,
                        onClick = { onChatClick("Selin") }
                    )
                }
            }
        }
    }

    if (showIcebreakerDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showIcebreakerDialog = false },
            title = { Text("AI Buz Kırıcı 🧊", color = Color.White) },
            text = {
                if (isGeneratingIcebreaker) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.material3.CircularProgressIndicator(color = NovaNeonPink)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Elena için (Seyahat, Müzik) açılış cümlesi hazırlanıyor...",
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    Text(icebreakerText, color = Color.White, fontSize = 16.sp)
                }
            },
            containerColor = Color(0xFF2D1B36),
            confirmButton = {
                if (!isGeneratingIcebreaker) {
                    androidx.compose.material3.Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(icebreakerText))
                            showIcebreakerDialog = false
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = NovaNeonPink)
                    ) {
                        Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kopyala", color = Color.White)
                    }
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showIcebreakerDialog = false }) {
                    Text("Kapat", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun MatchCircle(profile: Profile) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .border(2.dp, Color(0xFF3B82F6).copy(alpha = 0.8f), CircleShape) // Pulsing Blue (static for now)
        ) {
            AsyncImage(
                model = profile.imageUrl,
                contentDescription = profile.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = profile.name,
            color = Color.White,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ChatRow(
    name: String,
    message: String,
    time: String,
    isUnread: Boolean,
    aiSuggestion: String? = null,
    imageUrl: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .border(
                    if (isUnread) 2.dp else 0.dp,
                    if (isUnread) NovaNeonPink else Color.Transparent,
                    CircleShape
                )
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Gray) // Placeholder
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Content
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = time,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = message,
                color = if (isUnread) Color.White else Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            if (aiSuggestion != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI",
                        tint = NovaElectricPurple,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "AI Önerisi: $aiSuggestion",
                        color = NovaElectricPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (isUnread) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(NovaNeonPink, CircleShape)
            )
        }
    }
}
