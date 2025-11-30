package com.nova.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.app.data.FilterOptions
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    currentFilters: FilterOptions,
    onApplyFilters: (FilterOptions) -> Unit,
    onDismiss: () -> Unit,
    onShowPremium: () -> Unit
) {
    var isAiEnabled by remember { mutableStateOf(currentFilters.isAiEnabled) }
    var genderPreference by remember { mutableStateOf(currentFilters.genderPreference) }
    var ageRange by remember { mutableStateOf(currentFilters.ageRange) }
    var maxDistance by remember { mutableStateOf(currentFilters.maxDistance) }
    
    // Premium Filters State
    var heightRange by remember { mutableStateOf(150f..190f) }
    var selectedZodiacs by remember { mutableStateOf(emptyList<String>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A0526).copy(alpha = 0.95f), // Dark, semi-transparent
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
            )
        }
    ) {
        // Neon Contour at Top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, NovaNeonPink, NovaElectricPurple, Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tercihlerini Ayarla",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                TextButton(onClick = {
                    // Reset Logic
                    isAiEnabled = true
                    genderPreference = "All"
                    ageRange = 18f..50f
                    maxDistance = 50f
                    heightRange = 150f..190f
                    selectedZodiacs = emptyList()
                }) {
                    Text("Sıfırla", color = NovaElectricPurple)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // A. AI Smart Filter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, NovaNeonPink.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = NovaNeonPink,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Nova AI Akıllı Eşleştirme",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Yapay zeka senin tipini öğrensin.",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                    Switch(
                        checked = isAiEnabled,
                        onCheckedChange = { isAiEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NovaNeonPink,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.DarkGray
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // B. Gender Selection
            Text("Kimi Gösterelim?", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val genders = listOf("Kadınlar" to "Female", "Erkekler" to "Male", "Herkes" to "All")
                genders.forEach { (label, value) ->
                    val isSelected = genderPreference == value
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) Brush.horizontalGradient(listOf(NovaNeonPink, NovaElectricPurple))
                                else SolidColor(Color.White.copy(alpha = 0.05f))
                            )
                            .clickable { genderPreference = value },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // C. Age Range
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Yaş Aralığı", color = Color.White, fontSize = 14.sp)
                Text(
                    "${ageRange.start.toInt()} - ${ageRange.endInclusive.toInt()}",
                    color = NovaNeonPink,
                    fontWeight = FontWeight.Bold
                )
            }
            RangeSlider(
                value = ageRange,
                onValueChange = { ageRange = it },
                valueRange = 18f..60f,
                colors = SliderDefaults.colors(
                    thumbColor = NovaNeonPink,
                    activeTrackColor = NovaNeonPink,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // D. Distance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Maksimum Mesafe", color = Color.White, fontSize = 14.sp)
                Text(
                    "${maxDistance.toInt()} km",
                    color = NovaNeonPink,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = maxDistance,
                onValueChange = { maxDistance = it },
                valueRange = 5f..150f,
                colors = SliderDefaults.colors(
                    thumbColor = NovaNeonPink,
                    activeTrackColor = NovaNeonPink,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // E. Premium Filters (Always Visible & Interactive)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Gelişmiş Filtreler", color = NovaNeonPink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (!com.nova.app.data.CurrentUser.isPremium) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.Lock, "Premium", tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            // Height Filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Boy Aralığı", color = Color.White, fontSize = 12.sp)
                Text(
                    "${heightRange.start.toInt()} - ${heightRange.endInclusive.toInt()} cm",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
            RangeSlider(
                value = heightRange,
                onValueChange = { heightRange = it },
                valueRange = 140f..220f,
                colors = SliderDefaults.colors(thumbColor = NovaNeonPink, activeTrackColor = NovaNeonPink)
            )
            
            // Zodiac Filter
            Text("Burçlar", color = Color.White, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Koç", "Boğa", "İkizler", "Yengeç", "Aslan", "Başak").forEach { zodiac ->
                    val isSelected = selectedZodiacs.contains(zodiac)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedZodiacs = if (isSelected) selectedZodiacs - zodiac else selectedZodiacs + zodiac
                        },
                        label = { Text(zodiac) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NovaNeonPink,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 4. Bottom CTA
            Button(
                onClick = {
                    // Check if premium filters are used
                    val isPremiumFilterUsed = selectedZodiacs.isNotEmpty() || heightRange != 150f..190f
                    
                    if (isPremiumFilterUsed && !com.nova.app.data.CurrentUser.isPremium) {
                        // Redirect to Premium
                        onShowPremium()
                    } else {
                        // Apply Filters
                        onApplyFilters(
                            currentFilters.copy(
                                isAiEnabled = isAiEnabled,
                                genderPreference = genderPreference,
                                ageRange = ageRange,
                                maxDistance = maxDistance
                            )
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(NovaNeonPink, NovaElectricPurple)),
                            RoundedCornerShape(50)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (!com.nova.app.data.CurrentUser.isPremium && (selectedZodiacs.isNotEmpty() || heightRange != 150f..190f)) 
                            "Nova Stars ile Uygula 🔒" 
                        else 
                            "Uygula (140+ Kişi Bulundu)",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
