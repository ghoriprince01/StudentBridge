package com.example.studentbridge.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import android.net.Uri
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.navigation.NavController
import com.example.studentbridge.model.allCountries
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.AuthState
import com.example.studentbridge.viewmodel.AuthViewModel
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, vm: AuthViewModel) {
    val user by vm.currentUser.collectAsState()
    val authState by vm.authState.collectAsState()
    val db = FirebaseFirestore.getInstance()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var university by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var homeCountry by remember { mutableStateOf("") }
    var destCountry by remember { mutableStateOf("") }
    var isLoadingData by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var retryTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(user, retryTrigger) {
        val currentUser = user
        if (currentUser == null) {
            isLoadingData = false
            return@LaunchedEffect
        }
        
        // Listen to the document in real-time instead of a one-time get
        db.collection("users").document(currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message ?: "Failed to load profile data"
                    isLoadingData = false
                    return@addSnapshotListener
                }
                
                if (snapshot != null && snapshot.exists()) {
                    val u = snapshot.toObject(com.example.studentbridge.model.User::class.java)
                    u?.let {
                        firstName = it.firstName
                        lastName = it.lastName
                        bio = it.bio
                        university = it.university
                        city = it.city
                        homeCountry = it.homeCountry
                        destCountry = it.destinationCountry
                    }
                }
                errorMessage = null
                isLoadingData = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (isLoadingData) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else if (errorMessage != null && !errorMessage!!.contains("offline", ignoreCase = true)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(errorMessage!!, color = Color.Red, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { 
                        isLoadingData = true
                        errorMessage = null
                        retryTrigger++
                    }) {
                        Text("Retry")
                    }
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (errorMessage != null) { // Show a small warning if offline but allowing edit
                    Text("You are offline. Some data might be missing.", color = Color.Gray, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                }

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                    FieldLabel("First Name")
                    RoundedField(firstName, { firstName = it }, "First Name")
                    Spacer(Modifier.height(16.dp))

                    FieldLabel("Last Name")
                    RoundedField(lastName, { lastName = it }, "Last Name")
                    Spacer(Modifier.height(16.dp))

                    FieldLabel("Bio")
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        placeholder = { Text("Tell us about yourself...", color = Color.LightGray) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            focusedBorderColor = PrimaryBlue
                        )
                    )
                    Spacer(Modifier.height(16.dp))

                    FieldLabel("University")
                    RoundedField(university, { university = it }, "University")
                    Spacer(Modifier.height(16.dp))

                    FieldLabel("City")
                    RoundedField(city, { city = it }, "City")
                    Spacer(Modifier.height(16.dp))

                    FieldLabel("Home Country")
                    DropdownField(value = homeCountry, onValueChange = { homeCountry = it },
                        placeholder = "Home Country", options = allCountries)
                    Spacer(Modifier.height(16.dp))

                    FieldLabel("Destination Country")
                    DropdownField(value = destCountry, onValueChange = { destCountry = it },
                        placeholder = "Destination Country", options = allCountries)

                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = {
                            vm.updateProfile(
                                firstName = firstName,
                                lastName = lastName,
                                bio = bio,
                                university = university,
                                city = city,
                                homeCountry = homeCountry,
                                destinationCountry = destCountry
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        enabled = authState !is AuthState.Loading
                    ) {
                        if (authState is AuthState.Loading) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Save Changes", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        }
                    }
                    
                    if (authState is AuthState.Error) {
                        Text((authState as AuthState.Error).msg, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
                    }
                }
                
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
