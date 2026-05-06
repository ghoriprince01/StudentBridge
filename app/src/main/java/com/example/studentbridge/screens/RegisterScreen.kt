package com.example.studentbridge.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import androidx.navigation.NavController
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.model.Country
import com.example.studentbridge.model.allCountries
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.AuthState
import com.example.studentbridge.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, vm: AuthViewModel) {
    var firstName   by remember { mutableStateOf("") }
    var lastName    by remember { mutableStateOf("") }
    var email       by remember { mutableStateOf("") }
    var password    by remember { mutableStateOf("") }
    var showPass    by remember { mutableStateOf(false) }
    var homeCountry by remember { mutableStateOf("") }
    var destCountry by remember { mutableStateOf("") }
    var university  by remember { mutableStateOf("") }
    var city        by remember { mutableStateOf("") }
    val authState   by vm.authState.collectAsState()
    val context     = LocalContext.current

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
                vm.logout()
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).msg, Toast.LENGTH_LONG).show()
            }
            else -> {}
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color.White)
            .verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        // Header
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("StudentBridge", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { navController.navigate(Screen.Login.route) }) {
                Text("In", color = PrimaryBlue)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Create your account", fontWeight = FontWeight.Bold, fontSize = 26.sp)
        Text("Let's get you set up with your student profile.", color = Color.Gray, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))

        // Fields
        FieldLabel("First Name")
        RoundedField(value = firstName, onValueChange = { firstName = it }, placeholder = "Alex")
        Spacer(Modifier.height(12.dp))

        FieldLabel("Last Name")
        RoundedField(value = lastName, onValueChange = { lastName = it }, placeholder = "Taylor")
        Spacer(Modifier.height(12.dp))

        FieldLabel("Email Address")
        RoundedField(value = email, onValueChange = { email = it },
            placeholder = "alex.taylor@email.com",
            keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))

        FieldLabel("Password")
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("••••••••", color = Color.LightGray) },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFE5E7EB),
                focusedBorderColor = PrimaryBlue
            )
        )
        Spacer(Modifier.height(12.dp))

        FieldLabel("Home Country")
        DropdownField(value = homeCountry, onValueChange = { homeCountry = it },
            placeholder = "Select origin",
            options = allCountries)
        Spacer(Modifier.height(12.dp))

        FieldLabel("Destination Country")
        DropdownField(value = destCountry, onValueChange = { destCountry = it },
            placeholder = "Select destination",
            options = allCountries)
        Spacer(Modifier.height(12.dp))

        FieldLabel("University")
        RoundedField(value = university, onValueChange = { university = it },
            placeholder = "e.g. University of London")
        Spacer(Modifier.height(12.dp))

        FieldLabel("City")
        RoundedField(value = city, onValueChange = { city = it },
            placeholder = "e.g. London")
        
        Spacer(Modifier.height(28.dp))

        // Create Account button
        Button(
            onClick = { vm.register(firstName, lastName, email, password, homeCountry, destCountry, university, city) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            enabled = authState !is AuthState.Loading
        ) {
            if (authState is AuthState.Loading)
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else
                Text("Create Account →", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        if (authState is AuthState.Error) {
            Spacer(Modifier.height(8.dp))
            Text((authState as AuthState.Error).msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically) {
            Divider(Modifier.weight(1f)); Text("  OR JOIN WITH  ", color = Color.Gray, fontSize = 12.sp); Divider(Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            OutlinedButton(onClick = {}, Modifier.fillMaxWidth(0.6f).height(46.dp), shape = RoundedCornerShape(12.dp)) {
                Text("Google", fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Already have an account? ", color = Color.Gray, fontSize = 13.sp)
            Text("Sign In", color = PrimaryBlue, fontSize = 13.sp,
                modifier = Modifier.clickable { navController.navigate(Screen.Login.route) })
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(text, fontWeight = FontWeight.Medium, fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp))
}

@Composable
fun RoundedField(value: String, onValueChange: (String) -> Unit, placeholder: String,
                 keyboardType: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = Color.LightGray) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE5E7EB),
            focusedBorderColor = Color(0xFF1A56DB)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(value: String, onValueChange: (String) -> Unit,
                  placeholder: String, options: List<Country>) {
    var expanded by remember { mutableStateOf(false) }
    val selectedCountry = options.find { it.name == value }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = if (selectedCountry != null) "${selectedCountry.flag}  ${selectedCountry.name}" else value,
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(placeholder, color = Color.LightGray) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFE5E7EB),
                focusedBorderColor = PrimaryBlue
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White).fillMaxWidth()
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(option.flag, fontSize = 18.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(option.name)
                        }
                    },
                    onClick = { onValueChange(option.name); expanded = false }
                )
            }
        }
    }
}
