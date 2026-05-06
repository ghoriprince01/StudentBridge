package com.example.studentbridge.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.ui.components.BottomNavBar
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.SearchViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(navController: NavController, vm: SearchViewModel = viewModel()) {
    val students by vm.results.collectAsState()
    var selectedStudent by remember { mutableStateOf<com.example.studentbridge.model.User?>(null) }
    val context = LocalContext.current
    
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
    }

    val cameraPos = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(51.5074, -0.1278), 13f)
    }

    LaunchedEffect(hasLocationPermission) {
        if (!hasLocationPermission) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            // Move camera to user location once if permission granted
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    cameraPos.position = CameraPosition.fromLatLngZoom(LatLng(it.latitude, it.longitude), 13f)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("StudentBridge", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.Notifications, null, tint = PrimaryBlue)
            }
        },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPos,
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
            ) {
                students.forEach { student ->
                    if (student.latitude != 0.0) {
                        Marker(
                            state = MarkerState(LatLng(student.latitude, student.longitude)),
                            title = "${student.firstName} ${student.lastName}",
                            onClick = { selectedStudent = student; false }
                        )
                    }
                }
            }

            // Filter chips on top
            Row(Modifier.padding(12.dp).align(Alignment.TopStart),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Country", "University").forEach { filter ->
                    Surface(shape = RoundedCornerShape(24.dp), color = Color.White,
                        shadowElevation = 4.dp) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(filter, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Selected student popup
            selectedStudent?.let { student ->
                Card(
                    Modifier.fillMaxWidth().padding(16.dp).align(Alignment.Center),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
                                .background(Color.LightGray))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${student.firstName} ${student.lastName}",
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(student.university, fontSize = 13.sp, color = Color.Gray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, null,
                                        tint = PrimaryBlue, modifier = Modifier.size(12.dp))
                                    Text(" 250m away", fontSize = 12.sp, color = PrimaryBlue)
                                }
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                                Text("VISA OK", Modifier.padding(6.dp, 3.dp),
                                    color = Color(0xFF16A34A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                navController.navigate(Screen.ChatDetail.create(student.uid))
                                selectedStudent = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) { Text("View Profile") }
                    }
                }
            }

            // Map controls
            Column(Modifier.align(Alignment.BottomStart).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MapControlButton(Icons.Default.Layers) {}
                MapControlButton(Icons.Default.MyLocation) {
                    if (hasLocationPermission) {
                        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                            location?.let {
                                cameraPos.move(com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude, it.longitude), 15f))
                            }
                        }
                    } else {
                        launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                }
            }

            // Navigate button
            Button(
                onClick = {},
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.Navigation, null)
                Spacer(Modifier.width(6.dp))
                Text("Navigate")
            }
        }
    }
}

@Composable
fun MapControlButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(Modifier.size(44.dp).clickable { onClick() }, shape = RoundedCornerShape(10.dp), shadowElevation = 4.dp) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(20.dp))
        }
    }
}