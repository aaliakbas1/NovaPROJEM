package com.nova.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nova.app.data.auth.SupabaseAuthRepository
import com.nova.app.ui.components.GradientButton
import com.nova.app.ui.theme.NovaDarkBackground
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onNavigateToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val authRepository = remember { SupabaseAuthRepository() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBackground)
    ) {
        // Background Image
        AsyncImage(
            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDGicGNiFNpx_N8L7Rm1hY4T80EDYPaL-302b50NdQqByHI79sE_Mhyj7sGaxBk_gjvwpIVHiMnzYZE5trDcA8KIvO_cETPZe3908coTW_OW-BqtdBhFTITLRBTpW8O_jgd9jXFLIHshXH-VLAbNTK9xPkAzCY3vc_cf35Hhfknqt-H8Tu8nV_xXjPyMT0WyixBpJShHTNXpsgllIOPmr1j2MKDvMuNbj9DyZnGAiBYoOWaqsfdODHyLLnEx3WYTsuqkjuww3I3gBg",
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(2.dp),
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToScale(0.7f, 0.7f, 0.7f, 1f) })
        )

        // Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NovaDarkBackground.copy(alpha = 0.3f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            Text(
                text = "NOVA",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 4.sp,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Glass Card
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Aramıza Katıl",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Email Input
                    GlassTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "E-posta Adresi"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Input
                    GlassTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Şifre",
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onPasswordToggle = { passwordVisible = !passwordVisible }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Error Message
                    if (error != null) {
                        Text(
                            text = com.nova.app.ui.auth.mapAuthError(error), // Use the helper from LoginScreen
                            color = NovaNeonPink,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 16.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    // Register Button
                    GradientButton(
                        text = if (isLoading) "Kayıt Olunuyor..." else "Kayıt Ol",
                        onClick = {
                            if (!isLoading) {
                                scope.launch {
                                    isLoading = true
                                    error = null
                                    val result = authRepository.signUp(email, password)
                                    isLoading = false
                                    if (result.isSuccess) {
                                        onRegisterSuccess()
                                    } else {
                                        // Pass the raw message to the mapper
                                        error = result.exceptionOrNull()?.message
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Login Link
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Zaten hesabın var mı? ",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Giriş Yap",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { onNavigateToLogin() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Footer Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.2f)
                )
                Text(
                    text = "Veya şununla devam et",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Divider(
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.2f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Social Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                SocialLoginButton(text = "G") { /* TODO */ } // Google
                SocialLoginButton(text = "A") { /* TODO */ } // Apple
                SocialLoginButton(text = "F") { /* TODO */ } // Facebook
            }
        }
    }
}
