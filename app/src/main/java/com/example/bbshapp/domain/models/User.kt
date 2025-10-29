package com.example.bbshapp.domain.models

import com.google.firebase.firestore.DocumentId
import kotlinx.serialization.Serializable

@Serializable
data class User(
    @DocumentId val id: String = "",
    val phone: String = "",
    val fcmToken: String = "",
    val name: String? = null,
    val surname: String? = null,
    val banned: Boolean = false,
    val favourites: List<String> = listOf(),
)
