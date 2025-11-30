package com.nova.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun VoicePlayer(
    voiceUrl: String,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    
    // Simulate playback
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            val startTime = System.currentTimeMillis()
            val duration = 5000L // 5 seconds dummy duration
            
            while (isPlaying && progress < 1f) {
                val elapsedTime = System.currentTimeMillis() - startTime
                progress = (elapsedTime / duration.toFloat()).coerceIn(0f, 1f)
                delay(50) // Update every 50ms
                
                if (progress >= 1f) {
                    isPlaying = false
                    progress = 0f
                }
            }
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { 
                    isPlaying = !isPlaying 
                    if (isPlaying) println("Playing: $voiceUrl")
                },
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            ) {
                Icon(
                    if (isPlaying) Icons.Default.PlayArrow else Icons.Default.PlayArrow, // Use Pause icon if available, sticking to Play for simplicity or import Pause
                    contentDescription = if (isPlaying) "Duraklat" else "Oynat",
                    tint = Color.White
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Visualizer / Progress Bar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // Background track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                )
                
                // Progress indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(4.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                )
                
                // Animated waves (only when playing)
                if (isPlaying) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(10) {
                            val infiniteTransition = rememberInfiniteTransition()
                            val height by infiniteTransition.animateFloat(
                                initialValue = 4f,
                                targetValue = 16f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(300, delayMillis = it * 50, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                )
                            )
                            
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(height.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), CircleShape)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = if (isPlaying) "0:0${(progress * 5).toInt()}" else "0:05",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
