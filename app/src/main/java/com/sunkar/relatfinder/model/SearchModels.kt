package com.sunkar.relatfinder.model

data class SearchPost(
    val id: String = "",
    val authorId: String = "",
    val authorEmail: String = "",
    val title: String = "",
    val category: String = "Игры",
    val format: String = "Онлайн",
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class PostResponse(
    val id: String = "",
    val postId: String = "",
    val postTitle: String = "",
    val senderId: String = "",
    val senderEmail: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
