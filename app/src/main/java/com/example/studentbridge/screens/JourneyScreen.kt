package com.example.studentbridge.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentbridge.ui.components.BottomNavBar
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.JourneyViewModel

@Composable
fun JourneyScreen(navController: NavController, vm: JourneyViewModel = viewModel()) {
    val items    by vm.journeyItems.collectAsState()
    val progress by vm.progress.collectAsState()
    val done     = items.count { it.status in listOf("Done","Approved","Active") }
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000),
        label = "progressAnimation"
    )

    Scaffold(
        topBar = {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(PrimaryBlue),
                    contentAlignment = Alignment.Center) {
                    Text("🎓", fontSize = 16.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text("StudentBridge", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.Notifications, null, tint = Color.Gray)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(32.dp).clip(CircleShape).background(Color.Gray))
            }
        },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            item {
                Card(Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxSize(),
                                color = PrimaryBlue,
                                strokeWidth = 8.dp,
                                trackColor = Color(0xFFE5E7EB)
                            )
                            Text("${(progress * 100).toInt()}%",
                                fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryBlue)
                        }
                        
                        Spacer(Modifier.width(20.dp))
                        
                        Column {
                            Text("Your Journey", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("$done of ${items.size} essentials completed",
                                fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // Mentor card
            item {
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)) {
                    Row(Modifier.padding(16.dp)) {
                        Box(Modifier.size(52.dp).clip(CircleShape).background(Color.LightGray))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("YOUR MENTOR: SARAH CHEN", fontSize = 10.sp,
                                color = PrimaryBlue, fontWeight = FontWeight.Bold)
                            Text("Ready for your big move to London?", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("I've prepared this guide to help you navigate the essentials.",
                                fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Journey items
            items(items) { item ->
                val statusColor = when (item.status) {
                    "Approved", "Active", "Done" -> Color(0xFF10B981)
                    "InProgress" -> Color(0xFFF59E0B)
                    else -> Color.Gray
                }
                val statusBg = when (item.status) {
                    "Approved", "Active", "Done" -> Color(0xFFDCFCE7)
                    "InProgress" -> Color(0xFFFEF3C7)
                    else -> Color(0xFFF3F4F6)
                }
                
                val itemIcon = when {
                    item.title.contains("Visa", ignoreCase = true) -> Icons.Default.Verified
                    item.title.contains("Health", ignoreCase = true) -> Icons.Default.HealthAndSafety
                    item.title.contains("Housing", ignoreCase = true) -> Icons.Default.HomeWork
                    item.title.contains("Bank", ignoreCase = true) -> Icons.Default.AccountBalance
                    item.title.contains("Transport", ignoreCase = true) -> Icons.Default.DirectionsBus
                    item.title.contains("University", ignoreCase = true) -> Icons.Default.School
                    else -> Icons.Default.Description
                }

                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(40.dp), shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF0F4FF)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(itemIcon, null,
                                    tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                                    modifier = Modifier.weight(1f))
                                if (item.status != "Pending") {
                                    Surface(shape = RoundedCornerShape(6.dp), color = statusBg) {
                                        Text(item.status, Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            Text(item.description, fontSize = 12.sp, color = Color.Gray)
                            if (item.actionLabel.isNotEmpty() && item.status !in listOf("Done","Approved","Active")) {
                                Spacer(Modifier.height(6.dp))
                                Button(onClick = { vm.updateStatus(item.id, "Done") },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("${item.actionLabel} →", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Pro tip card
            item {
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("PRO-TIP FROM SARAH", fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                        Text("Download the Uni-App early", fontWeight = FontWeight.Bold,
                            color = Color.White, fontSize = 16.sp)
                        Text("Most universities release their timetable and orientation schedules 2 weeks before classes start!",
                            fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = {},
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(0.5f))) {
                            Text("View Orientation Calendar ↗", fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(80.dp))
            }
        }
    }
}
