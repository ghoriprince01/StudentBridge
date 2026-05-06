package com.example.studentbridge.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.studentbridge.model.Post
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.HomeViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(navController: NavController, postId: String, vm: HomeViewModel = viewModel()) {
    val posts by vm.posts.collectAsState()
    val post = posts.find { it.id == postId }
    val currentUserId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        if (post != null) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .background(Color.White)
            ) {
                // Main Post Content
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = post.authorImageUrl,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text("@${post.authorUniversity.replace(" ", "").lowercase()}", color = Color.Gray, fontSize = 14.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, null) }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(post.content, fontSize = 18.sp, lineHeight = 26.sp)

                    if (post.imageUrl.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        AsyncImage(
                            model = post.imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.FillWidth
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        "${formatDetailedTime(post.timestamp)} • ${post.category}",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )

                    HorizontalDivider(Modifier.padding(vertical = 16.dp), color = Color(0xFFF3F4F6))

                    Row {
                        Text(fontWeight = FontWeight.Bold, text = "${post.likes} ")
                        Text(color = Color.Gray, text = "Likes")
                        Spacer(Modifier.width(20.dp))
                        Text(fontWeight = FontWeight.Bold, text = "${post.comments} ")
                        Text(color = Color.Gray, text = "Comments")
                    }

                    HorizontalDivider(Modifier.padding(vertical = 16.dp), color = Color(0xFFF3F4F6))

                    // Action Icons
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        val isLiked = post.likedBy.contains(currentUserId)
                        IconButton(onClick = {}) { Icon(Icons.Default.ChatBubbleOutline, null, tint = Color.Gray) }
                        IconButton(onClick = {}) { Icon(Icons.Default.Repeat, null, tint = Color.Gray) }
                        IconButton(onClick = { vm.toggleLike(post) }) {
                            Icon(
                                imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isLiked) Color.Red else Color.Gray
                            )
                        }
                        IconButton(onClick = {}) { Icon(Icons.Default.Share, null, tint = Color.Gray) }
                    }
                    
                    HorizontalDivider(Modifier.padding(top = 8.dp), color = Color(0xFFF3F4F6))
                }
                
                // Placeholder for Replies
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No replies yet", color = Color.Gray)
                }
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        }
    }
}

// Re-using formatTime logic
private fun formatDetailedTime(ts: Long): String {
    val diff = System.currentTimeMillis() - ts
    return when {
        diff < 3600000  -> "${diff/60000}m ago"
        diff < 86400000 -> "${diff/3600000}h ago"
        else            -> "${diff/86400000}d ago"
    }
}
