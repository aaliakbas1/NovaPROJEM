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
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.app.ui.components.GradientButton
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCreationInterestsScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    // Sample Interests Data
    val interests = listOf(
        "Seyahat", "Müzik", "Kariyer", "Sanat", "Kahve",
        "Kitaplar", "Spor", "Oyun", "Filmler", "Yemek Yapmak",
        "Parti", "Hayvanlar", "Doğa Yürüyüşü", "Fotoğrafçılık",
        "Moda", "Teknoloji", "Yazılım", "Dans", "Yoga"
    )

    var selectedInterests by remember { mutableStateOf(setOf<String>()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // Background Abstract Lines (Simulated with blurred boxes for now)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(y = (-100).dp)
                .size(400.dp, 200.dp)
                .background(NovaNeonPink.copy(alpha = 0.15f), CircleShape)
                .blur(80.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(y = 100.dp)
                .size(400.dp, 200.dp)
                .background(NovaElectricPurple.copy(alpha = 0.15f), CircleShape)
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
                    text = "Adım 4 / 6", // Adjusted step number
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
                    text = "Nelerden Hoşlanırsın?",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp
                )
                
                Text(
                    text = "Sana en uygun kişileri bulmamız için en az 3 ilgi alanı seç. Seçtikçe parlayacaklar!",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
                )

                // Interests FlowRow
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = Int.MAX_VALUE
                ) {
                    interests.forEach { interest ->
                        val isSelected = selectedInterests.contains(interest)
                        InterestChip(
                            text = interest,
                            isSelected = isSelected,
                            onClick = {
                                selectedInterests = if (isSelected) {
                                    selectedInterests - interest
                                } else {
                                    selectedInterests + interest
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }

            // Bottom Action Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                val buttonText = if (selectedInterests.isNotEmpty()) "Devam Et (${selectedInterests.size} Seçildi)" else "Devam Et"
                val context = androidx.compose.ui.platform.LocalContext.current
                
                GradientButton(
                    text = buttonText,
                    onClick = {
                        com.nova.app.data.CurrentUser.values = selectedInterests.toList()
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
fun InterestChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Dynamic Gradient based on selection (Simulating the different colors in the design)
    // For simplicity, we alternate or pick a nice gradient for selected state
    val selectedBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFEC4899), // Pink-500
            Color(0xFFA855F7)  // Purple-500
        )
    )

    val shadowModifier = if (isSelected) {
        Modifier.shadow(
            elevation = 16.dp,
            spotColor = NovaNeonPink,
            ambientColor = NovaElectricPurple,
            shape = CircleShape
        )
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .then(shadowModifier)
            .height(40.dp)
            .clip(CircleShape)
            .background(
                brush = if (isSelected) selectedBrush else SolidColor(Color.White.copy(alpha = 0.1f))
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.2f)
                ),
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp).padding(end = 4.dp)
                )
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
