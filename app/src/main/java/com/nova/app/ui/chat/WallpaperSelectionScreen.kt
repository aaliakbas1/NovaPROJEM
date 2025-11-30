package com.nova.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

@Composable
fun WallpaperSelectionScreen(
    onBack: () -> Unit,
    viewModel: ChatViewModel = viewModel()
) {
    // Get options from ViewModel
    val wallpapers = viewModel.availableWallpapers

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A0526))
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Duvar Kağıdı Seç",
                color = Color.White,
                fontSize = 20.sp
            )
        }

        // Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(wallpapers.size) { index ->
                WallpaperItem(
                    colors = wallpapers[index],
                    onClick = {
                        viewModel.setWallpaper(index)
                        onBack()
                    }
                )
            }
        }
    }
}

@Composable
fun WallpaperItem(
    colors: List<Color>,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(0.6f) // Phone aspect ratio
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(colors))
            .clickable(onClick = onClick)
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
    )
}
