package com.example.studentbridge.model

data class Post(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorImageUrl: String = "",
    val authorUniversity: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val category: String = "All Posts", // "Housing", "Visa Help"
    val likes: Int = 0,
    val likedBy: List<String> = emptyList(),
    val comments: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)