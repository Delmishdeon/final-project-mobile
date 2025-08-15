package com.example.firebase_map_assignment.data

data class FeedbackData(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val feedback: String = "",
    val sentiment: String = "", // "satisfied", "not satisfied", "somewhat satisfied"
    val timestamp: Long = System.currentTimeMillis()
)
