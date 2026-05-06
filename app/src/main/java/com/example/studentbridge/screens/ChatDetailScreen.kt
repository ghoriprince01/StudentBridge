package com.example.studentbridge.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.example.studentbridge.ui.theme.PrimaryBlue
import com.example.studentbridge.viewmodel.ChatViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatDetailScreen(
    navController: NavController,
    otherUserId: String,
    vm: ChatViewModel = viewModel()
) {
    val messages  by vm.messages.collectAsState()
    val otherUser by vm.otherUser.collectAsState()
    val isTyping  by vm.isTyping.collectAsState()
    val myUid     = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var text      by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(otherUserId) {
        vm.loadMessages(otherUserId)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty())
            listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        containerColor = Color(0xFFF5F7FA),
        topBar = {
            Surface(shadowElevation = 4.dp, color = Color.White) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        vm.setTyping(otherUserId, false)
                        navController.popBackStack()
                    }) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.Black)
                    }

                    AsyncImage(
                        model = otherUser?.profileImageUrl?.ifEmpty {
                            "https://ui-avatars.com/api/?name=${otherUser?.firstName}+${otherUser?.lastName}&background=1A56DB&color=fff"
                        },
                        contentDescription = null,
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF3F4F6)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            "${otherUser?.firstName ?: ""} ${otherUser?.lastName ?: ""}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                        AnimatedContent(
                            targetState = isTyping,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "typing"
                        ) { typing ->
                            if (typing) {
                                Text("typing...", fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.Medium)
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Online", fontSize = 12.sp, color = Color(0xFF10B981))
                                }
                            }
                        }
                    }

                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Videocam, null, tint = PrimaryBlue)
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.MoreVert, null, tint = Color.Gray)
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 8.dp) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { newText ->
                            text = newText
                            vm.setTyping(otherUserId, newText.isNotBlank())
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...", color = Color.LightGray, fontSize = 14.sp) },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            focusedBorderColor = PrimaryBlue,
                            unfocusedContainerColor = Color(0xFFF9FAFB),
                            focusedContainerColor = Color(0xFFF9FAFB)
                        ),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (text.isNotBlank()) {
                                vm.sendMessage(otherUserId, text)
                                vm.setTyping(otherUserId, false)
                                text = ""
                            }
                        })
                    )

                    Spacer(Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                vm.sendMessage(otherUserId, text)
                                vm.setTyping(otherUserId, false)
                                text = ""
                            }
                        },
                        modifier = Modifier.size(46.dp).clip(CircleShape)
                            .background(if (text.isNotBlank()) PrimaryBlue else Color(0xFFE5E7EB))
                    ) {
                        Icon(
                            Icons.Default.Send, null,
                            tint = if (text.isNotBlank()) Color.White else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item { Spacer(Modifier.height(8.dp)) }

            // Group messages by date
            val grouped = messages.groupBy { msg ->
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(msg.timestamp))
            }

            grouped.forEach { (date, msgs) ->
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFE5E7EB)) {
                            Text(
                                formatDateHeader(date),
                                Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                fontSize = 11.sp, color = Color.Gray
                            )
                        }
                    }
                }
                items(msgs) { msg ->
                    MessageBubble(
                        text      = msg.text,
                        isMine    = msg.senderId == myUid,
                        timestamp = msg.timestamp,
                        isRead    = msg.isRead,
                        avatarUrl = otherUser?.profileImageUrl ?: ""
                    )
                }
            }

            // Typing indicator
            if (isTyping) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AsyncImage(
                            model = otherUser?.profileImageUrl?.ifEmpty {
                                "https://ui-avatars.com/api/?name=${otherUser?.firstName}&background=random"
                            },
                            contentDescription = null,
                            modifier = Modifier.size(28.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(topStart=16.dp, topEnd=16.dp, bottomStart=4.dp, bottomEnd=16.dp),
                            color = Color.White, shadowElevation = 1.dp
                        ) {
                            Row(
                                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(3) {
                                    Box(Modifier.size(6.dp).clip(CircleShape).background(Color.Gray))
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
fun MessageBubble(
    text: String,
    isMine: Boolean,
    timestamp: Long,
    isRead: Boolean,
    avatarUrl: String
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            AsyncImage(
                model = avatarUrl.ifEmpty { "https://ui-avatars.com/api/?name=User&background=random" },
                contentDescription = null,
                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFF3F4F6)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(6.dp))
        }

        Column(horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
            Surface(
                shape = RoundedCornerShape(
                    topStart    = 18.dp,
                    topEnd      = 18.dp,
                    bottomStart = if (isMine) 18.dp else 4.dp,
                    bottomEnd   = if (isMine) 4.dp else 18.dp
                ),
                color           = if (isMine) PrimaryBlue else Color.White,
                shadowElevation = 1.dp,
                modifier        = Modifier.widthIn(max = 280.dp)
            ) {
                Text(
                    text,
                    Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    color     = if (isMine) Color.White else Color.Black,
                    fontSize  = 15.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
            ) {
                Text(
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp)),
                    fontSize = 10.sp, color = Color.Gray
                )
                if (isMine) {
                    Spacer(Modifier.width(3.dp))
                    Icon(
                        if (isRead) Icons.Default.DoneAll else Icons.Default.Done,
                        null,
                        modifier = Modifier.size(14.dp),
                        tint     = if (isRead) PrimaryBlue else Color.Gray
                    )
                }
            }
        }

        if (!isMine) Spacer(Modifier.width(48.dp))
    }
}

private fun formatDateHeader(dateStr: String): String {
    val today     = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        .format(Date(System.currentTimeMillis() - 86400000))
    return when (dateStr) {
        today     -> "Today"
        yesterday -> "Yesterday"
        else      -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            .format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)!!)
    }
}