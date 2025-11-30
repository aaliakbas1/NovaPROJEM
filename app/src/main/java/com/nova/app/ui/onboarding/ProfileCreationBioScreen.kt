package com.nova.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.app.ui.components.GradientButton
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink
import com.nova.app.data.ai.GeminiService
import com.nova.app.data.CurrentUser
import kotlinx.coroutines.launch

@Composable
fun ProfileCreationBioScreen(
    onBackClick: () -> Unit,
    onCompleteClick: () -> Unit
) {
    var bioText by remember { mutableStateOf("") }
    val maxCharCount = 500
    val scope = rememberCoroutineScope()
    var isGenerating by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // Background Abstract Lines (Simulated)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 100.dp, y = (-50).dp)
                .size(300.dp)
                .background(NovaElectricPurple.copy(alpha = 0.15f), CircleShape)
                .blur(80.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-100).dp)
                .size(300.dp)
                .background(NovaNeonPink.copy(alpha = 0.15f), CircleShape)
                .blur(80.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Text(
                    text = "Adım 5 / 6", // Updated step
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Seni Biraz Tanıyalım",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "Kendi cümlelerinle kim olduğunu, ne aradığını veya komik bir detayını anlat. Biyografiler sohbet başlatmak için harikadır!",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )

                // Main Glass Panel for Input
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f) // Take available space
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.linearGradient(
                                    colors = listOf(
                                        NovaElectricPurple.copy(alpha = 0.5f),
                                        NovaNeonPink.copy(alpha = 0.5f)
                                    )
                                )
                            ),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        OutlinedTextField(
                            value = bioText,
                            onValueChange = { if (it.length <= maxCharCount) bioText = it },
                            placeholder = { 
                                Text(
                                    "Buraya yazmaya başla... Örneğin: 'Hafta sonları doğa yürüyüşlerini severim, iyi bir kahveye asla hayır demem. Ciddi bir ilişki arıyorum.'",
                                    color = Color.White.copy(alpha = 0.4f)
                                ) 
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor = NovaNeonPink,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        
                        // Bottom Row: AI Button and Counter
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // AI Assistant Button
                            Surface(
                                onClick = { 
                                    if (!isGenerating) {
                                        isGenerating = true
                                        scope.launch {
                                            val generatedBio = GeminiService.generateBio(
                                                name = CurrentUser.name,
                                                age = CurrentUser.age,
                                                job = CurrentUser.jobTitle ?: "Belirtilmemiş",
                                                interests = CurrentUser.values
                                            )
                                            bioText = generatedBio
                                            isGenerating = false
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, NovaNeonPink.copy(alpha = 0.5f)),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    NovaNeonPink.copy(alpha = 0.2f),
                                                    NovaElectricPurple.copy(alpha = 0.2f)
                                                )
                                            )
                                        )
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = NovaNeonPink,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Yazılıyor...",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "AI",
                                            tint = NovaNeonPink,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "AI ile Yazmama Yardım Et ✨",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "${bioText.length} / $maxCharCount",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Bottom Action Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                val context = androidx.compose.ui.platform.LocalContext.current
                GradientButton(
                    text = "Profili Tamamla",
                    onClick = {
                        com.nova.app.data.CurrentUser.bio = bioText
                        com.nova.app.data.PreferenceManager.saveCurrentUser(context)
                        onCompleteClick()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
