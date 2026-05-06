package com.example.studentbridge.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.studentbridge.model.getFlagByCountryName
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistDetailScreen(
    navController: NavController,
    country: String,
    itemId: String,
    vm: HomeViewModel = viewModel()
) {
    val checklist by vm.checklist.collectAsState()
    val item = checklist.find { it.id == itemId }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(country) {
        vm.setDestination(country)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${getFlagByCountryName(country)} $country Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        if (item != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val icon = when (item.state) {
                                "Success" -> Icons.Default.CheckCircle
                                "Warning" -> Icons.Default.Warning
                                "Error" -> Icons.Default.Error
                                else -> Icons.Default.Info
                            }
                            val color = when (item.state) {
                                "Success" -> Color(0xFF10B981)
                                "Warning" -> Color(0xFFF59E0B)
                                "Error" -> Color(0xFFEF4444)
                                else -> Color.Gray
                            }
                            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        }
                        
                        Spacer(Modifier.height(16.dp))
                        
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryBlue.copy(alpha = 0.1f)
                        ) {
                            Text(
                                "Status: ${item.status}",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                        
                        Spacer(Modifier.height(24.dp))
                        
                        Text("Explanation", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            item.description,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = Color.DarkGray
                        )
                        
                        Spacer(Modifier.height(32.dp))
                        
                        if (item.websiteUrl.isNotEmpty()) {
                            Button(
                                onClick = { uriHandler.openUri(item.websiteUrl) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Icon(Icons.Default.Info, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Visit Official Website")
                            }
                        } else {
                            Button(
                                onClick = { /* Mark as done or take action */ },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Take Action")
                            }
                        }
                    }
                }
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Item not found")
            }
        }
    }
}
