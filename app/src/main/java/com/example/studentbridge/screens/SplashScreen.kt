package com.example.studentbridge.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1000), label = ""
    )

    LaunchedEffect(Unit) {
        delay(2000)
        val dest = if (FirebaseAuth.getInstance().currentUser != null)
            Screen.Home.route else Screen.Login.route
        navController.navigate(dest) { popUpTo(Screen.Splash.route) { inclusive = true } }
    }

    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF0F4FF), Color(0xFFE8EFFF)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // App icon
            Box(
                Modifier.size(100.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF6C63FF), PrimaryBlue))),
                contentAlignment = Alignment.Center
            ) {
                Text("🎓", fontSize = 40.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text("StudentBridge", fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = Color(0xFF1A1A2E))
            Spacer(Modifier.height(48.dp))
            Text("SYNCHRONIZING", fontSize = 12.sp, color = PrimaryBlue, letterSpacing = 2.sp)
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(
                Modifier.size(24.dp),
                color = PrimaryBlue,
                strokeWidth = 2.dp
            )
        }
    }
}