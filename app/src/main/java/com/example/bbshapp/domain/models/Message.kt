package com.example.bbshapp.domain.models

import com.google.firebase.Timestamp

data class Message(
    val body: String = "",
    val title: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val isRead: Boolean = false,
    val userId: String = "",
)
