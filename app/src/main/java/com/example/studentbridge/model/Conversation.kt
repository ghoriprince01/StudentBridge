package com.example.studentbridge.model

data class Conversation(
    val chatId: String = "",
    val otherUser: User? = null,
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0
)