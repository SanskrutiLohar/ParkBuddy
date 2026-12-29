package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.auth.AuthState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.theme.ParkBluePrimary
import com.example.ui.theme.ParkCyanAccent

@Composable
fun ParkBuddyRoot(
    authViewModel: AuthViewModel = viewModel(),
    parkBuddyViewModel: ParkBuddyViewModel = viewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()

    Crossfade(
        targetState = authState,
        label = "AuthStateCrossfade"
    ) { state ->
        when (state) {
            is AuthState.Loading -> {
                // Short Splash screen with "P" logo
                SplashScreen()
            }

            is AuthState.LoggedOut -> {
                // Login / Sign Up Screen
                AuthScreen(
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onLogin = { email, pass, role, rememberMe ->
                        authViewModel.login(email, pass, role, rememberMe)
                    },
                    onSignUp = { name, email, phone, pass, confirmPass, role, terms ->
                        authViewModel.signUp(name, email, phone, pass, confirmPass, role, terms)
                    },
                    onClearError = {
                        authViewModel.clearError()
                    }
                )
            }

            is AuthState.LoggedIn -> {
                // Show Welcome message in snackbar if present
                LaunchedEffect(state.welcomeMessage) {
                    state.welcomeMessage?.let { msg ->
                        parkBuddyViewModel.showSnackbar(msg)
                        authViewModel.clearWelcomeMessage()
                    }
                }

                // Main App Experience
                ParkBuddyApp(
                    currentUser = state.user,
                    onLogout = {
                        authViewModel.logout()
                    },
                    viewModel = parkBuddyViewModel
                )
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ParkBluePrimary, ParkCyanAccent)
                )
            )
            .testTag("auth_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "P",
                    color = ParkBluePrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 44.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Park",
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    color = Color.White
                )
                Text(
                    text = "Buddy",
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Text(
                text = "Finding your perfect spot...",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp
            )
        }
    }
}
