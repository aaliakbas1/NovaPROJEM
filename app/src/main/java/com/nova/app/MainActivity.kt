package com.nova.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.nova.app.data.PreferenceManager
import com.nova.app.data.SupabaseClient
import com.nova.app.domain.NovaAnalytics
import com.nova.app.ui.MainScreen
import com.nova.app.ui.auth.LoginScreen
import com.nova.app.ui.auth.RegisterScreen
import com.nova.app.ui.onboarding.NotificationPrimingScreen
import com.nova.app.ui.onboarding.OnboardingScreen
import com.nova.app.ui.onboarding.ProfileCreationBasicInfoScreen
import com.nova.app.ui.welcome.WelcomeScreen
import com.nova.app.ui.theme.NovaTheme
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Supabase
        SupabaseClient.initialize(this)
        
        // Enable Edge-to-Edge
        enableEdgeToEdge()
        
        // Load saved data
        PreferenceManager.loadCurrentUser(this)
        
        // Log App Open
        NovaAnalytics.logEvent("app_open")
        
        setContent {
            NovaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NovaApp()
                }
            }
        }
    }
}

@Composable
fun NovaApp() {
    // Check initial auth state
    val sessionStatus by SupabaseClient.client.auth.sessionStatus.collectAsState(initial = SessionStatus.LoadingFromStorage)
    
    // -1: Login, -2: Register, 0: Onboarding, 1: Notification, 2: Main, 3: Quiz, 4: Teaser, 5: Welcome, 100: Splash
    var currentScreen by remember { mutableStateOf(100) } 
    val scope = rememberCoroutineScope()
    val authRepository = remember { com.nova.app.data.auth.SupabaseAuthRepository() }
    val context = LocalContext.current

    LaunchedEffect(sessionStatus) {
        when (sessionStatus) {
            is SessionStatus.Authenticated -> {
                // Only go to Main if we are not already in Profile Creation flow (Screen 6)
                // And not explicitly navigating there from Login/Register
                if (currentScreen != 6) {
                    currentScreen = 2 // Go to Main
                }
            }
            is SessionStatus.NotAuthenticated -> {
                // Check if user has seen onboarding
                if (PreferenceManager.hasSeenOnboarding(context)) {
                    currentScreen = 5 // Welcome (Login/Register)
                } else {
                    currentScreen = 0 // Onboarding
                }
            }
            else -> { /* Loading */ }
        }
    }

    var showLegalDialog by remember { mutableStateOf(false) }

    // Back Navigation Handling
    androidx.activity.compose.BackHandler(enabled = currentScreen != 5 && currentScreen != 2 && currentScreen != 0) {
        currentScreen = when (currentScreen) {
            -1 -> 5 // Login -> Welcome
            -2 -> 5 // Register -> Welcome
            6 -> -1 // ProfileCreation -> Login (or Welcome)
            7 -> 6 // BasicInfo -> PhotoScreen
            11 -> 7 // Details -> BasicInfo
            8 -> 11 // Interests -> Details
            9 -> 8 // Bio -> Interests
            10 -> 10 // Success -> No Back (Wait for redirect)
            1 -> 0 // Notification -> Onboarding
            3 -> 1 // Quiz -> Notification
            4 -> 3 // Result -> Quiz
            else -> 5 // Default back to Welcome
        }
    }

    if (showLegalDialog) {
        com.nova.app.ui.components.LegalDialog(
            onDismiss = { showLegalDialog = false }
        )
    }

    when (currentScreen) {
        5 -> WelcomeScreen(
            onLoginClick = { currentScreen = -1 },
            onCreateAccountClick = { currentScreen = -2 },
            onTermsClick = { showLegalDialog = true }
        )
        -1 -> LoginScreen(
            onLoginSuccess = { currentScreen = 2 }, // Go to Main Screen (Returning User)
            onNavigateToRegister = { currentScreen = -2 }
        )
        -2 -> RegisterScreen(
            onRegisterSuccess = { currentScreen = 6 }, // Go to Profile Creation
            onNavigateToLogin = { currentScreen = -1 }
        )
        6 -> com.nova.app.ui.onboarding.ProfileCreationPhotoScreen(
            onBackClick = { currentScreen = -2 },
            onContinueClick = { currentScreen = 7 }, // Go to Basic Info
            onSkipClick = { currentScreen = 7 } // Go to Basic Info even if skipped
        )
        7 -> ProfileCreationBasicInfoScreen(
            onBackClick = { currentScreen = 6 },
            onContinueClick = { currentScreen = 11 } // Go to Details
        )
        11 -> com.nova.app.ui.onboarding.ProfileCreationDetailsScreen(
            onBackClick = { currentScreen = 7 },
            onContinueClick = { currentScreen = 8 } // Go to Interests
        )
        8 -> com.nova.app.ui.onboarding.ProfileCreationInterestsScreen(
            onBackClick = { currentScreen = 11 }, // Back to Details
            onContinueClick = { currentScreen = 9 } // Go to Bio
        )
        9 -> com.nova.app.ui.onboarding.ProfileCreationBioScreen(
            onBackClick = { currentScreen = 8 },
            onCompleteClick = { currentScreen = 10 } // Go to Success
        )
        10 -> com.nova.app.ui.onboarding.ProfileCreationSuccessScreen(
            onAnimationComplete = { currentScreen = 2 } // Go to Main Screen
        )
        0 -> OnboardingScreen(onFinished = { currentScreen = 1 })
        1 -> NotificationPrimingScreen(
            onPermissionGranted = { currentScreen = 3 }, // Go to Quiz
            onSkip = { currentScreen = 3 } // Go to Quiz
        )
        3 -> com.nova.app.ui.onboarding.QuickMatchQuizScreen(
            onFinished = { currentScreen = 4 } // Go to Teaser
        )
        4 -> com.nova.app.ui.onboarding.TeaserResultScreen(
            onShowMatches = { 
                PreferenceManager.setHasSeenOnboarding(context, true)
                currentScreen = 5 // Go to Welcome Screen
            } 
        )
        2 -> MainScreen(
            onLogout = {
                scope.launch {
                    authRepository.signOut()
                    currentScreen = 5 // Go back to Welcome
                }
            }
        )
        100 -> com.nova.app.ui.SplashScreen()
    }
}
