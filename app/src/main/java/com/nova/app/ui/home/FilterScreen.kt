package com.nova.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nova.app.data.FilterOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    currentFilters: FilterOptions,
    onApplyFilters: (FilterOptions) -> Unit,
    onDismiss: () -> Unit
) {
    var gender by remember { mutableStateOf(currentFilters.genderPreference) }
    var sleepChronotype by remember { mutableStateOf(currentFilters.sleepChronotype) }
    var loveLanguage by remember { mutableStateOf(currentFilters.loveLanguage) }
    
    // Temporary state for UI
    val scrollState = rememberScrollState()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text("Filtrele", style = MaterialTheme.typography.headlineSmall)
            
            Spacer(modifier = Modifier.height(16.dp))

            // Gender
            Text("Cinsiyet", style = MaterialTheme.typography.titleMedium)
            Row {
                val genderOptions = mapOf(
                    "All" to "Hepsi",
                    "Male" to "Erkek",
                    "Female" to "Kadın"
                )
                genderOptions.forEach { (key, label) ->
                    FilterChip(
                        selected = gender == key,
                        onClick = { gender = key },
                        label = { Text(label) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Niche: Sleep Chronotype
            Text("Uyku Düzeni 🦉☀️", style = MaterialTheme.typography.titleMedium)
            Row {
                val sleepOptions = mapOf(
                    "Early Bird" to "Sabahçı ☀️",
                    "Night Owl" to "Gece Kuşu 🦉"
                )
                sleepOptions.forEach { (key, label) ->
                    FilterChip(
                        selected = sleepChronotype == key,
                        onClick = { sleepChronotype = if (sleepChronotype == key) null else key },
                        label = { Text(label) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Niche: Love Language
            Text("Aşk Dili ❤️", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                val loveOptions = mapOf(
                    "Words" to "Sözler",
                    "Touch" to "Temas",
                    "Gifts" to "Hediye",
                    "Acts" to "Hizmet",
                    "Time" to "Zaman"
                )
                loveOptions.forEach { (key, label) ->
                    FilterChip(
                        selected = loveLanguage == key,
                        onClick = { loveLanguage = if (loveLanguage == key) null else key },
                        label = { Text(label) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onApplyFilters(
                        currentFilters.copy(
                            genderPreference = gender,
                            sleepChronotype = sleepChronotype,
                            loveLanguage = loveLanguage
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Uygula")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
