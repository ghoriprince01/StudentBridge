package com.example.studentbridge.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.studentbridge.ui.components.BottomNavBar
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.AuthState
import com.example.studentbridge.viewmodel.AuthViewModel
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.model.getFlagByCountryName
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, authViewModel: AuthViewModel) {
    val userData by authViewModel.userProfile.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val isLoaded by authViewModel.isInitialLoadComplete.collectAsState()
    
    val context = LocalContext.current

    LaunchedEffect(authState) {
        val currentAuthState = authState
        if (currentAuthState is AuthState.Error) {
            Toast.makeText(context, currentAuthState.msg, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(bottomBar = { BottomNavBar(navController) }) { padding ->
        if (!isLoaded) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = PrimaryBlue)
                    Spacer(Modifier.height(16.dp))
                    Text("Connecting...", color = Color.Gray)
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                // Header
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    Box(Modifier.fillMaxWidth().height(150.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF6C63FF), PrimaryBlue))))
                    
                    Box(Modifier.align(Alignment.BottomCenter)) {
                        val nameForAvatar = "${userData?.firstName ?: "Student"}+${userData?.lastName ?: ""}"
                        
                        AsyncImage(
                            model = "https://ui-avatars.com/api/?name=$nameForAvatar&background=random&size=128",
                            contentDescription = "Profile Photo",
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .border(4.dp, Color.White, CircleShape)
                                .background(Color(0xFFF3F4F6)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${userData?.firstName ?: "Student"} ${userData?.lastName ?: ""}",
                        fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(getFlagByCountryName(userData?.homeCountry ?: ""), fontSize = 16.sp)
                        Spacer(Modifier.width(6.dp))
                        Text("${userData?.homeCountry ?: "Home"} → ${userData?.destinationCountry ?: "Dest"}",
                            color = PrimaryBlue, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.width(6.dp))
                        Text(getFlagByCountryName(userData?.destinationCountry ?: ""), fontSize = 16.sp)
                    }
                    
                    Text(userData?.university ?: "University Name", color = Color.Gray, fontSize = 14.sp)
                    
                    Spacer(Modifier.height(24.dp))
                    
                    // Stats
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ProfileStat("Posts", "0")
                        ProfileStat("Connections", "0")
                        ProfileStat("Visa", userData?.visaStatus ?: "Pending")
                    }

                    Spacer(Modifier.height(24.dp))

                    // Bio
                    if (!userData?.bio.isNullOrEmpty()) {
                        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                            Text("Bio", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(userData?.bio ?: "", color = Color.DarkGray, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }

                    // User Info
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            InfoItem(Icons.Default.Email, "Email", userData?.email ?: "N/A")
                            InfoItem(Icons.Default.LocationOn, "Current City", userData?.city ?: "N/A")
                            InfoItem(Icons.Default.Cake, "Joined", formatJoinedDate(userData?.createdAt ?: 0))
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    
                    OutlinedButton(
                        onClick = { navController.navigate(Screen.EditProfile.route) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Profile Details")
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            authViewModel.logout()
                            navController.navigate("login") { popUpTo(0) { inclusive = true } }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Logout, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Logout from Account")
                    }
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun InfoItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, color = Color.Gray, fontSize = 11.sp)
            Text(value, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}

fun formatJoinedDate(timestamp: Long): String {
    if (timestamp == 0L) return "Recently"
    val sdf = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
