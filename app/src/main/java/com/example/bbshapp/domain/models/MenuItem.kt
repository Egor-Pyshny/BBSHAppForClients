package com.example.bbshapp.domain.models

import kotlinx.serialization.Serializable

@Serializable
sealed interface MenuItem {
    val id: String
    val title: String
    val imageUrl: String
    val description: String?
    val sizes: List<SizePrice>
    val availability: Map<String, Boolean>
}