package com.nova.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.app.ui.components.GradientButton
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun ProfileCreationBasicInfoScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var birthday by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Erkek") } // Default selection for demo
    val context = androidx.compose.ui.platform.LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // Background Glows
        Box(
            modifier = Modifier
                .offset(x = (-100).dp, y = (-100).dp)
                .size(300.dp)
                .background(NovaElectricPurple.copy(alpha = 0.2f), CircleShape)
                .blur(100.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 100.dp)
                .size(300.dp)
                .background(NovaNeonPink.copy(alpha = 0.2f), CircleShape)
                .blur(100.dp)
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
                    text = "Adım 3 / 6", // Consistent with previous screen's 2/6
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
                    text = "Temel Bilgiler",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "Seni tanımaları için bu alanları doldur.\nYaşın herkese açık gösterilecek.",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )

                // Main Glass Panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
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
                        .padding(24.dp)
                ) {
                    Column {
                        // Name Input
                        InputLabel(text = "Adın")
                        GlassInput(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Adını gir...",
                            icon = Icons.Default.Person
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))

                        // Birthday Input
                        InputLabel(text = "Doğum Günün")
                        GlassInput(
                            value = birthday,
                            onValueChange = { birthday = it },
                            placeholder = "GG / AA / YYYY",
                            icon = Icons.Default.CalendarToday
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))

                        // Location Input
                        InputLabel(text = "Konumun")
                        GlassInput(
                            value = location,
                            onValueChange = { location = it },
                            placeholder = "Şehir, Ülke",
                            icon = Icons.Default.LocationOn
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))

                        // Gender Selection
                        InputLabel(text = "Cinsiyetin")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GenderOption(
                                text = "Kadın",
                                selected = selectedGender == "Kadın",
                                onClick = { selectedGender = "Kadın" },
                                modifier = Modifier.weight(1f)
                            )
                            GenderOption(
                                text = "Erkek",
                                selected = selectedGender == "Erkek",
                                onClick = { selectedGender = "Erkek" },
                                modifier = Modifier.weight(1f)
                            )
                            GenderOption(
                                text = "Diğer",
                                selected = selectedGender == "Diğer",
                                onClick = { selectedGender = "Diğer" },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Bottom Action Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                GradientButton(
                    text = "Devam Et",
                    onClick = {
                        // Save Data
                        com.nova.app.data.CurrentUser.name = name
                        com.nova.app.data.CurrentUser.location = location
                        // Simple age calculation (approximate)
                        val year = birthday.takeLast(4).toIntOrNull() ?: 2000
                        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                        com.nova.app.data.CurrentUser.age = currentYear - year
                        
                        com.nova.app.data.PreferenceManager.saveCurrentUser(context)
                        onContinueClick()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun InputLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.8f),
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun GlassInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.4f)) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f)
            )
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White.copy(alpha = 0.05f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
            focusedBorderColor = NovaNeonPink.copy(alpha = 0.5f),
            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
            cursorColor = NovaNeonPink,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = true
    )
}

@Composable
fun GenderOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(
                brush = if (selected) {
                    Brush.linearGradient(
                        colors = listOf(NovaNeonPink, NovaElectricPurple)
                    )
                } else {
                    SolidColor(Color.White.copy(alpha = 0.05f))
                }
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (selected) Color.Transparent else Color.White.copy(alpha = 0.1f)
                ),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White.copy(alpha = if (selected) 1f else 0.6f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}
