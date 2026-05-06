package com.example.studentbridge.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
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
import com.example.studentbridge.model.getFlagByCountryName
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.ui.components.BottomNavBar
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.SearchViewModel

@Composable
fun SearchScreen(navController: NavController, vm: SearchViewModel = viewModel()) {
    var query     by remember { mutableStateOf("") }
    val results   by vm.results.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val filter    by vm.filter.collectAsState()
    val countries by vm.countries.collectAsState()
    val followingIds by vm.followingIds.collectAsState()

    Scaffold(
        topBar = {
            Column(Modifier.background(Color.White).padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Explore", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {}) { Icon(Icons.Default.Notifications, null, tint = Color.Gray) }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it; vm.search(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by name, university or city", fontSize = 14.sp, color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = PrimaryBlue) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF3F4F6),
                        focusedContainerColor = Color(0xFFF3F4F6),
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = PrimaryBlue
                    ),
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(countries) { c ->
                        FilterChip(
                            selected = filter == c,
                            onClick = { vm.setFilter(c) },
                            label = { Text(c, fontSize = 12.sp) },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFF3F4F6),
                                labelColor = Color.Gray
                            ),
                            border = null
                        )
                    }
                }
            }
        },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            if (results.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Default.SearchOff, null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Spacer(Modifier.height(16.dp))
                        Text("No students found", fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(
                            if (query.isEmpty()) "There are no other students registered yet." 
                            else "No results match your search \"$query\"",
                            fontSize = 14.sp, color = Color.Gray, 
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding).background(Color.White),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(results) { user ->
                        Column {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { navController.navigate(Screen.ChatDetail.create(user.uid)) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    AsyncImage(
                                        model = user.profileImageUrl.ifEmpty { "https://ui-avatars.com/api/?name=${user.firstName}+${user.lastName}&background=random" },
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF3F4F6)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text(
                                        getFlagByCountryName(user.homeCountry),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .wrapContentSize(Alignment.Center),
                                        fontSize = 12.sp
                                    )
                                }
                                
                                Spacer(Modifier.width(16.dp))
                                
                                Column(Modifier.weight(1f)) {
                                    Text("${user.firstName} ${user.lastName}",
                                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                                    Text(user.university, fontSize = 13.sp, color = Color.Gray, maxLines = 1)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                                        Text(" ${user.city}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }

                                Button(
                                    onClick = { navController.navigate(Screen.ChatDetail.create(user.uid)) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimaryBlue.copy(alpha = 0.1f),
                                        contentColor = PrimaryBlue
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Chat", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 12.dp),
                                thickness = 1.dp,
                                color = Color(0xFFF3F4F6)
                            )
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}
