package com.nova.app.ui.onboarding

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nova.app.R
import com.nova.app.data.PreferenceManager
import com.nova.app.ui.components.GradientCard
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.scale

data class QuizQuestion(
    val id: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String? = null
)

@Composable
fun QuickMatchQuizScreen(onFinished: () -> Unit) {
    val questions = remember {
        listOf(
            QuizQuestion("weekend", "İdeal hafta sonun?", "🏠 Netflix & Chill", "🌲 Doğaya Kaçış"),
            QuizQuestion("relationship", "İlişkide hangisi daha önemli?", "🔥 Tutku", "🤝 Güven"),
            QuizQuestion("time", "Sabah insanı mı, gece kuşu mu?", "☀️ Sabah", "🌙 Gece"),
            QuizQuestion("decision", "Kararlarını nasıl alırsın?", "🧠 Mantıkla", "❤️ Hislerimle"),
            QuizQuestion("date", "İlk buluşmada hesap?", "💸 Alman Usulü", "🍷 Ben Öderim", "🤷 Fark Etmez")
        )
    }

    var currentQuestionIndex by remember { mutableStateOf(0) }
    var matchCount by remember { mutableStateOf(3) }
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Progress Bar Animation
    val progress by animateIntAsState(
        targetValue = ((currentQuestionIndex + 1) * 100) / questions.size,
        label = "progress"
    )

    // Match Counter Animation (Slot machine effect)
    val animatedMatchCount by animateIntAsState(
        targetValue = matchCount,
        animationSpec = tween(durationMillis = 500),
        label = "matchCount"
    )

    if (currentQuestionIndex < questions.size) {
        val currentQuestion = questions[currentQuestionIndex]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Text(
                text = stringResource(id = R.string.quiz_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Bar
            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Question Card
            GradientCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Options
                    QuizOptionButton(text = currentQuestion.optionA) {
                        // Save answer logic here (PreferenceManager)
                        PreferenceManager.saveQuizAnswer(context, currentQuestion.id, currentQuestion.optionA)
                        com.nova.app.domain.NovaAnalytics.logEvent("quiz_answer", mapOf("question" to currentQuestion.id, "answer" to currentQuestion.optionA))
                        matchCount += (2..4).random() // Gamification: Increase matches
                        if (currentQuestionIndex < questions.size - 1) {
                            currentQuestionIndex++
                        } else {
                            com.nova.app.domain.NovaAnalytics.logEvent("quiz_completed")
                            onFinished()
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    QuizOptionButton(text = currentQuestion.optionB) {
                        PreferenceManager.saveQuizAnswer(context, currentQuestion.id, currentQuestion.optionB)
                        com.nova.app.domain.NovaAnalytics.logEvent("quiz_answer", mapOf("question" to currentQuestion.id, "answer" to currentQuestion.optionB))
                        matchCount += (2..4).random()
                        if (currentQuestionIndex < questions.size - 1) {
                            currentQuestionIndex++
                        } else {
                            com.nova.app.domain.NovaAnalytics.logEvent("quiz_completed")
                            onFinished()
                        }
                    }

                    if (currentQuestion.optionC != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        QuizOptionButton(text = currentQuestion.optionC) {
                            matchCount += (2..4).random()
                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                            } else {
                                onFinished()
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Counter
            Text(
                text = "${stringResource(id = R.string.quiz_match_potential)} $animatedMatchCount",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun QuizOptionButton(text: String, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "scale"
    )


    Button(
        onClick = {
            isPressed = true
            // Delay slightly to show animation before action
            // In a real app, we might use interactionSource
            onClick() // The onClick passed here must NOT contain composable calls
            isPressed = false 
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.2f),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(text = text, fontSize = 18.sp)
    }
}
