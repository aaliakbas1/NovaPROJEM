
package com.nova.app.ui.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nova.app.ui.components.GlassButton
import com.nova.app.ui.components.GradientButton
import com.nova.app.ui.theme.NovaDarkBackground

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onTermsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // Background Image with Blur and Darkening
        AsyncImage(
            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDGicGNiFNpx_N8L7Rm1hY4T80EDYPaL-302b50NdQqByHI79sE_Mhyj7sGaxBk_gjvwpIVHiMnzYZE5trDcA8KIvO_cETPZe3908coTW_OW-BqtdBhFTITLRBTpW8O_jgd9jFLLIHshXH-VLAbNTK9xPkAzCY3vc_cf35Hhfknqt-H8Tu8nV_xXjPyMT0WyixBpJShHTNXpsgllIOPmr1j2MKDvMuNbj9DyZnGAiBYoOWaqsfdODHyLLnEx3WYTsuqkjuww3I3gBg",
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(2.dp),
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToScale(0.7f, 0.7f, 0.7f, 1f) }) // Brightness 0.7
        )

        // Gradient Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NovaDarkBackground.copy(alpha = 0.5f),
                            NovaDarkBackground,
                            NovaDarkBackground
                        )
                    )
                )
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Text(
                    text = "nova",
                    color = Color.White,
                    fontSize = 60.sp, // 6xl approx
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-2).sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                // Headline
                Text(
                    text = "Yıldızların Ötesinde Bağ Kur.",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // Center Image
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuBWWN9JiOAFXK1ugVGcbPDFChxiLSEGbN-VtuqrL7PDJseGMmmgZinqB9GWYGcYVkPBevvLzNF1mR-8zg63IUDyBNL_KvihoCg25ouLZM5G1gdzxJ-RxJ5orbj8V1GbEKMvrxz_WXz_pksIduBZs5pBeZG8Hp9ZexEz6ev2rJr4vdDqWGZgqyzFLw-q_Lv0Cvk-URjiAXUrhlm2l783XdDL509nuZWVyeb9TeAaZMkZJOxmxGcuPY_ZJjctBKqO2LNMr-NkhRNak7I",
                    contentDescription = "Futuristic Orb",
                    modifier = Modifier
                        .size(300.dp) // max-w-xs approx
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GradientButton(
                    text = "Hesap Oluştur",
                    onClick = onCreateAccountClick,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                GlassButton(
                    text = "Giriş Yap",
                    onClick = onLoginClick,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Şartlar ve Gizlilik",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onTermsClick() }
                )
            }
        }
    }
}
