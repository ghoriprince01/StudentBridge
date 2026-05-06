package com.example.studentbridge.model

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val date: String = "",
    val time: String = "",
    val category: String = "Community",
    val imageUrl: String = "",
    val attendees: Int = 0,
    val joinedUserIds: List<String> = emptyList()
)