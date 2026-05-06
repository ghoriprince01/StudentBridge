package com.example.studentbridge.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.AuthState
import com.example.studentbridge.viewmodel.AuthViewModel

@Composable
fun LoginScreen(navController: NavController, vm: AuthViewModel) {
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    val authState by vm.authState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            Toast.makeText(context, "Welcome back!", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color.White).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("StudentBridge", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        Spacer(Modifier.height(8.dp))
        Text("Welcome back", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text("Sign in to your account", color = Color.Gray, fontSize = 14.sp)
        Spacer(Modifier.height(32.dp))
        FieldLabel("Email")
        RoundedField(email, { email = it }, "your@email.com", KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        FieldLabel("Password")
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFFE5E7EB), focusedBorderColor = PrimaryBlue)
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { vm.login(email, password) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            enabled = authState !is AuthState.Loading
        ) {
            if (authState is AuthState.Loading)
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Sign In", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
        if (authState is AuthState.Error) {
            Spacer(Modifier.height(8.dp))
            Text((authState as AuthState.Error).msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Don't have an account? ", color = Color.Gray, fontSize = 13.sp)
            Text("Register", color = PrimaryBlue, fontSize = 13.sp,
                modifier = Modifier.clickable { navController.navigate(Screen.Register.route) })
        }
    }
}