package com.example.bbshapp.domain.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Message(
    @DocumentId val id: String = "",
    val body: String = "",
    val title: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    var isRead: Boolean = false,
    val userId: String = "",
)
