package com.nova.app.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nova.app.R
import com.nova.app.data.CurrentUser
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink
import android.widget.Toast
import com.nova.app.data.ai.GeminiService
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit,
    onPreviewProfile: () -> Unit,
    onAiPlanClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    
    // UI States
    var showSettingsMenu by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showPreviewToast by remember { mutableStateOf(false) }
    
    // AI Analysis State
    val scope = rememberCoroutineScope()
    var aiAnalysis by remember { mutableStateOf<String?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }

    // Edit Profile States
    var editName by remember { mutableStateOf(CurrentUser.name) }
    var editBio by remember { mutableStateOf(CurrentUser.bio) }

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
                .padding(bottom = 100.dp) // Space for Bottom Nav
        ) {
            // 2. Hero Section (Photo)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp) // ~60% of screen height
            ) {
                // Main Photo
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(CurrentUser.imageUrl ?: R.drawable.ic_launcher_foreground) // Fallback
                        .crossfade(true)
                        .build(),
                    contentDescription = "Profile Photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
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
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    Box {
                        IconButton(
                            onClick = { showSettingsMenu = true },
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
                        
                        DropdownMenu(
                            expanded = showSettingsMenu,
                            onDismissRequest = { showSettingsMenu = false },
                            modifier = Modifier.background(Color(0xFF2D1B36))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Ayarlar", color = Color.White) },
                                onClick = { 
                                    showSettingsMenu = false 
                                    Toast.makeText(context, "Ayarlar yakında eklenecek! ⚙️", Toast.LENGTH_SHORT).show()
                                },
                                leadingIcon = { Icon(Icons.Default.Settings, null, tint = Color.White) }
                            )
                            DropdownMenuItem(
                                text = { Text("Gizlilik", color = Color.White) },
                                onClick = { 
                                    showSettingsMenu = false 
                                    Toast.makeText(context, "Gizlilik ayarları yakında! 🔒", Toast.LENGTH_SHORT).show()
                                },
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.White) }
                            )
                            Divider(color = Color.White.copy(alpha = 0.1f))
                            DropdownMenuItem(
                                text = { Text("Çıkış Yap", color = NovaNeonPink) },
                                onClick = { 
                                    showSettingsMenu = false
                                    onLogout() 
                                },
                                leadingIcon = { Icon(Icons.Default.ExitToApp, null, tint = NovaNeonPink) }
                            )
                        }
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
                                text = "${CurrentUser.name}, ${CurrentUser.age}",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (CurrentUser.isVerified) {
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
                            text = "${CurrentUser.location} • Aktif Şimdi",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Mid-Section Actions & AI
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Preview Button
                GlassActionButton(
                    icon = Icons.Outlined.RemoveRedEye,
                    text = "Önizle",
                    modifier = Modifier.weight(1f),
                    onClick = onPreviewProfile
                )

                // Edit Profile Button (Main)
                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.linearGradient(listOf(NovaNeonPink, NovaElectricPurple))
                            ),
                            RoundedCornerShape(50)
                        )
                        .clickable { onEditProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Profili Düzenle",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }

                // Share Button
                GlassActionButton(
                    icon = Icons.Outlined.Share,
                    text = "Paylaş",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val sendIntent: android.content.Intent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, "Nova'da beni bul! Kullanıcı adım: ${CurrentUser.name}")
                            type = "text/plain"
                        }
                        val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // AI Analysis Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NovaElectricPurple.copy(alpha = 0.3f),
                                NovaNeonPink.copy(alpha = 0.1f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        NovaElectricPurple.copy(alpha = 0.5f),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = !isAnalyzing) {
                        if (CurrentUser.isAiSubscriber) {
                            if (aiAnalysis == null) {
                                isAnalyzing = true
                                scope.launch {
                                    aiAnalysis = GeminiService.analyzeProfile()
                                    isAnalyzing = false
                                }
                            }
                        } else {
                            onAiPlanClick()
                        }
                    }
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = NovaNeonPink,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Yapay zeka profilini inceliyor...",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI",
                                tint = NovaNeonPink,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = aiAnalysis ?: "Nova AI Analizi: Profilin harika görünüyor! Detaylı analiz için tıkla ✨",
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // Refresh Button (Only show if analysis exists and not loading)
                    if (aiAnalysis != null && !isAnalyzing) {
                        IconButton(
                            onClick = {
                                isAnalyzing = true
                                scope.launch {
                                    aiAnalysis = GeminiService.analyzeProfile()
                                    isAnalyzing = false
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Yenile",
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 4. Bottom Content - Details
            
            // Bio Section
            ProfileSection(title = "Hakkımda") {
                Text(
                    text = CurrentUser.bio.ifEmpty { "Henüz bir biyografi yazılmadı." },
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
                    CurrentUser.values.forEach { interest ->
                        GlowingInterestChip(text = interest)
                    }
                    if (CurrentUser.values.isEmpty()) {
                         Text(
                            text = "Henüz ilgi alanı seçilmedi.",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Gallery Section
            ProfileSection(title = "Diğer Fotoğraflar") {
                // Mock Gallery Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GalleryPlaceholder(modifier = Modifier.weight(1f).aspectRatio(1f))
                        GalleryPlaceholder(modifier = Modifier.weight(1f).aspectRatio(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GalleryPlaceholder(modifier = Modifier.weight(1f).aspectRatio(1f))
                        GalleryPlaceholder(modifier = Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
        
        // Edit Profile Dialog
        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Profili Düzenle", color = Color.White) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("İsim", color = Color.White.copy(alpha = 0.7f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NovaNeonPink,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Biyografi", color = Color.White.copy(alpha = 0.7f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NovaNeonPink,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                    }
                },
                containerColor = Color(0xFF2D1B36),
                confirmButton = {
                    Button(
                        onClick = {
                            // In a real app, update ViewModel/Repository
                            CurrentUser.name = editName
                            CurrentUser.bio = editBio
                            showEditDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NovaNeonPink)
                    ) {
                        Text("Kaydet", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("İptal", color = Color.White)
                    }
                }
            )
        }

        // Preview Toast (Mock)
        if (showPreviewToast) {
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                showPreviewToast = false
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text("👀 Önizleme Modu: Profiliniz başkalarına böyle görünüyor.", color = Color.White)
            }
        }
    }
}

@Composable
fun GlassActionButton(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.05f))
            .border(
                1.dp,
                Color.White.copy(alpha = 0.1f),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ProfileSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            color = NovaElectricPurple,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        content()
    }
}

@Composable
fun GlowingInterestChip(text: String) {
    // Determine color based on text hash for variety (simple logic)
    val color = when (text.length % 4) {
        0 -> Color(0xFF3B82F6) // Blue
        1 -> Color(0xFFA855F7) // Purple
        2 -> Color(0xFFF59E0B) // Amber
        else -> Color(0xFFEC4899) // Pink
    }

    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.linearGradient(
                    colors = listOf(color.copy(alpha = 0.2f), color.copy(alpha = 0.1f))
                )
            )
            .border(
                1.dp,
                color.copy(alpha = 0.5f),
                RoundedCornerShape(50)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun GalleryPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Image,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.2f),
            modifier = Modifier.size(32.dp)
        )
    }
}
