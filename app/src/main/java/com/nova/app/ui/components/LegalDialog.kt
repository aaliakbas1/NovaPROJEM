package com.nova.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun LegalDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(600.dp)
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Yasal Bilgilendirme",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    LegalSection(
                        title = "1. Kullanıcı Sözleşmesi",
                        content = "Bu uygulama üzerinden sunulan hizmetlerden yararlanan kullanıcılar, aşağıdaki şartları kabul etmiş sayılırlar. (Buraya avukatınızın hazırladığı detaylı kullanım şartları gelmelidir.)"
                    )
                    
                    LegalSection(
                        title = "2. Gizlilik Politikası",
                        content = "Kullanıcı verilerinin nasıl toplandığı, kullanıldığı ve saklandığına dair detaylar. (Google Play ve App Store politikalarına uygun olmalıdır.)"
                    )
                    
                    LegalSection(
                        title = "3. KVKK Aydınlatma Metni",
                        content = "6698 sayılı Kişisel Verilerin Korunması Kanunu uyarınca, kişisel verilerinizin işlenmesi hakkında bilgilendirme. Veri Sorumlusu: Nova App A.Ş. (Buraya KVKK metni gelmelidir.)"
                    )
                    
                    LegalSection(
                        title = "4. Açık Rıza Metni",
                        content = "Özel nitelikli kişisel verileriniz (örneğin konum, fotoğraflar) için açık rızanız gerekmektedir."
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kapat")
                }
            }
        }
    }
}

@Composable
fun LegalSection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
