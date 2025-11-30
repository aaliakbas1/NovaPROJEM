package com.nova.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.app.data.CurrentUser
import com.nova.app.ui.components.GradientButton
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun ProfileCreationDetailsScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    var height by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var zodiac by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // Background Effects
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 100.dp, y = (-50).dp)
                .size(300.dp)
                .background(NovaElectricPurple.copy(alpha = 0.2f), CircleShape)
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
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBackIosNew, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Adım 4 / 6",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Detaylar",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Seni daha yakından tanıyalım.",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )

                // Form
                GlassInput(
                    value = height,
                    onValueChange = { if (it.all { char -> char.isDigit() }) height = it },
                    placeholder = "Boyun (cm)",
                    icon = Icons.Default.Height
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                GlassInput(
                    value = education,
                    onValueChange = { education = it },
                    placeholder = "Eğitim Durumu / Okul",
                    icon = Icons.Default.School
                )
                Spacer(modifier = Modifier.height(16.dp))

                GlassInput(
                    value = zodiac,
                    onValueChange = { zodiac = it },
                    placeholder = "Burcun",
                    icon = Icons.Default.Star
                )
            }

            Box(modifier = Modifier.padding(24.dp)) {
                GradientButton(
                    text = "Devam Et",
                    onClick = {
                        CurrentUser.height = height
                        CurrentUser.education = education
                        CurrentUser.zodiac = zodiac
                        onContinueClick()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
