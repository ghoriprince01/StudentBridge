package com.example.studentbridge.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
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
import com.example.studentbridge.model.Post
import com.example.studentbridge.navigation.Screen
import com.example.studentbridge.ui.components.BottomNavBar
import com.example.studentbridge.ui.theme.*
import com.example.studentbridge.viewmodel.HomeViewModel

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.example.studentbridge.model.allCountries
import com.example.studentbridge.model.getFlagByCountryName

@Composable
fun HomeScreen(navController: NavController, vm: HomeViewModel = viewModel()) {
    val posts            by vm.posts.collectAsState()
    val nearby           by vm.nearbyStudents.collectAsState()
    val events           by vm.upcomingEvents.collectAsState()
    val user             by vm.currentUserData.collectAsState()
    val category         by vm.selectedCategory.collectAsState()
    val checklist        by vm.checklist.collectAsState()
    val selectedDest     by vm.selectedDestination.collectAsState()
    val isUploading      by vm.isUploading.collectAsState()
    val postSuccess      by vm.postSuccess.collectAsState()
    val errorMessage     by vm.errorMessage.collectAsState()
    val currentUserId    = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }
    
    var showPostDialog   by remember { mutableStateOf(false) }
    var showCountryMenu  by remember { mutableStateOf(false) }
    var newPostText      by remember { mutableStateOf("") }
    var postCategory     by remember { mutableStateOf("All Posts") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isEcoMode        by remember { mutableStateOf(false) }

    // Redirect to home and close dialog after successful upload
    LaunchedEffect(postSuccess) {
        if (postSuccess) {
            showPostDialog = false
            newPostText = ""
            selectedImageUri = null
            vm.resetPostSuccess()
            // "Redirect" to homepage by navigating to home route (clears stack or refreshes)
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
            }
        }
    }
    
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    Scaffold(
        topBar = {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (!isEcoMode) {
                    AsyncImage(
                        model = "https://ui-avatars.com/api/?name=${user?.firstName}+${user?.lastName}&background=random",
                        contentDescription = null,
                        modifier = Modifier.size(36.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(PrimaryBlue.copy(0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(user?.firstName?.take(1) ?: "S", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text("StudentBridge", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {}) { Icon(Icons.Default.Notifications, null, tint = Color.Gray) }
            }
        },
        bottomBar = { BottomNavBar(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showPostDialog = true },
                containerColor = PrimaryBlue, contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Default.Add, null) }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).background(BackgroundGray)) {

            // Greeting
            item {
                Column(Modifier.background(Color.White).padding(16.dp)) {
                    Text("Hi, ${user?.firstName ?: ""}! 👋", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text("Ready for your new journey in ${user?.city ?: "London"}?", color = Color.Gray, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = "", onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search for roommates, events, or guide", color = Color.LightGray, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFFE5E7EB))
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModeChip(
                            selected = isEcoMode,
                            onClick = { isEcoMode = true },
                            label = "Eco Mode",
                            icon = Icons.Default.Bolt,
                            description = "Efficiency first",
                            modifier = Modifier.weight(1f)
                        )
                        ModeChip(
                            selected = !isEcoMode,
                            onClick = { isEcoMode = false },
                            label = "Visual Mode",
                            icon = Icons.Default.AutoAwesome,
                            description = "Experience first",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Quick Checklist
            item {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Quick Checklist", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.weight(1f))
                    // Country Selector
                    Box {
                        Surface(
                            modifier = Modifier.clickable { showCountryMenu = true },
                            shape = RoundedCornerShape(16.dp),
                            color = PrimaryBlue.copy(alpha = 0.1f)
                        ) {
                            Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                val flag = getFlagByCountryName(selectedDest)
                                Text("$flag ${if (selectedDest.isEmpty()) "Select Country" else selectedDest}", 
                                    color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.ArrowDropDown, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            }
                        }
                        DropdownMenu(
                            expanded = showCountryMenu,
                            onDismissRequest = { showCountryMenu = false },
                            modifier = Modifier.heightIn(max = 300.dp)
                        ) {
                            allCountries.forEach { country ->
                                DropdownMenuItem(
                                    text = { Text("${country.flag} ${country.name}") },
                                    onClick = {
                                        vm.setDestination(country.name)
                                        showCountryMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(checklist) { item ->
                        val color = when(item.state) {
                            "Success" -> Color(0xFF10B981)
                            "Warning" -> Color(0xFFF59E0B)
                            "Error"   -> Color(0xFFEF4444)
                            else      -> Color.Gray
                        }
                        ChecklistCard(
                            id = item.id,
                            title = item.title, 
                            status = item.status, 
                            statusColor = color, 
                            modifier = Modifier.width(160.dp).clickable {
                                navController.navigate(Screen.ChecklistDetail.create(selectedDest, item.id))
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Nearby Students
            item {
                SectionHeader(if (selectedDest.isEmpty()) "Nearby Students" else "Students in $selectedDest", "See Map") { navController.navigate(Screen.Map.route) }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(nearby) { student ->
                        NearbyStudentCard(
                            name = "${student.firstName} ${student.lastName}",
                            university = student.university,
                            distance = "0.5km",
                            imageUrl = student.profileImageUrl,
                            isEcoMode = isEcoMode,
                            onClick = { navController.navigate(Screen.ChatDetail.create(student.uid)) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Community Feed
            item {
                SectionHeader("Community Feed", "") {}
                // Post creation box (Twitter Style)
                if (!isEcoMode) {
                    Row(Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
                        AsyncImage(model = "https://ui-avatars.com/api/?name=${user?.firstName}+${user?.lastName}&background=random", contentDescription = null,
                            modifier = Modifier.size(44.dp).clip(CircleShape).clickable { navController.navigate(Screen.Profile.route) }, 
                            contentScale = ContentScale.Crop)
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(24.dp))
                                .clickable { showPostDialog = true },
                            color = Color(0xFFF3F4F6),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                        ) {
                            Text("What's happening?",
                                Modifier.padding(horizontal = 16.dp, vertical = 10.dp), 
                                color = Color.Gray, fontSize = 15.sp)
                        }
                    }
                    HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 8.dp)
                }
                // Filter chips
                Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(), 
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All Posts", "Housing", "Visa Help").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { vm.loadPosts(cat) },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Posts
            items(posts) { post -> 
                PostCard(
                    post = post, 
                    currentUserId = currentUserId,
                    isEcoMode = isEcoMode,
                    onLike = { vm.toggleLike(post) },
                    onClick = { navController.navigate(Screen.PostDetail.create(post.id)) }
                ) 
                HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 1.dp)
            }

            // Upcoming Events
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Upcoming Events", "Explore") { navController.navigate(Screen.Events.route) }
            }
            items(events.take(2)) { event ->
                EventListItem(event.title, event.location, event.date)
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showPostDialog) {
        AlertDialog(
            onDismissRequest = { 
                if (!isUploading) {
                    showPostDialog = false
                    vm.clearError()
                }
            },
            title = { Text("New Post") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = newPostText,
                        onValueChange = { newPostText = it },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        placeholder = { Text("What's on your mind?") }
                    )
                    
                    Spacer(Modifier.height(12.dp))
                    
                    if (selectedImageUri != null) {
                        Box(Modifier.fillMaxWidth().height(150.dp)) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { selectedImageUri = null },
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp).background(Color.Black.copy(0.5f), CircleShape)
                            ) {
                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Add Photo")
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = errorMessage!!,
                            color = Color.Red,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Category", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All Posts","Housing","Visa Help").forEach { cat ->
                            FilterChip(
                                selected = postCategory == cat,
                                onClick = { postCategory = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val canPost = (newPostText.isNotBlank() || selectedImageUri != null)
                TextButton(
                    onClick = { vm.createPost(newPostText, postCategory, selectedImageUri) },
                    enabled = canPost && !isUploading
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PrimaryBlue, strokeWidth = 2.dp)
                    } else {
                        Text("Post", color = if (canPost) PrimaryBlue else Color.Gray)
                    }
                }
            },
            dismissButton = { 
                if (!isUploading) {
                    TextButton(onClick = { 
                        showPostDialog = false 
                        vm.clearError()
                    }) { Text("Cancel") }
                }
            }
        )
    }
}

@Composable
fun ModeChip(selected: Boolean, onClick: () -> Unit, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PrimaryBlue.copy(alpha = 0.1f) else Color.White,
        border = BorderStroke(1.dp, if (selected) PrimaryBlue else Color(0xFFE5E7EB))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PrimaryBlue else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) PrimaryBlue else Color.Black
                )
                Text(
                    text = description,
                    fontSize = 10.sp,
                    color = if (selected) PrimaryBlue.copy(alpha = 0.7f) else Color.Gray
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, action: String, onAction: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(Modifier.weight(1f))
        if (action.isNotEmpty())
            Text(action, color = PrimaryBlue, fontSize = 13.sp, modifier = Modifier.clickable(onClick = onAction))
    }
}

@Composable
fun ChecklistCard(id: String, title: String, status: String, statusColor: Color, modifier: Modifier) {
    val icon = when {
        id.contains("visa") || id.contains("permit") || id.contains("cas") -> Icons.Default.Verified
        id.contains("passport") -> Icons.Default.ContactPage
        id.contains("health") || id.contains("nhs") || id.contains("oshc") -> Icons.Default.HealthAndSafety
        id.contains("bank") -> Icons.Default.AccountBalance
        id.contains("housing") || id.contains("accommodation") -> Icons.Default.HomeWork
        id.contains("sim") -> Icons.Default.SimCard
        id.contains("travel") -> Icons.Default.Flight
        id.contains("packing") -> Icons.Default.Luggage
        id.contains("university") || id.contains("enroll") || id.contains("i20") || id.contains("coe") -> Icons.Default.School
        else -> Icons.Default.Description
    }

    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6))
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(PrimaryBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                }
                Box(Modifier.size(8.dp).clip(CircleShape).background(statusColor))
            }
            
            Column {
                Text(
                    title, 
                    fontSize = 13.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = Color.Black,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(status, fontSize = 11.sp, color = statusColor, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun NearbyStudentCard(name: String, university: String, distance: String,
                      imageUrl: String, isEcoMode: Boolean = false, onClick: () -> Unit) {
    Card(Modifier.width(if (isEcoMode) 150.dp else 130.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)) {
        if (!isEcoMode) {
            Column {
                AsyncImage(model = if (imageUrl.isNotEmpty()) imageUrl else "https://ui-avatars.com/api/?name=$name&background=random", contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                    contentScale = ContentScale.Crop)
                Column(Modifier.padding(8.dp)) {
                    Text(name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("$university • $distance", fontSize = 10.sp, color = Color.Gray)
                }
            }
        } else {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(PrimaryBlue.copy(0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(name.take(1), color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(distance, fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun PostCard(post: Post, currentUserId: String, isEcoMode: Boolean = false, onLike: () -> Unit, onClick: () -> Unit) {
    val isLiked = post.likedBy.contains(currentUserId)
    
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(Color.White)
            .padding(12.dp)
    ) {
        // Left: Avatar
        if (!isEcoMode) {
            AsyncImage(
                model = "https://ui-avatars.com/api/?name=${post.authorName}&background=random",
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
        } else {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(post.authorName.take(1), color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.width(8.dp))
        }
        
        // Right: Content
        Column(Modifier.weight(1f)) {
            // Header: Name, Handle, Time
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    post.authorName, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = if (isEcoMode) 14.sp else 15.sp,
                    maxLines = 1
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "@${post.authorUniversity.replace(" ", "").lowercase()} • ${formatTime(post.timestamp)}", 
                    fontSize = if (isEcoMode) 12.sp else 13.sp, 
                    color = Color.Gray,
                    maxLines = 1
                )
                if (post.category != "All Posts" && !isEcoMode) {
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFFEBF5FF)) {
                        Text(post.category, Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            color = PrimaryBlue, fontSize = 10.sp)
                    }
                }
            }
            
            Spacer(Modifier.height(4.dp))
            
            // Content
            Text(post.content, fontSize = if (isEcoMode) 14.sp else 15.sp, lineHeight = if (isEcoMode) 18.sp else 20.sp, color = Color.Black)
            
            if (post.imageUrl.isNotEmpty() && !isEcoMode) {
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Spacer(Modifier.height(if (isEcoMode) 8.dp else 12.dp))
            
            // Actions (Twitter style row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reply
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {}) {
                    Icon(Icons.Default.ChatBubbleOutline, null, tint = Color.Gray, modifier = Modifier.size(if (isEcoMode) 16.dp else 18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${post.comments}", fontSize = 12.sp, color = Color.Gray)
                }
                
                if (!isEcoMode) {
                    // Retweet (Simulated)
                    Icon(Icons.Default.Repeat, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
                
                // Like
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onLike)) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isLiked) Color.Red else Color.Gray,
                        modifier = Modifier.size(if (isEcoMode) 16.dp else 18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${post.likes}", 
                        fontSize = 12.sp, 
                        color = if (isLiked) Color.Red else Color.Gray
                    )
                }
                
                // Share
                Icon(Icons.Default.Share, null, tint = Color.Gray, modifier = Modifier.size(if (isEcoMode) 16.dp else 18.dp))
            }
        }
    }
}

@Composable
fun PostActionChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable {}) {
        Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 12.sp, color = PrimaryBlue)
    }
}

@Composable
fun EventListItem(title: String, location: String, date: String) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(52.dp), shape = RoundedCornerShape(10.dp), color = Color(0xFFF0F4FF)) {
                Icon(Icons.Default.Event, null, tint = PrimaryBlue,
                    modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("$location • $date", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

fun formatTime(ts: Long): String {
    val diff = System.currentTimeMillis() - ts
    return when {
        diff < 3600000  -> "${diff/60000}m ago"
        diff < 86400000 -> "${diff/3600000}h ago"
        else            -> "${diff/86400000}d ago"
    }
}