package com.nova.app.ui.premium

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun NovaStarsScreen(
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A0526)) // Deep base
    ) {
        // 1. Cosmic Background (Nebula Effect)
        Box(modifier = Modifier.fillMaxSize()) {
            // Center Burst
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-100).dp)
                    .size(600.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFD700).copy(alpha = 0.2f), // Gold
                                NovaElectricPurple.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                    )
                    .blur(80.dp)
            )
            // Swirling Stars (Simulated with gradients)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize()
                    .background(
                        Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                NovaNeonPink.copy(alpha = 0.1f),
                                NovaElectricPurple.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp) // Space for bottom CTA
        ) {
            // 2. Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Hero Logo & Text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Stylized Logo (Placeholder for complex graphic)
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFD700), NovaElectricPurple)
                            ),
                            CircleShape
                        )
                        .border(4.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .border(4.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .shadow(elevation = 20.dp, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "N",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "NOVA STARS'a Yüksel",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = Brush.horizontalGradient(
                            listOf(Color.White, Color(0xFFFFD700)) // White to Gold
                        )
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Sınırları kaldır. Evrenin sana sunduğu\nen iyi eşleşmeleri keşfet.",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 3. Benefits Grid
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BenefitCard(
                        icon = Icons.Default.Visibility,
                        title = "Seni Beğenenleri Gör",
                        desc = "Kimlerin radarındasın? Hepsini anında gör.",
                        color = Color(0xFFFFD700), // Gold
                        modifier = Modifier.weight(1f)
                    )
                    BenefitCard(
                        icon = Icons.Outlined.AllInclusive,
                        title = "Sınırsız Kaydırma",
                        desc = "Limit yok. Dilediğin kadar profil gez.",
                        color = NovaElectricPurple,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BenefitCard(
                        icon = Icons.Default.RocketLaunch,
                        title = "AI Önceliklendirme",
                        desc = "Profilin %50 daha fazla görüntülensin.",
                        color = NovaNeonPink,
                        modifier = Modifier.weight(1f)
                    )
                    BenefitCard(
                        icon = Icons.Default.FilterList,
                        title = "Gelişmiş Filtreler",
                        desc = "Tam olarak aradığın kişiyi nokta atışı bul.",
                        color = Color(0xFF3B82F6), // Blue
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // 4. Pricing Options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                PricingCard(
                    months = "1 Ay",
                    price = "₺199",
                    isPopular = false,
                    modifier = Modifier.weight(1f)
                )
                PricingCard(
                    months = "6 Ay",
                    price = "₺129/ay",
                    isPopular = true,
                    modifier = Modifier.weight(1.2f)
                )
                PricingCard(
                    months = "12 Ay",
                    price = "₺99/ay",
                    isPopular = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. Bottom CTA
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xFF1A0526))
                    )
                )
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PulsingCTAButton(
                    text = "Nova Stars Ol (₺129/Ay)",
                    onPurchase = {
                        com.nova.app.data.CurrentUser.isPremium = true
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "İstediğin zaman iptal et. Şartlar ve Koşullar geçerlidir.",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun BenefitCard(
    icon: ImageVector,
    title: String,
    desc: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(160.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun PricingCard(
    months: String,
    price: String,
    isPopular: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isPopular) Color(0xFFFFD700) else Color.White.copy(alpha = 0.2f)
    val bgAlpha = if (isPopular) 0.15f else 0.05f
    val height = if (isPopular) 180.dp else 150.dp

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = bgAlpha))
            .border(if (isPopular) 2.dp else 1.dp, borderColor, RoundedCornerShape(24.dp))
    ) {
        if (isPopular) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color(0xFFFFD700))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "EN POPÜLER ⭐",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = months,
                color = Color.White,
                fontSize = if (isPopular) 20.sp else 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = price,
                color = if (isPopular) Color(0xFFFFD700) else Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun PulsingCTAButton(text: String, onPurchase: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )

    Button(
        onClick = onPurchase,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .shadow(16.dp, RoundedCornerShape(50)),
            // .shadow(16.dp, NovaNeonPink.copy(alpha = 0.4f), RoundedCornerShape(50)), // spotColor issue
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFFFD700), NovaNeonPink)
                    ),
                    RoundedCornerShape(50)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
