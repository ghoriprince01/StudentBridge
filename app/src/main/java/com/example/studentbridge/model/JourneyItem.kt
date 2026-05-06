package com.example.studentbridge.model

data class JourneyItem(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val status: String = "Pending", // "Approved", "Active", "Done", "InProgress"
    val actionLabel: String = "",
    val order: Int = 0
)