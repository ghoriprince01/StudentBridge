package com.example.studentbridge.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.studentbridge.model.Event
import com.example.studentbridge.ui.components.BottomNavBar
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.HomeViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun EventsScreen(navController: NavController, vm: HomeViewModel = viewModel()) {
    val events by vm.upcomingEvents.collectAsState()
    var selectedFilter by remember { mutableStateOf("All Events") }

    Scaffold(
        topBar = {
            Column(Modifier.background(Color.White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(model = "", contentDescription = null,
                        modifier = Modifier.size(36.dp).clip(CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text("StudentBridge", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Notifications, null, tint = PrimaryBlue)
                }
                // Filters
                Row(Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All Events","Academic","Social").forEach { f ->
                        FilterChip(
                            selected = selectedFilter == f,
                            onClick = { selectedFilter = f },
                            label = { Text(f, fontSize = 12.sp) },
                            leadingIcon = if (f != "All Events") ({
                                Icon(Icons.Default.School, null, Modifier.size(14.dp))
                            }) else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                // Search bar
                OutlinedTextField(
                    value = "", onValueChange = {},
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp),
                    placeholder = { Text("Search meetups, workshops", color = Color.LightGray, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                    trailingIcon = { Icon(Icons.Default.MyLocation, null, tint = PrimaryBlue) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFFE5E7EB))
                )
            }
        },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            items(events) { event -> EventDetailCard(event) }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun EventDetailCard(event: Event) {
    val db   = FirebaseFirestore.getInstance()
    val uid  = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var joined by remember { mutableStateOf(event.joinedUserIds.contains(uid)) }

    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)) {
        Column {
            // Image placeholder with city background
            Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color(0xFFCFE2F3)))

            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF16A34A)) {
                        Text(event.category.uppercase(), Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        Text(" ${event.attendees} Joined", fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(event.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(4.dp))
                Text(event.description, fontSize = 13.sp, color = Color.Gray, lineHeight = 18.sp)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${event.date} • ${event.time}", fontSize = 13.sp)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(event.location, fontSize = 13.sp)
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (!joined) {
                            db.collection("events").document(event.id)
                                .update("joinedUserIds", event.joinedUserIds + uid,
                                    "attendees", event.attendees + 1)
                            joined = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (joined) Color(0xFF10B981) else PrimaryBlue)
                ) { Text(if (joined) "✓ Joined!" else "Join Event", fontWeight = FontWeight.SemiBold) }

                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = {}, Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Default.Directions, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Route")
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = {}, Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Default.BookmarkBorder, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save")
                    }
                }
            }
        }
    }
}